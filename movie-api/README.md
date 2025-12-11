# Movie Rating API 🎬

A production-ready RESTful API for managing movies and ratings, built with Spring Boot, Docker, and CI/CD pipeline.

[![Build Status](https://img.shields.io/badge/build-passing-brightgreen)]()
[![Tests](https://img.shields.io/badge/tests-117%20passed-success)]()
[![Java](https://img.shields.io/badge/java-11-blue)]()
[![Spring Boot](https://img.shields.io/badge/spring%20boot-2.7.x-brightgreen)]()

## 📋 Table of Contents

- [Author](#author)
- [Features](#features)
- [Quick Start](#quick-start)
- [API Documentation](#api-documentation)
- [Testing](#testing)
- [Docker Deployment](#docker-deployment)
- [CI/CD Pipeline](#cicd-pipeline)
- [Project Structure](#project-structure)
- [Configuration](#configuration)
- [Troubleshooting](#troubleshooting)

## 👤 Author

- **Name:** Noah
- **Student ID:** 2023901706

## ✨ Features

- 🎯 **RESTful API** - Complete CRUD operations for movies and ratings
- 🔍 **Advanced Search** - Search by title, director, keyword, and year range
- 📊 **Rating Statistics** - Average ratings, rating counts, and high-rated movies
- 🧪 **Comprehensive Testing** - 117 unit and integration tests with full edge case coverage
- 🐳 **Docker Support** - Multi-stage builds with Docker Compose orchestration
- 🔄 **CI/CD Pipeline** - Automated build, test, and package with Gitea Actions
- 📚 **API Documentation** - Swagger/OpenAPI documentation
- 🔒 **Input Validation** - Comprehensive validation for all endpoints
- 🗄️ **Database Support** - H2 for development/testing, PostgreSQL for production

## 🚀 Quick Start

### Prerequisites

- **Java 11+** - JDK 11 or higher
- **Maven 3.6+** - Build tool
- **Docker & Docker Compose** - For containerized deployment (optional)
- **PostgreSQL** - For production (H2 used for development/testing)

### Local Development

1. **Clone the repository** (if applicable)
   ```bash
   git clone <repository-url>
   cd movie-api
   ```

2. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

3. **Access the API**
   - API Base URL: http://localhost:8080/api
   - Swagger UI: http://localhost:8080/swagger-ui.html
   - H2 Console: http://localhost:8080/h2-console
     - JDBC URL: `jdbc:h2:mem:moviedb`
     - Username: `sa`
     - Password: (leave empty)

4. **Test the API**
   ```bash
   # Get all movies
   curl http://localhost:8080/api/movies
   
   # Create a movie
   curl -X POST http://localhost:8080/api/movies \
     -H "Content-Type: application/json" \
     -d '{"title":"Inception","director":"Christopher Nolan","releaseYear":2010,"description":"A mind-bending thriller"}'
   ```

### Docker Deployment

1. **Prepare environment file**
   ```bash
   cp .env.example .env
   # Edit .env with your database credentials
   ```

2. **Start services**
   ```bash
   docker-compose up --build
   ```

3. **Access the application**
   - API: http://localhost:8080/api
   - Swagger UI: http://localhost:8080/swagger-ui.html

4. **Stop services**
   ```bash
   docker-compose down
   ```

**Docker Services:**
- **app**: Spring Boot application container (port 8080)
- **db**: PostgreSQL database container (port 5432)
- **Volumes**: Persistent data storage for PostgreSQL
- **Networks**: Isolated network for service communication

## 🧪 Testing

### Run Tests

```bash
# Run all tests
mvn test

# Run with coverage report
mvn test jacoco:report

# Run specific test class
mvn test -Dtest=MovieServiceTest
```

### Test Coverage

The project includes **117 comprehensive tests** with full edge case coverage:

| Test Class | Tests | Coverage |
|------------|-------|----------|
| **MovieServiceTest** | 24 | CRUD, search, validation, boundary values |
| **RatingServiceTest** | 34 | CRUD, statistics, validation, boundary values |
| **MovieControllerTest** | 19 | All REST endpoints, HTTP responses, validation |
| **RatingControllerTest** | 20 | All REST endpoints, error handling |
| **MovieIntegrationTest** | 14 | End-to-end flows, database interactions |
| **ExceptionTest** | 6 | Exception scenarios, error handling |
| **Total** | **117** | **100% core functionality** |

### Edge Cases Covered

✅ **Boundary Values:**
- Year: 1887 (invalid), 1888 (min valid), 2100 (max valid), 2101 (invalid)
- Rating Score: 0 (invalid), 1 (min valid), 10 (max valid), 11 (invalid)

✅ **Validation:**
- Null/empty strings for title, director, reviewerName
- Null values for releaseYear, score
- Invalid year ranges
- Resource not found scenarios

✅ **Test Frameworks:**
- **JUnit 5** - Test execution framework
- **Mockito** - Mocking for unit tests
- **Spring Boot Test** - Integration testing
- **H2 Database** - In-memory database for fast test execution

## 📚 API Documentation

### Swagger UI

Interactive API documentation is available at:
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/v3/api-docs

### Movies Endpoints

| Method | Endpoint | Description | Request Body |
|--------|----------|-------------|--------------|
| `GET` | `/api/movies` | Get all movies | - |
| `GET` | `/api/movies/{id}` | Get movie by ID | - |
| `POST` | `/api/movies` | Create a new movie | `Movie` object |
| `PUT` | `/api/movies/{id}` | Update movie | `Movie` object |
| `DELETE` | `/api/movies/{id}` | Delete movie | - |
| `GET` | `/api/movies/search/title?title={title}` | Search by title | - |
| `GET` | `/api/movies/search/director?director={director}` | Search by director | - |
| `GET` | `/api/movies/search/keyword?keyword={keyword}` | Search by keyword | - |
| `GET` | `/api/movies/year-range?startYear={start}&endYear={end}` | Filter by year range | - |

**Movie Model:**
```json
{
  "id": 1,
  "title": "Inception",
  "director": "Christopher Nolan",
  "releaseYear": 2010,
  "description": "A mind-bending thriller"
}
```

**Validation Rules:**
- `title`: Required, 1-200 characters
- `director`: Required, 1-100 characters
- `releaseYear`: Required, between 1888 and 2100

### Ratings Endpoints

| Method | Endpoint | Description | Request Body |
|--------|----------|-------------|--------------|
| `GET` | `/api/movies/{movieId}/ratings` | Get all ratings for a movie | - |
| `GET` | `/api/movies/{movieId}/ratings/{id}` | Get rating by ID | - |
| `POST` | `/api/movies/{movieId}/ratings` | Create a rating | `Rating` object |
| `PUT` | `/api/movies/{movieId}/ratings/{id}` | Update rating | `Rating` object |
| `DELETE` | `/api/movies/{movieId}/ratings/{id}` | Delete rating | - |
| `GET` | `/api/movies/{movieId}/ratings/average` | Get average rating | - |
| `GET` | `/api/movies/{movieId}/ratings/count` | Get rating count | - |
| `GET` | `/api/movies/{movieId}/ratings/reviewer/{reviewerName}` | Get ratings by reviewer | - |

**Rating Model:**
```json
{
  "id": 1,
  "score": 9,
  "comment": "Amazing movie!",
  "reviewerName": "Alice",
  "movie": { "id": 1 }
}
```

**Validation Rules:**
- `score`: Required, between 1 and 10
- `reviewerName`: Required, 1-50 characters
- `comment`: Optional, max 500 characters

### Example Requests

**Create a Movie:**
```bash
curl -X POST http://localhost:8080/api/movies \
  -H "Content-Type: application/json" \
  -d '{
    "title": "The Matrix",
    "director": "The Wachowskis",
    "releaseYear": 1999,
    "description": "A computer hacker learns about the true nature of reality"
  }'
```

**Create a Rating:**
```bash
curl -X POST http://localhost:8080/api/movies/1/ratings \
  -H "Content-Type: application/json" \
  -d '{
    "score": 9,
    "comment": "Mind-blowing!",
    "reviewerName": "Bob"
  }'
```

**Search Movies:**
```bash
# By title
curl "http://localhost:8080/api/movies/search/title?title=Matrix"

# By year range
curl "http://localhost:8080/api/movies/year-range?startYear=2000&endYear=2010"
```

## 🔄 CI/CD Pipeline

The project uses **Gitea Actions** for continuous integration and deployment.

### Pipeline Configuration

**Location:** `.gitea/workflows/2023901706.yaml`

**Trigger:** Automatically runs on every push to the `2023901706` branch

### Pipeline Stages

1. **🔨 Build Stage**
   - Compiles the Java application using Maven
   - Validates project structure and dependencies
   - Fails on compilation errors

2. **✅ Test Stage**
   - Runs all 117 JUnit tests
   - Validates test coverage
   - Fails if any test fails

3. **📦 Package Stage**
   - Builds Docker image
   - Verifies containerization
   - Ensures image is ready for deployment

### Pipeline Features

- ✅ **Automatic Execution** - Runs on every push
- ✅ **Fail-Fast** - Stops on first failure
- ✅ **Comprehensive Testing** - All tests must pass
- ✅ **Docker Verification** - Ensures containerization works

### View Pipeline Status

Check the Gitea Actions tab in your repository to view:
- Pipeline execution history
- Build logs
- Test results
- Deployment status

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

## 📁 Project Structure

```
movie-api/
├── src/
│   ├── main/
│   │   ├── java/com/movies/
│   │   │   ├── controller/          # REST API controllers
│   │   │   │   ├── MovieController.java
│   │   │   │   ├── RatingController.java
│   │   │   │   └── GlobalExceptionHandler.java
│   │   │   ├── service/             # Business logic layer
│   │   │   │   ├── MovieService.java
│   │   │   │   └── RatingService.java
│   │   │   ├── repository/          # Data access layer (JPA)
│   │   │   │   ├── MovieRepository.java
│   │   │   │   └── RatingRepository.java
│   │   │   ├── model/               # Entity models
│   │   │   │   ├── Movie.java
│   │   │   │   └── Rating.java
│   │   │   └── config/              # Configuration classes
│   │   │       └── SwaggerConfig.java
│   │   └── resources/
│   │       ├── application.properties           # Default config (H2)
│   │       ├── application-prod.properties      # Production (PostgreSQL)
│   │       └── application-test.properties     # Test config (H2)
│   └── test/
│       └── java/com/movies/
│           ├── service/             # Unit tests (24 + 34 tests)
│           │   ├── MovieServiceTest.java
│           │   ├── RatingServiceTest.java
│           │   └── ExceptionTest.java
│           ├── controller/          # Controller tests (19 + 20 tests)
│           │   ├── MovieControllerTest.java
│           │   └── RatingControllerTest.java
│           └── integration/       # Integration tests (14 tests)
│               └── MovieIntegrationTest.java
├── .gitea/
│   └── workflows/
│       └── 2023901706.yaml         # CI/CD pipeline
├── Dockerfile                       # Multi-stage Docker build
├── docker-compose.yml               # Container orchestration
├── .env.example                     # Environment variables template
├── .gitignore                       # Git ignore rules
├── pom.xml                          # Maven dependencies & plugins
└── README.md                        # This file
```

### Key Components

- **Controllers**: Handle HTTP requests and responses
- **Services**: Business logic and validation
- **Repositories**: Database operations using Spring Data JPA
- **Models**: JPA entities with validation annotations
- **Tests**: Comprehensive test suite covering all layers

## 🎯 Design Decisions

1. **Database Strategy**
   - H2 in-memory for development/testing (fast, no setup required)
   - PostgreSQL for production (robust, scalable)

2. **Health Checks**
   - Uses `/api/movies` endpoint instead of Spring Actuator for simplicity
   - Lightweight and sufficient for container health monitoring

3. **Docker Architecture**
   - Multi-stage builds for smaller, optimized images
   - Non-root user execution for enhanced security
   - Volume persistence for database data

4. **Testing Strategy**
   - Independent tests that can run in any order
   - Fast execution with H2 in-memory database
   - Comprehensive edge case coverage

5. **API Design**
   - RESTful principles with proper HTTP methods
   - Consistent error handling with GlobalExceptionHandler
   - Input validation at both controller and service layers

## 🔧 Troubleshooting

### Docker Issues

**Containers won't start:**
```bash
# Check logs
docker-compose logs app
docker-compose logs db

# Restart services
docker-compose down
docker-compose up --build
```

**Port conflicts:**
- Ensure ports 8080 (app) and 5432 (db) are not in use
- Change ports in `docker-compose.yml` if needed

**Environment variables:**
- Verify `.env` file exists and contains all required variables
- Check file permissions: `chmod 600 .env`

### Test Issues

**Tests fail:**
```bash
# Clean and rebuild
mvn clean test

# Run with verbose output
mvn test -X

# Check test profile
# Ensure @ActiveProfiles("test") is present
```

**H2 database issues:**
- Verify H2 dependency in `pom.xml`
- Check `application-test.properties` configuration

### Database Connection

**Development (H2):**
- Console: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:moviedb`
- Username: `sa`
- Password: (empty)

**Production (PostgreSQL):**
- Verify environment variables in `.env`
- Check database container is running: `docker-compose ps`
- Test connection: `docker-compose exec db psql -U $DB_USER -d $DB_NAME`

### Common Errors

**"Port already in use":**
```bash
# Find process using port
netstat -ano | findstr :8080  # Windows
lsof -i :8080                 # Linux/Mac

# Kill process or change port
```

**"Database connection failed":**
- Check database container is healthy: `docker-compose ps`
- Verify credentials in `.env` file
- Check network connectivity: `docker-compose exec app ping db`

## 📝 License

This project is created for educational purposes as part of the **System Administration & DevOps** course final exam.

---

**Built with ❤️ using Spring Boot, Docker, and modern DevOps practices**

