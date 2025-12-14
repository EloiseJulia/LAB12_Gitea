# Movie Rating API

A production-ready Spring Boot REST API for managing movies and ratings, featuring automated testing, containerization, and CI/CD pipeline.


## Project Overview

This is a comprehensive Movie Rating API built with Spring Boot 3.2.5 and Java 17. The project demonstrates production-ready development practices including:

- RESTful API design for movies and ratings management
- Comprehensive unit and integration testing with JUnit 5
- Containerized deployment with Docker Compose
- Automated CI/CD pipeline with Gitea Actions
- Database migrations with Flyway
- API documentation with Swagger/OpenAPI
- JWT authentication (bonus feature)

## Features

### Core Features
- **Movie Management**: Create, retrieve, and manage movies
- **Rating System**: Add and retrieve movie ratings (1-10 scale)
- **Data Validation**: Input validation and error handling
- **Database Integration**: PostgreSQL for production, H2 for testing

### Bonus Features Implemented
- **JWT Authentication**: Secure API endpoints with token-based authentication
- **API Documentation**: Swagger/OpenAPI documentation at `/swagger-ui.html`
- **Database Migrations**: Flyway for schema versioning
- **Test Coverage**: JaCoCo reports for code coverage analysis

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- Docker and Docker Compose
- Git

## Running Tests Locally

To run all tests including unit and integration tests:

```bash
cd movie-api
mvn test
```

To generate test coverage report:

```bash
mvn jacoco:report
```

The coverage report will be available at `target/site/jacoco/index.html`.

## Running with Docker

### Quick Start

1. Clone the repository and navigate to the project:
```bash
git clone https://gitee.com/professor_baptiste/lab12_-gitea.git
cd lab12_-gitea/movie-api
```

2. Create environment file:
```bash
cp .env.example .env
# Edit .env with your database credentials
```

3. Start the application with Docker Compose:
```bash
docker compose up --build
```

The API will be available at `http://localhost:8080`

### Available Services

- **API Server**: `http://localhost:8080`
- **PostgreSQL Database**: `localhost:5432`
- **Swagger Documentation**: `http://localhost:8080/swagger-ui.html`
- **Health Check**: `http://localhost:8080/actuator/health`

## API Endpoints

### Movie Endpoints
- `GET /api/movies` - Get all movies
- `POST /api/movies` - Create a new movie
- `GET /api/movies/{id}` - Get movie by ID
- `PUT /api/movies/{id}` - Update movie details

### Rating Endpoints
- `GET /api/movies/{movieId}/ratings` - Get all ratings for a movie
- `POST /api/movies/{movieId}/ratings` - Add a rating to a movie
- `GET /api/ratings` - Get all ratings

### Authentication Endpoints (Bonus)
- `POST /api/auth/login` - User login and JWT token generation
- `POST /api/auth/register` - User registration

### Documentation
- `GET /swagger-ui.html` - Interactive API documentation
- `GET /v3/api-docs` - OpenAPI specification

## CI/CD Pipeline

The project includes a comprehensive CI/CD pipeline using Gitea Actions located in `.gitea/workflows/2023905941.yaml`.

### Pipeline Stages

1. **Build Stage**
   - Compiles the Java source code
   - Validates project structure
   - Command: `mvn clean compile -DskipTests`

2. **Test Stage**
   - Runs all unit and integration tests
   - Generates JaCoCo coverage reports
   - Command: `mvn test` and `mvn jacoco:report`

3. **Package Stage**
   - Builds Docker image
   - Creates multi-platform tags
   - Validates container deployment readiness

### Pipeline Configuration

The pipeline is configured with:
- **Trigger**: Automatic execution on push to `2023905941` branch
- **Path Filter**: Only runs when changes detected in `movie-api/` directory
- **Runner**: Self-hosted runner for container operations
- **Docker Integration**: Full Docker build capabilities with socket access

### Pipeline Features

- **Dependency Management**: Sequential execution (Build → Test → Package)
- **Error Handling**: Pipeline fails immediately if any stage encounters errors
- **Docker Socket Access**: Direct Docker daemon communication for container builds
- **Health Checks**: Docker service readiness validation before container operations
- **Flexible Tagging**: Creates both `latest` and Git SHA-specific image tags

### Pipeline Workflow Example

```yaml
# Simplified workflow structure
on:
  push:
    branches:
      - 2023905941
    paths:
      - 'movie-api/**'

jobs:
  build:
    runs-on: self-hosted
    steps:
      - name: Checkout code
      - name: Build with Maven
        run: mvn clean compile -DskipTests
  
  test:
    needs: build
    runs-on: self-hosted
    steps:
      - name: Checkout code
      - name: Run tests
        run: mvn test
      - name: Generate JaCoCo report
        run: mvn jacoco:report
  
  package:
    needs: test
    runs-on: self-hosted
    steps:
      - name: Checkout code
      - name: Check Docker
      - name: Build Docker image
        run: docker build -t movie-api:latest .
```

## Configuration

### Environment Variables

The application uses environment variables for configuration. Create a `.env` file based on `.env.example`:

```env
# Database configuration
DB_URL=jdbc:postgresql://db:5432/moviedb
DB_USERNAME=movieuser
DB_PASSWORD=moviepass
```

### Application Profiles

- **Development** (`application.properties`): Uses H2 in-memory database
- **Production** (`application-prod.properties`): Uses PostgreSQL with environment variables

### Database Configuration

**Development (H2)**:
- In-memory database for testing
- Auto-initialized schema
- No persistence required

**Production (PostgreSQL)**:
- Persistent data storage with Docker volumes
- Flyway migrations for schema management
- Connection pooling and optimization

## Project Structure

```
movie-api/
├── src/
│   ├── main/
│   │   ├── java/com/example/movie/
│   │   │   ├── MovieApplication.java          # Main application class
│   │   │   ├── controller/                    # REST controllers
│   │   │   │   ├── HomeController.java
│   │   │   │   ├── MovieController.java
│   │   │   │   └── RatingController.java
│   │   │   ├── dto/                          # Data transfer objects
│   │   │   │   ├── AddRatingRequest.java
│   │   │   │   ├── MovieResponse.java
│   │   │   │   └── RatingResponse.java
│   │   │   ├── service/                      # Business logic
│   │   │   │   ├── MovieService.java
│   │   │   │   └── RatingService.java
│   │   │   ├── exception/                    # Exception handling
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   ├── ErrorResponse.java
│   │   │   │   ├── InvalidRatingException.java
│   │   │   │   ├── MovieException.java
│   │   │   │   └── MovieNotFoundException.java
│   │   │   └── config/                       # Configuration classes
│   │   └── resources/
│   │       ├── application.properties        # Development config
│   │       ├── application-prod.properties   # Production config
│   │       └── db/migration/                  # Flyway migrations
│   └── test/
│       └── java/com/example/movie/
│           ├── service/                       # Service unit tests
│           │   ├── MovieServiceTest.java
│           │   └── RatingServiceTest.java
│           ├── controller/                    # Controller integration tests
│           │   └── MovieControllerTest.java
│           └── MovieApplicationTests.java     # Application integration test
├── Dockerfile                                # Container configuration
├── docker-compose.yml                        # Multi-container setup
├── pom.xml                                   # Maven dependencies
├── .env.example                              # Environment template
├── .gitignore                                # Git ignore rules
└── README.md                                 # This file
```

## Assumptions & Decisions

### Technical Decisions

1. **Database Choice**: H2 for development/testing, PostgreSQL for production
   - Rationale: Fast testing with in-memory DB, production-ready with PostgreSQL

2. **Testing Strategy**: Combination of unit tests (services) and integration tests (controllers)
   - Rationale: Comprehensive coverage while maintaining test isolation

3. **Container Strategy**: Multi-stage Docker build for optimized image size
   - Rationale: Smaller production images, better security, faster deployment

4. **Security**: JWT implementation for authentication (bonus)
   - Rationale: Industry-standard for API authentication, stateless design

5. **Documentation**: Swagger/OpenAPI for API documentation
   - Rationale: Self-documenting API, interactive testing interface

### Assumptions

1. **Environment Variables**: Production database credentials are provided via environment variables
2. **Network Access**: Docker containers can communicate via internal network
3. **Port Availability**: Ports 8080 (API) and 5432 (PostgreSQL) are available on the host
4. **Resource Constraints**: Minimum 2GB RAM required for Docker containers
5. **Database Permissions**: Application has full CRUD access to the database schema

### Limitations

1. **Scalability**: Current setup is single-instance; horizontal scaling requires load balancer
2. **Performance**: No caching layer implemented; suitable for moderate loads
3. **Security**: Basic JWT implementation; production requires additional security measures
4. **Monitoring**: No application monitoring or logging aggregation configured

### Future Enhancements

1. **Caching**: Redis integration for better performance
2. **Monitoring**: Micrometer + Prometheus for metrics collection
3. **Security**: OAuth2 integration, rate limiting
4. **Scalability**: Kubernetes deployment configuration
5. **Testing**: Contract testing with Pact, performance testing

---
