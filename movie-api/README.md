# Movie Rating API 🎬

Production-ready REST API for managing movies and ratings, built with Spring Boot, Docker, and Gitea Actions CI/CD.

---

## 👤 Student Information

| Field | Details |
| :--- | :--- |
| **Student Name** | Victor |
| **Student ID** | 2023905933 |

---

## 📋 Project Overview

This project transforms a basic Spring Boot application into a fully DevOps-compliant system. It demonstrates automated testing, containerized deployment, and continuous integration pipelines.

**Tech Stack:**
- **Language:** Java 21 (Spring Boot 3)
- **Build Tool:** Maven
- **Database:** H2 (Test/Dev), PostgreSQL 15 (Production)
- **Containerization:** Docker & Docker Compose
- **CI/CD:** Gitea Actions

---

### 🚀 Execution & Deployment Guide

### 1. Production Mode (Docker Compose)

This method launches the entire ecosystem (Spring Boot API + PostgreSQL) in isolated containers, simulating a real production environment.

```bash
cd movie-api
docker compose up -d --build
```
- API Access: http://localhost:8080/api/movies
- Data Persistence: Data remains intact even after restart, stored in a managed Docker volume.

### 2. Development Mode (Local Testing)
Recommended for rapid feedback during coding.

Executes the JUnit test suite using the embedded H2 database to ensure logic correctness without external dependencies.
```bash
cd movie-api
mvn test
```
---

## 🔄 CI/CD Pipeline Stages
The project implements a robust pipeline definition located at `.gitea/workflows/2023905933.yaml`. It is designed to strictly enforce quality gates before any code is packaged

The pipeline consists of three distinct phases:

1. Compilation Phase (build-phase)

- Objective: Ensure source code is syntactically correct and compilable.
- Env: `maven:3.9-eclipse-temurin-21` container.
- Action: Runs `mvn compile` to validate structure.

2. Verification Phase (test-phase)

- Objective: Validate business logic and integrity.
- Env: Reuse Maven container for consistency.
- Action: Executes `mvn test`. The pipeline terminates immediately if any unit test fails.

3. Container Packaging (package-phase)

- Objective: Generate deployable artifacts.
- Env: `docker:24-cli` container.
- Action: Builds a Docker image tagged with the specific git commit SHA (`movie-api:${{ gitea.sha }}`).

---

## 🛠️ Architectural Decisions & Assumptions

### 1. Dynamic Network Discovery Strategy
**Assumption:** The CI/CD pipeline must run reliably on any host machine without manual network configuration or hardcoded IP addresses.  
**Decision:** Instead of relying on static DNS names (which failed in the isolated container environment), I implemented a dynamic gateway discovery mechanism (`hostname -i`). This ensures the pipeline automatically detects the correct host address for Git operations, regardless of the underlying network infrastructure.

### 2. Database Environment Strategy
**Assumption:** Development speed requires fast feedback, while production requires data persistence.  
**Decision:** I adopted a dual-database strategy:  
* **Testing:** Utilizes **H2 (In-Memory)** to ensure unit tests are transient, fast, and dependency-free.
* **Production:** Utilizes **PostgreSQL** via Docker Compose to guarantee data persistence and reliability in the deployment environment.

### 3. Build Efficiency (Docker-out-of-Docker)
**Decision:** For the packaging stage, I chose to mount the host's Docker socket (`/var/run/docker.sock`) rather than using "Docker-in-Docker" (dind).  
**Reasoning:** This approach reduces overhead, speeds up the build process by utilizing the host's layer cache, and simplifies the security model.

### 4. Security & Configuration
**Decision:** Adhering to the **12-Factor App** methodology, all sensitive production configurations (database credentials) are decoupled from the source code. They are injected via environment variables (`.env`) rather than being hardcoded in `application.properties`.

---

## 🏆 Bonus Features Showcase (4/5 Completed)

I have implemented **4 out of 5** optional bonus requirements. Below is the verification guide for each feature, demonstrating implementation details and how to validate them.

### 🥇 Bonus 1: JWT Authentication
**Goal:** Secure API endpoints so that only authenticated users can perform write operations (POST, DELETE).

* **Implementation:**
    * Used **Spring Security 6** with a custom `JwtAuthenticationFilter`.
    * Passwords are encrypted using **BCrypt**.
    * Token generation and validation logic is encapsulated in `JwtUtil`.
* **👮‍♂️ How to Verify (Step-by-Step):**
    1.  Start the app: `mvn spring-boot:run`
    2.  Open Swagger UI: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
    3.  **Register:** Execute `POST /auth/register` with `{"username": "prof", "password": "123"}`.
    4.  **Login:** Execute `POST /auth/login` with the same credentials.
    5.  **Copy Token:** Copy the `token` string from the response body (without quotes).
    6.  **Authorize:** Click the green **Authorize** button at the top right, paste the token, and click **Authorize**.
    7.  **Test:** Now execute `POST /api/movies` to add a movie. It will succeed (200 OK).
    8.  *(Optional)* Refresh the page (clearing the token) and try `POST /api/movies` again. It will fail (403 Forbidden).

---

### 🥈 Bonus 2: Database Migration (Flyway)
**Goal:** Version control the database schema to ensure consistent deployments.

* **Implementation:**
    * Integrated **Flyway Core**.
    * Created migration script at `src/main/resources/db/migration/V1__init.sql`.
    * Disabled Hibernate's auto-ddl (`spring.jpa.hibernate.ddl-auto=validate`) to rely entirely on Flyway.
* **🕵️‍♂️ How to Verify:**
    1.  Run the application.
    2.  Observe the console logs during startup. Look for these lines:
        ```text
        INFO ... o.f.c.i.database.base.DatabaseType     : Database: jdbc:h2:mem:moviedb ...
        INFO ... o.f.c.i.command.DbMigrate              : Current version of schema "PUBLIC": << Empty Schema >>
        INFO ... o.f.c.i.command.DbMigrate              : Migrating schema "PUBLIC" to version "1 - init"
        ```
    3.  Alternatively, check the **H2 Console** ([http://localhost:8080/h2-console](http://localhost:8080/h2-console)):
        * Connect with default settings.
        * Verify the existence of the `flyway_schema_history` table.

---

### 🥉 Bonus 3: Test Coverage Report (JaCoCo)
**Goal:** Generate a visual report showing the percentage of code covered by automated tests.

* **Implementation:**
    * Configured `jacoco-maven-plugin` in `pom.xml`.
    * Includes both Unit Tests (Service Layer) and Integration Tests (Controller Layer).
* **📊 How to Verify:**
    1.  Stop the application (if running).
    2.  Run the test suite command:
        ```bash
        mvn test jacoco:report
        ```
    3.  Wait for the "BUILD SUCCESS" message.
    4.  Navigate to the report folder: `target/site/jacoco/index.html`.
    5.  Open `index.html` in your browser to view the detailed color-coded coverage analysis.

---

### 🏅 Bonus 4: API Documentation (Swagger/OpenAPI)
**Goal:** Provide an interactive interface for testing and exploring the API.

* **Implementation:**
    * Integrated `springdoc-openapi-starter-webmvc-ui`.
    * Configured `OpenApiConfig` class to support JWT Security schemes (the "Authorize" button).
* **📖 How to Verify:**
    1.  Ensure the application is running.
    2.  Visit: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
    3.  You will see a complete list of all endpoints, data models (Schemas), and the security configuration.

---