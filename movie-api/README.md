# Movie Rating API

## Description
A production-ready Movie Rating API built with Spring Boot, PostgreSQL, and Docker.

## Prerequisites
- Java 17
- Maven
- Docker & Docker Compose

## Running Tests
To run unit and integration tests:
```bash
cd movie-api
mvn test
```

## Running with Docker
To start the application and database:
1. Copy `.env.example` to `.env` and configure secrets (optional, defaults provided in example).
2. Run:
```bash
cd movie-api
docker compose up --build
```
The API will be available at `http://localhost:8080`.

## CI/CD Pipeline
The project includes a Gitea Actions pipeline defined in `.gitea/workflows/2023905316.yaml`.
Stages:
1. **Build**: Compiles the Java code.
2. **Test**: Runs JUnit tests.
3. **Package**: Builds the JAR file and Docker image.

## API Endpoints
- `GET /api/movies`: List all movies
- `GET /api/movies/{id}`: Get movie details
- `POST /api/movies`: Create a new movie
- `POST /api/movies/{id}/ratings`: Add a rating (1-5)
