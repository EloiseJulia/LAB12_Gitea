## Overview
Spring Boot Movie API with unit/integration tests, Dockerization, and Gitea Actions CI.

## Run Tests Locally
```bash
cd movie-api
mvn test
```

## Run with Docker Compose
Ensure `.env` exists (see `.env.example`):
```bash
cd movie-api
docker compose up --build
# API: http://localhost:8080
```

## Configuration
- `src/main/resources/application.properties`: local/H2
- `src/main/resources/application-prod.properties`: prod with DB_* env vars
- `.env.example`: DB placeholders; do not commit real `.env`

## CI/CD (Gitea Actions)
- Trigger: push to branch `2023900902`
- Stages: Build (mvn compile) → Test (mvn test) → Package (mvn package -DskipTests + docker build)
- Workflow: `.gitea/workflows/2023900902.yaml`
- Note: When self-hosting Gitea/Act runner in containers, avoid `localhost` for checkout; use a host-reachable URL/IP for `gitea.server_url` (e.g., `http://<host-ip>:3000`), otherwise the runner cannot reach Gitea.

## Requirements
- JDK 21
- Maven 3.8+
- Docker / Docker Compose
