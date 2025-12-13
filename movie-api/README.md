# Movie Rating API

A production-ready REST API for managing movies and ratings, built with Spring Boot, Docker, and CI/CD.

## Features

- RESTful API for movies and ratings
- PostgreSQL database with Docker
- JUnit tests with H2 in-memory database
- Docker containerization with multi-stage build
- CI/CD pipeline with Gitea Actions
- Environment-based configuration

## Technologies

- Java 11
- Spring Boot 2.7.0
- Spring Data JPA
- PostgreSQL / H2 (for testing)
- Docker & Docker Compose
- Maven
- JUnit 5

## Prerequisites

- Java 11 or higher
- Maven 3.6+
- Docker & Docker Compose
- Git

## Quick Start

### 1. Clone and setup

```bash
git clone <repository-url>
cd movie-api
cp .env.example .env
# Edit .env file with your database credentials
2. Run with Docker Compose
bash
docker compose up --build
The API will be available at: http://localhost:8080

3. Test endpoints
bash
# Get all movies
curl http://localhost:8080/api/movies

# Get specific movie
curl http://localhost:8080/api/movies/1

# Add a rating
curl -X POST http://localhost:8080/api/movies/1/ratings \
  -H "Content-Type: application/json" \
  -d '{"score": 5, "comment": "Excellent movie!"}'
Development
Run locally with Maven
bash
mvn spring-boot:run
Run tests
bash
mvn test
Build JAR
bash
mvn clean package
Docker
Build image
bash
docker build -t movie-api:latest .
Run with Docker Compose
bash
docker compose up -d
View logs
bash
docker compose logs -f
Stop services
bash
docker compose down
Remove volumes (CAUTION: deletes all data)
bash
docker compose down -v
API Endpoints
Movies
GET /api/movies - Get all movies

GET /api/movies/{id} - Get movie by ID

POST /api/movies - Create new movie

PUT /api/movies/{id} - Update movie

DELETE /api/movies/{id} - Delete movie

GET /api/movies/search?title={title} - Search movies

GET /api/movies/{id}/average-rating - Get average rating

Ratings
GET /api/movies/{movieId}/ratings - Get ratings for movie

POST /api/movies/{movieId}/ratings - Add rating to movie

Testing
Run all tests
bash
mvn test
Test coverage
MovieService: 5 unit tests

RatingService: 7 unit tests

MovieController: 5 integration tests

Total: 17 tests

CI/CD Pipeline
The project includes a Gitea Actions workflow with three stages:

Build - Compile the project with Maven

Test - Run all JUnit tests

Package - Build Docker image

Pipeline file: .gitea/workflows/2023903114.yaml

Database
Development/Test: H2 in-memory database

Production: PostgreSQL with Docker volume persistence

Environment Variables
Copy .env.example to .env and configure:

env
DB_HOST=db
DB_PORT=5432
DB_NAME=moviedb
DB_USER=postgres
DB_PASSWORD=your_password
SERVER_PORT=8080
SPRING_PROFILES_ACTIVE=prod
Project Structure
text
movie-api/
├── src/main/java/com/movies/
│   ├── controller/     # REST controllers
│   ├── entity/        # JPA entities
│   ├── repository/    # Spring Data repositories
│   ├── service/       # Business logic
│   └── exception/     # Custom exceptions
├── src/test/          # JUnit tests
├── src/main/resources/
│   ├── application.properties      # Dev config
│   └── application-prod.properties # Prod config
├── Dockerfile
├── docker-compose.yml
├── .env.example
└── pom.xml
License
MIT