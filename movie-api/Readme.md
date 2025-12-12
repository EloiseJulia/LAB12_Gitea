# Movie Rating API - Final Exam
**Student ID:** 2023905938
**Course:** System Administration & DevOps

## 📖 Project Description
A production-ready REST API for movies and ratings. This project is built using:
* **Java 17 & Spring Boot 3**: Backend framework.
* **PostgreSQL**: Production database.
* **H2 Database**: In-memory database for testing.
* **Docker & Docker Compose**: Containerized deployment.
* **Gitea Actions**: CI/CD pipeline for automated testing and building.

---

## 🚀 Getting Started

### Prerequisites
* Docker & Docker Compose
* Java 17 SDK (for local development)
* Maven

### 1. Configuration (Secrets)
Before running the application, you must configure the environment variables.
1.  Copy the example environment file:
    ```bash
    cp .env.example .env
    ```
2.  Open `.env` and set your database credentials (or keep the defaults for testing):
    ```ini
    DB_NAME=moviedb
    DB_USER=postgres
    DB_PASSWORD=password
    ```

### 2. Run with Docker (Production Mode)
This is the recommended way to run the application. It sets up both the API and the PostgreSQL database.

```bash
docker compose up --build
API URL: http://localhost:8080/api/movies
```
Database: PostgreSQL running on port 5432

To stop the application:

```Bash
docker compose down
```
3. Run Tests (Development Mode)
Unit and integration tests run using the H2 in-memory database (fast and isolated).

```Bash
mvn test
```

🛠️ CI/CD Pipeline
The Continuous Integration pipeline is defined in .gitea/workflows/2023905938.yaml. It triggers automatically on every push to the branch.

Pipeline Stages:

Build: Compiles the Java source code to ensure no syntax errors.

Test: Runs all JUnit 5 unit and integration tests.

Package: Builds the Docker image to verify containerization logic.