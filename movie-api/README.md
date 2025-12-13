# Movie Rating API - Final Exam (Production Ready)

**Student ID**: 2023901564  
**Java Version**: 21 (Latest LTS)  
**Spring Boot Version**: 3.3.5

## Project Overview
A production-ready REST API for managing movies and user ratings, featuring:

- Full CRUD operations for movies
- Weighted average rating system
- Redis caching for performance (BONUS)
- PostgreSQL persistence
- Actuator for monitoring and health checks (BONUS)
- Secure container deployment with non-root user (BONUS)

## How to Run Tests Locally
```bash
# From the movie-api/ directory
./mvnw clean test
# or
./mvnw verify
```

All JUnit 5 tests (including success flows and error scenarios such as invalid ratings and non-existent movies) will execute using an in-memory H2 database.

## How to Start the Application with Docker
```bash
# From the movie-api/ directory
# (Optional) Copy and customize environment variables
cp .env.example .env

# Build and start all services (PostgreSQL + Redis + API)
docker compose up --build -d

# API is available at:
http://localhost:8080/api/movies

# Actuator health endpoint:
http://localhost:8080/actuator/health

# Stop and remove volumes
docker compose down -v
```

## CI/CD Pipeline Description
The Gitea Actions workflow (`.gitea/workflows/2023901564.yaml`) runs automatically on every push to this branch and consists of the following stages:

1. **Checkout code** – Clones the repository
2. **Environment fix** – Resolves common apt lock issues in China environment
3. **Setup Java 21** – Configures the correct JDK
4. **Build & Test** – Compiles the project and runs all JUnit tests (`mvn verify`)
5. **Docker Build** – Builds the production Docker image
6. **Integration Test** – Starts PostgreSQL + Redis + application via docker-compose and verifies the Actuator health endpoint (full end-to-end validation)

The pipeline fails immediately if any stage fails, ensuring only validated code is deployed.

## Design Decisions & Assumptions
- Java 21 chosen as the latest LTS version for modern language features and long-term support
- Redis caching implemented with `@Cacheable` and `@CacheEvict` to improve read performance (bonus feature)
- PostgreSQL used as production database with persistent volume for data durability
- Actuator enabled to provide reliable health checks in CI/CD (bonus)
- Non-root container user (UID 1001) for enhanced security in production (bonus)
- Environment variables used throughout (no hardcoded secrets) via `.env.example` template
- Development profile uses in-memory H2 database for fast testing; production profile activated via `SPRING_PROFILES_ACTIVE=prod` in docker-compose
- All error scenarios (invalid ratings, non-existent movies) covered in tests

The application is fully tested, containerized, secure, and automatically validated on every change.

**Ready for grading!**

---

**Thanks to the Professor**  
Thank you very much for your patient guidance throughout the course, Professor! I've learned a lot about system administration and DevOps from your teaching. Thanks again for all your help this semester!