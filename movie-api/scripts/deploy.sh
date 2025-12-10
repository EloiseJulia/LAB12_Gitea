#!/bin/bash

# Movie API Deployment Script
# Usage: ./deploy.sh [environment] [action]

set -e

# Configuration
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"
TIMESTAMP=$(date '+%Y%m%d-%H%M%S')
DEPLOY_LOG="$PROJECT_ROOT/logs/deploy-$TIMESTAMP.log"

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Default values
ENVIRONMENT="production"
ACTION="deploy"
BUILD_NUMBER=${BUILD_NUMBER:-$TIMESTAMP}
DOCKER_REGISTRY=""
DOCKER_IMAGE_TAG="movie-api:$BUILD_NUMBER"

# Load environment specific configuration
load_config() {
    local env=$1
    local config_file="$SCRIPT_DIR/config/$env.sh"
    
    if [ -f "$config_file" ]; then
        source "$config_file"
    else
        echo -e "${RED}Config file not found: $config_file${NC}"
        exit 1
    fi
}

# Logging functions
log() {
    echo -e "${BLUE}[$(date '+%Y-%m-%d %H:%M:%S')]${NC} $1" | tee -a "$DEPLOY_LOG"
}

log_success() {
    echo -e "${GREEN}✓ $1${NC}" | tee -a "$DEPLOY_LOG"
}

log_error() {
    echo -e "${RED}✗ $1${NC}" | tee -a "$DEPLOY_LOG"
}

log_warning() {
    echo -e "${YELLOW}! $1${NC}" | tee -a "$DEPLOY_LOG"
}

# Check prerequisites
check_prerequisites() {
    log "Checking prerequisites..."
    
    local missing_deps=()
    
    # Check Docker
    if ! command -v docker &> /dev/null; then
        missing_deps+=("docker")
    else
        log_success "Docker is installed"
    fi
    
    # Check Docker Compose
    if ! command -v docker-compose &> /dev/null; then
        missing_deps+=("docker-compose")
    else
        log_success "Docker Compose is installed"
    fi
    
    # Check Java for building
    if [ "$ACTION" = "build" ] || [ "$ACTION" = "deploy" ]; then
        if ! command -v java &> /dev/null; then
            log_warning "Java not found, skipping Maven build"
        else
            log_success "Java is installed"
        fi
    fi
    
    # Check Maven
    if [ "$ACTION" = "build" ] && ! command -v mvn &> /dev/null; then
        log_warning "Maven not found, using Docker build instead"
    fi
    
    # Check kubectl if deploying to Kubernetes
    if [ "$DEPLOY_TARGET" = "kubernetes" ] && ! command -v kubectl &> /dev/null; then
        missing_deps+=("kubectl")
    fi
    
    if [ ${#missing_deps[@]} -gt 0 ]; then
        log_error "Missing dependencies: ${missing_deps[*]}"
        exit 1
    fi
}

# Create directory structure
create_directories() {
    log "Creating directory structure..."
    
    local directories=(
        "$PROJECT_ROOT/logs"
        "$PROJECT_ROOT/backups"
        "$PROJECT_ROOT/config"
        "$PROJECT_ROOT/secrets"
    )
    
    for dir in "${directories[@]}"; do
        if [ ! -d "$dir" ]; then
            mkdir -p "$dir"
            log_success "Created directory: $dir"
        fi
    done
}

# Backup current deployment
backup_deployment() {
    log "Creating backup of current deployment..."
    
    local backup_dir="$PROJECT_ROOT/backups/$TIMESTAMP"
    mkdir -p "$backup_dir"
    
    # Backup Docker Compose files
    cp "$PROJECT_ROOT/docker-compose.yml" "$backup_dir/" 2>/dev/null || true
    cp "$PROJECT_ROOT/docker-compose.prod.yml" "$backup_dir/" 2>/dev/null || true
    
    # Backup environment files
    cp "$PROJECT_ROOT/.env" "$backup_dir/" 2>/dev/null || true
    cp -r "$PROJECT_ROOT/config" "$backup_dir/" 2>/dev/null || true
    
    # Backup database (if running)
    if docker ps --format "{{.Names}}" | grep -q "postgres"; then
        log "Backing up database..."
        docker exec postgres pg_dump -U "$DB_USER" "$DB_NAME" > "$backup_dir/database-backup.sql" 2>/dev/null || \
            log_warning "Failed to backup database"
    fi
    
    log_success "Backup created: $backup_dir"
}

# Build the application
build_application() {
    log "Building application..."
    
    cd "$PROJECT_ROOT"
    
    # Clean previous builds
    if [ -d "target" ]; then
        rm -rf target/*
    fi
    
    # Option 1: Use Maven
    if command -v mvn &> /dev/null; then
        log "Building with Maven..."
        
        # Run tests
        if [ "$SKIP_TESTS" != "true" ]; then
            log "Running tests..."
            mvn clean test
        
            if [ $? -ne 0 ]; then
                log_error "Tests failed!"
                exit 1
            fi
        fi
        
        # Package application
        mvn clean package -DskipTests
        
        if [ $? -ne 0 ]; then
            log_error "Maven build failed!"
            exit 1
        fi
        
        log_success "Maven build completed"
        
    # Option 2: Use Docker
    else
        log "Building with Docker..."
        
        docker build -t "$DOCKER_IMAGE_TAG" .
        
        if [ $? -ne 0 ]; then
            log_error "Docker build failed!"
            exit 1
        fi
        
        log_success "Docker build completed"
    fi
    
    # If registry is specified, push the image
    if [ -n "$DOCKER_REGISTRY" ]; then
        log "Pushing image to registry..."
        
        docker tag "$DOCKER_IMAGE_TAG" "$DOCKER_REGISTRY/$DOCKER_IMAGE_TAG"
        docker push "$DOCKER_REGISTRY/$DOCKER_IMAGE_TAG"
        
        if [ $? -ne 0 ]; then
            log_error "Failed to push image to registry"
            exit 1
        fi
        
        log_success "Image pushed to registry: $DOCKER_REGISTRY/$DOCKER_IMAGE_TAG"
    fi
}

# Run database migrations
run_migrations() {
    log "Running database migrations..."
    
    cd "$PROJECT_ROOT"
    
    # Check if Flyway is configured
    if [ -f "flyway.conf" ] || [ -n "$FLYWAY_URL" ]; then
        if command -v flyway &> /dev/null; then
            flyway migrate
        else
            # Use Maven Flyway plugin
            if command -v mvn &> /dev/null; then
                mvn flyway:migrate
            else
                log_warning "Flyway not available, skipping migrations"
                return 0
            fi
        fi
        
        if [ $? -ne 0 ]; then
            log_error "Database migrations failed!"
            exit 1
        fi
        
        log_success "Database migrations completed"
    else
        log "No Flyway configuration found, skipping migrations"
    fi
}

# Deploy to Docker Compose
deploy_docker_compose() {
    log "Deploying with Docker Compose..."
    
    cd "$PROJECT_ROOT"
    
    # Stop existing services
    log "Stopping existing services..."
    docker-compose down --remove-orphans
    
    # Pull latest images if using registry
    if [ -n "$DOCKER_REGISTRY" ]; then
        log "Pulling latest images..."
        docker-compose pull
    fi
    
    # Start services
    log "Starting services..."
    docker-compose up -d
    
    # Wait for services to be healthy
    log "Waiting for services to be healthy..."
    sleep 30
    
    # Check service status
    if docker-compose ps | grep -q "Up"; then
        log_success "Services are running"
    else
        log_error "Some services failed to start"
        docker-compose logs
        exit 1
    fi
}

# Deploy to Kubernetes
deploy_kubernetes() {
    log "Deploying to Kubernetes..."
    
    # Apply configurations
    kubectl apply -f "$PROJECT_ROOT/k8s/namespace.yaml"
    kubectl apply -f "$PROJECT_ROOT/k8s/configmap.yaml"
    kubectl apply -f "$PROJECT_ROOT/k8s/secrets.yaml"
    kubectl apply -f "$PROJECT_ROOT/k8s/deployment.yaml"
    kubectl apply -f "$PROJECT_ROOT/k8s/service.yaml"
    kubectl apply -f "$PROJECT_ROOT/k8s/ingress.yaml"
    
    # Wait for rollout
    kubectl rollout status deployment/movie-api -n movie-api
    
    log_success "Kubernetes deployment completed"
}

# Perform health check
perform_health_check() {
    log "Performing health check..."
    
    # Give services time to start
    sleep 10
    
    # Run health check script
    if [ -f "$SCRIPT_DIR/health-check.sh" ]; then
        "$SCRIPT_DIR/health-check.sh" "$ENVIRONMENT"
        
        if [ $? -ne 0 ]; then
            log_error "Health check failed!"
            return 1
        fi
    else
        log_warning "Health check script not found, skipping"
    fi
    
    log_success "Health check passed"
}

# Perform rollback
perform_rollback() {
    log "Performing rollback..."
    
    local latest_backup=$(ls -td "$PROJECT_ROOT/backups"/* | head -1)
    
    if [ -z "$latest_backup" ]; then
        log_error "No backup found for rollback"
        exit 1
    fi
    
    log "Rolling back to backup: $latest_backup"
    
    # Stop current services
    cd "$PROJECT_ROOT"
    docker-compose down
    
    # Restore from backup
    cp "$latest_backup/docker-compose.yml" . 2>/dev/null || true
    cp "$latest_backup/.env" . 2>/dev/null || true
    
    # Restart services
    docker-compose up -d
    
    # Restore database if backup exists
    if [ -f "$latest_backup/database-backup.sql" ]; then
        log "Restoring database..."
        docker exec -i postgres psql -U "$DB_USER" "$DB_NAME" < "$latest_backup/database-backup.sql" || \
            log_warning "Failed to restore database"
    fi
    
    log_success "Rollback completed"
}

# Cleanup old backups and images
cleanup() {
    log "Cleaning up old resources..."
    
    # Keep only last 5 backups
    if [ -d "$PROJECT_ROOT/backups" ]; then
        cd "$PROJECT_ROOT/backups"
        ls -t | tail -n +6 | xargs rm -rf 2>/dev/null || true
        log_success "Old backups cleaned up"
    fi
    
    # Remove old Docker images (keep last 3)
    if command -v docker &> /dev/null; then
        docker images movie-api --format "{{.ID}} {{.CreatedAt}}" | \
            sort -rk 2 | tail -n +4 | cut -d' ' -f1 | \
            xargs docker rmi 2>/dev/null || true
        log_success "Old Docker images cleaned up"
    fi
    
    # Clean Docker system
    docker system prune -f 2>/dev/null || true
}

# Display deployment information
display_info() {
    log_success "Deployment completed successfully!"
    echo ""
    echo "=========================================="
    echo "Deployment Summary"
    echo "=========================================="
    echo "Environment: $ENVIRONMENT"
    echo "Build Number: $BUILD_NUMBER"
    echo "Timestamp: $TIMESTAMP"
    echo ""
    echo "Services Deployed:"
    echo "  - Movie API (Spring Boot)"
    echo "  - PostgreSQL Database"
    echo "  - Frontend (Vue.js)"
    echo "  - Monitoring (Prometheus + Grafana)"
    echo ""
    echo "Access URLs:"
    echo "  - API: http://localhost:8080"
    echo "  - API Documentation: http://localhost:8080/swagger-ui.html"
    echo "  - Frontend: http://localhost:80"
    echo "  - Grafana: http://localhost:3001"
    echo "  - Prometheus: http://localhost:9090"
    echo ""
    echo "Health Check:"
    echo "  Run: ./scripts/health-check.sh $ENVIRONMENT"
    echo ""
    echo "Logs:"
    echo "  View logs: docker-compose logs -f"
    echo "  Deployment log: $DEPLOY_LOG"
    echo "=========================================="
}

# Main deployment process
main() {
    # Create log directory
    mkdir -p "$(dirname "$DEPLOY_LOG")"
    
    log "Starting deployment process..."
    log "Environment: $ENVIRONMENT"
    log "Action: $ACTION"
    log "Build Number: $BUILD_NUMBER"
    
    # Load environment configuration
    load_config "$ENVIRONMENT"
    
    # Check prerequisites
    check_prerequisites
    
    # Create necessary directories
    create_directories
    
    case $ACTION in
        "deploy")
            # Backup current deployment
            backup_deployment
            
            # Build application
            build_application
            
            # Run migrations
            run_migrations
            
            # Deploy based on target
            case $DEPLOY_TARGET in
                "docker-compose")
                    deploy_docker_compose
                    ;;
                "kubernetes")
                    deploy_kubernetes
                    ;;
                *)
                    deploy_docker_compose
                    ;;
            esac
            
            # Health check
            perform_health_check || {
                log_error "Deployment failed health check, rolling back..."
                perform_rollback
                exit 1
            }
            
            # Cleanup
            cleanup
            
            # Display information
            display_info
            ;;
            
        "build")
            build_application
            ;;
            
        "migrate")
            run_migrations
            ;;
            
        "rollback")
            perform_rollback
            ;;
            
        "healthcheck")
            perform_health_check
            ;;
            
        "cleanup")
            cleanup
            ;;
            
        *)
            log_error "Unknown action: $ACTION"
            echo "Usage: $0 [environment] [action]"
            echo "Environments: production, staging, development"
            echo "Actions: deploy, build, migrate, rollback, healthcheck, cleanup"
            exit 1
            ;;
    esac
    
    log "Deployment process completed!"
}

# Parse command line arguments
while [[ $# -gt 0 ]]; do
    case $1 in
        --env)
            ENVIRONMENT="$2"
            shift 2
            ;;
        --action)
            ACTION="$2"
            shift 2
            ;;
        --build-number)
            BUILD_NUMBER="$2"
            shift 2
            ;;
        --registry)
            DOCKER_REGISTRY="$2"
            shift 2
            ;;
        --skip-tests)
            SKIP_TESTS="true"
            shift
            ;;
        --help)
            echo "Movie API Deployment Script"
            echo ""
            echo "Usage: $0 [options]"
            echo ""
            echo "Options:"
            echo "  --env <environment>    Deployment environment (default: production)"
            echo "  --action <action>      Action to perform: deploy, build, migrate, rollback, healthcheck, cleanup (default: deploy)"
            echo "  --build-number <num>   Build number (default: timestamp)"
            echo "  --registry <url>       Docker registry URL"
            echo "  --skip-tests          Skip running tests during build"
            echo "  --help                Show this help message"
            exit 0
            ;;
        *)
            if [[ $1 == --* ]]; then
                log_error "Unknown option: $1"
                exit 1
            else
                ENVIRONMENT="$1"
                shift
                if [[ $# -gt 0 ]] && [[ $1 != --* ]]; then
                    ACTION="$1"
                    shift
                fi
            fi
            ;;
    esac
done

# Start main process
trap 'log_error "Deployment interrupted!"; exit 1' INT TERM
main