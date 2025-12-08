# Movie Rating API 🎬

A production-ready REST API for managing movies and ratings, built with Spring Boot.

**Student ID:** 2023901707  
**Course:** System Administration & DevOps

## 📋 Features

- **RESTful API** for movies and ratings management
- **JWT Authentication** for secure endpoints
- **PostgreSQL** database with Flyway migrations
- **Docker Compose** deployment
- **CI/CD Pipeline** with Gitea Actions
- **Swagger/OpenAPI** documentation
- **JaCoCo** test coverage reports
- **Vue.js** frontend application

## 🚀 Quick Start

### Prerequisites

- Java 17+
- Maven 3.9+
- Docker & Docker Compose

### Run Tests Locally

```bash
cd movie-api
mvn test
```

This will run all JUnit tests and generate a JaCoCo coverage report at `target/site/jacoco/index.html`.

### Start with Docker Compose

1. Create your environment file:

```bash
cp .env.example .env
# Edit .env with your actual credentials
```

2. Build and start all services:

```bash
docker compose up --build
```

3. Access the application:
   - **API:** http://localhost:8080
   - **Swagger UI:** http://localhost:8080/swagger-ui.html
   - **Frontend:** http://localhost:3000

### Stop Services

```bash
docker compose down
```

To also remove volumes (database data):

```bash
docker compose down -v
```

## 📚 API Documentation

Once the application is running, visit the Swagger UI at:

```
http://localhost:8080/swagger-ui.html
```

### Main Endpoints

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | `/api/auth/register` | Register new user | No |
| POST | `/api/auth/login` | Login and get JWT token | No |
| GET | `/api/movies` | Get all movies | No |
| GET | `/api/movies/{id}` | Get movie by ID | No |
| POST | `/api/movies` | Create movie | Yes |
| PUT | `/api/movies/{id}` | Update movie | Yes |
| DELETE | `/api/movies/{id}` | Delete movie | Yes |
| GET | `/api/ratings/movie/{movieId}` | Get ratings for movie | No |
| POST | `/api/ratings` | Create rating | Yes |

### Authentication

1. Register or login to get a JWT token
2. Include the token in subsequent requests:

```
Authorization: Bearer <your-token>
```

## 🔧 CI/CD Pipeline

The pipeline runs automatically on every push and includes three stages:

### Stage 1: Build
- Compiles the Java code
- Validates project structure

### Stage 2: Test
- Runs all JUnit tests
- Generates JaCoCo coverage report
- Fails if any test fails

### Stage 3: Package
- Builds the JAR file
- Creates Docker image
- Tags with commit SHA

## 📁 Project Structure

```
movie-api/
├── src/
│   ├── main/
│   │   ├── java/com/movies/
│   │   │   ├── config/          # Security & Swagger config
│   │   │   ├── controller/      # REST controllers
│   │   │   ├── dto/             # Data Transfer Objects
│   │   │   ├── exception/       # Custom exceptions & handlers
│   │   │   ├── model/           # JPA entities
│   │   │   ├── repository/      # Data repositories
│   │   │   ├── security/        # JWT authentication
│   │   │   └── service/         # Business logic
│   │   └── resources/
│   │       ├── db/migration/    # Flyway SQL scripts
│   │       ├── application.properties
│   │       └── application-prod.properties
│   └── test/
│       └── java/com/movies/
│           ├── controller/      # Integration tests
│           └── service/         # Unit tests
├── Dockerfile                   # Multi-stage Docker build
├── docker-compose.yml           # App + PostgreSQL
├── .env.example                 # Environment template
├── .gitignore
├── pom.xml
└── README.md
```

## 🧪 Testing

### Test Categories

| Component | Test Type | Count |
|-----------|-----------|-------|
| MovieService | Unit Tests | 8 |
| RatingService | Unit Tests | 9 |
| MovieController | Integration Tests | 8 |

### Run Specific Tests

```bash
# Run all tests
mvn test

# Run only service tests
mvn test -Dtest="*ServiceTest"

# Run only controller tests
mvn test -Dtest="*ControllerTest"
```

### Coverage Report

After running tests, view the coverage report:

```bash
open target/site/jacoco/index.html
```

## 🛠️ Technology Stack

- **Backend:** Spring Boot 3.2, Java 17
- **Database:** PostgreSQL 15, H2 (tests)
- **Security:** Spring Security, JWT
- **Documentation:** SpringDoc OpenAPI
- **Testing:** JUnit 5, Mockito
- **Coverage:** JaCoCo
- **Migration:** Flyway
- **Containerization:** Docker, Docker Compose
- **CI/CD:** Gitea Actions
- **Frontend:** Vue.js 3

## 📝 Design Decisions

1. **Multi-stage Docker build:** Reduces final image size by using JRE-only runtime
2. **H2 for tests, PostgreSQL for production:** Faster tests, production-like deployment
3. **JWT authentication:** Stateless auth suitable for containerized environments
4. **Flyway migrations:** Version-controlled database schema
5. **Separate profiles:** Dev/Prod configurations isolated

## ⚙️ Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| DB_HOST | Database host | db |
| DB_PORT | Database port | 5432 |
| DB_NAME | Database name | moviedb |
| DB_USER | Database user | postgres |
| DB_PASSWORD | Database password | postgres |
| JWT_SECRET | JWT signing key | (default key) |
| JWT_EXPIRATION | Token expiration (ms) | 86400000 |

## 📄 License

MIT License - See LICENSE file for details.


# Trigger CI
