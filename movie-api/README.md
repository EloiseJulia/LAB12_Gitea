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

- Build: `mvn compile` in movie-api
- Test: `mvn test`
- Package: `docker build` image tag `movie-api:latest` and `movie-api:${{ gitea.sha }}`

## Assumptions & decisions

- H2 for tests; PostgreSQL for production.
- Environment variables drive DB connection; no hardcoded secrets.
- Multi-stage Dockerfile to reduce image size.