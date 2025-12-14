# Movie API - Spring Boot REST Application

A RESTful API for managing movies and ratings, built with Spring Boot 3.5.8, PostgreSQL, and Docker.

## 📋 Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Quick Start](#quick-start)
- [Running Tests](#running-tests)
- [Docker Deployment](#docker-deployment)
- [API Endpoints](#api-endpoints)
- [CI/CD Pipeline](#cicd-pipeline)
- [Architecture Decisions](#architecture-decisions)

---

## ✨ Features

- **Movie Management**: Browse movies with ratings
- **Rating System**: Add and view ratings (1-5 stars) for movies
- **Average Ratings**: Automatic calculation of average ratings
- **Data Validation**: Input validation with meaningful error messages
- **Interactive API Documentation**: Swagger UI for API exploration and testing 🎉 (Bonus Feature)
- **Code Coverage Reporting**: JaCoCo integration with 80% coverage 🎉 (Bonus Feature)
- **Database Migration Management**: Flyway version-controlled schema evolution 🎉 (Bonus Feature)
- **JWT Authentication**: Secure API endpoints with token-based authentication 🎉 (Bonus Feature)
- **Database Persistence**: PostgreSQL for production, H2 for testing
- **Comprehensive Testing**: 27 JUnit 5 tests (unit + integration)
- **Docker Support**: Complete containerization with Docker Compose
- **CI/CD Pipeline**: Automated testing and deployment with Gitea Actions

---

## 🛠️ Tech Stack

**Backend Framework:**
- Spring Boot 3.3.6
- Spring Data JPA
- Spring Validation
- Spring Security (JWT Authentication)
- Java 21

**Database:**
- PostgreSQL 15 (Production)
- H2 Database (Testing)
- Flyway Migration Tool

**Testing:**
- JUnit 5
- Mockito
- MockMvc (Integration Tests)
- AssertJ
- JaCoCo (Code Coverage)

**DevOps:**
- Docker & Docker Compose
- Multi-stage Dockerfile
- Gitea Actions CI/CD

---

## 🚀 Quick Start

### Prerequisites

- Java 21 or higher
- Maven 3.9+
- Docker & Docker Compose
- Git

### Local Development (with H2)

```bash
# Clone repository
git clone <repository-url>
cd movie-api

# Run application (uses H2 in-memory database)
./mvnw spring-boot:run

# API will be available at http://localhost:8080
```

---

## 🧪 Running Tests

All 27 tests use H2 in-memory database for isolation and speed.

```bash
# Run all tests
./mvnw test

# Run tests with coverage report
./mvnw verify

# Run specific test class
./mvnw test -Dtest=MovieServiceTest

# Run with verbose output
./mvnw test -X
```

### Test Coverage

- **MovieServiceTest** (6 tests): Unit tests for business logic
- **RatingServiceTest** (7 tests): Unit tests for rating operations
- **MovieControllerTest** (6 tests): Integration tests for REST endpoints
- **ExceptionHandlingTest** (7 tests): Error handling validation
- **MovieApiApplicationTests** (1 test): Context loading

**All tests pass successfully ✓**

### JaCoCo Code Coverage

The project uses JaCoCo Maven plugin to generate code coverage reports:

```bash
# Generate coverage report
./mvnw verify

# View HTML report (after running verify)
open target/site/jacoco/index.html
```

**Coverage Metrics:**
- **Instruction Coverage**: 80% ✅ (exceeds 60% minimum requirement)
- **Branch Coverage**: 100% ✅
- **Line Coverage**: 76%

---

## 🔒 JWT Authentication

The API uses **JWT (JSON Web Token)** for authentication. Protected endpoints require a valid token.

### Authentication Endpoints

#### Login
```bash
POST /auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "admin",
  "message": "Login successful"
}
```

#### Get Demo Users
```bash
GET /auth/demo-users
```

**Available Demo Users:**
- `admin` / `admin123` (admin role)
- `user` / `user123` (user role)
- `demo` / `demo123` (demo role)

### Using JWT Tokens

**Protected Endpoints** (require authentication):
- `POST /api/ratings` - Add a new rating

**Public Endpoints** (no authentication required):
- `GET /api/movies/**` - Browse movies
- `GET /api/ratings/**` - View ratings
- All other GET endpoints

**Example: Add a rating with JWT:**
```bash
# 1. Login to get token
TOKEN=$(curl -s -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' | jq -r '.token')

# 2. Use token to add rating
curl -X POST http://localhost:8080/api/ratings \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "movieId": 1,
    "score": 5,
    "comment": "Great movie!"
  }'
```

**Token Configuration:**
- **Expiration**: 24 hours (configurable in `application.properties`)
- **Algorithm**: HMAC-SHA256
- **Secret Key**: Configurable via `jwt.secret` property

> ⚠️ **Security Note**: In production, change the JWT secret key and use environment variables!

- **Method Coverage**: 73%
- **Class Coverage**: 94% (15/16 classes)

**Module Coverage:**
- Service Layer: 100% (core business logic)
- Configuration: 100%
- Model: 82%
- Exception Handlers: 69%
- DTOs: 57%

The build enforces a minimum 60% instruction coverage threshold and will fail if coverage drops below this level.

---

## 🐳 Docker Deployment

### Production Setup with PostgreSQL

```bash
# 1. Create environment file
cp .env.example .env

# 2. Edit .env with secure passwords
nano .env

# 3. Start all services
docker compose up --build -d

# 4. Verify services are running
docker compose ps

# 5. Check application logs
docker compose logs -f app

# 6. Test API
curl http://localhost:8080/api/movies
```

### Docker Services

| Service | Container Name | Port | Description |
|---------|---------------|------|-------------|
| `app` | `movieapi_app` | 8080 | Spring Boot application |
| `db` | `movieapi_db` | 5432 | PostgreSQL database |

### Data Persistence

Data is persisted in a Docker named volume `postgres_data`. Data survives container restarts:

```bash
# Stop containers (data preserved)
docker compose down

# Restart containers (data intact)
docker compose up -d

# Remove everything INCLUDING data
docker compose down -v
```

---

## 📡 API Endpoints

### 🎯 Interactive API Documentation

**Swagger UI** is available for interactive API exploration and testing:

- **Swagger UI**: http://localhost:8080/swagger-ui/index.html
- **OpenAPI JSON**: http://localhost:8080/v3/api-docs

> **Note**: You can also use `http://localhost:8080/swagger-ui.html` (automatically redirects to `/swagger-ui/index.html`)

Swagger UI provides:
- ✅ Complete API documentation with request/response examples
- ✅ Interactive "Try it out" feature to test endpoints directly
- ✅ Automatic schema validation and error messages
- ✅ No need to write curl commands manually!

This is a **bonus feature** that enhances the professional quality of the API.

---

### Movies

#### Get All Movies
```http
GET /api/movies
```

**Response:**
```json
[
  {
    "id": 1,
    "title": "Inception",
    "director": "Christopher Nolan",
    "releaseYear": 2010,
    "genre": "Sci-Fi",
    "averageRating": 4.5,
    "totalRatings": 2
  }
]
```

#### Get Movie by ID
```http
GET /api/movies/{id}
```

**Response:** Single movie object or 404 if not found.

#### Get Average Rating
```http
GET /api/movies/{id}/average
```

**Response:**
```json
4.5
```

### Ratings

#### Add Rating
```http
POST /api/ratings
Content-Type: application/json

{
  "movieId": 1,
  "userName": "Alice",
  "stars": 5,
  "comment": "Amazing movie!"
}
```

**Validation:**
- `movieId`: Required, movie must exist
- `userName`: Required, 2-50 characters
- `stars`: Required, must be 1-5
- `comment`: Optional, max 500 characters

**Response:**
```json
{
  "id": 1,
  "userName": "Alice",
  "stars": 5,
  "comment": "Amazing movie!",
  "createdAt": "2024-12-08T15:30:00"
}
```

#### Get Ratings for Movie
```http
GET /api/ratings/movie/{movieId}
```

**Response:** Array of rating objects or 404 if movie not found.

### Error Responses

**404 Not Found:**
```json
{
  "message": "Movie with id 999 not found",
  "timestamp": "2024-12-08T15:30:00"
}
```

**400 Bad Request:**
```json
{
  "message": "stars: Rating must be at least 1 star",
  "timestamp": "2024-12-08T15:30:00"
}
```

---

## 🔄 CI/CD Pipeline

### Gitea Actions Workflow

Located at `.gitea/workflows/2023900899.yaml`

#### Pipeline Stages

**✅ All stages passing successfully (as of December 14, 2025)**

1. **Build Stage** (~9 minutes)
   - Installs dependencies (Git, Maven) using Aliyun mirrors for faster downloads
   - Configures Maven to use Aliyun repository mirror
   - Checks out code from Gitea using `host.docker.internal` for Mac compatibility
   - Verifies Java 21 and Maven installation
   - Compiles Java code with Maven wrapper (`./mvnw compile`)
   - Validates compilation artifacts in `target/classes/`

2. **Test Stage** (~8-9 minutes)
   - Installs dependencies in fresh container
   - Configures Maven Aliyun mirror
   - Checks out code
   - Runs all 27 JUnit tests with `./mvnw verify`
   - Generates JaCoCo code coverage reports
   - Enforces 60% minimum coverage threshold (achieves 80%)
   - Displays test results and coverage metrics
   - Fails pipeline if any test fails or coverage drops below threshold

3. **Package Stage** (~13 minutes)
   - Installs dependencies including Docker CLI via `apt-get install docker.io`
   - Configures Maven Aliyun mirror
   - Checks out code
   - Builds production JAR file with `./mvnw package -DskipTests`
   - Builds Docker image tagged with commit SHA
   - Builds Docker image tagged as `latest`
   - Verifies all images created successfully
   - Displays final pipeline success message

#### Performance Optimizations

- **Aliyun Mirrors**: Used for both apt packages and Maven dependencies to speed up downloads in China
- **Docker CLI Installation**: Uses Ubuntu's `docker.io` package via apt instead of downloading binaries
- **Dockerfile Maven Mirror**: Configured Maven Aliyun mirror in Dockerfile for faster dependency resolution during Docker builds
- **Shallow Clone**: Uses `--depth 1` for faster git clones
- **Skip Tests in Package**: JAR build skips tests since they already ran in Test Stage

#### Trigger Conditions

- Runs on every push to any branch
- Runs on pull requests to any branch

#### Key Features

- **Gitea-native**: No external dependencies (GitHub Actions compatible)
- **Subdirectory aware**: Correctly navigates to `movie-api/` subdirectory
- **Self-hosted runner**: Runs on local infrastructure with act_runner
- **Reproducible builds**: Uses commit SHA for Docker image tagging
- **China-optimized**: Aliyun mirrors for all package downloads
- **Mac-compatible**: Uses `host.docker.internal` for container-to-host communication
- **Multi-stage isolation**: Each stage runs in fresh container for consistency
- **Dependency caching**: Docker socket mounted for efficient Docker-in-Docker operations

#### Execution Times (Latest Run)

| Stage | Duration | Status |
|-------|----------|--------|
| Build | 9m14s | ✅ Pass |
| Test | 8m49s | ✅ Pass |
| Package | 13m6s | ✅ Pass |
| **Total** | **~31 minutes** | ✅ **All Pass** |

#### Container Environment

- **Base Image**: `eclipse-temurin:21-jdk-jammy` (ARM64)
- **Package Manager**: Ubuntu 22.04 (Jammy)
- **Docker Engine**: Accessed via `/var/run/docker.sock` mount
- **Network**: Uses `host.docker.internal` for Gitea access on macOS

---

## 🏗️ Architecture Decisions

### Why PostgreSQL?

- **Production-ready**: Mature, reliable, ACID compliant
- **JSON support**: Native JSON types for future extensibility
- **Open source**: No licensing costs
- **Docker-friendly**: Official Alpine image is lightweight

### Why H2 for Testing?

- **Speed**: In-memory database, no I/O overhead
- **Isolation**: Each test gets fresh database
- **No setup**: Works out of the box
- **Development**: Useful for local dev without PostgreSQL

### Why Multi-stage Dockerfile?

- **Smaller images**: Runtime image only contains JRE (not Maven)
- **Faster builds**: Build stage cached separately
- **Security**: Fewer attack surfaces in production image
- **Best practice**: Industry standard for Java applications

### Why Separate application-prod.properties?

- **Security**: Production config uses environment variables
- **Flexibility**: Easy to switch between dev and prod
- **12-Factor App**: Configuration through environment
- **No secrets in code**: Passwords never committed

### Database Schema Strategy

- **Development/Testing**: Uses Hibernate DDL auto-generation with H2 (`create-drop` mode)
- **Production**: Uses Flyway database migrations for version-controlled schema management
- **Migration Files**: Located in `src/main/resources/db/migration/`
  - `V1__init_schema.sql`: Initial schema creation with indexes and sample data
- **Flyway Features**:
  - Baseline on migrate enabled for existing databases
  - Validation on migrate ensures schema consistency
  - Clean disabled in production for safety
- **Benefits**: Repeatable deployments, version control for schema, audit trail of changes

#### Flyway Configuration

Production mode (`application-prod.properties`) uses Flyway to manage PostgreSQL schema:

```properties
spring.jpa.hibernate.ddl-auto=validate  # Hibernate validates, Flyway manages
spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration
spring.flyway.baseline-on-migrate=true
```

Testing mode (`application.properties`) disables Flyway and uses Hibernate auto-DDL:

```properties
spring.flyway.enabled=false  # H2 tests use JPA create-drop
```

To view Flyway migration history:

```sql
-- Connect to PostgreSQL
docker compose exec db psql -U movieuser -d moviedb

-- Check migration history
SELECT * FROM flyway_schema_history;
```

---

## 📝 Assumptions

1. **Pre-seeded Data**: Application includes 3 sample movies (Amelie, Inception, The Godfather)
2. **No Authentication**: API is open (would add Spring Security in production)
3. **Single User Ratings**: No user management, just usernames as strings
4. **English Only**: All error messages, documentation, and code in English
5. **Local Deployment**: Designed for localhost deployment, not cloud-native (yet)

---

## 🤝 Development Guidelines

- **Code Style**: Follow Spring Boot conventions
- **Commit Messages**: Clear, descriptive, in English
- **Testing**: All new features must have tests
- **Documentation**: Keep README updated with changes

---

## 🎓 Academic Context

This project is part of a System Administration final exam, demonstrating:
- REST API design with Spring Boot
- Database integration (dev vs prod)
- Containerization with Docker
- CI/CD pipeline implementation
- Professional code quality standards

**Student ID**: 2023900899  
**Branch**: 2023900899  
**Submission Date**: December 14, 2025

---

## 📄 License

This project is for educational purposes. No license restrictions apply.
