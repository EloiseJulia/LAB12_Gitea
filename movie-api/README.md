# Movie Rating API

A production-ready RESTful API for managing movies and user ratings, built with Spring Boot, containerized with Docker, and validated via CI/CD.

**Student:** Landy (赵书炜)  
**Student ID:** 2023902038  
**Date:** 2025.12.9

## ✅ Features

- Fetch paginated list of movies
- Add new movies
- Submit user ratings (1–5 stars)
- Automatically compute average rating per movie
- Robust error handling (e.g., invalid ratings, movie not found)

## 🧪 Running Tests Locally

The project uses **JUnit 5** with **Spring Boot Test**.  
Tests run against an **in-memory H2 database** for speed and isolation.

```bash
cd movie-api
./mvnw test          # or mvn test if Maven is installed globally
```

> ✅ Includes:
> - Unit tests for `MovieService` and `RatingService`
> - Integration tests for `MovieController`
> - Tests for error scenarios (e.g., negative ratings, missing movies)

All tests are independent, meaningful, and follow the **Arrange–Act–Assert** pattern.

## 🐳 Running with Docker Compose (Production Mode)

The application runs alongside a **PostgreSQL database** using Docker Compose.

### Steps:

1. Create your `.env` file from the template:
   ```bash
   cp .env.example .env
   ```
   > 💡 The default values in `.env.example` are ready to use—no changes needed for local testing.

2. Build and start services:
   ```bash
   docker compose up --build
   ```

3. Access the API:
   - Open in browser: http://localhost:8080/movies
   - Or via terminal: `curl http://localhost:8080/movies`

4. Stop services (data persists):
   ```bash
   docker compose down
   ```
   > 🗃️ Database data is persisted via a Docker volume (`db_data`), so it survives container restarts.

## 🔄 CI/CD Pipeline (Gitea Actions)

On every `push` to the `2023902038` branch, **Gitea Actions** automatically runs:

1. **Build**: Installs JDK 21, Maven, Docker, and Docker Compose  
2. **Test**: Executes all JUnit tests (`mvn test`)  
3. **Package & Validate**:
   - Builds the Docker image from `Dockerfile`
   - Starts the full stack (`app` + `PostgreSQL`) via `docker compose`
   - Verifies the API responds correctly (e.g., `curl localhost:8080/movies`)

> 🚦 Workflow file: `.gitea/workflows/2023902038.yaml`  
> ❌ The pipeline fails immediately if tests fail or containers don’t start.

## ⚙️ Design & Configuration Decisions

- **Separation of test and production databases**:
  - **Test**: H2 (in-memory, fast, no setup)
  - **Production**: PostgreSQL (persistent, real-world compatible)
- **Security best practices**:
  - Database credentials are injected via environment variables
  - **No secrets hardcoded** in source code
  - `.gitignore` excludes `.env` and build artifacts (`target/`)
- **Profile-based configuration**:
  - `application.properties`: used during development/testing (H2)
  - `application-prod.properties`: loaded in production (uses `${SPRING_DATASOURCE_*}` env vars)
  - Activated via `SPRING_PROFILES_ACTIVE=prod` in `docker-compose.yml`
- **Resilient container startup**:
  - PostgreSQL health check using `pg_isready`
  - Application waits for DB to be healthy before starting (`depends_on: condition: service_healthy`)

---
> 🎓 Course: System Administration & DevOps — Final Exam  
> Student ID: 2023902038