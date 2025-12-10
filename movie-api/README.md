# Movie Rating API

This directory contains the Movie Rating API used for the final exam.

## Quickstart

Prerequisites: Docker, Docker Compose, Java 21, Maven

Run unit & integration tests locally:

```bash
cd movie-api
mvn test
```

Start the app with Docker Compose:

```bash
cd movie-api
# copy env template to .env and edit if needed
cp .env.example .env
docker compose up --build
```

API endpoints are available at `http://localhost:8080/api/movies` and `http://localhost:8080/api/ratings`.

## Tests

- Unit tests use JUnit 5 and Mockito (see `src/test/java/com/movies/service`)
- Controller integration tests use `@SpringBootTest` with an in-memory H2 database

Run the integration script (lightweight):

```bash
./integration-test.sh
```

## CI/CD

The repository contains a Gitea workflow in `.gitea/workflows/` which runs three stages:

1. Build (mvn compile)  
2. Test (mvn test)  
3. Package (docker build)  

If your runner cannot pull marketplace actions, there is an alternative workflow file: `.gitea/workflows/2023905942_compat.yml`.

## Notes and assumptions

- Tests run against H2 (in-memory). Production uses PostgreSQL via `application-prod.properties`.  
- `.env.example` contains example env vars. Do not commit `.env` with real secrets. `.gitignore` already ignores `.env`.
- If you want Flyway or JaCoCo, I can add them as bonus features.