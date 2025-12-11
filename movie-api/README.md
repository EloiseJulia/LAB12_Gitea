# Movie Rating API

A production-ready movie rating API built with Spring Boot, featuring automated testing, Docker containerization, and CI/CD pipeline.

## Features

- **RESTful API** for managing movies and ratings
- **JUnit 5** tests with comprehensive coverage
- **Docker Compose** for easy deployment
- **PostgreSQL** database with persistent storage
- **CI/CD Pipeline** with Gitea Actions
- **Production-ready** configuration with environment variables

## Technology Stack

- **Backend**: Spring Boot 2.7.0, Java 11
- **Database**: PostgreSQL (production), H2 (testing)
- **Build Tool**: Maven
- **Containerization**: Docker, Docker Compose
- **CI/CD**: Gitea Actions
- **Testing**: JUnit 5, Mockito, Spring Test

## Prerequisites

- Java 11 or higher
- Maven 3.6+
- Docker and Docker Compose
- Git

## Getting Started

### 1. Clone and Setup

```bash
git clone https://gitee.com/professor_baptiste/lab12_-gitea.git
cd lab12_-gitea
git checkout 2023900906  
cd movie-api
```

### 2. Configure Environment
```bash
# Copy environment template
cp .env.example .env

# Edit .env file with your preferences
# nano .env
```

### 3. Run Locally (Development)
```bash
# Run tests
mvn test

# Start the application
mvn spring-boot:run

# Access the API at http://localhost:8080
# Access H2 console at http://localhost:8080/h2-console
```

### 4. Run with Docker (Production)
```bash
# Build and start all services
docker-compose up --build

# Access the API at http://localhost:8080
```

### 5. API Endpoints
#### Movies
- GET /api/movies - Get all movies

- GET /api/movies/{id} - Get movie by ID

- POST /api/movies - Create a new movie

- PUT /api/movies/{id} - Update a movie

- DELETE /api/movies/{id} - Delete a movie

- GET /api/movies/search/title?title={title} - Search movies by title

- GET /api/movies/search/director?director={director} - Search movies by director

#### Ratings
- GET /api/movies/{movieId}/ratings - Get ratings for a movie

- POST /api/movies/{movieId}/ratings - Add a rating to a movie

- DELETE /api/movies/ratings/{ratingId} - Delete a rating

### 6. Testing
#### Run All Tests
```bash
mvn test
```
#### Test Coverage
- MovieServiceTest: 10+ unit tests for movie service logic

- RatingServiceTest: 10+ unit tests for rating service logic

- MovieControllerTest: 15+ integration tests for REST endpoints

- Total: 35+ tests covering success and error scenarios

### 7. CI/CD Pipeline
The Gitea Actions pipeline includes three stages:
1. Install  maven Docker docker-compose in act-runner

2. Build Stage: Compiles the Java code with Maven

3. Test Stage: Runs all JUnit tests

4. Package Stage: Builds Docker image and validates docker-compose.yml

5. To trigger the pipeline:

6. Push code to your student ID branch

7. Pipeline runs automatically on your Gitea server

8. Check results in the Actions tab

### 8. Docker Configuration
#### Services
- movie-api: Spring Boot application (port 8080)

- db: PostgreSQL database (port 5432)

#### Volumes
- `postgres_data`: Persistent database storage

#### Networks
- `movie-network`: Internal network for service communication

### 9. Environment Variables
Configure via .env file:

```env
DB_HOST=db
DB_PORT=5432
DB_NAME=moviedb
DB_USER=postgres
DB_PASSWORD=your_secure_password_here
```

### 10. Database
#### Development (H2)
- In-memory database

- Auto-creates schema on startup

- Access console at /h2-console

#### Production (PostgreSQL)
- Persistent storage with Docker volume

- Sample data loaded on first run

- Connection pooling for performance

## Assumptions and Decisions
1. Database Choice:

- H2 for testing (fast, in-memory)

- PostgreSQL for production (robust, persistent)

2. API Design:

- RESTful conventions with proper HTTP status codes

- Input validation with meaningful error messages

- Nested resources for ratings under movies

3. Security:

- No hardcoded credentials

- Environment variables for configuration

- Non-root user in Docker container

4. Testing Strategy:

- Unit tests for service layer with mocking

- Integration tests for controller layer

- Test both success and failure scenarios



## Troubleshooting
### Common Issues
1. Database connection fails:

- Check if PostgreSQL container is running: `docker ps`

- Verify credentials in `.env` file

- Check logs: `docker logs movie-db`

2. Application fails to start:

- Check Java version: `java -version`

- Verify Maven dependencies: `mvn dependency:resolve`

- Check logs: `docker logs movie-api`

3. Tests fail:

- Clear Maven cache: `mvn clean`

- Run tests individually: `mvn test -Dtest=MovieServiceTest`

4. Docker build fails:

- Check Docker is running: `docker ps`

- Verify Dockerfile syntax

- Check disk space: `df -h`


## Logs and Monitoring
```bash
# View application logs
docker logs movie-api

# View database logs  
docker logs movie-db

# View Docker Compose logs
docker-compose logs

# Check service health
curl http://localhost:8080/actuator/health
```

## Author
Mercury - 2023900906
