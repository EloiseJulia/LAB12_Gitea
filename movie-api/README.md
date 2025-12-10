# 🎬 Movie Rating API - Final Exam

> **Student ID:** 2023905330  Rock
> **Course:** System Administration & DevOps

A production-ready REST API for managing movies and ratings. This project transforms a basic Java application into a fully containerized, tested, and automated system with a modern Vue.js frontend.

---

## ✨ Features (Bonuses Implemented)

This project includes several advanced features beyond the basic requirements:

* **🔐 JWT Authentication**: Secure login/register endpoints using stateless JWT tokens.
    * `GET` requests are public.
    * `POST` requests (Ratings) are protected and require a valid Token.
* **💻 Frontend Application**: A responsive **Vue.js** SPA served via Nginx to browse movies and submit ratings.
* **🐘 Production Database**: Uses **PostgreSQL** in Docker (persists data via volumes), while keeping **H2** for fast local unit testing.
* **🛡️ Security**: BCrypt password hashing and CORS configuration for frontend integration.
* **✅ Test Coverage Report**: Integrated `JaCoCo` plugin to generate code coverage reports during the `test` stage. The report is uploaded as a pipeline artifact.
* **📖 API Documentation**: Integrated **Swagger/OpenAPI** (SpringDoc) for interactive API testing and documentation.
---
## 🛠️ Tech Stack

**Backend:**
* Java 21
* Spring Boot 3
* Spring Security + JWT (io.jsonwebtoken)
* Spring Data JPA
* PostgreSQL (Production) / H2 (Testing)

**Frontend:**
* Vue.js 3 (Composition API)
* Vite
* Nginx (Production Server)

**DevOps:**
* Docker & Docker Compose
* Gitea Actions (CI/CD)
* Maven Multi-stage Build

---

## 🚀 How to Run the Application (Docker)

This is the recommended way to run the full stack (Backend + Database + Frontend).

### 1. Configure Environment
Create a `.env` file from the example template:
```bash
cd movie-api
cp .env.example .env
(No changes needed for default local testing, but ensure the file exists)
```
### 2. Start Containers
Run the following command to build and start all services:
```bash
docker compose up --build
```

### 3. Access the Application
### 3. Access the Application
* **Frontend UI**: [http://localhost:5173](http://localhost:5173) (Use this!)
* **Backend API**: [http://localhost:8080/api/movies](http://localhost:8080/api/movies)
* **Swagger UI**: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html) (Interactive Docs)

### Test Credentials:
* **You can register a new user via the UI, or use:**
* **Username: `rock_star`**
* **Password: `password123`**

---
## 🧪 How to Run Tests Locally

Unit and Integration tests run using an in-memory`H2 database`,ensuring they are fast and independent of the Docker environment.
```bash
cd movie-api
mvn test
```
### MovieServiceTest
- Tests the business logic of movie-related operations

### RatingServiceTest
- Tests rating logic and validation rules
- Ensures data integrity and business validations

### ControllerTests
- Tests API endpoints using Spring's MockMvc
- Validates HTTP responses, status codes, and data formats

### Security Testing
- Tests run with `addFilters = false` configuration
- This allows focusing on business logic without security filter interference
- Security integration tests are handled separately in dedicated test classes

---
## 🔄 CI/CD Pipeline Stages

The Gitea Actions workflow (`.gitea/workflows/2023905330.yaml`) automates the following pipeline on every push:

### 🔨 Build
- Compiles the Java source code using Maven (JDK 21)

### ✅ Test
- Runs all JUnit 5 tests
- The pipeline fails if any test fails, ensuring code quality

### 📦 Package
- Builds the Docker image (`movie-api:latest`) to verify containerization readiness
- Validates that the application can be properly containerized for deployment

---
## 🛠️ Project Decisions & Assumptions

### 1. Architecture Split (Profile Strategy)

- **dev/test (Default)**: Uses H2 Database for `mvn test`. This ensures tests run anywhere without requiring a running Postgres container.

- **prod (Docker)**: Uses PostgreSQL. The `docker-compose.yml` sets `SPRING_PROFILES_ACTIVE=prod` to switch database drivers and settings automatically.

### 2. Security & JWT Strategy

- **Public Read, Authenticated Write**: Reading data (Movies, Ratings) is public to attract users, but writing data (Adding Ratings) requires authentication.

- **CORS Handling**: The `SecurityConfig` explicitly allows OPTIONS requests to handle CORS Preflight checks, enabling the Vue frontend to communicate with the Backend API safely.

### 3. Frontend Containerization

- **Multi-Stage Docker Build**: The frontend uses a two-stage build:
  1. **Build Stage**: Compiles the Vue app using Node.js.
  2. **Production Stage**: Copies the static build files to a lightweight Nginx image.
- This approach mimics a real-world production deployment, optimizing for both build needs and runtime efficiency.

### 4. Secrets Management

- **No Hardcoded Secrets**: Sensitive data (DB passwords, JWT secrets) are never hardcoded in the codebase.
- **Environment-Based Configuration**:
  - For Docker: Secrets are managed via the `.env` file.
  - For the Spring Boot `prod` profile: Configuration is handled via `application-prod.properties`, with values injected through environment variables.

---
## 📖 Interactive API Documentation (Swagger)

This project integrates **SpringDoc OpenAPI**. You can test APIs directly in the browser without Postman.

**How to authenticate in Swagger:**
1. Call `POST /api/auth/login` to get a token.
2. Click the green **Authorize** button at the top.
3. Paste the token into the value box (no "Bearer" prefix needed) and click **Authorize**.
4. Now you can test protected endpoints like `POST /api/ratings`.

---
## 📚 API Endpoints (Quick Reference)

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/api/auth/register` | Register new user | ❌ No |
| POST | `/api/auth/login` | Login & get Token | ❌ No |
| GET | `/api/movies` | List all movies | ❌ No |
| POST | `/api/ratings` | Add a rating | ✅ Yes (JWT) |