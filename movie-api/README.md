# Movie Rating API - Production Ready

A production-ready Movie Rating API built with Spring Boot, Docker, and CI/CD pipeline.

## 🚀 Features

- RESTful API for managing movies and ratings
- JUnit 5 unit and integration tests
- Docker containerization with PostgreSQL
- CI/CD pipeline using Gitea Actions
- Environment-based configuration
- Input validation and error handling

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6+
- Docker and Docker Compose
- PostgreSQL (for production)

## 🏗️ Project Structure
movie-api/ ├── src/ │ ├── main/java/com/movies/ │ │ ├── controller/ # REST controllers │ │ ├── service/ # Business logic │ │ ├── repository/ # Data access layer │ │ ├── model/ # Entity classes │ │ └── exception/ # Exception handling │ └── resources/ │ ├── application.properties # Development config │ └── application-prod.properties # Production config ├── src/test/ # Test classes ├── Dockerfile # Docker configuration ├── docker-compose.yml # Multi-container setup ├── .env.example # Environment template └── README.md # This file



## 🧪 Running Tests

### Unit Tests
```bash
cd movie-api
mvn test
```

## Integration Tests
```bash
mvn verify
```

## Test Coverage
 The project includes comprehensive tests for:

- MovieService (3+ unit tests)
- RatingService (3+ unit tests)
- MovieController (2+ integration tests)
- Error scenarios (2+ tests)
## 🐳 Running with Docker
1. Set up environment variables
cp .env.example .env
# Edit .env with your database credentials
2. Build and run with Docker Compose
docker-compose up --build
3. Access the application
- API: http://localhost:8080
- API Endpoints:
- GET /api/movies - List all movies
- POST /api/movies - Create a movie
- GET /api/movies/{id} - Get movie by ID
- PUT /api/movies/{id} - Update movie
- DELETE /api/movies/{id} - Delete movie
- GET /api/movies/search?title={title} - Search movies
- GET /api/movies/{movieId}/ratings - Get movie ratings
- POST /api/movies/{movieId}/ratings - Add rating to movie
- GET /api/ratings/{id} - Get rating by ID
- PUT /api/ratings/{id} - Update rating
- DELETE /api/ratings/{id} - Delete rating
4. Stop the application
docker-compose down
🔄 CI/CD Pipeline
The project includes a Gitea Actions pipeline with three stages:

Pipeline Stages:
Build - Compiles the Java application using Maven
Test - Runs all JUnit tests (unit and integration)
Package - Builds Docker image and validates docker-compose configuration
Pipeline File:
Location: .gitea/workflows/{student-id}.yaml
Triggers on push to your student branch
Fails if any tests fail
Validates Docker configuration
To test the pipeline locally:
# Run tests
mvn clean test

# Build Docker image
docker build -t movie-api .

# Validate docker-compose
docker-compose config
⚙️ Configuration
Development (H2 Database)
Uses in-memory H2 database
Auto-configured via application.properties
Access H2 console at: http://localhost:8080/h2-console
JDBC URL: jdbc:h2:mem:moviedb
Username: sa
Password: (empty)
Production (PostgreSQL)
Uses PostgreSQL database
Configured via environment variables
Database connection parameters:
DB_HOST: Database host (default: db)
DB_PORT: Database port (default: 5432)
DB_NAME: Database name (default: moviedb)
DB_USER: Database user
DB_PASSWORD: Database password
## 🗄️ Database Schema
Movies Table
CREATE TABLE movies (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    director VARCHAR(100) NOT NULL,
    release_date DATE
);
Ratings Table
CREATE TABLE ratings (
    id BIGSERIAL PRIMARY KEY,
    score INTEGER NOT NULL CHECK (score >= 1 AND score <= 10),
    comment TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    movie_id BIGINT NOT NULL,
    FOREIGN KEY (movie_id) REFERENCES movies(id) ON DELETE CASCADE
);
## 🧹 Code Quality
Coding Standards
Meaningful class, method, and variable names
Consistent formatting (4-space indentation)
No commented-out code
Comprehensive error handling
Input validation using Jakarta Validation
Git Commit Guidelines
Clear, descriptive commit messages
Atomic commits (one logical change per commit)
Regular commits showing progression
No secrets committed to repository
## 🎯 API Examples
Create a Movie
curl -X POST http://localhost:8080/api/movies \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Inception",
    "director": "Christopher Nolan",
    "releaseDate": "2010-07-16"
  }'
Add a Rating
curl -X POST http://localhost:8080/api/movies/1/ratings \
  -H "Content-Type: application/json" \
  -d '{
    "score": 9,
    "comment": "Mind-blowing movie!"
  }'
Get All Movies
curl http://localhost:8080/api/movies
🔧 Troubleshooting
Common Issues
Database connection failed

Check if PostgreSQL container is running: docker ps
Verify credentials in .env file
Check logs: docker logs movie-db
Application won't start

Check application logs: docker logs movie-api
Verify port 8080 is available
Ensure Java 17 is used in Dockerfile
Tests failing

Run mvn clean test to clear cache
Check H2 database configuration
Verify test data setup
Docker Commands
# View running containers
docker ps

# View logs
docker logs movie-api
docker logs movie-db

# Stop all containers
docker-compose down

# Remove volumes (caution: deletes data)
docker-compose down -v

# Rebuild and restart
docker-compose up --build
