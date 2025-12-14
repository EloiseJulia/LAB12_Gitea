# Movie Rating API

A production-ready RESTful API for movie ratings built with Spring Boot, with a Vue.js frontend.

**Student ID:** 2023903991  
**Course:** System Administration & DevOps  
**Deadline:** Sunday December 14, 2025

---

## 📋 Overview

This project is a complete Movie Rating application that includes:

- **RESTful API** for movies and ratings management
- **Vue.js Frontend** for user interaction
- **JWT authentication** for secure API access
- **Docker containerization** with PostgreSQL database
- **CI/CD pipeline** using Gitea Actions
- **API documentation** with Swagger/OpenAPI
- **Database migrations** with Flyway
- **Test coverage reports** with JaCoCo

---

## ✅ Project Completion Checklist

### Part 1: Unit & Integration Tests (25%)

| Requirement | Status | Implementation |
|-------------|--------|----------------|
| MovieService ≥3 unit tests | ✅ Done | `MovieServiceTest.java` - 6 tests |
| RatingService ≥3 unit tests | ✅ Done | `RatingServiceTest.java` - 6 tests |
| MovieController ≥2 integration tests | ✅ Done | `MovieControllerTest.java` - 8 tests |
| Exception cases ≥2 tests | ✅ Done | Included in service/controller tests |
| H2 in-memory database for tests | ✅ Done | `application-test.properties` |
| @SpringBootTest for integration | ✅ Done | Controller test classes |
| @MockBean for unit tests | ✅ Done | Service test classes |
| Tests pass with `mvn test` | ✅ Done | Verified locally and in CI/CD |

### Part 2: Docker Compose (35%)

| Requirement | Status | Implementation |
|-------------|--------|----------------|
| Dockerfile for Spring Boot | ✅ Done | Multi-stage build with Java 21 |
| docker-compose.yml (App + DB) | ✅ Done | 3 services: app, db, frontend |
| App connects to database | ✅ Done | Via environment variables |
| Volume persistence | ✅ Done | `postgres-data` volume |
| Health checks | ✅ Done | PostgreSQL health check |
| Environment variables | ✅ Done | No hardcoded credentials |
| application-prod.properties | ✅ Done | PostgreSQL + Flyway config |
| .env.example template | ✅ Done | With placeholder values |
| .gitignore excludes .env | ✅ Done | First line of .gitignore |

### Part 3: CI/CD Pipeline (30%)

| Requirement | Status | Implementation |
|-------------|--------|----------------|
| Workflow in `.gitea/workflows/` | ✅ Done | `2023903991.yaml` |
| Triggers on push | ✅ Done | All branches |
| Build stage (compile) | ✅ Done | `mvn compile -DskipTests` |
| Test stage (run tests) | ✅ Done | `mvn test` + JaCoCo |
| Package stage (docker build) | ✅ Done | `mvn package` + verify JAR |
| Pipeline fails on test failure | ✅ Done | `needs:` dependencies |
| Handles movie-api/ subdirectory | ✅ Done | `cd movies-api` in steps |

### Part 4: Code Quality (10%)

| Requirement | Status | Implementation |
|-------------|--------|----------------|
| Meaningful names | ✅ Done | Clear class/method names |
| No commented-out code | ✅ Done | Clean codebase |
| Consistent formatting | ✅ Done | Standard Java conventions |
| README.md complete | ✅ Done | This file |

### Bonus Features

| Feature | Status | Implementation |
|---------|--------|----------------|
| JWT Authentication | ✅ Done | Login/register + protected routes |
| Vue.js Frontend | ✅ Done | Containerized with nginx |
| JaCoCo Test Coverage | ✅ Done | Generated in CI/CD pipeline |
| Flyway Migration | ✅ Done | `V1__create_tables.sql` |
| Swagger/OpenAPI | ✅ Done | `/swagger-ui.html` endpoint |

---

## 🚀 Quick Start

### Prerequisites

- Java 21+
- Maven 3.6+
- Docker & Docker Compose
- Node.js 18+ (for frontend development)

### Run Tests Locally

```bash
cd movies-api
mvn test
```

This will:
- Run all unit and integration tests
- Generate JaCoCo coverage report at `target/site/jacoco/index.html`

### Start Application with Docker

1. **Create environment file:**

```bash
cp .env.example .env
```

2. **Edit `.env` with your values:**

```env
DB_HOST=db
DB_PORT=5432
DB_NAME=moviedb
DB_USER=movieuser
DB_PASSWORD=your_secure_password
JWT_SECRET=your_jwt_secret_key_at_least_32_characters_long
```

3. **Start all services:**

```bash
docker compose up --build
```

4. **Access the application:**
   - **Frontend**: http://localhost:3000
   - **API**: http://localhost:8080
   - **Swagger UI**: http://localhost:8080/swagger-ui.html
   - **API Docs**: http://localhost:8080/api-docs

---

## 📚 API Endpoints

### Authentication

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/api/auth/register` | Register new user | No |
| POST | `/api/auth/login` | Login and get JWT token | No |

### Movies

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/api/movies` | Get all movies | No |
| GET | `/api/movies/{id}` | Get movie by ID | No |
| GET | `/api/movies/{id}/average` | Get average rating | No |

### Ratings

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/api/ratings/movie/{movieId}` | Get ratings for movie | No |
| POST | `/api/ratings` | Add new rating | **Yes** |

---

## 🔄 CI/CD Pipeline

The Gitea Actions pipeline runs on every push with three stages:

```
┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│    Build    │───▶│    Test     │───▶│   Package   │
│  (compile)  │    │ (mvn test)  │    │   (JAR)     │
└─────────────┘    └─────────────┘    └─────────────┘
```

### Stage Details

| Stage | Duration | Actions |
|-------|----------|---------|
| Build | ~3 min | Compile source code, download dependencies |
| Test | ~4 min | Run JUnit tests, generate JaCoCo report |
| Package | ~4 min | Build JAR, verify artifact |

---

## 🏗️ Project Structure

```
movies-api/
├── src/
│   ├── main/java/com/movies/movies/
│   │   ├── config/           # OpenAPI configuration
│   │   ├── controller/       # REST controllers (Auth, Movie, Rating)
│   │   ├── dto/              # Request/Response DTOs
│   │   ├── exception/        # Global exception handling
│   │   ├── model/            # JPA entities (Movie, Rating, User)
│   │   ├── repository/       # Spring Data repositories
│   │   ├── security/         # JWT filter, config
│   │   └── service/          # Business logic
│   ├── main/resources/
│   │   ├── application.properties       # Dev config (H2)
│   │   ├── application-prod.properties  # Prod config (PostgreSQL)
│   │   └── db/migration/                 # Flyway scripts
│   └── test/java/com/movies/movies/
│       ├── controller/       # Integration tests
│       └── service/          # Unit tests
├── frontend/                 # Vue.js application
│   ├── src/
│   │   ├── components/       # MovieCard.vue
│   │   ├── views/            # Home.vue, Login.vue
│   │   ├── services/         # API client
│   │   └── App.vue
│   ├── Dockerfile
│   └── nginx.conf
├── Dockerfile                # Multi-stage build
├── docker-compose.yml        # App + DB + Frontend
├── .env.example
└── pom.xml
```

---

## 🔧 Development Problems & Solutions

During the development of this project, I encountered several challenges. Here's what I learned:

### Problem 1: CI/CD Pipeline Cannot Find Maven

**Symptom:** `mvn: command not found` in Gitea Actions

**Cause:** The default runner container didn't have Maven installed.

**Solution:** Added `container: image: maven:3.9-eclipse-temurin-21` to each job in the workflow file to ensure Maven and Java are available.

### Problem 2: Container Cannot Connect to Gitea

**Symptom:** `Failed to connect to localhost port 3000` during git clone in CI/CD

**Cause:** Inside a container, `localhost` refers to the container itself, not the host machine running Gitea.

**Solution:** Used Docker bridge gateway IP (`172.18.0.1`) instead of `localhost` in the workflow file to access Gitea from within containers.

### Problem 3: Java Version Mismatch

**Symptom:** `error: release version 17 not supported` when building

**Cause:** Local machine had Java 21, but project was configured for Java 17.

**Solution:** Updated `pom.xml`, `Dockerfile`, and CI/CD workflow to use Java 21 consistently across all environments.

### Problem 4: Unit Test Mock Not Complete

**Symptom:** `MovieNotFoundException: Movie with id 1 not found` in tests

**Cause:** The `getAllMovies` method internally calls `getAverageRating`, which calls `findById`. But the test only mocked `findAll`, not `findById`.

**Solution:** Added `when(movieRepository.findById(anyLong())).thenReturn(...)` to properly mock all repository calls.

### Problem 5: Act Runner Not Registered

**Symptom:** Workflow shows warning icon, status shows "0s", pipeline doesn't run

**Cause:** Gitea Actions requires a registered runner to execute workflows, but no runner was configured.

**Solution:** 
1. Created a new runner in Gitea Settings → Actions → Runners
2. Registered the runner using `docker run gitea/act_runner register`
3. Started the runner container with proper volume mounts

---

## 🎯 Key Learnings

1. **CI/CD is essential** - Automated testing and building catches errors early and ensures consistent deployments.

2. **Container networking is tricky** - Understanding Docker networks and how containers communicate is crucial for multi-container applications.

3. **Mock carefully in tests** - When a method calls other methods internally, all dependencies must be properly mocked.

4. **Read the documentation** - Many issues were solved by carefully reading Gitea Actions docs and understanding the differences from GitHub Actions.

5. **Version consistency matters** - Java version must match across local development, Docker builds, and CI/CD pipelines.

---

## 📊 Technologies Used

| Category | Technologies |
|----------|-------------|
| Backend | Spring Boot 3.5, Spring Security, Spring Data JPA |
| Database | PostgreSQL (prod), H2 (dev/test) |
| Auth | JWT (jjwt library) |
| Migration | Flyway |
| Testing | JUnit 5, Mockito, JaCoCo |
| Docs | SpringDoc OpenAPI (Swagger) |
| Frontend | Vue.js 3, Vue Router, Axios, Vite |
| DevOps | Docker, Docker Compose, Gitea Actions |

---

**Student ID:** 2023903991  
**Repository:** https://gitee.com/professor_baptiste/lab12_-gitea  
**Branch:** 2023903991
