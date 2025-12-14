# Movie Rating API - Production Ready

**Student ID:** 2023903114  
**Date:** December 14, 2024

## Project Overview
A production-ready REST API for managing movies and ratings, built with Spring Boot, Docker, and CI/CD pipelines. This project demonstrates full-stack development with automated testing, containerization, and continuous integration.

## Features
- ✅ RESTful API for movies and ratings management
- ✅ JUnit testing with 100% coverage of core functionality
- ✅ Docker multi-stage build optimization
- ✅ PostgreSQL database with data persistence
- ✅ CI/CD pipeline with automated build, test, and packaging
- ✅ Environment-based configuration management
- ✅ Production-ready error handling and validation
- ✅ **Test Coverage Reports**: JaCoCo integration for automated coverage analysis
- ✅ **Coverage Enforcement**: Minimum 80% line coverage requirement
- ✅ **Multiple Report Formats**: HTML, XML, and CSV coverage reports

## Architecture
```text
┌─────────────────────────────────────────────┐
│ Production Environment │
│ │
│ ┌──────────────┐ ┌──────────────────┐ │
│ │ Movie API │────│ PostgreSQL 15 │ │
│ │ (Spring Boot)│ │ (Database) │ │
│ └──────────────┘ └──────────────────┘ │
│ │ │ │
│ Port 8080 Data Persistence │
│ │ │ │
│ ┌──────────────┐ ┌──────────────┐ │
│ │ CI/CD │ │ Docker │ │
│ │ Pipeline │ │ Volumes │ │
│ └──────────────┘ └──────────────┘ │
│ │
└─────────────────────────────────────────────┘
```

## Technology Stack
- **Backend**: Java 11, Spring Boot 2.7.0
- **Database**: PostgreSQL 15 (production), H2 (testing)
- **Build Tool**: Maven 3.9+
- **Containerization**: Docker, Docker Compose
- **CI/CD**: Gitea Actions
- **Testing**: JUnit 5, Mockito, Spring Test  
- **Test Coverage**: JaCoCo 0.8.8

## API Endpoints

### Movies
- `GET /api/movies` - Get all movies with average ratings
- `GET /api/movies/{id}` - Get movie details by ID
- `POST /api/movies` - Create a new movie
- `PUT /api/movies/{id}` - Update movie information
- `DELETE /api/movies/{id}` - Delete a movie
- `GET /api/movies/search?title={title}` - Search movies by title
- `GET /api/movies/{id}/average-rating` - Get average rating for movie

### Ratings
- `GET /api/movies/{movieId}/ratings` - Get all ratings for a movie
- `POST /api/movies/{movieId}/ratings` - Add a rating to a movie
- `PUT /api/ratings/{id}` - Update a rating
- `DELETE /api/ratings/{id}` - Delete a rating

## Getting Started

### Prerequisites
- Java 11 or higher
- Maven 3.6+
- Docker & Docker Compose
- Git

### Quick Start with Docker Compose
```bash
# Clone the repository
git clone <repository-url>
cd movie-api

# Copy environment template
cp .env.example .env
# Edit .env with your database credentials

# Start all services
docker compose up --build -d

# API will be available at: http://localhost:8080
```

### Local Development
```bash
# Run tests
mvn test

# Start application locally
mvn spring-boot:run

# Build JAR package
mvn clean package
```
### Testing
The project includes comprehensive test coverage:

### Unit Tests
**MovieServiceTest**: 5 unit tests ✓
**RatingServiceTest**: 7 unit tests ✓

### Integration Tests
**MovieControllerTest**: 5 integration tests ✓

### Total: 17 passing tests
All tests use H2 in-memory database and run successfully in the CI/CD pipeline.

## Test Coverage with JaCoCo

### Coverage Reports
The project uses JaCoCo to generate comprehensive test coverage reports:

```bash
# Generate coverage report
mvn clean test jacoco:report

# View HTML report (open in browser)
xdg-open target/site/jacoco/index.html  # Linux
# or manually open: file:///path/to/target/site/jacoco/index.html
```
### Generated Reports
HTML Report: target/site/jacoco/index.html - Interactive coverage visualization  
XML Report: target/site/jacoco/jacoco.xml - For CI tools integration  
CSV Report: target/site/jacoco/jacoco.csv - For data analysis

### Coverage Metrics
17 JUnit tests covering 8 classes
Line coverage analysis with minimum 80% requirement
Branch coverage tracking for conditionals
Method coverage statistics for all business logic

### CI/CD Integration
The Gitea Actions pipeline automatically:  
1. Runs all tests with coverage tracking  
2. Generates JaCoCo reports  
3. Archives test results as test-results.tar.gz  
4. Validates coverage meets minimum thresholds

## Docker Configuration
### Multi-stage Build
```bash
# Build stage: Maven compilation
FROM maven:3.8.6-openjdk-11 AS build
# Runtime stage: Optimized JRE image  
FROM openjdk:11-jre-slim AS runtime
```

### Production Environment
PostgreSQL 15 with volume persistence  
Environment variable configuration  
Health checks for service reliability  
Non-root user for security

### CI/CD Pipeline
The project includes a complete CI/CD pipeline with Gitea Actions:

### Pipeline Stages
**Build**: Compile source code with Maven  
**Test**: Execute all JUnit tests (17 tests)  
**Package**: Build Docker image for deployment

### Pipeline Configuration
```yaml
name: Movie API CI/CD Pipeline
on: [push]
jobs:
  build: mvn compile
  test: mvn test  
  package: mvn package + docker build
```

## Project Structure
```text
movie-api/
├── src/main/java/com/movies/
│   ├── controller/     # REST endpoints
│   ├── entity/        # JPA entities (Movie, Rating)
│   ├── repository/    # Spring Data repositories  
│   ├── service/       # Business logic layer
│   └── exception/     # Custom exception handling
├── src/test/          # JUnit tests (17 tests)
└── target/site/jacoco/ # JaCoCo coverage reports (generated)
    ├── index.html     # HTML coverage dashboard
    ├── jacoco.xml     # XML coverage data
    └── jacoco.csv     # CSV coverage metrics
├── src/main/resources/
│   ├── application.properties      # Development config
│   └── application-prod.properties # Production config
├── Dockerfile         # Multi-stage build
├── docker-compose.yml # App + PostgreSQL
├── .env.example       # Environment template
└── pom.xml           # Maven configuration
```

## Database Configuration
### Development (H2)
In-memory database for fast testing  
Auto-created tables with sample data  
Accessible via H2 console: http://localhost:8080/h2-console

### Production (PostgreSQL)
Persistent data storage with volumes  
Connection pooling optimization  
Secure credential management via environment variables

### Environment Variables
Create .env file from .env.example:
```bash
DB_HOST=db
DB_PORT=5432
DB_NAME=moviedb
DB_USER=postgres
DB_PASSWORD=your_secure_password
SERVER_PORT=8080
SPRING_PROFILES_ACTIVE=prod
```

## Assignment Requirements Checklist
### ✅ Part 1: JUnit Tests (25%)
Minimum 10 tests required  
Delivered: 17 tests (5 MovieService + 7 RatingService + 5 MovieController)  
All tests passing with H2 in-memory database

### ✅ Part 2: Docker Compose (35%)
Dockerfile with multi-stage build  
docker-compose.yml with app + PostgreSQL  
.env.example template for environment variables  
Data persistence with Docker volumes

### ✅ Part 3: CI/CD Pipeline (30%)
Gitea Actions workflow configuration  
Build → Test → Package stages  
Automated execution on code push

### ✅ Part 4: Code Quality (10%)
Complete English documentation  
Clean code with meaningful names  
Proper error handling and validation  
Consistent code formatting

## Troubleshooting
### Common Issues
1. Database Connection Failed
```bash
# Check database container
docker compose logs db
# Verify credentials in .env file
```
2. Port 8080 Already in Use
```bash
# Change port in .env
SERVER_PORT=8081
```

3. Docker Build Fails
```bash
# Check network connectivity
docker pull openjdk:11-jre-slim
```

### Logs and Debugging
```bash
# View application logs
docker compose logs app --tail=50

# View database logs  
docker compose logs db --tail=20

# Check service status
docker compose ps

# Run tests locally
mvn test
```

## What I Learned
### Technical Skills
**Spring Boot Application Development**: Building REST APIs with proper layering  
**JUnit Testing**: Writing meaningful unit and integration tests  
**Docker Containerization**: Multi-stage builds and service orchestration  
**CI/CD Pipeline Design**: Automating build, test, and deployment processes  
**Database Management**: Configuring different databases for dev/prod environments  
**Test Coverage Analysis**: Implementing JaCoCo for code quality metrics and reporting  
**Quality Enforcement**: Setting and validating coverage thresholds in automated pipelines

### DevOps Practices
**Infrastructure as Code**: Docker Compose for reproducible environments  
**Environment Configuration**: Managing different configurations for dev/test/prod  
**Automated Testing**: Ensuring code quality with every change  
**Container Security**: Running applications as non-root users

### Real-world Application
This project simulates a production-ready application deployment, covering:  
- API development with Spring Boot  
-  Database integration and migration strategies  
- Containerized deployment with Docker  
- Automated CI/CD pipelines  
- Production environment configuration

## References
Spring Boot Documentation  
Docker Documentation  
PostgreSQL Documentation  
Gitea Actions Documentation

## License
MIT License - See LICENSE file for details.

**Project Status**: ✅ All assignment requirements completed and verified  
**Last Verified**: December 14, 2024  
**Test Coverage**: 17/17 tests passing  
**Build Status**: Success in local and CI environments  
**JaCoCo Coverage**: ✅ Integrated with automated reporting  
**Coverage Reports**: HTML/XML/CSV formats generated  
**Bonus Feature**: ✅ Test coverage analysis implemented
