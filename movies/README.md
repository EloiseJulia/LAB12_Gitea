# 🎬 Movie Rating API — Production Ready

This project is a Spring Boot REST API for managing movies and user ratings. It has been enhanced with automated testing, containerized deployment, and a CI/CD pipeline to meet production readiness standards.

## 🧪 How to Run Tests Locally

The application includes JUnit 5 unit and integration tests using an in-memory H2 database.

```bash
cd movie-api
mvn test
```
## ✅ All tests must pass. Coverage includes:

- MovieService (3+ unit tests)
- RatingService (3+ unit tests)
- MovieController (2+ integration tests)
- Error scenarios (e.g., invalid rating, movie not found)

<b>🐳 How to Run with Docker Compose</b>
The app runs in a container and connects to a PostgreSQL database.

<b>Prerequisites</b>
Docker and Docker Compose installed

<b>Steps</b>
Copy the environment template:
```bash
cp .env.example .env
(Optional) Edit .env to customize credentials (default values work out of the box).
```
Start the services:
```bash
docker compose up --build
Endpoints
Once running, the API is available at:

http://localhost:8080/movies (GET/POST)
http://localhost:8080/ratings (POST)
```
💡 The database data persists across restarts thanks to a Docker volume (pgdata).

## 🤖 CI/CD Pipeline (Gitea Actions)
A Gitea Actions workflow is configured to run on every push to your student ID branch (e.g., 2023901707).

<b>Pipeline Stages</b>
- Build – Compiles the Java code with Maven.
- Test – Runs all JUnit tests (mvn test). Fails if any test fails.
- Package – Builds the Docker image to validate the Dockerfile.
- Workflow File
- Located at: .gitea/workflows/2023903117.yaml


The pipeline runs on your private Gitea + Act Runner instance from Lab 12.

## 🔒 Security & Configuration

No hardcoded secrets: Database credentials are injected via environment variables.

<b>Separate profiles:</b>
- application.properties: Used during development/testing (H2)
- application-prod.properties: Used in Docker (PostgreSQL, reads from env vars)

<b>Secrets management:</b>
- .env contains real secrets (never committed)
- .env.example is a template (committed)
- .gitignore excludes .env and build artifacts

## 📝 Assumptions & Design Decisions

- Chose PostgreSQL as the production database for reliability and compatibility.
- Used Spring Boot’s auto-configuration with profile-based property files.
- Integration tests use @SpringBootTest with TestRestTemplate for realistic HTTP simulation.
- Docker image uses a multi-stage build to reduce final image size.
- All REST endpoints return consistent JSON error responses for exceptions.

## 📁 Project Structure Highlights
```text
movie-api/
├── src/main/java/com/movies/...     # Core application code
├── src/test/java/...                # JUnit tests
├── Dockerfile                       # Multi-stage build
├── docker-compose.yml               # App + PostgreSQL
├── .env.example                     # Environment template
├── application-prod.properties      # Production config
└── README.md                        # This file
```

✨ Submitted by: Jobs

🆔 Student ID: 2023903117

📅 Exam for: System Administration & DevOps — Final Project