# Movie Rating API (J09)

Spring Boot implementation of the J09 Movie Rating API practice with Docker & CI ready structure.

## Local Running
```bash
cd movie-api
mvn spring-boot:run
```
H2 Console：`/h2-console`（JDBC URL: `jdbc:h2:mem:moviedb`）.

## Test
```bash
mvn test
```
Covers service unit tests and controller integration tests.

## Docker
1. Copy .env.example to .env, then fill in values for DB_USER, DB_PASSWORD, etc.  
2. Build and start：
```bash
docker compose up --build
```
Application uses `SPRING_PROFILES_ACTIVE=prod` connect Postgres。

## CI/CD
- 提供 `.gitea/workflows/2023901566.yaml` 
- 阶段：Build（mvn clean compile）→ Test（mvn test）→ Package（docker build）

## Main Endpoints
- `GET /api/movies` — List movies and their average ratings
- `GET /api/movies/{id}` — Movie details
- `GET /api/movies/{id}/average` — Average rating
- `POST /api/ratings` — Add a new rating (JSON: movieId, userName, stars 1-5, comment optional)
- `GET /api/ratings/movie/{movieId}` — View movie ratings
## Additional Notes
- Preloaded movies: Amelie, Inception, The Godfather (via `CommandLineRunner`)
- Validation and business exceptions are returned in a unified `ErrorResponse` format.
