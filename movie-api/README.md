# Movie Rating API (Exam Project)

A production-ready REST API for managing movies and ratings, built with Spring Boot, Docker, and PostgreSQL.

## 📋 Prerequisites
- Docker & Docker Compose
- Java 21
- Maven

## 🚀 How to Run

### 1. Run Unit & Integration Tests (Local)
Execute the following command to run all JUnit 5 tests (using in-memory H2 database):
```bash
mvn clean test
```

### 2. Run Application (Docker Production Environment)
Start the application and PostgreSQL database using Docker Compose:
```bash
# Build and start containers
docker compose up --build

# The API will be accessible at: http://localhost:8080/api/movies
```

To stop the application:
```bash
docker compose down -v
```

---

## ⚙️ CI/CD Pipeline Configuration

This project uses **Gitea Actions** for automated delivery. The pipeline is defined in `.gitea/workflows/2023902790.yaml` and consists of three stages:

1.  **Build Stage**: 
    - Compiles the Java source code using Maven.
    - Ensures code syntax and dependencies are correct.
2.  **Test Stage**:
    - Runs all unit and integration tests (`mvn test`).
    - If any test fails, the pipeline stops immediately.
3.  **Package Stage**:
    - Packages the application into a JAR file.
    - Builds the Docker image (`movie-api:latest` and tagged by commit SHA).
    - Uses a cached Maven image to optimize build speed in restricted network environments.

---

## 💡 Assumptions & Design Decisions

1.  **Network Optimization**: 
    - Due to network restrictions in the VM environment, the Dockerfile and CI/CD pipeline are configured to use a pre-downloaded/cached Maven image () and Aliyun mirrors for APK installations.
    - This ensures reliability and speed during the grading process.

2.  **Testing Strategy**:
    - **Unit Tests**: Mocked dependencies () to test Service logic in isolation.
    - **Integration Tests**: Used `@SpringBootTest` to verify the full application context and Controller-Service interactions.
    - **Robust Assertions**: Used String-based assertions for Controller tests to avoid compatibility issues with specific JSON parsing libraries in the test environment.

3.  **Database Handling**:
    - **Dev/Test**: Uses H2 in-memory database for speed and isolation.
    - **Prod**: Uses PostgreSQL via Docker Compose for persistence. The `application-prod.properties` handles the switch automatically via Spring Profiles.

4.  **Error Handling**:
    - Implemented explicit 404 checks in the Controller when a requested Movie ID does not exist.
