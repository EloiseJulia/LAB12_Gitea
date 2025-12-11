# Movie Rating API - Final Exam Project

## 📋 Project Overview

This is a Spring Boot-based movie rating API with a complete CI/CD pipeline. The project implements the following functionalities:

- ✅ RESTful API (movie management, rating functionality)
- ✅ JUnit unit tests and integration tests
- ✅ Docker containerized deployment (application + PostgreSQL)
- ✅ Gitea Actions automated pipeline
- ✅ Multi-environment configuration (development/production)

---

## 🚀 Quick Start

### Prerequisites

- Java 11 or higher
- Maven 3.6+
- Docker and Docker Compose
- Git

### 1. Clone the Project

```bash
git clone https://gitee.com/professor_baptiste/lab12_-gitea.git
cd lab12_-gitea
git checkout 2023902791
```

### 2. Local Development Run

```bash
# Enter the project directory
cd movie-api

# Compile the project
mvn clean compile

# Run tests
mvn test

# Start the application (development environment, uses H2 in-memory database)
mvn spring-boot:run

# The application will start at http://localhost:8080
# H2 console: http://localhost:8080/h2-console
```

---

## 🐳 Docker Deployment

### 1. Start Movie API (Using Docker Compose)

```bash
# Enter the movie-api directory
cd movie-api

# Copy the environment variable template
cp .env.example .env

# Edit the .env file to set the database password
nano .env  # Modify DB_PASSWORD=your_password

# Clean up and build the project
mvn clean package -DskipTests

# Build and start
docker compose up --build

# Or run in the background
docker compose up -d
```

### 2. Verify Deployment

```bash
# Check container status
docker compose ps

# View application logs
docker compose logs app -f

# Test the API
curl http://localhost:8080/api/movies
```

### 3. Stop Services

```bash
# Stop and remove containers
docker compose down

# Stop and remove containers and volumes
docker compose down -v
```

---

## 🧪 Testing

### Run All Tests

```bash
cd movie-api
mvn test
```

### Test Report Locations

- **Unit Test Report**: `target/surefire-reports/`
- **Coverage Report** (if JaCoCo is enabled): `target/site/jacoco/`

### Test Coverage Requirements

This project meets the exam's required test coverage:

| Component           | Test Type        | Minimum Tests | Actually Completed |
| ------------------- | ---------------- | ------------- | ------------------ |
| MovieService        | Unit Test        | 3             | ✅ Completed        |
| RatingService       | Unit Test        | 3             | ✅ Completed        |
| MovieController     | Integration Test | 2             | ✅ Completed        |
| Exception Scenarios | Error Test       | 2             | ✅ Completed        |

---

## 📊 API Documentation

### Main Endpoints

| Method | Endpoint                       | Description                          | Status Codes |
| ------ | ------------------------------ | ------------------------------------ | ------------ |
| GET    | `/api/movies`                  | Get all movies (with average rating) | 200          |
| GET    | `/api/movies/{id}`             | Get specific movie details           | 200/404      |
| GET    | `/api/movies/{id}/average`     | Get movie average rating             | 200/404      |
| POST   | `/api/ratings`                 | Add a movie rating                   | 201/400      |
| GET    | `/api/ratings/movie/{movieId}` | Get all ratings for a movie          | 200/404      |

---

## 🔄 CI/CD Pipeline

This project uses **Gitea Actions** to implement automated CI/CD.

### Pipeline Stages

```mermaid
graph LR
    A[Code Push] --> B[Build Stage]
    B --> C[Test Stage]
    C --> D[Package Stage]

    subgraph Build Stage
        B1[Code Checkout]
        B2[Maven Compile]
    end

    subgraph Test Stage
        C1[JUnit Tests]
        C2[Generate Test Report]
    end

    subgraph Package Stage
        D1[Docker Image Build]
        D2[Image Verification]
    end
```

### Workflow File Location

```
.gitea/workflows/
└── 2023902791.yaml
```

### Workflow Trigger Conditions

- Push to any branch
- Creating a Pull Request

### View Pipeline Status

1. Visit your Gitea server (default: `http://localhost:3000`)
2. Enter the `lab12_-gitea` repository
3. Click the **Actions** tab

---

## 🗂️ Project Structure

```
lab12_-gitea/
├── movie-api/                       # Main directory for exam project
│   ├── src/                         # Source code
│   │   ├── main/java/com/movies/    # Main code
│   │   │   ├── controller/          # REST controllers
│   │   │   ├── service/             # Business logic layer
│   │   │   ├── repository/          # Data access layer
│   │   │   ├── model/               # Entity classes
│   │   │   ├── dto/                 # Data Transfer Objects
│   │   │   └── exception/           # Custom exceptions
│   │   └── test/java/com/movies/    # Test code
│   │       ├── service/             # Service layer tests
│   │       └── controller/          # Controller tests
│   ├── docker-compose.yml           # Movie API + PostgreSQL
│   ├── Dockerfile                   # Application container configuration
│   ├── .env.example                 # Environment variable template
│   ├── pom.xml                      # Maven configuration
│   └── README.md                    # Project documentation
├── .gitea/                          # Gitea configuration
│   └── workflows/                   # CI/CD workflows
│       └── 2023902791.yaml          # Workflow
├── docker-compose.yml               # Gitea server configuration
├── .env.example                     # Gitea environment variable template
├── PLAN.md                          # Lab 12 plan document
└── .gitignore                       # Git ignore file
```