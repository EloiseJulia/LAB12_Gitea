# Movie Rating API

A Spring Boot 3.1.12 service with JWT-protected movie catalog and ratings, containerized with PostgreSQL and front-end proxy. CI is handled by Gitea Actions.

## Repository layout
```
movies/
├── src/main/java/com/movies/...          # API code, security, controllers, services
├── src/main/resources/
│   ├── application.properties            # Dev (H2)
│   └── application-prod.properties       # Prod (env-driven Postgres)
├── src/test/java/com/movies/...          # JUnit tests (service + controller)
├── Dockerfile                            # Multi-stage build
├── docker-compose.yml                    # app + db + frontend
├── .env.example                          # env template for prod run
├── pom.xml
└── README.md
```
- Workflow lives at `.gitea/workflows/2023905324.yaml` (run path assumes repo root, working dir `movies`).
- Root repo also keeps Lab12 infra files; this app stays under `movies/`.

## Prerequisites
- JDK 21 (Maven wrapper included)
- Docker & Docker Compose (for containerized run)
- Node/npm only if you want to develop the frontend locally (not required for the API)

## Run tests locally
```bash
cd movies
./mvnw test
```
- Uses H2 in-memory database for tests.
- Test suites: `MovieServiceTest`, `RatingServiceTest`, `MovieControllerTest`, `MoviesApplicationTests`.

## Run the app locally (dev profile)
```bash
cd movies
./mvnw spring-boot:run
```
- Default dev config uses H2 (`application.properties`).
- Swagger UI (springdoc) available at `http://localhost:8080/swagger-ui/index.html`.

## Run with Docker Compose (prod profile)
```bash
cd movies
cp .env.example .env    # set DB creds and APP_JWT_SECRET
SECRET=$(openssl rand -hex 32) && sed -i '' "s/^APP_JWT_SECRET=.*/APP_JWT_SECRET=$SECRET/" .env
docker compose up --build
```
- Frontend: http://localhost:5173
- API base: http://localhost:8081 (swagger: http://localhost:8081/swagger-ui/index.html)

### Swagger Auth How-To
1) In Swagger UI, call `POST /api/auth/token` with body `{ "username": "user", "password": "password" }` (or `admin`/`admin`).
2) Copy only the `token` value from the response (do not include the `Bearer ` prefix).
3) Click the top-right **Authorize** button, paste the token into `bearerAuth` and confirm.
4) Now `POST /api/ratings` and other protected endpoints will include the `Authorization: Bearer <token>` header automatically.
5) If you rotate `APP_JWT_SECRET` or restart containers, obtain a fresh token and re-authorize.

## CI/CD (Gitea Actions)
- Workflow: `.gitea/workflows/2023905324.yaml` (branch `2023905324`).
- Stages:
  1) Checkout
  2) Set up Temurin JDK 21 + Maven cache
  3) Build (compile, skip tests)
  4) Test (`./mvnw test`)
  5) Package Docker image (`docker build -t movies-app .` in `movies/`)
- Trigger: any push to branch `2023905324` on your Gitea server.

## Configuration
- Dev: `src/main/resources/application.properties` (H2, no secrets needed).
- Prod: `src/main/resources/application-prod.properties` (reads env for DB and JWT secret).
- Secrets: `.env` is ignored by git; `.env.example` provides placeholders.
- Frontend build arg `VITE_API_BASE` points to host-published API port (8081 by default) so browser calls hit the backend through compose.

## Assumptions / decisions
- Keep project root name `movies` while workflow and compose paths point to this directory.
- Tests rely on in-memory H2; production runs on Postgres via env vars.
- JWT secret is supplied at runtime (`APP_JWT_SECRET`); do not commit real secrets.
- Frontend container is included for bonus; API works independently if you omit `frontend` service.

## Useful endpoints
- Swagger UI: `GET /swagger-ui/index.html`
- Movies: `GET /api/movies`
- Ratings: `POST /api/ratings` (JWT required)
- Auth token: `POST /api/auth/token` (basic auth with seeded user) to obtain bearer JWT

## Troubleshooting
- 500 on `/api/auth/token`: ensure `APP_JWT_SECRET` is 64 hex chars (32 bytes). Regenerate with `SECRET=$(openssl rand -hex 32)` then restart compose.
- DB auth failures on startup: remove the volume with `docker volume rm movies_pgdata`, then rerun the compose commands.

