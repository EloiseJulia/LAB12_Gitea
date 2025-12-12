# Movie Rating API

A movie rating API service based on Spring Boot, supporting JWT authentication, a PostgreSQL database, Docker containerized deployment, and CI/CD automation pipelines.

## Features

- 🎬 Movie information management (CRUD)
- ⭐ User rating system
- 🔐 JWT authentication and authorization
- 🐳 Docker containerized deployment
- 🔄 CI/CD automation pipeline (Gitea Actions)

## Technology Stack

- **Backend**: Spring Boot 3.5.7, Java 21
- **Database**: PostgreSQL 16 (production), H2 (testing)
- **Security**: Spring Security + JWT
- **Containerization**: Docker, Docker Compose
- **CI/CD**: Gitea Actions

## Project Structure

```
movie-api/
├── src/
│   ├── main/
│   │   ├── java/com/movies/
│   │   │   ├── controller/     # REST controllers
│   │   │   ├── dto/            # Data Transfer Objects
│   │   │   ├── exception/      # Exception handling
│   │   │   ├── model/          # JPA entities
│   │   │   ├── repository/     # Data access layer
│   │   │   ├── security/       # Security configuration
│   │   │   └── service/        # Business logic layer
│   │   └── resources/
│   │       ├── application.properties      # Development configuration (H2)
│   │       └── application-prod.properties # Production configuration (PostgreSQL)
│   └── test/
│       └── java/com/movies/
│           ├── controller/     # integration tests
│           └── service/        # unit tests
├── Dockerfile                  # multi-stage Docker build
├── docker-compose.yml          # Docker Compose configuration
├── .env.example                # environment variables template
├── pom.xml                     # Maven configuration
└── README.md                   # project documentation
```

## Quick Start

### 1. Run Tests Locally

```bash
# Enter the project directory
cd movie-api

# Run all tests
mvn test

# View test reports
# Test results are located at: target/surefire-reports/
```

### 2. Start the application using Docker Compose

```bash
# Enter the project directory
cd movie-api

# Copy the environment variable template
cp .env.example .env

# Edit the .env file and set your password
# vim .env

# Build and start the service
docker compose up --build

# Run in the background
docker compose up --build -d

# View logs
docker compose logs -f app

# Stop Service
docker compose down

# Stop and Remove Volumes
docker compose down -v
```

After startup, the API service will be available at http://localhost:8080.

### 3. API Endpoints

#### Authentication API (Public)

```bash
# Register User
POST /api/auth/register
{
"username": "user1",
  "password": "password123",
  "email": "user1@example.com"
}

# User Login
POST /api/auth/login
{
  "username": "user1",
"password": "password123"
}
```

#### Movie API (authentication required)

```bash
# Get all movies
GET /api/movies
Authorization: Bearer <token>```

# Get a Single Movie
GET /api/movies/{id}
Authorization: Bearer <token>

# Get Movie Average Rating
GET /api/movies/{id}/average
Authorization: Bearer <token>

# Delete movie (admin only)
DELETE /api/movies/{id}
Authorization: Bearer <token>
```

#### Scoring API (requires authentication)

```bash
Add Rating
POST /api/ratings
Authorization: Bearer <token>
{
"movieId": 1,
  "userName": "user1",
  "stars": 5,
  "comment": "Great movie!"
}

# Get movie ratings list
GET /api/ratings/movie/{movieId}
Authorization: Bearer <token>
```

## CI/CD pipeline

The project uses Gitea Actions to implement continuous integration and continuous deployment.

### Pipeline stage

```
┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│    Build    │───▶│    Test     │───▶│   Package   │
│  (compile)  │    │ (mvn test)  │    │(docker build)│
└─────────────┘    └─────────────┘    └─────────────┘
```

1. **Build phase**: compile the project code
2. **Test phase**: run all JUnit tests
3. **Package stage**: build Docker image

### Workflow file

The workflow configuration is located at: `.gitea/workflows/2023905332.yaml`

The pipeline is automatically triggered on every push to any branch. If tests fail, the pipeline will stop and not execute subsequent stages.

## Test Instructions

### Test Coverage

| Component | Test Type | Number of Tests |
|------|----------|----------|
| MovieService | Unit tests | 10 |
| RatingService | Unit tests | 7 |
| MovieController | Integration tests | 6 |
| ExceptionHandler | Integration tests | 6 |

### Running specific tests

```bash
# Run all tests
mvn test

# Run a specific test class
mvn test -Dtest=MovieServiceTest

# Run a specific test method
mvn test -Dtest=MovieServiceTest#getAllMovies_ShouldReturnAllMovies
```

## Environment Setup

Development Environment

- Use H2 in-memory database
- Automatically create table schema (ddl-auto=create-drop)
- H2 console available: http://localhost:8080/h2-console

### Production Environment

- Use PostgreSQL database
- Update table structure (ddl-auto=update)
- Configure sensitive information via environment variables
- Disable H2 console

## Design decisions

1. **Lightweight Docker image**: Uses Eclipse Temurin JRE Alpine base image for minimal footprint and security (non-root user). The JAR is built by the CI/CD pipeline before Docker image creation.
2. **H2 + PostgreSQL dual database configuration**: Use H2 for development and testing to improve efficiency, and PostgreSQL in production to ensure reliability
3. **JWT stateless authentication**: Suitable for distributed deployment, no server-side session storage required
4. **Environment variable configuration**: Do not hard-code sensitive information, in line with the 12-Factor App principles

## Author

Student ID: 2023905332

## License

This project is for learning purposes only.