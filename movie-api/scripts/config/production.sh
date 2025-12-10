#!/bin/bash

# Production environment configuration

# Database configuration
export DB_HOST="postgres"
export DB_PORT="5432"
export DB_NAME="moviedb"
export DB_USER="movie_app"
export DB_PASSWORD="${DB_PASSWORD:-changeme_production}"
export READONLY_PASSWORD="${READONLY_PASSWORD:-changeme_readonly}"
export MIGRATOR_PASSWORD="${MIGRATOR_PASSWORD:-changeme_migrator}"
export ADMIN_PASSWORD="${ADMIN_PASSWORD:-Admin123!}"

# Application configuration
export SPRING_PROFILES_ACTIVE="production"
export SERVER_PORT="8080"
export JWT_SECRET="${JWT_SECRET:-your-jwt-secret-key-here-change-in-production}"
export JWT_EXPIRATION="86400000" # 24 hours

# Monitoring
export PROMETHEUS_ENABLED="true"
export GRAFANA_ENABLED="true"
export METRICS_ENABLED="true"

# Logging
export LOG_LEVEL="INFO"
export LOG_FILE="/var/log/movie-api/movie-api.log"

# Deployment
export DEPLOY_TARGET="docker-compose"
export DOCKER_REGISTRY="your-registry.com"
export DOCKER_IMAGE_TAG="movie-api:${BUILD_NUMBER}"

# Performance
export JAVA_OPTS="-Xmx1024m -Xms512m -XX:+UseG1GC -XX:MaxGCPauseMillis=200"
export DB_MAX_POOL_SIZE="20"
export DB_CONNECTION_TIMEOUT="30000"

# Security
export CORS_ALLOWED_ORIGINS="http://localhost:80,http://localhost:3000"
export RATE_LIMIT_ENABLED="true"
export RATE_LIMIT_REQUESTS="1000"
export RATE_LIMIT_DURATION="3600" # 1 hour

# Email (for password reset, etc.)
export SMTP_HOST="smtp.gmail.com"
export SMTP_PORT="587"
export SMTP_USERNAME="noreply@movieapi.com"
export SMTP_PASSWORD="${SMTP_PASSWORD}"
export SMTP_FROM="noreply@movieapi.com"

# Frontend
export FRONTEND_URL="http://localhost:80"
export API_URL="http://localhost:8080"

# Backup
export BACKUP_ENABLED="true"
export BACKUP_SCHEDULE="0 2 * * *" # Daily at 2 AM
export BACKUP_RETENTION_DAYS="30"