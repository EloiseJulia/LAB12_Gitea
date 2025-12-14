# Movie Rating API

A production-ready Movie Rating API built with Spring Boot, featuring automated testing, containerized deployment, and CI/CD pipeline integration.

## Features

- RESTful API for managing movies and ratings
- PostgreSQL database for production
- H2 in-memory database for testing
- Comprehensive JUnit test coverage
- Docker containerization with multi-stage build
- CI/CD pipeline with Gitea Actions
- Environment-based configuration

## Technology Stack

- **Framework**: Spring Boot 3.2.0
- **Java Version**: 17
- **Build Tool**: Maven
- **Database**: PostgreSQL 15 (production), H2 (testing)
- **Containerization**: Docker & Docker Compose

## Project Structure

```
movie-api/
├── src/
│   ├── main/
│   │   ├── java/com/movies/
│   │   │   ├── controller/     # REST controllers
│   │   │   ├── service/        # Business logic
│   │   │   ├── repository/     # Data access layer
│   │   │   └── model/          # Entity classes
│   │   └── resources/
│   │       ├── application.properties          # Development config (H2)
│   │       └── application-prod.properties     # Production config (PostgreSQL)
│   └── test/
│       └── java/com/movies/
│           ├── service/        # Service unit tests
│           └── controller/     # Controller integration tests
├── Dockerfile
├── docker-compose.yml
├── pom.xml
└── README.md
```

## API Endpoints

### Movies

- `GET /api/movies` - Get all movies
- `GET /api/movies/{id}` - Get movie by ID
- `POST /api/movies` - Create a new movie
- `PUT /api/movies/{id}` - Update a movie
- `DELETE /api/movies/{id}` - Delete a movie

### Ratings

- `GET /api/movies/{movieId}/ratings` - Get all ratings for a movie
- `POST /api/movies/{movieId}/ratings` - Create a rating for a movie

## Running Tests Locally

To run all JUnit tests:

```bash
cd movie-api
mvn test
```

The tests use H2 in-memory database and include:
- **MovieService**: 9 unit tests covering CRUD operations and edge cases
- **RatingService**: 8 unit tests covering rating management
- **MovieController**: 11 integration tests covering all API endpoints

All tests are independent and can run in any order.

## Running with Docker Compose

### Prerequisites

- Docker Engine 20.10+
- Docker Compose 2.0+

### Setup

1. **Create environment file** (copy from example):
   ```bash
   cd movie-api
   cp .env.example .env
   ```

2. **Edit `.env` file** with your database credentials:
   ```env
   DB_HOST=db
   DB_PORT=5432
   DB_NAME=moviedb
   DB_USER=postgres
   DB_PASSWORD=your_secure_password
   ```

3. **Start the application**:
   ```bash
   docker compose up --build
   ```

   This will:
   - Build the Spring Boot application Docker image
   - Start PostgreSQL database container
   - Start the application container
   - Wait for database to be healthy before starting the app

4. **Access the API**:
   - API: http://localhost:8080
   - Health check: http://localhost:8080/actuator/health

### Stop the application

```bash
docker compose down
```

### View logs

```bash
docker compose logs -f app
docker compose logs -f db
```

## CI/CD Pipeline

The project includes a Gitea Actions workflow (`.gitea/workflows/2023901702.yaml`) that runs automatically on every push.

### Pipeline Stages

1. **Build Stage**
   - Checks out the code from Gitea repository
   - Compiles the project with Maven
   - Validates that the code compiles successfully

2. **Test Stage**
   - Runs all JUnit tests
   - Validates test coverage
   - Fails the pipeline if any test fails

3. **Package Stage**
   - Builds the JAR file
   - Builds Docker image with tags:
     - `movie-api:latest`
     - `movie-api:{commit-sha}`
   - Validates that the Docker image builds successfully

### Pipeline Configuration

- **Trigger**: Push to any branch
- **Runner**: Self-hosted Gitea runner
- **Working Directory**: `movie-api/` subdirectory

The pipeline ensures that:
- Code compiles without errors
- All tests pass
- Docker image can be built successfully

## Configuration

### Development Profile

Uses H2 in-memory database (configured in `application.properties`):
- No external database required
- Data is lost on application restart
- H2 console available at `/h2-console`

### Production Profile

Uses PostgreSQL database (configured in `application-prod.properties`):
- Database connection via environment variables
- Persistent data storage
- Connection pooling configured

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `DB_HOST` | Database hostname | `db` |
| `DB_PORT` | Database port | `5432` |
| `DB_NAME` | Database name | `moviedb` |
| `DB_USER` | Database username | `postgres` |
| `DB_PASSWORD` | Database password | `postgres` |

## Assumptions and Decisions

1. **Database Choice**: PostgreSQL for production (industry standard), H2 for testing (fast, no setup required)

2. **Multi-stage Docker Build**: Used to create smaller final image by separating build and runtime stages

3. **Health Checks**: Implemented for both database and application containers to ensure proper startup order

4. **Validation**: Used Jakarta Validation annotations to ensure data integrity at the API level

5. **Exception Handling**: Custom runtime exceptions for not found scenarios, with proper HTTP status codes

6. **Test Strategy**: 
   - Unit tests for service layer (mocked repositories)
   - Integration tests for controller layer (MockMvc)
   - All tests use H2 to avoid external dependencies

7. **CI/CD**: Gitea Actions workflow uses self-hosted runner to avoid external network dependencies

## Troubleshooting

### Database Connection Issues

If the application fails to connect to the database:
1. Check that the database container is healthy: `docker compose ps`
2. Verify environment variables in `.env` file
3. Check database logs: `docker compose logs db`

### Port Conflicts

If port 8080 is already in use, modify `docker-compose.yml`:
```yaml
ports:
  - "8081:8080"  # Change 8080 to 8081
```

### Build Failures

If Maven build fails:
1. Ensure Java 17 is installed
2. Check network connectivity for dependency downloads
3. Clear Maven cache: `mvn clean`

## License

This project is part of a System Administration & DevOps course assignment.

