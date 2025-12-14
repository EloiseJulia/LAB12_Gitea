Movie Rating API - Production Ready
Student ID: 2023905331
Submission Date: December 2025,12,14

🎬 Project Overview
Movie Rating API is a comprehensive RESTful application built with Spring Boot that allows users to browse movies, rate them, and view ratings from other users. The system includes JWT-based authentication, role-based authorization, and a modern microservices architecture with containerized deployment.

🏗️ Architecture
The application follows a modern three-tier architecture:

Frontend: Vue.js SPA with Vuex state management and Vue Router

Backend: Spring Boot REST API with JWT authentication

Data Layer: PostgreSQL database with Redis caching

Monitoring: Prometheus + Grafana for metrics and monitoring

Infrastructure: Docker Compose for container orchestration

text
┌─────────────────────────────────────────────────────────────────────┐
│                        User Interface Layer                          │
│                    Vue.js Frontend (movie-frontend)                  │
└───────────────────────┬─────────────────────────────────────────────┘
                        │ HTTP/HTTPS
┌───────────────────────▼─────────────────────────────────────────────┐
│                       Application Layer                               │
│            Spring Boot REST API with JWT Authentication              │
└───────────────────────┬─────────────────────────────────────────────┘
                        │ JDBC / Redis
┌───────────────────────▼─────────────────────────────────────────────┐
│                        Data Layer                                    │
│         PostgreSQL (Primary) ───── Redis (Cache/Session)            │
└───────────────────────┬─────────────────────────────────────────────┘
                        │
┌───────────────────────▼─────────────────────────────────────────────┐
│                      Monitoring Layer                                │
│           Prometheus ────────────── Grafana                         │
└─────────────────────────────────────────────────────────────────────┘
🚀 Quick Start
Prerequisites
Java 17 or later

Maven 3.8+

Docker 20.10+ and Docker Compose 2.0+

Node.js 16+ (for frontend development only)

Running Tests Locally
bash
# Navigate to project root
cd movie-api

# Run all tests
mvn test

# Run tests with coverage report
mvn clean test jacoco:report

# View test coverage report
open target/site/jacoco/index.html
Test coverage includes:

MovieService: 3+ unit tests

RatingService: 3+ unit tests

MovieController: 2+ integration tests

Exception handling: 2+ error scenario tests

Running with Docker Compose
bash
# 1. Copy environment template
cp .env.example .env

# 2. Edit .env file with your configuration (optional)
# The default values should work for development

# 3. Build and start all services
docker-compose up --build

# 4. Access the application
# Frontend: http://localhost:3000
# Backend API: https://localhost:8080
# API Documentation: https://localhost:8080/swagger-ui.html
# PostgreSQL Admin: http://localhost:5050
# Redis Commander: http://localhost:8081
# Prometheus: http://localhost:9090
# Grafana: http://localhost:3001 (admin/grafana123)

# 5. Stop all services
docker-compose down
Default Credentials:

Admin User: admin / Admin123!

PostgreSQL Admin: admin@movieapi.com / admin123

Grafana: admin / grafana123

📚 API Documentation
Authentication Endpoints
Method	Endpoint	Description	Authentication
POST	/api/auth/register	Register new user	Public
POST	/api/auth/login	Login and get JWT token	Public
GET	/api/auth/me	Get current user info	Authenticated
POST	/api/auth/change-password	Change password	Authenticated
POST	/api/auth/deactivate	Deactivate account	Authenticated
Movie Endpoints
Method	Endpoint	Description	Role Required
GET	/api/movies	Get all movies	Public
GET	/api/movies/{id}	Get movie by ID	Public
GET	/api/movies/{id}/average	Get average rating	Public
GET	/api/movies/search?query=...	Search movies	Authenticated
GET	/api/movies/genre/{genre}	Filter by genre	Authenticated
GET	/api/movies/trending	Get trending movies	Authenticated
POST	/api/movies	Create movie	ADMIN
PUT	/api/movies/{id}	Update movie	ADMIN
DELETE	/api/movies/{id}	Delete movie	ADMIN
Rating Endpoints
Method	Endpoint	Description	Role Required
POST	/api/ratings	Add rating	Authenticated
GET	/api/ratings/movie/{movieId}	Get ratings by movie	Public
GET	/api/ratings/my-ratings	Get user's ratings	Authenticated
PUT	/api/ratings/{ratingId}	Update rating	Owner
DELETE	/api/ratings/{ratingId}	Delete rating	Owner or ADMIN
GET	/api/ratings/recent	Get recent ratings	Public
🧪 Testing Strategy
Unit Tests
MovieServiceTest: Tests movie business logic including creation, updates, and deletion

RatingServiceTest: Tests rating operations and validation

AuthServiceTest: Tests authentication and authorization logic

Integration Tests
MovieControllerTest: Tests REST endpoints for movie operations

Test configuration uses H2 in-memory database

All tests are independent with proper mocking

Test Coverage Requirements
Minimum 80% line coverage for service layer

All critical paths tested including edge cases

Error scenarios and validation thoroughly tested

🔄 CI/CD Pipeline
Pipeline Stages
yaml
Pipeline Structure:
1. Build Stage
   - Maven dependency resolution
   - Source code compilation
   - Docker image preparation

2. Test Stage
   - Unit tests execution
   - Integration tests execution
   - JaCoCo coverage report generation
   - Test failure stops pipeline

3. Package Stage
   - Docker image build
   - Image validation
   - Push to registry (optional)
Pipeline Configuration
Location: .gitea/workflows/[student-id].yaml

Triggers: Push to student branch

Environment: Uses Maven cache for faster builds

Artifacts: Test reports and coverage data

🐳 Docker Configuration
Multi-Service Architecture
The Docker Compose stack includes:

Application Service (app)

Multi-stage Docker build

Spring Boot application

Production profile with SSL enabled

Health checks configured

Database Service (postgres)

PostgreSQL 15 with Alpine base

Persistent volume for data

Health check with pg_isready

Initial schema via Flyway migrations

Cache Service (redis)

Redis 7 with authentication

Append-only file persistence

Health monitoring

Monitoring Services

Prometheus for metrics collection

Grafana for visualization

Pre-configured dashboards

Admin Tools

pgAdmin for database management

Redis Commander for cache inspection

Environment Configuration
Secrets Management: Environment variables with .env file

Profile-based Configuration: Separate properties for dev/test/prod

SSL Configuration: Self-signed certificates for HTTPS

CORS Configuration: Whitelisted origins for security

📁 Project Structure
text
movie-api/
├── src/main/java/com/example/Movie/
│   ├── config/           # Configuration classes
│   ├── controller/       # REST controllers
│   ├── service/         # Business logic
│   ├── repository/      # Data access layer
│   ├── model/          # JPA entities
│   ├── dto/            # Data transfer objects
│   ├── exception/      # Custom exceptions
│   └── security/       # Security components
├── src/test/java/      # Test classes
├── src/main/resources/
│   ├── application.properties      # Default config
│   ├── application-prod.properties # Production config
│   └── db/migration/   # Flyway migration scripts
├── movie-frontend/     # Vue.js frontend application
├── monitoring/         # Prometheus & Grafana configs
├── scripts/           # Deployment and DB scripts
└── docker-compose.yml # Multi-container orchestration
🔒 Security Features
JWT Authentication

Token-based stateless authentication

Configurable expiration times

Refresh token mechanism

Role-Based Access Control

Three roles: USER, ADMIN, MODERATOR

Method-level security annotations

Custom security expressions

Input Validation

Bean Validation annotations

Custom validators for business rules

Global exception handling

SSL/TLS Encryption

HTTPS enabled by default

Self-signed certificates for development

Configurable for production certificates

📊 Monitoring & Observability
Metrics Collection
Spring Boot Actuator: Health checks and metrics

Micrometer: Application metrics

Prometheus: Time-series data collection

Grafana: Visualization and dashboards

Available Dashboards
Application Metrics: Request rates, error rates, response times

JVM Metrics: Memory usage, GC activity, thread states

Database Metrics: Connection pool, query performance

System Metrics: CPU, memory, disk usage

Logging
Structured logging with log levels

Log rotation and archiving

Separate log files for different environments

🛠️ Development Setup
Backend Development
bash
# Clone the repository
git clone <repository-url>
cd movie-api

# Build with Maven
mvn clean install

# Run with development profile
mvn spring-boot:run -Dspring-boot.run.profiles=dev
Frontend Development
bash
cd movie-frontend

# Install dependencies
npm install

# Run development server
npm run serve

# Build for production
npm run build
Database Migrations
bash
# Manual migration (if needed)
mvn flyway:migrate -Dflyway.configFiles=src/main/resources/application.properties
🤝 Assumptions & Decisions
Technical Decisions
PostgreSQL over H2 for Production:

H2 used only for testing

PostgreSQL chosen for production robustness and features

Redis Caching Strategy:

Cache eviction on data modification

Time-based expiration for read-heavy operations

Separate cache configurations for dev/prod

Soft Delete Implementation:

All entities support soft delete with deleted flag

Audit columns for tracking create/update/delete times

Cascade soft delete for related entities

Container Orchestration:

Docker Compose chosen for simplicity and reproducibility

Health checks for all critical services

Named volumes for data persistence

Frontend-Backend Separation:

Separate Docker containers for frontend and backend

Nginx reverse proxy in frontend container

CORS configured for secure cross-origin requests

Security Decisions
JWT over Session Cookies:

Stateless authentication for scalability

Mobile-friendly token-based approach

Configurable token expiration

Environment-Based Configuration:

Secrets managed via environment variables

Separate SSL certificates per environment

Production-specific security hardening

Role-Based Design:

Fine-grained permission control

Moderator role for content management

Admin role for system administration

🧪 Test Coverage Report
The project includes comprehensive test coverage with JaCoCo integration. To view the coverage report:

bash
# Generate report
mvn jacoco:report

# Open report in browser
open target/site/jacoco/index.html
Coverage targets:

Service Layer: 85% line coverage

Controller Layer: 70% line coverage

Critical Paths: 100% coverage

Exception Handling: All custom exceptions tested

📈 Performance Considerations
Database Optimization:

Indexed foreign keys and search columns

Query optimization for frequently accessed data

Connection pooling with HikariCP

Caching Strategy:

Redis for frequently accessed data

Cache invalidation on write operations

Configurable TTL based on data volatility

API Performance:

Pagination for large result sets

Lazy loading for relationships

Compression for API responses

🚨 Troubleshooting
Common Issues
Port Conflicts

text
Error: Port already in use
Solution: Check running containers: docker ps
         Stop conflicting services or change ports in .env
Database Connection Issues

text
Error: Connection refused
Solution: Ensure PostgreSQL container is healthy
         Check credentials in .env file
SSL Certificate Errors

text
Error: SSL handshake failed
Solution: For development, accept self-signed certificate
         For production, replace keystore.p12 with valid certificate
Memory Issues

text
Error: OutOfMemoryError
Solution: Increase Docker memory allocation
         Adjust JVM heap size in Dockerfile
Debug Commands
bash
# Check container status
docker-compose ps

# View logs
docker-compose logs -f app

# Check database connectivity
docker-compose exec postgres pg_isready -U postgres

# Access application shell
docker-compose exec app sh

# Monitor resource usage
docker stats
📝 License
This project is developed for educational purposes as part of the System Administration & DevOps course.

🙏 Acknowledgments
Spring Boot team for the excellent framework

Docker team for containerization tools

Vue.js team for the frontend framework

Course instructors for guidance and support

Note: This project is a demonstration of production-ready API development with modern DevOps practices including containerization, CI/CD, monitoring, and comprehensive testing.

