# Movie Rating API

A production-ready movie rating API built with Spring Boot, Docker, and CI/CD.

## Author
- **Name:** Noah
- **Student ID:** 2023901706

## Project Overview

This is a RESTful API for managing movies and ratings. The application is containerized with Docker, includes comprehensive JUnit tests, and has an automated CI/CD pipeline using Gitea Actions.

## Prerequisites

- Java 11 or higher
- Maven 3.6+
- Docker and Docker Compose (for containerized deployment)
- PostgreSQL (for production, H2 for development/testing)

## How to Run

### Local Development

1. Install Java 11 and Maven
2. Run the application:
   ```bash
   mvn spring-boot:run
   ```
3. Access API at: http://localhost:8080
4. H2 Console available at: http://localhost:8080/h2-console
   - JDBC URL: `jdbc:h2:mem:moviedb`
   - Username: `sa`
   - Password: (leave empty)

### With Docker

1. Install Docker and Docker Compose
2. Copy `.env.example` to `.env` and configure your database credentials:
   ```bash
   cp .env.example .env
   # Edit .env with your actual database credentials
   ```
3. Build and start containers:
   ```bash
   docker-compose up --build
   ```
4. Access API at: http://localhost:8080

The Docker setup includes:
- **app**: Spring Boot application container
- **db**: PostgreSQL database container with persistent volume

## Testing

### Run All Tests
```bash
mvn test
```

### Test Coverage

The project includes comprehensive test coverage:

- **MovieService**: 14 unit tests covering all CRUD operations, search functionality, and validation
- **RatingService**: 14 unit tests covering rating operations, validation, and statistics
- **MovieController**: 12 integration tests covering all REST endpoints
- **Exception Handling**: 3 tests for error scenarios

Tests use:
- H2 in-memory database for fast execution
- Mockito for mocking dependencies in unit tests
- `@SpringBootTest` for integration tests
- `@WebMvcTest` for controller tests

## API Endpoints

### Movies
- `GET /api/movies` - Get all movies
- `POST /api/movies` - Create a new movie
- `GET /api/movies/{id}` - Get movie by ID
- `PUT /api/movies/{id}` - Update movie
- `DELETE /api/movies/{id}` - Delete movie
- `GET /api/movies/search/title?title={title}` - Search movies by title
- `GET /api/movies/search/director?director={director}` - Search movies by director
- `GET /api/movies/search/keyword?keyword={keyword}` - Search movies by keyword
- `GET /api/movies/year-range?startYear={start}&endYear={end}` - Get movies by year range

### Ratings
- `GET /api/movies/{movieId}/ratings` - Get all ratings for a movie
- `POST /api/movies/{movieId}/ratings` - Create a rating for a movie
- `GET /api/ratings/{id}` - Get rating by ID
- `PUT /api/ratings/{id}` - Update rating
- `DELETE /api/ratings/{id}` - Delete rating

## CI/CD Pipeline

The Gitea Actions pipeline (`.gitea/workflows/2023901706.yaml`) runs automatically on every push to the `2023901706` branch and includes three stages:

1. **Build Stage**: Compiles the Java application using Maven
2. **Test Stage**: Runs all JUnit tests to ensure code quality
3. **Package Stage**: Builds the Docker image to verify containerization

The pipeline fails if any stage fails, ensuring only tested and properly containerized code is merged.

## Configuration

### Environment Variables

The application uses environment variables for production configuration (see `.env.example`):

- `DB_HOST`: Database host (default: `db` for Docker)
- `DB_PORT`: Database port (default: `5432`)
- `DB_NAME`: Database name
- `DB_USER`: Database username
- `DB_PASSWORD`: Database password

### Profiles

- **Default**: Uses H2 in-memory database for development
- **test**: Uses H2 for testing (configured in `application-test.properties`)
- **prod**: Uses PostgreSQL (configured via environment variables in `application-prod.properties`)

## Project Structure

```
movie-api/
├── src/
│   ├── main/
│   │   ├── java/com/movies/
│   │   │   ├── controller/     # REST controllers
│   │   │   ├── service/        # Business logic
│   │   │   ├── repository/     # Data access layer
│   │   │   ├── model/          # Entity models
│   │   │   └── config/         # Configuration classes
│   │   └── resources/
│   │       ├── application.properties          # Dev config (H2)
│   │       ├── application-prod.properties    # Prod config (PostgreSQL)
│   │       └── application-test.properties    # Test config (H2)
│   └── test/
│       └── java/com/movies/
│           ├── service/        # Unit tests
│           ├── controller/     # Controller tests
│           └── integration/    # Integration tests
├── Dockerfile                  # Multi-stage Docker build
├── docker-compose.yml          # Container orchestration
├── .env.example                # Environment variables template
├── .gitignore                  # Git ignore rules
├── pom.xml                     # Maven configuration
└── README.md                   # This file
```

## Assumptions and Decisions

1. **Database**: Uses H2 for development/testing and PostgreSQL for production
2. **Health Checks**: Uses `/api/movies` endpoint instead of Spring Actuator for simplicity
3. **Multi-stage Docker Build**: Uses multi-stage build to create smaller, more secure images
4. **Non-root User**: Docker container runs as non-root user for security
5. **Volume Persistence**: PostgreSQL data persists via Docker volumes
6. **Test Independence**: All tests are independent and can run in any order

## Troubleshooting

### Docker Issues
- If containers fail to start, check logs: `docker-compose logs`
- Ensure `.env` file exists and has correct values
- Verify port 8080 and 5432 are not in use

### Test Issues
- Ensure H2 dependency is in `pom.xml`
- Check that test profile is active: `@ActiveProfiles("test")`

### Database Connection
- Development: H2 console available at `/h2-console`
- Production: Verify environment variables are set correctly

## License

This project is created for educational purposes as part of the System Administration & DevOps course final exam.

