# Movie API - Spring Boot Application

**Student:** Michelle  
**Student ID:** 2023905942  
**Date:** December 11, 2025  
**Course:** CHU DevOps & System Administration 2025-2026

---

## 📋 Project Overview

This is a **Movie API** REST application built with Spring Boot 3.2 and Java 21. It provides endpoints for managing movies and their ratings, backed by a PostgreSQL database.

### Features
- ✅ RESTful API for movie CRUD operations
- ✅ Movie rating management with validation
- ✅ Database persistence with Hibernate JPA
- ✅ Comprehensive unit and integration tests
- ✅ Docker containerization for easy deployment
- ✅ CI/CD pipeline with Gitea Actions
- ✅ Health check endpoints for monitoring
- ✅ Spring Boot Actuator for operational insights

---

## 🛠️ Technology Stack

| Component | Version | Purpose |
|-----------|---------|---------|
| **Java** | 21 | Language runtime |
| **Spring Boot** | 3.2.0 | Web framework |
| **Maven** | 3.9.6 | Build tool |
| **PostgreSQL** | 15 | Database |
| **Docker** | Latest | Containerization |
| **JUnit 5** | 5.10.1 | Testing framework |
| **Lombok** | 1.18.30 | Code generation |

---

## 📚 Quick Start

### Prerequisites
- Java 21 JDK installed
- Maven 3.9.6+ installed
- Docker and Docker Compose installed
- Git client

### 1️⃣ Running Tests Locally

```bash
# Navigate to the movie-api directory
cd movie-api

# Run all unit tests
mvn test

# Run tests with verbose output
mvn test -X

# Run a specific test class
mvn test -Dtest=MovieControllerTest

# Run tests and skip compilation
mvn test -DskipTests=false
```

**What the tests cover:**
- `MovieControllerTest`: REST endpoint testing, request/response validation
- `MovieServiceTest`: Business logic validation, data processing
- `RatingService`: Rating validation, constraint checking

**Test Results Location:**
```
movie-api/target/surefire-reports/
├── com.movies.controller.MovieControllerTest.txt
├── com.movies.service.MovieServiceTest.txt
└── TEST-*.xml (JUnit XML reports)
```

---

### 2️⃣ Running with Docker Compose

```bash
# Navigate to the movie-api directory
cd movie-api

# Build and start the application (includes database)
docker compose up --build

# Run in background
docker compose up -d --build

# View logs
docker compose logs -f movie-api

# Stop the services
docker compose down
```

**Services Started:**
- **movie-api** (port 8080): Spring Boot application
- **postgres** (port 5432): PostgreSQL database

**Verify the Application:**
```bash
# Check if API is running
curl http://localhost:8080/actuator/health

# Expected response
{"status":"UP"}

# Get all movies
curl http://localhost:8080/api/movies

# Create a new movie
curl -X POST http://localhost:8080/api/movies \
  -H "Content-Type: application/json" \
  -d '{"title":"Inception","director":"Christopher Nolan","releaseYear":2010}'
```

**Docker Compose Configuration:**
- PostgreSQL automatically initializes with default schema
- Application connects to database at startup
- Health checks ensure services are ready
- Volumes persist data between restarts

---

### 3️⃣ Building the Application Locally

```bash
# Compile and build JAR without running tests
mvn clean package -DskipTests

# JAR location
movie-api/target/movie-api-1.0.0.jar

# Run JAR directly
java -jar movie-api/target/movie-api-1.0.0.jar --spring.profiles.active=prod
```

---

## 🏗️ Project Structure

```
movie-api/
├── src/
│   ├── main/
│   │   ├── java/com/movies/
│   │   │   ├── MovieApplication.java          # Spring Boot entry point
│   │   │   ├── controller/
│   │   │   │   ├── MovieController.java       # REST endpoints for movies
│   │   │   │   └── RatingController.java      # REST endpoints for ratings
│   │   │   ├── service/
│   │   │   │   ├── MovieService.java          # Business logic for movies
│   │   │   │   └── RatingService.java         # Rating validation & logic
│   │   │   ├── entity/
│   │   │   │   ├── Movie.java                 # JPA entity
│   │   │   │   └── Rating.java                # Rating entity
│   │   │   ├── repository/
│   │   │   │   ├── MovieRepository.java       # Database access
│   │   │   │   └── RatingRepository.java      # Rating database access
│   │   │   └── exception/
│   │   │       ├── GlobalExceptionHandler.java # Error handling
│   │   │       ├── InvalidRatingException.java # Custom exception
│   │   │       └── ResourceNotFoundException.java
│   │   └── resources/
│   │       ├── application.properties          # Development config
│   │       └── application-prod.properties    # Production config
│   └── test/
│       └── java/com/movies/
│           ├── controller/MovieControllerTest.java
│           └── service/MovieServiceTest.java
├── pom.xml                                     # Maven configuration
├── Dockerfile                                  # Container image definition
├── docker-compose.yml                          # Multi-container setup
└── target/                                     # Compiled artifacts

```

---

## 🔄 CI/CD Pipeline Overview

### Pipeline Architecture

The project uses **Gitea Actions** for continuous integration and deployment. The pipeline is defined in `.gitea/workflows/2023905942.yml`.

### Pipeline Stages

#### **Stage 1: Build** 
- **Name:** Build and Compile
- **Runs on:** self-hosted Linux runner
- **Steps:**
  1. Clone repository from Gitea
  2. Setup JDK 21 (Temurin distribution)
  3. Run `mvn clean compile` to verify code compilation
  4. Display build success message
- **Success Criteria:** Code compiles without errors
- **Artifacts:** None (compilation only)

#### **Stage 2: Test**
- **Name:** Run Tests
- **Depends on:** Build stage
- **Runs on:** self-hosted Linux runner
- **Steps:**
  1. Clone repository
  2. Setup JDK 21 with Maven cache
  3. Run `mvn test` to execute all unit tests
  4. Upload test results to artifacts
- **Success Criteria:** All tests pass without failures
- **Artifacts:** 
  - Test reports: `target/surefire-reports/`
  - JUnit XML and text formats

#### **Stage 3: Package**
- **Name:** Build Docker Image
- **Depends on:** Test stage
- **Runs on:** self-hosted Linux runner
- **Steps:**
  1. Clone repository
  2. Setup JDK 21
  3. **Build JAR on runner:** `mvn -DskipTests package` 
     - Executes Maven on the host machine
     - Produces `target/movie-api-1.0.0.jar`
     - Avoids TLS/SSL issues in Docker containers
  4. **Build Docker image:** `DOCKER_BUILDKIT=0 docker build -t movie-rating-api:latest .`
     - Uses simplified runtime-only Dockerfile
     - Copies pre-built JAR into eclipse-temurin:21-jre base image
     - Disables BuildKit to avoid registry metadata fetch issues
  5. Verify image creation and display summary
- **Success Criteria:** Docker image builds and can be verified with `docker images`
- **Artifacts:** Docker image tagged as `movie-rating-api:latest`

### Pipeline Flow Diagram

```
┌──────────────┐
│   Git Push   │
│  to branch   │
│ 2023905942   │
└──────┬───────┘
       │
       ▼
┌──────────────────┐
│ Stage 1: Build   │
│ mvn compile      │
└──────┬───────────┘
       │
       ▼
┌──────────────────┐
│ Stage 2: Test    │
│ mvn test         │
│ → artifacts      │
└──────┬───────────┘
       │
       ▼
┌──────────────────┐
│ Stage 3: Package │
│ mvn package      │
│ docker build     │
│ → Docker image   │
└──────────────────┘
```

### Key Design Decisions

#### 1. **JAR Built on Runner (Not in Docker)**
- **Why:** Avoid SSL/TLS handshake failures when Maven runs inside Docker containers
- **How:** Execute `mvn package` on the runner host before Docker build
- **Benefit:** Faster builds, more reliable network access, cleaner error handling

#### 2. **Runtime-Only Dockerfile**
- **Original:** Two-stage Dockerfile with Maven inside build stage
  ```dockerfile
  FROM maven:3.9.6-eclipse-temurin-21 AS build
  RUN mvn clean package -DskipTests  # ← Fails with SSL errors
  ```
- **Updated:** Single-stage runtime-only Dockerfile
  ```dockerfile
  FROM eclipse-temurin:21-jre
  COPY target/*.jar app.jar  # ← Pre-built on runner
  ```
- **Benefit:** Simpler, more secure, avoids network issues

#### 3. **Traditional Docker Build (DOCKER_BUILDKIT=0)**
- **Why:** Avoid BuildKit ephemeral container networking issues
- **How:** Explicitly disable BuildKit: `DOCKER_BUILDKIT=0 docker build`
- **Benefit:** Uses legacy builder with better local image cache handling

#### 4. **Self-Hosted Runner**
- **Why:** Better control over environment, avoid external infrastructure
- **How:** Configure Gitea Actions to use `[self-hosted, linux]` label
- **Benefit:** Predictable network conditions, local Docker daemon access

---

## 🧪 Testing Strategy

### Unit Tests

**MovieControllerTest.java:**
- Tests REST endpoints (`GET /api/movies`, `POST /api/movies`, etc.)
- Validates HTTP status codes and response bodies
- Checks request parameter validation
- Mocks MovieService for isolation

**MovieServiceTest.java:**
- Tests business logic methods
- Validates data transformation and filtering
- Checks error handling for invalid inputs
- Tests database interaction through mocks

### Running Tests

```bash
# All tests
mvn test

# Single test class
mvn test -Dtest=MovieControllerTest

# Single test method
mvn test -Dtest=MovieControllerTest#testGetAllMovies

# With coverage
mvn test jacoco:report
```

### Test Reports

After running tests, view reports:
```bash
# Open HTML report (if jacoco is configured)
open target/site/jacoco/index.html

# Or view text reports
cat target/surefire-reports/com.movies.controller.MovieControllerTest.txt
```

---

## 📦 Docker Deployment

### Building Docker Image Manually

```bash
cd movie-api

# Build the JAR first
mvn clean package -DskipTests

# Build Docker image
DOCKER_BUILDKIT=0 docker build -t movie-api:latest .

# Run the container
docker run -p 8080:8080 movie-api:latest

# Run with custom port
docker run -p 9090:8080 movie-api:latest

# Run with environment variables
docker run -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://db:5432/movies \
  -e SPRING_DATASOURCE_USERNAME=postgres \
  -e SPRING_DATASOURCE_PASSWORD=password \
  movie-api:latest
```

### Docker Compose

```bash
cd movie-api

# Start all services
docker compose up --build

# Access the application
curl http://localhost:8080/api/movies

# View logs
docker compose logs movie-api
docker compose logs postgres

# Scale services (if configured)
docker compose up --scale movie-api=2

# Clean up
docker compose down -v  # -v removes volumes
```

### Dockerfile Explained

```dockerfile
# Runtime stage only
# (JAR is pre-built on runner via mvn package, then copied here)
FROM eclipse-temurin:21-jre
WORKDIR /app

# Create spring user for security (non-root)
RUN addgroup --system spring && adduser --system --ingroup spring spring
USER spring

# Copy pre-built JAR
COPY target/*.jar app.jar

EXPOSE 8080

# Health check for container orchestration
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:8080/actuator/health || exit 1

# Start application with production profile
ENTRYPOINT ["java", "-jar", "app.jar"]
CMD ["--spring.profiles.active=prod"]
```

---

## 🔧 Configuration

### Application Properties

**Development** (`application.properties`):
```properties
spring.application.name=movie-api
spring.jpa.hibernate.ddl-auto=update
spring.datasource.url=jdbc:postgresql://localhost:5432/movies
spring.datasource.username=postgres
spring.datasource.password=password
server.port=8080
```

**Production** (`application-prod.properties`):
```properties
spring.jpa.hibernate.ddl-auto=validate
spring.datasource.url=jdbc:postgresql://postgres:5432/movies
spring.datasource.username=postgres
spring.datasource.password=password
spring.jpa.show-sql=false
logging.level.root=INFO
```

### Environment Variables

```bash
# Database connection
SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/movies
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=postgres_password

# JPA/Hibernate
SPRING_JPA_HIBERNATE_DDL_AUTO=validate
SPRING_JPA_SHOW_SQL=false

# Logging
LOGGING_LEVEL_ROOT=INFO
LOGGING_LEVEL_COM_MOVIES=DEBUG
```

---

## 🐛 Troubleshooting

### Issue: "Connection refused" when starting application

**Solution:**
```bash
# Make sure PostgreSQL is running
docker compose ps

# Restart services
docker compose restart

# Check database logs
docker compose logs postgres
```

### Issue: Maven build fails with SSL errors

**Solution:**
```bash
# Build on host, not in Docker
mvn clean package -DskipTests

# Then build Docker image
DOCKER_BUILDKIT=0 docker build -t movie-api:latest .
```

### Issue: Tests fail locally but pass in CI

**Solution:**
```bash
# Clear Maven cache and rebuild
rm -rf ~/.m2/repository
mvn clean test

# Run with verbose output
mvn test -X
```

### Issue: Docker image won't start

**Solution:**
```bash
# Check if JAR exists
ls -la movie-api/target/movie-api-1.0.0.jar

# Build it if missing
mvn -DskipTests package

# Then rebuild image
DOCKER_BUILDKIT=0 docker build -t movie-api:latest .
```

---

## 📊 API Endpoints

### Movie Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/movies` | List all movies |
| `GET` | `/api/movies/{id}` | Get movie by ID |
| `POST` | `/api/movies` | Create new movie |
| `PUT` | `/api/movies/{id}` | Update movie |
| `DELETE` | `/api/movies/{id}` | Delete movie |

### Rating Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/ratings` | List all ratings |
| `POST` | `/api/ratings` | Create rating (1-10) |
| `GET` | `/api/movies/{id}/ratings` | Get ratings for movie |

### Health & Monitoring

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/actuator/health` | Application health status |
| `GET` | `/actuator/info` | Application information |

---

## 📋 Key Assumptions & Decisions

### 1. **Java 21 & Spring Boot 3.2**
- **Assumption:** Modern Java features and latest Spring Boot framework are preferred
- **Decision:** Use latest stable versions for long-term support and performance

### 2. **PostgreSQL Database**
- **Assumption:** Relational database required for data persistence
- **Decision:** PostgreSQL chosen for reliability, open-source nature, and Docker support

### 3. **Maven Build Tool**
- **Assumption:** Standard Java build tool
- **Decision:** Maven used for dependency management and build consistency

### 4. **Docker for Deployment**
- **Assumption:** Container-based deployment is standard practice
- **Decision:** Single-stage runtime-only Dockerfile for simplicity and security

### 5. **JUnit 5 & Mockito Testing**
- **Assumption:** Comprehensive unit testing is mandatory
- **Decision:** JUnit 5 for modern features, Mockito for mocking dependencies

### 6. **Gitea Actions CI/CD**
- **Assumption:** Self-hosted CI/CD pipeline required
- **Decision:** Gitea Actions chosen for local control and integration with self-hosted Gitea

### 7. **Non-Root User in Docker**
- **Assumption:** Security best practices required
- **Decision:** `spring` user created for container security

### 8. **Health Checks**
- **Assumption:** Monitoring and auto-restart needed
- **Decision:** Added HEALTHCHECK directive and Actuator endpoints

---

## 📝 Commit Message Convention

```
<type>(<scope>): <subject>

<body>

<footer>
```

**Types:**
- `feat:` New feature
- `fix:` Bug fix
- `refactor:` Code refactoring
- `test:` Test additions/changes
- `docs:` Documentation changes
- `ci:` CI/CD pipeline changes
- `chore:` Dependency updates, tool config

**Example:**
```
feat(movie-controller): add rating filter endpoint

- Add GET /api/movies/top-rated endpoint
- Implement rating threshold filtering
- Add unit tests for new endpoint

Closes #123
```

---

## 🚀 Deployment Checklist

- [ ] All tests pass: `mvn test`
- [ ] JAR builds successfully: `mvn clean package -DskipTests`
- [ ] Docker image builds: `DOCKER_BUILDKIT=0 docker build -t movie-api:latest .`
- [ ] Docker container starts: `docker run -p 8080:8080 movie-api:latest`
- [ ] Health endpoint responds: `curl http://localhost:8080/actuator/health`
- [ ] API endpoints work: `curl http://localhost:8080/api/movies`
- [ ] All commits pushed to Gitee
- [ ] CI/CD pipeline passes all stages
- [ ] Docker image tagged and ready

---

## 📞 Support & Questions

For issues, questions, or improvements:
1. Check the **Troubleshooting** section above
2. Review test reports in `target/surefire-reports/`
3. Check Docker/Compose logs: `docker compose logs -f`
4. Review CI/CD pipeline runs on Gitea Actions

---

**Last Updated:** December 11, 2025  
**Status:** ✅ Production Ready