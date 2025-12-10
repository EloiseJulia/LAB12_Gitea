#!/bin/bash

# Movie API Health Check Script
# Usage: ./health-check.sh [environment]

set -e

ENVIRONMENT=${1:-production}
TIMEOUT=30
RETRY_INTERVAL=5
MAX_RETRIES=6

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Configuration based on environment
case $ENVIRONMENT in
    production)
        API_URL="http://localhost:8080"
        DB_HOST="localhost"
        DB_PORT="5432"
        ;;
    staging)
        API_URL="http://staging.local:8080"
        DB_HOST="staging-db"
        DB_PORT="5432"
        ;;
    development)
        API_URL="http://localhost:8080"
        DB_HOST="localhost"
        DB_PORT="5432"
        ;;
    docker)
        API_URL="http://movie-api:8080"
        DB_HOST="postgres"
        DB_PORT="5432"
        ;;
    *)
        echo -e "${RED}Unknown environment: $ENVIRONMENT${NC}"
        exit 1
        ;;
esac

# Load environment variables
if [ -f "../.env" ]; then
    export $(grep -v '^#' ../.env | xargs)
fi

print_status() {
    echo -e "${BLUE}[$(date '+%Y-%m-%d %H:%M:%S')]${NC} $1"
}

print_success() {
    echo -e "${GREEN}✓ $1${NC}"
}

print_error() {
    echo -e "${RED}✗ $1${NC}"
}

print_warning() {
    echo -e "${YELLOW}! $1${NC}"
}

check_dependency() {
    if ! command -v $1 &> /dev/null; then
        print_error "$1 is not installed"
        exit 1
    fi
    print_success "$1 is installed"
}

check_port() {
    local host=$1
    local port=$2
    local service=$3
    
    if nc -z -w5 "$host" "$port" 2>/dev/null; then
        print_success "$service is listening on $host:$port"
        return 0
    else
        print_error "$service is not accessible on $host:$port"
        return 1
    fi
}

check_database() {
    print_status "Checking database connectivity..."
    
    if command -v psql &> /dev/null; then
        if PGPASSWORD="$DB_PASSWORD" psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$DB_NAME" -c "SELECT 1" &>/dev/null; then
            print_success "Database connection successful"
            
            # Check database health
            local query="SELECT 
                'Database Size: ' || pg_size_pretty(pg_database_size('$DB_NAME')) as db_size,
                'Connections: ' || count(*) as connections,
                'Cache Hit Ratio: ' || round(blks_hit*100/(blks_hit+blks_read+1), 2) || '%' as cache_ratio
                FROM pg_stat_database d, pg_stat_activity a 
                WHERE d.datname = '$DB_NAME' AND a.datname = d.datname 
                GROUP BY d.datname, d.blks_hit, d.blks_read"
            
            local result=$(PGPASSWORD="$DB_PASSWORD" psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$DB_NAME" -t -c "$query")
            echo "$result" | while read line; do
                print_status "  $line"
            done
            
            # Check for long running queries
            local long_queries=$(PGPASSWORD="$DB_PASSWORD" psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$DB_NAME" -t -c \
                "SELECT COUNT(*) FROM pg_stat_activity WHERE state = 'active' AND now() - query_start > interval '5 minutes'")
            
            if [ "$long_queries" -gt 0 ]; then
                print_warning "Found $long_queries long running queries (>5 minutes)"
            fi
            
            return 0
        else
            print_error "Database connection failed"
            return 1
        fi
    else
        print_warning "psql not available, skipping detailed database checks"
        return 0
    fi
}

check_application_health() {
    print_status "Checking application health endpoints..."
    
    local endpoints=(
        "/actuator/health"
        "/actuator/health/liveness"
        "/actuator/health/readiness"
        "/actuator/info"
        "/actuator/metrics"
    )
    
    for endpoint in "${endpoints[@]}"; do
        local url="$API_URL$endpoint"
        local response=$(curl -s -o /dev/null -w "%{http_code}" "$url" --max-time 10 2>/dev/null || true)
        
        if [ "$response" = "200" ] || [ "$response" = "204" ]; then
            print_success "$endpoint is healthy (HTTP $response)"
        else
            print_error "$endpoint is unhealthy (HTTP $response)"
        fi
    done
}

check_api_endpoints() {
    print_status "Checking API endpoints..."
    
    # Public endpoints (should work without authentication)
    local public_endpoints=(
        "/api/movies"
        "/api/movies/1"
        "/api/auth/register"
    )
    
    for endpoint in "${public_endpoints[@]}"; do
        local url="$API_URL$endpoint"
        
        # Use appropriate HTTP method
        local method="GET"
        if [[ "$endpoint" == *"/register" ]]; then
            method="POST"
        fi
        
        local response=$(curl -s -o /dev/null -w "%{http_code}" -X "$method" "$url" --max-time 10 2>/dev/null || true)
        
        if [ "$response" = "200" ] || [ "$response" = "201" ] || [ "$response" = "400" ]; then
            print_success "$endpoint is accessible (HTTP $response)"
        else
            print_error "$endpoint is not accessible (HTTP $response)"
        fi
    done
}

check_disk_space() {
    print_status "Checking disk space..."
    
    local threshold=90
    local usage=$(df -h / | awk 'NR==2 {print $5}' | sed 's/%//')
    
    if [ "$usage" -lt "$threshold" ]; then
        print_success "Disk usage: $usage% (below $threshold% threshold)"
    else
        print_error "Disk usage: $usage% (above $threshold% threshold)"
    fi
}

check_memory() {
    print_status "Checking memory usage..."
    
    local total=$(free -m | awk 'NR==2 {print $2}')
    local used=$(free -m | awk 'NR==2 {print $3}')
    local percentage=$((used * 100 / total))
    local threshold=85
    
    if [ "$percentage" -lt "$threshold" ]; then
        print_success "Memory usage: $percentage% (below $threshold% threshold)"
    else
        print_error "Memory usage: $percentage% (above $threshold% threshold)"
    fi
}

check_containers() {
    if command -v docker &> /dev/null; then
        print_status "Checking Docker containers..."
        
        local containers=$(docker ps --format "{{.Names}}\t{{.Status}}" 2>/dev/null || true)
        
        if [ -n "$containers" ]; then
            echo "$containers" | while read line; do
                local name=$(echo "$line" | awk '{print $1}')
                local status=$(echo "$line" | cut -f2-)
                
                if [[ "$status" == Up* ]]; then
                    print_success "Container $name is running ($status)"
                else
                    print_error "Container $name is not running ($status)"
                fi
            done
            
            # Check for unhealthy containers
            local unhealthy=$(docker ps --filter "health=unhealthy" --format "{{.Names}}" | wc -l)
            if [ "$unhealthy" -gt 0 ]; then
                print_error "Found $unhealthy unhealthy containers"
            fi
        else
            print_warning "No Docker containers found or Docker not running"
        fi
    fi
}

performance_test() {
    print_status "Running quick performance test..."
    
    local endpoint="$API_URL/api/movies"
    local requests=10
    local concurrent=2
    
    if command -v ab &> /dev/null; then
        print_status "Benchmarking $endpoint with $requests requests..."
        ab -n $requests -c $concurrent "$endpoint" 2>/dev/null | \
            grep -E "Time taken|Requests per second|Failed requests" | \
            while read line; do
                print_status "  $line"
            done
    else
        print_warning "Apache Bench (ab) not installed, skipping performance test"
    fi
}

generate_report() {
    local report_file="health-check-report-$(date '+%Y%m%d-%H%M%S').txt"
    
    {
        echo "Movie API Health Check Report"
        echo "=============================="
        echo "Date: $(date)"
        echo "Environment: $ENVIRONMENT"
        echo "API URL: $API_URL"
        echo ""
        
        echo "1. Dependencies:"
        echo "   - curl: $(command -v curl &>/dev/null && echo "installed" || echo "missing")"
        echo "   - netcat: $(command -v nc &>/dev/null && echo "installed" || echo "missing")"
        echo "   - psql: $(command -v psql &>/dev/null && echo "installed" || echo "missing")"
        echo "   - docker: $(command -v docker &>/dev/null && echo "installed" || echo "missing")"
        echo ""
        
        echo "2. Database:"
        echo "   Host: $DB_HOST:$DB_PORT"
        echo "   Database: $DB_NAME"
        echo "   Status: $(check_database &>/dev/null && echo "OK" || echo "FAILED")"
        echo ""
        
        echo "3. Application:"
        echo "   - Health endpoints: See detailed output above"
        echo "   - API endpoints: See detailed output above"
        echo ""
        
        echo "4. System Resources:"
        echo "   - Disk space: $(df -h / | awk 'NR==2 {print $5}') used"
        echo "   - Memory: $(free -m | awk 'NR==2 {printf "%.1f%%", $3/$2*100}') used"
        echo ""
        
        echo "5. Containers:"
        docker ps --format "{{.Names}}: {{.Status}}" 2>/dev/null || echo "   Docker not available"
        echo ""
        
        echo "6. Recommendations:"
        echo "   $(date)"
        
    } > "$report_file"
    
    print_success "Report generated: $report_file"
}

main() {
    print_status "Starting health check for $ENVIRONMENT environment..."
    print_status "API URL: $API_URL"
    print_status "Database: $DB_HOST:$DB_PORT"
    
    echo ""
    
    # Check dependencies
    print_status "Checking dependencies..."
    check_dependency curl
    check_dependency nc
    
    echo ""
    
    # Check ports
    print_status "Checking network ports..."
    check_port "$DB_HOST" "$DB_PORT" "Database"
    check_port "$(echo $API_URL | sed 's|http://||' | sed 's/:.*//')" \
               "$(echo $API_URL | sed 's|.*:||')" "API Server"
    
    echo ""
    
    # Database check
    check_database
    
    echo ""
    
    # Application health
    check_application_health
    
    echo ""
    
    # API endpoints
    check_api_endpoints
    
    echo ""
    
    # System resources
    check_disk_space
    check_memory
    
    echo ""
    
    # Container status
    check_containers
    
    echo ""
    
    # Optional performance test
    if [ "$PERFORMANCE_TEST" = "true" ]; then
        performance_test
        echo ""
    fi
    
    # Generate report
    generate_report
    
    print_status "Health check completed!"
}

# Parse command line arguments
while [[ $# -gt 0 ]]; do
    case $1 in
        --env)
            ENVIRONMENT="$2"
            shift 2
            ;;
        --performance)
            PERFORMANCE_TEST="true"
            shift
            ;;
        --help)
            echo "Usage: $0 [--env production|staging|development|docker] [--performance]"
            exit 0
            ;;
        *)
            ENVIRONMENT="$1"
            shift
            ;;
    esac
done

main