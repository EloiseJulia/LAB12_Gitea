# Movie Rating API - Production Ready Application

> A comprehensive exam project demonstrating production-grade development practices with containerization, automated testing, and CI/CD pipelines.

## Overview

This project is a **Movie Rating API** built with Spring Boot 3.5.8 (Java 21), containerized with Docker, and deployed via Gitea Actions CI/CD pipeline. It showcases industry-standard practices for:

- ✅ Automated unit and integration testing (JUnit 5 + Mockito)
- ✅ Containerized deployment (Docker + Docker Compose)
- ✅ Database persistence (PostgreSQL)
- ✅ Continuous Integration/Continuous Deployment (Gitea Actions)
- ✅ Clean code principles and professional Git hygiene

## Project Structure

```
lab12_gitea/
├── README.md                          ← This file
├── movie-api/                         ← Exam deliverable (Spring Boot application)
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/movie/movie_project/
│   │   │   │   ├── MovieApplication.java       ← Entry point with DB init
│   │   │   │   ├── controller/                 ← REST endpoints
│   │   │   │   │   ├── MovieController.java
│   │   │   │   │   └── RatingController.java
│   │   │   │   ├── service/                    ← Business logic
│   │   │   │   │   ├── MovieService.java
│   │   │   │   │   └── RatingService.java
│   │   │   │   ├── model/                      ← JPA entities
│   │   │   │   │   ├── Movie.java
│   │   │   │   │   └── Rating.java
│   │   │   │   ├── repository/                 ← Data access layer
│   │   │   │   │   ├── MovieRepository.java
│   │   │   │   │   └── RatingRepository.java
│   │   │   │   ├── dto/                        ← Data transfer objects
│   │   │   │   │   ├── MovieResponse.java
│   │   │   │   │   ├── RatingResponse.java
│   │   │   │   │   └── AddRatingRequest.java
│   │   │   │   └── exception/                  ← Custom exceptions
│   │   │   │       └── InvalidRatingException.java
│   │   │   └── resources/
│   │   │       ├── application.properties      ← Dev config (H2)
│   │   │       └── application-prod.properties ← Prod config (PostgreSQL)
│   │   └── test/
│   │       └── java/com/movie/movie_project/
│   │           ├── service/
│   │           │   ├── MovieServiceTest.java          ← 3 unit tests
│   │           │   └── RatingServiceTest.java         ← 3 unit tests
│   │           ├── controller/
│   │           │   └── MovieControllerIntegrationTest.java
│   │           ├── ApiIntegrationTests.java           ← 5 integration tests
│   │           └── MovieProjectApplicationTests.java  ← Context tests
│   ├── pom.xml                                ← Maven configuration
│   ├── Dockerfile                             ← Multi-stage Docker build
│   ├── docker-compose.yml                     ← App + PostgreSQL 15
│   ├── .env.example                           ← Environment template
│   ├── .gitignore                             ← Excludes .env, target/, logs
│   └── README.md                              ← Application-specific guide
├── .gitea/
│   └── workflows/
│       └── 2023905937.yaml                    ← CI/CD Pipeline (my student ID)
│
└── (Other Lab 12 Gitea server files remain here)
```

## Technology Stack

| Component          | Technology              | Version  |
| ------------------ | ----------------------- | -------- |
| **Java Runtime**   | Eclipse Temurin JDK     | 21 (LTS) |
| **Framework**      | Spring Boot             | 3.5.8    |
| **Build Tool**     | Maven + Maven Wrapper   | 3.9.4    |
| **Testing**        | JUnit 5 + Mockito       | Latest   |
| **Database (Dev)** | H2 In-Memory            | 2.2.220  |
| **Database (Prod)** | PostgreSQL             | 15       |
| **Containerization** | Docker + Docker Compose | Latest   |
| **CI/CD**          | Gitea Actions           | Via Act  |

## Getting Started

### Prerequisites

- **Java 21+** (Temurin or Oracle)
- **Maven 3.9.4+** (or use Maven Wrapper `./mvnw`)
- **Docker & Docker Compose** (for containerized deployment)
- **Git** (for version control)

### Installation & Setup

1. **Clone the repository:**
   ```bash
   git clone https://gitee.com/professor_baptiste/lab12_-gitea.git
   cd lab12_-gitea
   ```

2. **Switch to the student branch:**
   ```bash
   git checkout 2023905937 
   ```

3. **Navigate to the application:**
   ```bash
   cd movie-api
   ```

## Running the Application

### Option 1: Local Development (H2 In-Memory Database)

This runs the app with H2 in-memory database for rapid development/testing.

```bash
cd movie-api

# Build the project
./mvnw clean package -DskipTests

# Run the application
./mvnw spring-boot:run
```

The API will be available at: `http://localhost:8080`

**Available endpoints:**
- `GET /api/movies` - Retrieve all movies
- `GET /api/movies/{id}` - Get movie by ID
- `POST /api/ratings` - Add a rating to a movie
- `GET /api/ratings/movie/{movieId}` - Get all ratings for a movie
- `GET /api/movies/{id}/average` - Get average rating for a movie
- `GET /h2-console` - H2 database console (development only)
- `GET /actuator/health` - Health check endpoint

### Option 2: Docker Compose (Production Setup with PostgreSQL)

This runs the app with a real PostgreSQL database, simulating production.

```bash
cd movie-api

# Create .env file from template (if not present)
cp .env.example .env
# Edit .env if needed (default values should work for local dev)

# Build and start containers
docker compose up --build -d

# Check container status
docker compose ps

# View application logs
docker compose logs -f app

# Stop containers
docker compose down
```

**Expected output:**
```
NAME                IMAGE              STATUS
movie_api_app       movie-api:latest   Up (healthy)
movie_api_db        postgres:15        Up (healthy)
```

API is available at: `http://localhost:8080`

Database details:
- Host: `localhost`
- Port: `5432` (default)
- Database: `moviedb`
- User: `movieuser`
- Password: (need input in `.env`)

**Volume persistence:**
- Database data is stored in `postgres_data` volume
- Container restarts preserve data
- To reset: `docker compose down -v`

## Testing

### Run All Tests

Tests use H2 in-memory database and are fully isolated/independent.

```bash
cd movie-api

# Run all tests
./mvnw test

# Run specific test class
./mvnw test -Dtest=MovieServiceTest

# Run with coverage report (optional)
./mvnw test jacoco:report
```

### Test Coverage

| Component               | Tests | Coverage                  |
| ----------------------- | ----- | ------------------------- |
| `MovieService`          | 3     | Unit tests (mocking)      |
| `RatingService`         | 3     | Unit tests (mocking)      |
| `MovieController`       | 5+    | Integration tests         |
| Exception scenarios     | 2+    | Invalid input validation  |
| **Total**               | 12+   | Comprehensive coverage    |

**Test Examples:**
- `MovieServiceTest.getAllMovies_returnsMappedResponses()` - Verifies service layer mapping
- `RatingServiceTest.addRating_invalidStars_throwsInvalidRatingException()` - Tests error handling
- `ApiIntegrationTests.testGetAllMovies()` - Full endpoint-to-database flow
- `ApiIntegrationTests.testInvalidRatingValidation()` - Validates constraint enforcement

### Manual API Testing

Use `api-tests.http` with VS Code REST Client extension:

```http
# Get all movies
GET http://localhost:8080/api/movies

# Add a rating
POST http://localhost:8080/api/ratings
Content-Type: application/json

{
    "movieId": 1,
    "userName": "Alice",
    "stars": 4,
    "comment": "Great movie!"
}
```

Or use `curl`:

```bash
# Health check
curl http://localhost:8080/actuator/health

# Get all movies
curl http://localhost:8080/api/movies

# Add rating
curl -X POST http://localhost:8080/api/ratings \
  -H "Content-Type: application/json" \
  -d '{"movieId":1,"userName":"Alice","stars":4,"comment":"Great!"}'
```

## CI/CD Pipeline

### Overview

The Gitea Actions pipeline runs on every push to your student branch and validates:

1. **Build Stage** - Compiles the project with Maven
2. **Test Stage** - Executes all unit and integration tests
3. **Package Stage** - Builds Docker image and validates containerization

### Pipeline File

Located at: `.gitea/workflows/2023905937.yaml`

```yaml
Pipeline Flow:
┌──────────────────┐    ┌──────────────────┐    ┌──────────────────┐
│   Build (mvn)    │───▶│  Test (mvn test) │───▶│ Package (docker) │
│  (compile JAR)   │    │ (JUnit 5 tests)  │    │ (build image)    │
└──────────────────┘    └──────────────────┘    └──────────────────┘
     Passes               All tests pass           Docker builds OK
```

### Running the Pipeline

1. **Commit and push to your student branch:**
   ```bash
   git add .
   git commit -m "Add JUnit tests for MovieService"
   git push origin 2023905937
   ```

2. **View pipeline status:**
   - Go to Gitea → Your Repository → Actions
   - Click the workflow run to see logs
   - Green checkmark = all stages passed
   - Red X = pipeline failed (check logs)

3. **Pipeline failure scenarios:**
   - Compilation error → Build stage fails
   - Test failure → Test stage fails (stops pipeline)
   - Docker build error → Package stage fails

### Local Pipeline Testing (Optional)

If you have `act` runner installed locally:

```bash
# Simulate pipeline locally
act push -W .gitea/workflows/2023905937.yaml
```

## Deployment Guide

### Prerequisites

Ensure your Gitea server from Lab 12 Exercise 2 is set up with:
- Gitea installed and configured
- Act Runner registered and running
- Your student branch created and pushed

### Deployment Steps

1. **Verify local build:**
   ```bash
   cd movie-api
   ./mvnw clean package
   docker build -t movie-api:latest .
   ```

2. **Push to Gitea:**
   ```bash
   git add .
   git commit -m "Production-ready Movie API"
   git push origin 2023905937
   ```

3. **Monitor pipeline:**
   - Open Gitea Actions tab
   - Wait for all stages to complete (green)
   - If failed: check logs and fix issues

4. **Validate deployment:**
   ```bash
   # Verify image exists locally
   docker images | grep movie-api

   # Test container locally
   docker run -p 8080:8080 movie-api:latest
   ```

## Configuration

### Environment Variables

Create `movie-api/.env` (never commit):

```env
# Database Configuration
DB_HOST=db
DB_PORT=5432
DB_NAME=moviedb
DB_USER=movieuser
DB_PASSWORD=your_secure_password

# Server
SERVER_PORT=8080

# JVM Memory
JAVA_OPTS=-Xms128m -Xmx512m
```

### Database Profiles

**Development** (`application.properties`):
- Uses H2 in-memory database
- `ddl-auto=create-drop` (recreates schema on startup)
- H2 console enabled at `/h2-console`

**Production** (`application-prod.properties`):
- Uses PostgreSQL
- `ddl-auto=update` (evolves schema)
- Environment variables for credentials
- No sensitive data in code

## Troubleshooting

### Docker Compose Issues

**Problem:** Containers fail to start
```bash
# Check logs
docker compose logs app
docker compose logs db

# Verify image built correctly
docker images movie-api

# Rebuild from scratch
docker compose down -v
docker compose up --build
```

**Problem:** `Connection refused` when calling API
- Ensure `docker compose ps` shows `app` as `Up (healthy)`
- Wait 10-15 seconds for app to fully initialize
- Check database connection: `docker compose logs db`
- Verify port 8080 is not in use: `netstat -an | findstr 8080`

**Problem:** Database authentication failed
- Verify `.env` values match compose service environment
- Check PostgreSQL user exists: `docker exec movie_api_db psql -U postgres -l`
- Reset database: `docker compose down -v && docker compose up -d`

### Pipeline Issues

**Problem:** Build fails in pipeline
- Check Maven version in workflow: `mvn -v`
- Review compilation errors in pipeline logs
- Test locally: `./mvnw clean compile`

**Problem:** Tests fail in pipeline
- Tests pass locally but fail in CI: check database setup
- Pipeline uses different environment: verify env variables
- Review test logs in pipeline output

**Problem:** Docker build fails in pipeline
- Verify Dockerfile syntax: `docker build -f Dockerfile .`
- Check Docker image availability in CI environment
- View full build logs in Gitea Actions


## API Documentation

### Endpoints

#### Get All Movies
```
GET /api/movies
Response: [MovieResponse, ...]
Status: 200 OK
```

#### Get Movie by ID
```
GET /api/movies/{id}
Response: MovieResponse
Status: 200 OK | 404 Not Found
```

#### Add Rating
```
POST /api/ratings
Content-Type: application/json

Request:
{
  "movieId": 1,
  "userName": "string (min 2 chars)",
  "stars": 1-5,
  "comment": "string"
}

Response: RatingResponse
Status: 201 Created | 400 Bad Request | 404 Not Found
```

#### Get Ratings by Movie
```
GET /api/ratings/movie/{movieId}
Response: [RatingResponse, ...]
Status: 200 OK | 404 Not Found
```

#### Get Average Rating
```
GET /api/movies/{id}/average
Response: double (average stars)
Status: 200 OK | 404 Not Found
```

#### Health Check
```
GET /actuator/health
Response: {"status":"UP"}
Status: 200 OK
```

## Performance & Scalability

### Current Configuration

| Setting              | Value              | Purpose                    |
| -------------------- | ------------------ | -------------------------- |
| JVM Heap Min         | 128 MB             | Minimum memory             |
| JVM Heap Max         | 512 MB             | Maximum memory             |
| DB Connection Pool   | HikariCP (default) | Connection pooling         |
| Batch Size (Hibernate) | 20               | INSERT/UPDATE optimization |
| Health Check Interval | 30 seconds        | Container readiness        |


