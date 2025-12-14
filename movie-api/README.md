# Movie Rating API

**Author:** Tom (Student ID: 2023901563)  
**Class:** Group 1  
**Course:** System Administration & DevOps  
**Repository Branch:** 2023901563  

This project is a production-ready Movie Rating API built with Spring Boot, implementing REST endpoints for managing movies (including titles, directors, release years, and ratings). It includes JUnit tests, containerization with Docker Compose, and a CI/CD pipeline using Gitea Actions. This fulfills the requirements for the Final Exam: Movie Rating API — Production Ready.

**Note:** The API focuses on Movie entities with integrated rating functionality. For simplicity, ratings are stored as a field in the Movie entity. If separate Rating entities are needed, they can be extended in future iterations.

## 📋 Project Overview

- **Technologies Used:**
  - Java 21 (Eclipse Temurin)
  - Spring Boot (Web, JPA)
  - PostgreSQL (or H2 for testing)
  - Maven for build management
  - JUnit 5 for unit and integration testing
  - Docker & Docker Compose for containerization
  - Gitea Actions for CI/CD

- **Key Features:**
  - REST API endpoints: GET /movies (list all movies), POST /movies (add a new movie), PUT /movies/{id}/rate (update rating)
  - Validation: Ensures movie title is not empty; rating must be between 0 and 10
  - Database persistence with JPA
  - Unit tests for services (MovieService with 3 tests, including exception handling; RatingService with 3 tests, including 2 exception cases)
  - Integration tests for controllers (MovieController with 3 tests: GET, POST, and PUT rating update)
  - Dockerized application with multi-stage build
  - CI/CD pipeline with stages: Build, Test, Package (including Docker build)

## 📚 Prerequisites

- Java 21 JDK
- Maven 3.9+
- Docker and Docker Compose
- PostgreSQL (for production; H2 used in tests)
- Git (for cloning and pushing to Gitea/Gitee)

For local development, ensure you have a PostgreSQL instance running or use the Docker Compose setup.

## 🚀 Getting Started

### 1. Clone the Repository
Clone from your Gitea server (from Lab 12) or Gitee:

```bash
git clone https://gitee.com/professor_baptiste/lab12_-gitea.git
cd lab12_-gitea
git checkout 2023901563  # Switch to your branch
cd movie-api  # Enter the project directory
```

### 2. Local Development (Without Docker)
Configure `src/main/resources/application.properties` for your local database (e.g., H2 or PostgreSQL).

Run the application:

```bash
mvn spring-boot:run
```

The API will be available at `http://localhost:8080/movies`.

### 3. Running Tests Locally
Execute all JUnit tests:

```bash
mvn test
```

- **MovieService Tests:** Covers adding valid/invalid movies and retrieving all movies (3 tests, including exception handling).
- **RatingService Tests:** Covers updating rating with valid/invalid values and movie not found scenario (3 tests, including 2 exception handling cases).
- **MovieController Tests:** Integration tests for GET all movies, POST new movie, and PUT rating update (3 tests).

All tests should pass with green output.

### 4. Docker Setup
The application is containerized with a multi-stage Dockerfile (builds JAR with Maven, runs on lightweight JRE).

#### Environment Variables
Copy `.env.example` to `.env` and fill in your values (do not commit `.env`!):

```
DB_HOST=db
DB_PORT=5432
DB_NAME=moviedb
DB_USER=postgres
DB_PASSWORD=change_me_in_production
POSTGRES_PASSWORD=your_secure_password  # Used for PostgreSQL container
```

#### Run with Docker Compose
This starts the Spring Boot app and PostgreSQL database:

```bash
docker compose up --build -d
```

- Access the API at `http://localhost:8080/movies`.
- Stop and clean up: `docker compose down -v`.

The `application-prod.properties` is used in production mode (activated via `SPRING_PROFILES_ACTIVE=prod`), connecting to the database via environment variables.

### 5. API Endpoints

- **GET /movies**: Retrieve all movies (returns JSON list).

- **POST /movies**: Add a new movie (JSON body: `{ "title": "Movie Title", "director": "Director Name", "releaseYear": 2025, "rating": 8.5 }`).
  - Validation: Title required; throws 400 Bad Request if empty.

- **PUT /movies/{id}/rate**: Update movie rating (JSON body: `{ "rating": 9.0 }`).
  - Validation: Rating must be between 0 and 10; throws exception if invalid or movie not found.

Test with curl:

```bash
# Add a movie
curl -X POST http://localhost:8080/movies -H "Content-Type: application/json" -d '{"title":"Interstellar","director":"Nolan","releaseYear":2014,"rating":8.6}'

# List movies
curl http://localhost:8080/movies

# Update rating (replace 1 with actual movie ID)
curl -X PUT http://localhost:8080/movies/1/rate -H "Content-Type: application/json" -d '{"rating":9.0}'
```

## 🔧 CI/CD Pipeline
The pipeline is defined in `../../.gitea/workflows/2023901563.yaml` (at repository root, as per exam requirements).

- **Triggers:** On push to your branch.
- **Stages:**
  - **Build:** Compiles the code with Maven (`mvn compile -DskipTests`).
  - **Test:** Runs all JUnit tests (`mvn test`). Fails if tests don't pass.
  - **Package:** Builds the JAR and Docker image (`mvn package -DskipTests` and `docker build`).

- **Gitea-Specific:** Uses Gitea context variables (e.g., `${{ gitea.server_url }}`) and shell-based checkout to avoid GitHub dependencies, as per `gitea_china.md`.

Push changes to your Gitea server (from Lab 12) to test the pipeline. Once green, push to Gitee for submission.

## 🛠 Troubleshooting
- **Tests Fail:** Check mocks in service tests or database config in integration tests.
- **Docker Issues:** Ensure ports 8080 and 5432 are free. Use `docker logs <container>` for errors.
- **Database Connection:** Verify `.env` values match `application-prod.properties`.
- **Pipeline Fails:** Check Gitea runner logs; ensure Maven/Docker are installed on the runner.

## 📝 Notes for Grading
- Git History: Commits are atomic with clear messages (e.g., "Add JUnit tests for MovieService").
- No secrets committed (using `.env.example` and `.gitignore`).
- Bonus Considerations: Basic implementation; can add JWT or frontend for extra points.

If you encounter issues, refer to Spring Boot docs or Docker Compose reference.

---

**Submission Date:** December 14, 2025