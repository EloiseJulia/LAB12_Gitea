# Movie Rating API

A production-ready RESTful API for managing movies and ratings, built with Spring Boot, Docker, and CI/CD pipeline.

## Overview

This project demonstrates modern software development practices including:
- Automated testing with JUnit 5
- Containerized deployment with Docker Compose
- Continuous Integration with Gitea Actions
- API documentation with Swagger/OpenAPI

## Tech Stack

| Category | Technology |
|----------|------------|
| Framework | Spring Boot 3.2 |
| Language | Java 17 |
| Database | PostgreSQL 15 (Production), H2 (Testing) |
| Build Tool | Maven |
| Containerization | Docker & Docker Compose |
| CI/CD | Gitea Actions |
| Documentation | Swagger/OpenAPI 3.0 |
| Migration | Flyway |
| Coverage | JaCoCo |

## Project Structure

```
movie-api/
├── src/
│   ├── main/
│   │   ├── java/com/movies/
│   │   │   ├── controller/      # REST API endpoints
│   │   │   ├── service/         # Business logic
│   │   │   ├── repository/      # Data access layer
│   │   │   ├── entity/          # JPA entities (Movie, Rating)
│   │   │   ├── dto/             # Data Transfer Objects
│   │   │   ├── exception/       # Custom exceptions
│   │   │   └── config/          # OpenAPI configuration
│   │   └── resources/
│   │       ├── application.properties      # Dev config (H2)
│   │       ├── application-prod.properties # Prod config (PostgreSQL)
│   │       └── db/migration/               # Flyway scripts
│   └── test/java/com/movies/
│       ├── service/             # Unit tests
│       └── controller/          # Integration tests
├── Dockerfile                   # Multi-stage Docker build
├── docker-compose.yml           # App + Database setup
├── .env.example                 # Environment template
├── pom.xml                      # Maven configuration
└── README.md
```

## Quick Start

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- Docker and Docker Compose

### Run Tests

```bash
cd movie-api
mvn test
```

All 19 test cases should pass:
- `MovieServiceTest`: 7 unit tests
- `RatingServiceTest`: 6 unit tests  
- `MovieControllerTest`: 6 integration tests

### Run with Docker Compose

1. **Create environment file** (optional):
   ```bash
   cp .env.example .env
   # Edit .env with your credentials
   ```

2. **Start the application**:
   ```bash
   docker compose up --build
   ```

3. **Verify deployment**:
   ```bash
   curl http://localhost:8080/api/movies
   ```

4. **Stop the application**:
   ```bash
   docker compose down
   # Add -v flag to remove volumes
   ```

## API Endpoints

### Movies

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/movies` | Get all movies |
| GET | `/api/movies/{id}` | Get movie by ID |
| POST | `/api/movies` | Create a movie |
| PUT | `/api/movies/{id}` | Update a movie |
| DELETE | `/api/movies/{id}` | Delete a movie |

### Ratings

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/movies/{id}/ratings` | Get ratings for a movie |
| POST | `/api/movies/{id}/ratings` | Add a rating (score 1-10) |

### Example Requests

**Create a movie:**
```bash
curl -X POST http://localhost:8080/api/movies \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Inception",
    "director": "Christopher Nolan",
    "releaseDate": "2010-07-16",
    "duration": 148
  }'
```

**Add a rating:**
```bash
curl -X POST http://localhost:8080/api/movies/1/ratings \
  -H "Content-Type: application/json" \
  -d '{
    "score": 9,
    "comment": "Mind-blowing movie!"
  }'
```

## CI/CD Pipeline

The project includes a Gitea Actions workflow (`.gitea/workflows/2023901700.yaml`) with three stages:

```
┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│    Build    │───▶│    Test     │───▶│   Package   │
│  (compile)  │    │ (mvn test)  │    │(docker build)│
└─────────────┘    └─────────────┘    └─────────────┘
```

### Pipeline Stages

1. **Build**: Compiles the project with Maven
2. **Test**: Runs all JUnit tests and generates JaCoCo coverage report
3. **Package**: Builds JAR file and Docker image

The pipeline fails if any test fails, ensuring code quality.

## Bonus Features

### 1. Swagger/OpenAPI Documentation

Access interactive API documentation at:
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/api-docs

### 2. JaCoCo Test Coverage

Generate coverage report locally:
```bash
mvn test jacoco:report
```
View report at `target/site/jacoco/index.html`

### 3. Flyway Database Migrations

Database schema is managed with version-controlled migrations:
- `V1__Create_movies_table.sql` - Creates movies table
- `V2__Create_ratings_table.sql` - Creates ratings table with foreign key

Migrations run automatically on application startup.

## Configuration

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `DB_HOST` | Database host | `db` |
| `DB_PORT` | Database port | `5432` |
| `DB_NAME` | Database name | `moviedb` |
| `DB_USER` | Database username | `postgres` |
| `DB_PASSWORD` | Database password | `postgres` |

### Docker Compose Services

| Service | Image | Port |
|---------|-------|------|
| `app` | movie-api (built) | 8080 |
| `db` | postgres:15-alpine | 15432 (external) |

> **Note**: External port is 15432 to avoid conflicts with local PostgreSQL installations.

## Troubleshooting

### Port Already in Use

If port 8080 or 5432 is occupied:
```bash
# Check which process is using the port
netstat -ano | findstr :8080

# Stop conflicting containers
docker stop movie-db movie-api
```

### Database Connection Failed

1. Check if database container is running:
   ```bash
   docker compose ps
   ```

2. View container logs:
   ```bash
   docker compose logs db
   ```

### Tests Fail

1. Clean and rebuild:
   ```bash
   mvn clean test
   ```

2. Ensure Java 17 is installed:
   ```bash
   java -version
   ```

## Development

### Running Locally (H2 Database)

```bash
mvn spring-boot:run
```
Application starts with H2 in-memory database at http://localhost:8080

### Code Quality

- Follow meaningful naming conventions
- Use clear commit messages (e.g., `feat: add movie search endpoint`)
- Keep test coverage high
- Document public APIs

## License

This project is for educational purposes.

## Author

Student ID: 2023901700
