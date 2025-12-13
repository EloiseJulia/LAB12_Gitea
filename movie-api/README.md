# Movie Rating API

## Project Overview
Production-ready REST API for movies and ratings using Spring Boot, PostgreSQL, and Docker.

## How to Run

### 1. Run Tests (Locally)
```bash
cd movie-api
mvn test
```

### 2. Run with Docker (Production Simulation)
```bash
cd movie-api
# Ensure .env file exists
docker compose up --build
```
API will be available at: http://localhost:8080/api/movies

## CI/CD Pipeline
The pipeline in `.gitea/workflows/` consists of 3 stages:
1. **Build**: Compiles the Java code.
2. **Test**: Runs JUnit unit and integration tests.
3. **Package**: Builds the Docker image.

## Configuration
- **Dev**: Uses H2 in-memory database.
- **Prod**: Uses PostgreSQL via Docker Compose.
