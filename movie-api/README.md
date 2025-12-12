# Movie API

## Run tests (no Docker)
```bash
./mvnw test
# Windows: mvnw.cmd test
```

## Run with PostgreSQL (Docker Compose)
```bash
cp .env.example .env   # first-time env setup
docker compose up --build
```
App: http://localhost:8080  
Data is persisted in volume `db-data`.

## Configuration
- Dev: `src/main/resources/application.properties` (H2 in-memory)
- Prod: `src/main/resources/application-prod.properties` using env vars `DB_HOST/DB_PORT/DB_NAME/DB_USER/DB_PASSWORD`

## CI Pipeline
- Trigger: push to branch `2023903116`
- Runner: self-hosted with Docker; Maven steps run inside `maven:3.9-eclipse-temurin-21` (source is streamed into the container; host `~/.m2` cache mounted)
- Stages: Build (`mvn compile`) → Test (`mvn test`) → Package (`mvn package -DskipTests` + `docker build`) → Compose smoke check (`docker compose up -d --build` then down; `.env` auto-copied from `.env.example` if missing)

## Notes
- Do not commit `.env`; use `.env.example` as the template.
- If Docker is unavailable, you can run dev locally: `./mvnw spring-boot:run` (uses H2).
- Assumptions/decisions: prod database is PostgreSQL via `docker-compose` (no seed data by default); dev profile uses H2 in-memory.
