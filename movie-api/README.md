# Movie Rating API - Final Exam

## 🎯 Overview
This is a production-ready Movie Rating API built with Spring Boot. It features automated testing, Docker containerization, and a CI/CD pipeline using Gitea Actions.

## 🚀 How to Run

### Prerequisites
- Docker & Docker Compose
- Java 21 & Maven (for local development)

### Running Tests Locally
To execute the JUnit unit and integration tests:

```bash
mvn test
```

### Running with Docker (Production Mode)
To start the application and the PostgreSQL database:

```bash
docker compose up --build
```

The API will be accessible at: `http://localhost:8080`

**Environment Variables:**
Configuration is managed via `.env` file. A template is provided in `.env.example`.

## 🛠 CI/CD Pipeline
The project includes a Gitea Actions workflow (`.gitea/workflows/2023903690.yaml`) that runs on every push:

1. **Build**: Compiles the Java code.
2. **Test**: Runs all unit and integration tests.
3. **Package**: Builds the executable JAR and the Docker image `movie-api:${commit_sha}`.

## 🧪 Testing Strategy
- **Unit Tests**: Cover `MovieService` and `RatingService` logic using Mockito.
- **Integration Tests**: Verify `MovieController` endpoints using `@WebMvcTest`.

## 📝 API Endpoints
- `GET /api/movies` - List all movies
- `GET /api/movies/{id}` - Get movie details
- `POST /api/ratings` - Add a new rating
