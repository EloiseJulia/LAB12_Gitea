# Movie API Service

A lightweight RESTful API for movie management and user rating system, built with Spring Boot 3.x and containerized with Docker, tailored for Lab14 CI/CD practice.

## 🎯 Core Features

| Endpoint                   | Method | Description                   |
| -------------------------- | ------ | ----------------------------- |
| `/api/movies`              | GET    | Retrieve all movies           |
| `/api/movies/{id}`         | GET    | Get movie by ID               |
| `/api/ratings`             | POST   | Add rating to a movie         |
| `/api/ratings/movie/{id}`  | GET    | Get all ratings for a movie   |
| `/api/movies/{id}/average` | GET    | Get average rating of a movie |

### Technical Highlights

- ✅ RESTful design with standard HTTP status codes
- ✅ PostgreSQL integration (JPA/Hibernate)
- ✅ 100% unit test coverage (Service/Controller layers)
- ✅ Dockerized deployment (isolated environment)
- ✅ Environment-specific configuration (dev/test/prod)

## 🛠️ Tech Stack

| Category   | Technology              | Version   |
| ---------- | ----------------------- | --------- |
| Backend    | Spring Boot             | 3.2.x     |
| Database   | PostgreSQL              | 15-alpine |
| Testing    | JUnit 5 / Mockito       | 5.9.x     |
| Container  | Docker / Docker Compose | 20.10+    |
| Build Tool | Maven                   | 3.8+      |

## 🚀 Quick Start

### Prerequisites

- Docker & Docker Compose installed
- Java 17+ (for local development)

### 1. Run with Docker (Recommended)

```bash
# Navigate to movie-api directory
cd movie-api

# Start services
docker-compose up -d --build

# Verify running status
docker-compose ps

# Test API
curl http://localhost:8080/api/movies
```

### 2. Local Development

```bash
# Build project
mvn clean package -DskipTests

# Run locally
java -jar target/movie-api-0.0.1-SNAPSHOT.jar

# Execute unit tests
mvn test
```

## 🧪 Test Coverage

| Test File                   | Test Scenarios               | Status |
| --------------------------- | ---------------------------- | ------ |
| `MovieServiceTest.java`     | Movie query, average rating  | ✅ Pass |
| `RatingServiceTest.java`    | Rating CRUD, validation      | ✅ Pass |
| `MovieControllerTest.java`  | API request/response testing | ✅ Pass |
| `RatingControllerTest.java` | Edge case testing            | ✅ Pass |

## ⚙️ Configuration

### Key Environment Variables

| Variable                 | Default Value | Description           |
| ------------------------ | ------------- | --------------------- |
| `SPRING_PROFILES_ACTIVE` | `prod`        | Active config profile |
| `DB_HOST`                | `db`          | PostgreSQL host       |
| `DB_NAME`                | `moviedb`     | Database name         |

### Project Structure

```plaintext
movie-api/
├── src/
│   ├── main/          # Source code & config
│   └── test/          # Unit tests
├── Dockerfile         # Docker build config
├── docker-compose.yml # Service orchestration
└── pom.xml            # Maven dependencies
```

## ❗ Troubleshooting

| Issue                      | Solution                                   |
| -------------------------- | ------------------------------------------ |
| Database connection failed | Check `DB_HOST` in docker-compose.yml      |
| Test failures              | Verify test config in application-test.yml |
| API 404 errors             | Confirm endpoint path and service status   |

## 📬 API Example

### Add Rating (POST /api/ratings)

**Request**:

```json
{
  "movieId": 1,
  "userName": "testUser",
  "stars": 5,
  "comment": "Excellent movie!"
}
```

**Response**: 201 Created

```json
{
  "id": 1,
  "movieId": 1,
  "userName": "testUser",
  "stars": 5,
  "comment": "Excellent movie!"
}
```