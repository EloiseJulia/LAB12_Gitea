# Movie Rating API - Final Exam

**Student ID:** 2023905932  
**Course:** System Administration & DevOps

## 📖 Project Overview

This is a production-ready RESTful API for managing movies and ratings. It allows users to view movies, add ratings, and calculate average scores. The project follows **Clean Code** principles and includes automated testing, containerized deployment, and a CI/CD pipeline.

### 🌟 Key Features
* **REST API**: CRUD operations for Movies and Ratings.
* **Database Migration**: Uses **Flyway** for reliable schema version control.
* **Documentation**: Integrated **OpenAPI/Swagger UI** for API exploration.
* **Test Coverage**: Unit and Integration tests with **JaCoCo** coverage reports.
* **Web Dashboard**: Includes a simple embedded UI to visualize movie data (served via static resources).
* **Security**: Environment variable based configuration for sensitive data.

---

## 🚀 How to Run Locally

### 1. Run Automated Tests
The project uses **JUnit 5** for testing. Tests run against an in-memory **H2 database** to ensure speed and isolation.

```bash
# Run all unit and integration tests
mvn test
````

*To view the JaCoCo test coverage report, open `target/site/jacoco/index.html` after running tests.*

### 2\. Start Application with Docker (Production Mode)

For production deployment, the application uses **PostgreSQL** running in a separate container.

**Prerequisites:** Ensure Docker and Docker Compose are installed.

**Step 1: Configure Environment Variables**
Create a `.env` file from the example template:

```bash
cp .env.example .env
```

*Note: You can modify `DB_PASSWORD` in `.env` if needed, but ensure it matches in `docker-compose.yml` if you change defaults manually.*

**Step 2: Build and Run**
This command will compile the code, package the JAR, build the Docker image, and start the containers (App + DB).

```bash
docker compose up --build
```

**Step 3: Access the Application**

  * **API Root**: `http://localhost:8080/api/movies`
  * **Swagger UI**: `http://localhost:8080/swagger-ui/index.html` (API Documentation)

To stop the application:

```bash
docker compose down
```

-----

## ⚙️ CI/CD Pipeline

This project uses **Gitea Actions** for Continuous Integration and Deployment. The workflow is defined in `.gitea/workflows/2023905932.yaml` and consists of three distinct stages:

1.  **Build Stage**

      * Compiles the Java source code using Maven (`mvn compile`).
      * Ensures the code is syntactically correct before testing.

2.  **Test Stage**

      * Runs the full JUnit test suite (`mvn test`).
      * **Gatekeeper**: The pipeline fails immediately if any test fails, preventing broken code from proceeding.

3.  **Package Stage**

      * Builds the Docker image using the `Dockerfile`.
      * Tags the image with the specific git commit SHA (`movie-api:${{ gitea.sha }}`) to ensure traceability.

-----

## 🛠️ Architecture & Design Decisions

### 1\. Database Strategy

  * **Development/Test**: Used **H2 In-Memory Database**.
      * *Decision*: Allows tests to run instantly without requiring a running PostgreSQL instance on the developer's machine.
  * **Production**: Used **PostgreSQL 15 (Alpine)**.
      * *Decision*: Industry-standard relational database. The `Alpine` version was chosen to minimize the container image size.

### 2\. Configuration Management

  * **Profiles**: Separated configuration into `application.properties` (default/dev) and `application-prod.properties` (production).
  * **Secrets**: Database credentials are **not hardcoded** in the Java code. They are injected via Environment Variables (`${DB_PASSWORD}`) sourced from the `.env` file in Docker Compose.

### 3\. Database Migration

  * **Flyway**: Implemented to manage database schema changes (`V1__init.sql`). This ensures that the database tables are created automatically and consistently across all environments (Dev, Test, Prod) upon startup.

### 4\. Code Quality

  * **DTO Pattern**: strictly used to separate internal Entities from external API representations.
  * **Global Exception Handling**: A `@RestControllerAdvice` is used to return consistent JSON error responses (404, 400, 500) instead of raw stack traces.

<!-- end list -->
