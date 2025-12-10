# Movie Rating API — Production Ready

A Spring Boot REST API for managing movies and user ratings, now fully containerized and automated with CI/CD.

## project structure

```
lab12_-gitea/
├── movie-api/                      
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/movies/...
│   │   │   └── resources/
│   │   │       ├── application.properties      ← Dev config (H2)
│   │   │       └── application-prod.properties ← Prod config (uses env vars)
│   │   └── test/
│   │       └── java/com/movies/
│   │           ├── service/
│   │           │   ├── MovieServiceTest.java
│   │           │   └── RatingServiceTest.java
│   │           └── controller/
│   │               └── MovieControllerTest.java
│   ├── Dockerfile
│   ├── docker-compose.yml       ← App + PostgreSQL
│   ├── .env.example            
│   ├── .gitignore             
│   ├── pom.xml
│   └── README.md
├── .gitea/
│   └── workflows/
│       └── 2023900901.yaml      
│
└── (Lab 12 files remain here: docker-compose.yml, PLAN.md,.runner,  etc.)
```

## 🧪 Run Tests Locally

All business logic is covered by JUnit 5 tests (unit and integration). To run them:

```bash
cd movie-api
mvn test
```

Tests use H2 in-memory database, so no external setup is needed.
Includes validation, service logic, controller behavior, and error handling (e.g., MovieNotFoundException).
### 💡 Note on Java Version:
The project is explicitly configured for Java 17 in pom.xml. This avoids the release version 21 not supported error that occurs when the CI/CD environment or local JDK does not match the project's Java version.

## 🐳 Run with Docker (Production Setup)
The application runs with PostgreSQL (not H2) in production, with persistent data storage.

Prerequisites
Docker and Docker Compose installed

Steps
```bash
cd movie-api
cp .env.example .env          # Use default credentials (or customize)
docker compose up --build
```

API is available at: http://localhost:8080
Database data persists across container restarts (via Docker volume)
Environment variables (from .env) configure the DB connection—no hardcoded secrets

### ✅ Verification:
After startup, visit http://localhost:8080/api/movies — you’ll see an empty list [], confirming the app connected to PostgreSQL successfully.

Configuration Files
Database: docker-compose.yml
Production Profile: src/main/resources/application-prod.properties
Secrets Template: .env.example

## 🤖 CI/CD Pipeline (Gitea Actions)
The pipeline runs on your self-hosted Gitea Act Runner (from Lab 12) and triggers on push to branch 2023900901.

### Pipeline Stages
Pipeline stages:
```

┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│    Build    │───▶│    Test     │───▶│   Package   │
│  (compile)  │    │ (mvn test)  │    │(docker build)│
└─────────────┘    └─────────────┘    └─────────────┘
```
The pipeline runs on your **self-hosted Gitea Act Runner** and triggers on every push to your student branch (`2023900901`). It consists of **three sequential stages** to ensure code quality and build reliability:

1. **Build**  
   - Compiles the Spring Boot application in a `maven:3.9-eclipse-temurin-17` container.
   - Executes: `cd movie-api && mvn compile -DskipTests`
   - **Purpose**: Verify that the code compiles without errors.

2. **Test**  
   - Runs all JUnit 5 unit and integration tests using H2 in-memory database.
   - Executes: `cd movie-api && mvn test`
   - **Purpose**: Ensure business logic is correct; pipeline **fails immediately** if any test fails.

3. **Package**  
   - Installs `docker.io` inside the container.
   - Builds the Docker image to validate that the `Dockerfile` works.
   - Executes: `cd movie-api && docker build -t movie-api:latest .`
   - **Purpose**: Confirm the application can be containerized for production.

### 💡 Key Design Decisions:

- No GitHub Actions dependency: We use git clone from the local Gitea server (http://172.17.0.1:3000) because the runner has no internet access. This makes the pipeline reliable in isolated networks.

- Single container per job: Each job runs in a clean maven:3.9-eclipse-temurin-17 container to ensure reproducibility.

- Explicit directory navigation: All mvn and docker build commands are prefixed with cd movie-api to avoid the Dockerfile not found or pom.xml not found errors.

### 🛠 Assumptions & Design Decisions

- Java 17 Everywhere: Enforced in pom.xml for compatibility with Spring Boot 3.x and the CI/CD environment.(despite i used Java 21 for windows)

- Database Strategy:
- Dev/Test: H2 (in-memory, fast, no setup)

- Prod: PostgreSQL (via docker-compose.yml), with volume for data persistence

- Security: All credentials via .env—never hardcoded. .env is excluded from Git via .gitignore.

- Environment Isolation: The application-prod.properties profile ensures no accidental H2 usage in production.
- CI/CD Reliability: The workflow avoids external network calls, making it suitable for air-gapped or restricted environments.
- This project demonstrates a complete DevOps lifecycle: code → test → containerize → automate — ready for real-world deployment.

## 🎁 Bonus Features Implemented

#### ✅ Swagger/OpenAPI Integration

- Zero-code API documentation powered by springdoc-openapi.
- Interactive docs auto-generated at /swagger-ui.html.

#### ✅ Test Coverage with JaCoCo

- Code coverage report generated during CI pipeline.
- Report location: target/site/jacoco/index.html.

#### ✅ Database Migration with Flyway

- Schema managed via versioned SQL scripts (e.g., V1__Create_movies_and_ratings.sql).
- Replaces ddl-auto=create-drop with production-safe, repeatable migrations.

### ✅ JWT Authentication

- Login endpoint: `POST /api/auth/login` (demo: any username + password)
- Protected endpoint: `POST /api/ratings` requires `Authorization: Bearer <token>`
- Uses `@PreAuthorize("hasRole('USER')")` for method-level security
