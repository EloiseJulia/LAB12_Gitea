# Movie API

This is a simple Spring Boot Movie Rating API prepared for the final exam.

## Run tests locally

```bash
cd movie-api
mvn test
```

## Run with Docker Compose

1. Copy `.env.example` to `.env` and fill values.

```bash
cp .env.example .env
# edit .env to set DB credentials
```

2. Start the application

```bash
cd movie-api
docker compose up --build
```

API will be available at `http://localhost:8080`.

## CI/CD pipeline

A Gitea Actions workflow is provided at `.gitea/workflows/2023903693.yaml` and runs the stages:
- Build (mvn package)
- Test (mvn test)
- Package (docker build)

## Notes / assumptions
- Tests run with H2 in-memory database (see `application.properties`).
- Production profile uses PostgreSQL via `application-prod.properties` and environment variables provided by `.env`.
- `.env` is excluded from Git; commit only `.env.example`.
