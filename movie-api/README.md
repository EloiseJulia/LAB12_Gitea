# 🎬 Movie Rating API - Production Ready

A RESTful API for movie ratings built with Spring Boot, featuring complete testing, containerized deployment, and CI/CD pipeline.

---

## 📋 Project Information

- **Student Name:** Apryl
- **Student ID:** 2023902788
- **Course:** System Administration & DevOps
- **Exam:** Final Exam - Movie Rating API

---

## 🚀 Quick Start

### Prerequisites

- Java 21 or higher
- Maven 3.6+
- Docker & Docker Compose
- Git

### 1. Clone the Project

```bash
git clone <your-gitea-repo-url>
cd movie-api
```

### 2. Local Development Run

```bash
# Run tests
mvn test

# Start application (using H2 in-memory database)
mvn spring-boot:run

# Access API
curl http://localhost:8080/api/movies
```

### Runner Setup

To run the CI/CD pipeline, you need to set up a self-hosted runner with:

1. Install JDK 21:
   ```bash
   # Ubuntu/Debian
   sudo apt update
   sudo apt install openjdk-21-jdk
   
   # Verify installation
   java -version
   javac -version
   ```

2. Install Maven 3.6+:
   ```bash
   # Ubuntu/Debian
   sudo apt install maven
   
   # Verify installation
   mvn -version
   ```

3. Install Docker Engine:
   ```bash
   # Ubuntu/Debian
   sudo apt install docker.io
   sudo systemctl start docker
   sudo systemctl enable docker
   
   # Add user to docker group
   sudo usermod -aG docker $USER
   ```

4. Register Runner with Gitea:
   ```bash
   # Download act_runner
   wget https://gitea.com/gitea/act_runner/releases/download/v0.2.10/act_runner-0.2.10-linux-amd64 -O act_runner
   chmod +x act_runner
   sudo mv act_runner /usr/local/bin/
   
   # Register runner (replace with your Gitea URL and token)
   act_runner register --instance http://your-gitea-url --token YOUR_TOKEN
   
   # Start runner
   act_runner daemon
   ```

### 3. Docker Containerized Deployment

```bash
# Start with docker-compose (PostgreSQL database)
docker compose up --build

# Run in background
docker compose up -d

# View logs
docker compose logs -f

# Stop services
docker compose down
```

Application will run at http://localhost:8080

---

## 🏗️ Project Architecture

```
movie-api/
├── src/
│   ├── main/
│   │   ├── java/com/movies/movieproject/
│   │   │   ├── controller/      # REST Controllers
│   │   │   ├── service/         # Business Logic Layer
│   │   │   ├── repository/      # Data Access Layer
│   │   │   ├── model/           # Entity Classes
│   │   │   ├── dto/             # Data Transfer Objects
│   │   │   └── exception/       # Exception Handling
│   │   └── resources/
│   │       ├── application.properties           # Development config (H2)
│   │       └── application-prod.properties      # Production config (PostgreSQL)
│   └── test/                    # JUnit Tests
├── .gitea/
│   └── workflows/
│       └── ci-cd-pipeline.yaml  # Complete CI/CD Pipeline
├── Dockerfile                   # Docker Image Build File
├── docker-compose.yml           # Container Orchestration Config
├── .env.example                 # Environment Variables Template
├── .gitignore                   # Git Ignore File
└── pom.xml                      # Maven Configuration
```

---

## 📡 API Endpoints

### Movies

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/movies` | Get all movies |
| GET | `/api/movies/{id}` | Get movie details by ID |

### Ratings

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/ratings` | Add a rating |
| GET | `/api/ratings/movie/{movieId}` | Get all ratings for a movie |

### Example Requests

**Get all movies**
```bash
curl http://localhost:8080/api/movies
```

**Add a rating**
```bash
curl -X POST http://localhost:8080/api/ratings \
  -H "Content-Type: application/json" \
  -d '{
    "movieId": 1,
    "userName": "John Doe",
    "stars": 5,
    "comment": "Amazing movie!"
  }'
```

**Get movie ratings**
```bash
curl http://localhost:8080/api/ratings/movie/1
```

---

## 🧪 Testing

### Run All Tests

```bash
mvn test
```

### Test Coverage

The project includes the following tests:

- **MovieService Unit Tests** - 3 test cases
- **RatingService Unit Tests** - 3 test cases
- **MovieController Integration Tests** - 2 test cases
- **Exception Scenario Tests** - 2 test cases

All tests use H2 in-memory database to ensure test independence and speed.

### Test Technology Stack

- JUnit 5
- Spring Boot Test
- Mockito (for unit tests)
- H2 Database (test environment)

### Prerequisites for Running Tests

- JDK 21 or higher
- Maven 3.6 or higher

---

## 🐳 Docker Configuration

### Dockerfile

Uses **multi-stage build** to optimize image size:

1. **Build Stage** - Uses Maven image to compile the project
2. **Run Stage** - Uses lightweight JRE image to run the application

**Important:** The Dockerfile uses `mvn` instead of `./mvnw` (Maven Wrapper) to ensure consistent builds across different environments.

### docker-compose.yml

Contains two services:

1. **app** - Spring Boot Application
   - Port: 8080
   - Dependency: Starts after db service health check passes
   - Environment: Uses `prod` profile, connects to PostgreSQL

2. **db** - PostgreSQL Database
   - Version: PostgreSQL 15 Alpine
   - Data Persistence: Uses Docker volume
   - Health Check: `pg_isready` command

### Environment Variables Configuration

Copy `.env.example` and modify as needed:

```bash
cp .env.example .env
```

`.env` file content:
```env
DB_HOST=db
DB_PORT=5432
DB_NAME=movie_db
DB_USER=movie_user
DB_PASSWORD=your_secure_password
```

⚠️ **Important:** The `.env` file is in `.gitignore` and **should not be committed to Git**

---

## 🔄 CI/CD Pipeline

### Pipeline Stages

The project uses **Gitea Actions** to implement automated CI/CD:

```
┌─────────────┐
│  1. Build   │  Compile Java project, check syntax errors
└──────┬──────┘
       ▼
┌─────────────┐
│  2. Test    │  Run JUnit tests, verify functionality
└──────┬──────┘
       ▼
┌─────────────┐
│  3. Package │  Build Docker image, prepare for deployment
└─────────────┘
```

### Runner Requirements

The pipeline requires a self-hosted runner with the following specifications:
- JDK 21 or higher
- Maven 3.6 or higher
- Docker Engine
- Access to Gitea server

### Trigger Conditions

- Push code to `2023902788` branch
- Create Pull Request

### View Pipeline Status

1. Visit the Gitea repository page
2. Click the "Actions" tab
3. View the latest workflow run record

---

## 🗄️ Database

### Development Environment (H2)

- **Type:** In-memory database
- **Purpose:** Local development and testing
- **Config:** `application.properties`
- **Startup:** `./mvnw spring-boot:run`

### Production Environment (PostgreSQL)

- **Type:** Relational database
- **Version:** PostgreSQL 15
- **Purpose:** Docker containerized deployment
- **Config:** `application-prod.properties`
- **Startup:** `docker compose up`

### Database Migration

Migration from **H2** to **PostgreSQL**:

- ✅ Updated dependencies (`postgresql` driver)
- ✅ Configured production data source
- ✅ Entity classes use compatible ID generation strategy (`IDENTITY`)
- ✅ Hibernate DDL set to `update`

---

## 🛠️ Technology Stack

### Backend Framework
- **Spring Boot 3.5.7**
- **Spring Data JPA** - ORM framework
- **Spring Web** - REST API
- **Hibernate** - JPA implementation

### Runtime Environment
- **JDK 21** - Java Development Kit
- **Maven 3.6+** - Build Tool

### Database
- **H2** - Development/Testing
- **PostgreSQL 15** - Production environment

### Build Tool
- **Maven 3.6+** - Dependency management and build

### Containerization
- **Docker** - Application containerization
- **Docker Compose** - Multi-container orchestration

### CI/CD
- **Gitea Actions** - Automated pipeline

### Runner Requirements
- **Self-hosted** - Runner labeled as `self-hosted`
- **JDK 21** - Java Development Kit
- **Maven 3.6+** - Build Tool
- **Docker Engine** - Containerization platform

### Testing
- **JUnit 5** - Unit testing framework
- **Mockito** - Mock framework
- **Spring Boot Test** - Integration testing

---

## 📝 Development Decisions and Assumptions

### 1. Database Selection

**Decision:** Use H2 for testing, PostgreSQL for production

**Reason:**
- H2 is fast and lightweight, suitable for unit testing
- PostgreSQL is an industry standard, stable and reliable for production
- Easy switching through Spring Profiles

### 2. ID Generation Strategy

**Decision:** Use `GenerationType.IDENTITY`

**Reason:**
- Compatible with both H2 and PostgreSQL
- Database manages IDs automatically, avoiding conflicts
- Good performance

### 3. Character Encoding

**Decision:** Force UTF-8

**Config:**
```properties
server.servlet.encoding.charset=UTF-8
server.servlet.encoding.force=true
```

**Reason:**
- Supports Chinese comments and usernames
- Avoids garbled characters

### 4. Docker Multi-stage Build

**Decision:** Use multi-stage Dockerfile

**Advantages:**
- Reduces final image size (contains only JRE and JAR)
- Separates build and runtime environments
- Improves security

### 5. Health Checks

**Decision:** Add health checks for PostgreSQL

**Config:**
```yaml
healthcheck:
  test: ["CMD-SHELL", "pg_isready -U ${DB_USER}"]
  interval: 10s
```

**Reason:**
- Ensures application starts after database is ready
- Avoids connection failures

---

## 🔒 Security Considerations

1. **Environment Variables** - Sensitive information (database passwords) uses environment variables
2. **Git Ignore** - `.env` file is not committed to version control
3. **Template File** - Provides `.env.example` as configuration example
4. **Error Messages** - Production environment does not expose stack traces

---

## 🐛 Troubleshooting

### Application Fails to Start

```bash
# View logs
docker compose logs app

# Common issues:
# 1. Database not ready - Wait for health check to pass
# 2. Port conflict - Check if port 8080 is occupied
# 3. Environment variable error - Check .env file configuration
```

### Database Connection Failure

```bash
# Check database container status
docker compose ps

# Enter database container
docker compose exec db psql -U movie_user -d movie_db

# Test connection
docker compose exec db pg_isready -U movie_user
```

### Test Failures

```bash
# Clean and re-run
mvn clean test

# View detailed logs
mvn test -X
```

---

## 📊 Project Statistics

- **Code Lines:** ~2000 lines of Java code
- **Test Coverage:** 10+ test cases
- **API Endpoints:** 4 REST endpoints
- **Entity Classes:** 2 (Movie, Rating)
- **Docker Image Size:** ~300MB (optimized)

---

## 🤝 Contribution Guidelines

Although this is a personal exam project, it follows these commit conventions:

### Git Commit Message Format

```
<type>: <subject>

<body>
```

**Types:**
- `feat`: New feature
- `fix`: Bug fix
- `test`: Add tests
- `docs`: Documentation updates
- `refactor`: Code refactoring
- `chore`: Build/tool changes

**Example:**
```
feat: Add rating validation for 1-5 stars range

- Add @Min and @Max annotations to stars field
- Add custom validation error messages
- Update tests to cover edge cases
```

---

## 📚 References

- [Spring Boot Official Documentation](https://spring.io/projects/spring-boot)
- [PostgreSQL Documentation](https://www.postgresql.org/docs/)
- [Docker Official Documentation](https://docs.docker.com/)
- [Gitea Actions Documentation](https://docs.gitea.io/en-us/actions/)
- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)

---

## 📄 License

This project is for educational purposes only.

---

## 👤 Author

**Student ID:** 2023902788  
**Course:** System Administration & DevOps  
**Semester:** 2024-2025

---

## ✅ Exam Requirements Checklist

Based on Subject.md requirements:

- [x] **Part 1: Unit & Integration Tests (25%)**
  - [x] MovieService unit tests (3)
  - [x] RatingService unit tests (3)
  - [x] MovieController integration tests (2)
  - [x] Exception scenario tests (2)
  - [x] Use H2 in-memory database
  - [x] All tests pass with `mvn test`

- [x] **Part 2: Docker Compose (35%)**
  - [x] Dockerfile (multi-stage build)
  - [x] docker-compose.yml (app + db)
  - [x] PostgreSQL database
  - [x] Data persistence (Docker volume)
  - [x] Health checks
  - [x] Environment variable configuration
  - [x] `.env.example` file
  - [x] `.gitignore` includes `.env`

- [x] **Part 3: CI/CD Pipeline (30%)**
  - [x] Workflow file: `.gitea/workflows/2023902788.yml`
  - [x] Three stages: Build → Test → Package
  - [x] Automatically triggered on push
  - [x] Handles movie-api subdirectory
  - [x] Pipeline fails when tests fail
  - [x] Uses Gitea native commands instead of external actions
  - [x] Uses self-hosted runner with proper JDK and Maven versions

- [x] **Part 4: Code Quality (10%)**
  - [x] Complete README.md
  - [x] Clean code structure
  - [x] Meaningful naming
  - [x] Consistent formatting

---

**Good Luck! 🍿**

_A well-tested, containerized application with automated pipelines is what professionals build every day._