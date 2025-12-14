# Movie Rating API

A production-ready RESTful API for managing movies and ratings, built with Spring Boot, Docker, and CI/CD.

## 📋 Overview

This project is a complete Movie Rating API that demonstrates modern software development practices including automated testing, containerization, and continuous integration. The API provides endpoints for managing movies and their ratings, with full CRUD operations and comprehensive test coverage.

## ✨ Features

- **Movie Management** - Full CRUD operations for movies
- **Rating System** - Add and retrieve ratings (1-10 scale) for movies
- **RESTful API** - Clean, well-structured REST endpoints
- **Data Validation** - Input validation and exception handling
- **Comprehensive Testing** - Unit and integration tests with high coverage
- **Docker Support** - Containerized deployment with Docker Compose
- **CI/CD Pipeline** - Automated build, test, and deployment with Gitea Actions

### 🎁 Bonus Features

- ✅ **Swagger/OpenAPI Documentation** - Interactive API documentation at `/swagger-ui.html`
- ✅ **JaCoCo Test Coverage Reports** - Automated test coverage reports in CI/CD pipeline
- ✅ **Flyway Database Migrations** - Version-controlled database schema migrations

## 🛠️ Tech Stack

- **Spring Boot 3.2** - Java web framework
- **Spring Data JPA** - Data persistence layer
- **PostgreSQL** - Production database
- **H2 Database** - In-memory database for testing
- **Maven** - Build automation and dependency management
- **JUnit 5** - Testing framework
- **Docker & Docker Compose** - Containerization
- **Gitea Actions** - CI/CD automation
- **Swagger/OpenAPI** - API documentation (Bonus)
- **Flyway** - Database migration tool (Bonus)
- **JaCoCo** - Code coverage tool (Bonus)

## 📁 Project Structure

```
movie-api/
├── src/
│   ├── main/
│   │   ├── java/com/movies/
│   │   │   ├── controller/          # REST controllers
│   │   │   ├── service/              # Business logic layer
│   │   │   ├── repository/           # Data access layer
│   │   │   ├── entity/               # JPA entities
│   │   │   ├── dto/                  # Data Transfer Objects
│   │   │   ├── exception/            # Custom exceptions
│   │   │   ├── config/               # Configuration classes (OpenAPI)
│   │   │   └── MovieApiApplication.java
│   │   └── resources/
│   │       ├── application.properties          # Development config (H2)
│   │       ├── application-prod.properties     # Production config (PostgreSQL)
│   │       └── db/migration/                   # Flyway migration scripts
│   └── test/
│       └── java/com/movies/
│           ├── service/              # Service layer unit tests
│           └── controller/            # Controller integration tests
├── .gitea/workflows/                 # CI/CD workflow definitions
├── Dockerfile                         # Docker image build file
├── docker-compose.yml                 # Docker Compose configuration
├── pom.xml                            # Maven project configuration
└── README.md                          # Project documentation
```

## 🚀 Quick Start

### Prerequisites

- **Java 21** or higher
- **Maven 3.6+**
- **Docker** and **Docker Compose** (for containerized deployment)
- **PostgreSQL** (optional, for local production testing)

### Local Development

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd lab12_-gitea/movie-api
   ```

2. **Run tests**
   ```bash
   mvn test
   ```

3. **Start the application**
   ```bash
   mvn spring-boot:run
   ```
   
   The application will start at `http://localhost:8080`

4. **Access API documentation**
   - Swagger UI: http://localhost:8080/swagger-ui.html
   - OpenAPI JSON: http://localhost:8080/api-docs

### Docker Compose Deployment

1. **Start services**
   ```bash
   docker compose up --build
   ```
   
   This will start:
   - PostgreSQL database (port 5432)
   - Movie API application (port 8080)

2. **Verify deployment**
   ```bash
   curl http://localhost:8080/api/movies
   ```

3. **Stop services**
   ```bash
   docker compose down
   ```
   
   **Note:** Data persists in Docker volumes. Use `docker compose down -v` to remove volumes.

## 📡 API Endpoints

### Movie Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/movies` | Get all movies |
| `GET` | `/api/movies/{id}` | Get movie by ID |
| `POST` | `/api/movies` | Create a new movie |
| `PUT` | `/api/movies/{id}` | Update a movie |
| `DELETE` | `/api/movies/{id}` | Delete a movie |

### Rating Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/movies/{id}/ratings` | Get all ratings for a movie |
| `POST` | `/api/movies/{id}/ratings` | Add a rating to a movie |

### Example Requests

**Create a movie:**
```bash
curl -X POST http://localhost:8080/api/movies \
  -H "Content-Type: application/json" \
  -d '{
    "title": "The Matrix",
    "director": "Wachowski Brothers",
    "releaseDate": "1999-03-31",
    "duration": 136
  }'
```

**Add a rating:**
```bash
curl -X POST http://localhost:8080/api/movies/1/ratings \
  -H "Content-Type: application/json" \
  -d '{
    "score": 9,
    "comment": "Amazing movie!"
  }'
```

**Get all movies:**
```bash
curl http://localhost:8080/api/movies
```

## 🧪 Testing

### Run All Tests

```bash
mvn test
```

### Test Coverage

The project includes comprehensive test coverage:

- **MovieServiceTest** - Unit tests for movie service (7 tests)
- **RatingServiceTest** - Unit tests for rating service (6 tests)
- **MovieControllerTest** - Integration tests for REST controller (6 tests)

**Total: 19 test cases** covering:
- CRUD operations
- Business logic validation
- Exception handling
- Edge cases

Tests use H2 in-memory database for fast, isolated execution.

### Generate Test Coverage Report

```bash
mvn test jacoco:report
```

The coverage report is generated at `target/site/jacoco/index.html`. Open it in a browser to view:
- Class coverage
- Method coverage
- Line coverage
- Branch coverage

## 🔄 CI/CD Pipeline

The project includes a Gitea Actions workflow located in `.gitea/workflows/`.

### Pipeline Stages

1. **Build** - Compile the project
   - Maven compilation
   - Skip tests for faster build

2. **Test** - Run all tests
   - Execute JUnit tests
   - Generate JaCoCo coverage report
   - Fail pipeline if tests fail

3. **Package** - Build and package
   - Create JAR file
   - Build Docker image
   - Tag image with commit SHA

### Configure Workflow

1. Copy the example workflow file:
   ```bash
   cp .gitea/workflows/example-student-id.yaml .gitea/workflows/2023000000.yaml
   ```
   (Replace `2023000000` with your actual student ID)

2. Push to your Gitea server to trigger the pipeline

3. View pipeline status in Gitea Actions tab

## 🎁 Bonus Features

### Swagger/OpenAPI Documentation

Interactive API documentation powered by Swagger/OpenAPI 3.0.

**Access:**
- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/api-docs

**Features:**
- Browse all API endpoints
- Test API requests directly
- View request/response models
- Auto-generated documentation

### JaCoCo Test Coverage Reports

Automated test coverage reports generated in the CI/CD pipeline.

**Local generation:**
```bash
mvn test jacoco:report
```

**View report:**
Open `target/site/jacoco/index.html` for detailed coverage metrics.

### Flyway Database Migrations

Version-controlled database schema migrations using Flyway.

**Migration scripts:**
- `V1__Create_movies_table.sql` - Creates movies table
- `V2__Create_ratings_table.sql` - Creates ratings table with foreign key

**How it works:**
- Migrations run automatically on application startup
- Scripts execute in version order
- Executed migrations are tracked to prevent re-execution

## ⚙️ Configuration

### Development Environment (`application.properties`)

- Uses H2 in-memory database
- SQL logging enabled
- H2 console enabled at `/h2-console`
- Flyway disabled (H2 doesn't support PostgreSQL-specific syntax)

### Production Environment (`application-prod.properties`)

- Uses PostgreSQL database
- Database configuration from environment variables
- SQL logging disabled for performance
- Flyway enabled for schema migrations

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `DB_HOST` | Database host | `localhost` |
| `DB_PORT` | Database port | `5432` |
| `DB_NAME` | Database name | `moviedb` |
| `DB_USER` | Database username | `postgres` |
| `DB_PASSWORD` | Database password | `postgres` |

## 🏗️ Architecture Decisions

### Why Multi-stage Docker Build?

- **Smaller image size** - Only runtime dependencies included
- **Better caching** - Build layers cached separately
- **Separation of concerns** - Build and runtime environments isolated

### Why H2 for Tests and PostgreSQL for Production?

- **H2** - Fast, in-memory database perfect for testing
- **PostgreSQL** - Production-grade database with persistence and performance
- **Best practice** - Test with lightweight DB, deploy with production DB

### Why Environment Variables?

- **Security** - Sensitive data not committed to repository
- **Flexibility** - Different configurations for different environments
- **12-Factor App** - Follows industry best practices

## 🔧 Troubleshooting

### Docker Compose Fails to Start

- Check if ports 8080 and 5432 are available
- Verify Docker and Docker Compose are installed correctly
- View container logs: `docker compose logs`

### Database Connection Failed

- Verify database credentials in `.env` file
- Check database container health: `docker compose ps`
- View application logs: `docker compose logs app`

### Tests Fail

- Ensure Java 21 is installed
- Run `mvn clean test` to clean and retest
- Check test logs for specific error messages

### Application Won't Start

- Verify Java version matches `pom.xml` (Java 21)
- Check port 8080 is not in use
- Review application logs for startup errors

## 📝 Development Workflow

### Git Workflow

1. **Create feature branch**
   ```bash
   git checkout -b feature/add-new-endpoint
   ```

2. **Make changes and commit**
   ```bash
   git add .
   git commit -m "feat: add movie search endpoint"
   ```

3. **Run tests**
   ```bash
   mvn test
   ```

4. **Push to remote**
   ```bash
   git push origin feature/add-new-endpoint
   ```

5. **Create Pull Request** (if using PR workflow)

### Commit Message Convention

Use clear, descriptive commit messages following conventional commits:

- ✅ `feat: add pagination support to movie list`
- ✅ `fix: resolve null pointer in rating validation`
- ✅ `test: add integration tests for MovieController`
- ✅ `docs: update API documentation`
- ❌ `fix` or `update` or `asdfgh`

## 📄 License

This project is for educational purposes.

## 👤 Author

[Your Name]

## 📚 Additional Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Docker Documentation](https://docs.docker.com/)
- [Gitea Actions Documentation](https://docs.gitea.com/usage/actions)
- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)

## 📈 Changelog

### v1.0.0 (Initial Release)

- ✅ Movie and Rating CRUD operations
- ✅ RESTful API endpoints
- ✅ Comprehensive unit and integration tests
- ✅ Docker Compose configuration
- ✅ CI/CD pipeline with Gitea Actions
- ✅ Swagger/OpenAPI documentation
- ✅ Flyway database migrations
- ✅ JaCoCo test coverage reports
