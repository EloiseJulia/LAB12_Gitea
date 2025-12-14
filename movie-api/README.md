# Movie Rating API

Student: Chen Zihan
Student ID: 2023900905

## How to run tests

```bash
cd movie-api
mvn test
```

## How to start with Docker

```bash
cd movie-api
cp .env.example .env
# Edit .env with real secrets
docker compose config --quiet && echo "Config valid" || echo "Config errors"
docker compose up --build -d
# API: http://localhost:8080
# Wait until app is healthy
docker compose ps
docker compose logs -f app

## Quick API checks

curl -I http://localhost:8080
curl -s http://localhost:8080/api/movies | jq .

## Troubleshooting

# Check container health and ports
docker compose ps

# See app logs
docker compose logs -f app

# Verify DB connectivity from app container (optional)
docker compose exec app sh -lc 'nc -zv db 5432 || (echo "DB not reachable" && exit 1)'
```

## CI/CD pipeline stages

- Branch trigger: only `2023900905` branch.
- Runner: uses `ubuntu-latest` label (requires Gitea Act Runner).
- Build: installs JDK 21 & Maven, runs `mvn compile` in `movie-api` directory.
- Test: runs `mvn test` with JaCoCo coverage collection, fails pipeline on test failures.
- Package: builds Docker image `movie-api:latest` and `movie-api:${{ gitea.sha }}`.
- Checkout uses Gitea-native `git clone` (no GitHub actions).

**Act Runner Setup (for grading):**
```bash
# Start Act Runner with Docker (requires Gitea registration token)
docker run -d --name gitea-runner --restart unless-stopped \
  -v /var/run/docker.sock:/var/run/docker.sock \
  -e GITEA_INSTANCE_URL=http://host.docker.internal:3000 \
  -e GITEA_RUNNER_REGISTRATION_TOKEN=<token-from-gitea> \
  -e GITEA_RUNNER_NAME=local-runner \
  gitea/act_runner:latest
```

## Assumptions & decisions

- H2 for tests; PostgreSQL for production.
- Environment variables drive DB connection; no hardcoded secrets.
- Multi-stage Dockerfile to reduce image size.
 - DB port is not exposed to host; app connects via Compose network.
 - `.env` is not committed; `.env.example` provided.

---

## 🎁 Bonus Features Implemented

### Swagger/OpenAPI Documentation

Interactive API documentation with Swagger UI.

**Access:**
- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

**Features:**
- Complete API endpoint documentation
- Try-it-out functionality to test endpoints directly
- Request/response schemas with examples
- Configured in `src/main/java/com/movies/config/OpenApiConfig.java`

### JaCoCo Test Coverage Report

Automated test coverage analysis generated during `mvn test`.

**Generate report:**
```bash
cd movie-api
mvn clean test
# Report generated at: target/site/jacoco/index.html
```

**View report:**
```bash
# Open in browser (Windows)
start target/site/jacoco/index.html

# Or navigate to: movie-api/target/site/jacoco/index.html
```

**Coverage metrics:**
- Line coverage
- Branch coverage
- Complexity analysis
- Minimum 50% line coverage enforced in build