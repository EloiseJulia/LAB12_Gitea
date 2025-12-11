# Movie Rating API

A Spring Boot REST API for managing movies and ratings.

## Prerequisites
*   Java 17
*   Maven 3.8+
*   Docker & Docker Compose

## 1. Running Unit Tests
To verify the JUnit 5 tests:

```bash
cd movie-rating-api
mvn clean test
```

## 2. Running with Docker
The application is containerized with a multi-stage Dockerfile and uses PostgreSQL.

1.  Configure environment variables:
    ```bash
    cd movie-rating-api
    cp .env.example .env
    ```
    *(Default values in .env.example work out-of-the-box for local docker-compose)*

2.  Start the application:
    ```bash
    docker compose up --build -d
    ```

3.  Check logs:
    ```bash
    docker compose logs -f app
    ```

The API will be available at `http://localhost:8080`.

## 3. API Usage Examples

**Add a Movie:**
```bash
curl -X POST http://localhost:8080/api/movies \
  -H "Content-Type: application/json" \
  -d '{"title":"The Matrix", "director":"Lana Wachowski", "releaseYear":1999, "genre":"Sci-Fi"}'
```

**Rate a Movie:**
```bash
curl -X POST http://localhost:8080/api/ratings \
  -H "Content-Type: application/json" \
  -d '{"movieId":1, "userName":"JohnDoe", "stars":5}'
```

**Get All Movies:**
```bash
curl http://localhost:8080/api/movies
```

## 4. CI/CD Pipeline
The CI/CD pipeline is defined in `.gitea/workflows/2023900904.yaml`.
It runs automatically on push and performs:
1.  **Build**: Compiles the code.
2.  **Test**: Runs JUnit tests.
3.  **Package**: Builds the Docker image.
## 5. Test Result
![CI/CD Success](image.png)

## 6. Bonus Features

### API Documentation (Swagger/OpenAPI)
The API documentation is available via Swagger UI.
*   **URL**: `http://localhost:8080/swagger-ui/index.html`
*   Provides interactive testing for all endpoints.

### Test Coverage Report (JaCoCo)
Code coverage reports are generated automatically during the build.
*   **Generate Report**: `mvn clean test`
*   **View Report**: Open `target/site/jacoco/index.html` in a browser.
