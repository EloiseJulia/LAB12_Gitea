# Movie Rating API

Spring Boot REST API with JWT auth, PostgreSQL (prod), H2 (tests), Docker Compose, and Gitea Actions CI.

## Local Testing
- JDK 21, Maven 3.9+
- Run all tests: `mvn test`

## Docker Run
1) Copy `.env.example` to `.env` and set:
```
DB_HOST=db
DB_PORT=5432
DB_NAME=moviedb
DB_USER=your_user
DB_PASSWORD=your_password
JWT_SECRET=replace_with_secure_value
PORT=8080
```
2) Build and start: `docker compose up --build`
3) API served at `http://localhost:8080` (prod profile uses `application-prod.properties` and env vars).

## CI (Gitea Actions)
- Workflow: `.gitea/workflows/2023905495.yaml`
- Jobs (self-hosted / ubuntu-latest):
  - Build: `mvn -B -DskipTests compile`
  - Test: `mvn -B test`
  - Package: `docker build -t movie-api:ci .`
- Trigger: push to branch `2023905495`.

## Notes
- `.env` is gitignored; never commit real secrets.
- PostgreSQL dependency is runtime-only; tests stay on H2 via default `application.properties`.
