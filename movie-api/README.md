# Movie Rating API

A production-ready movie rating API built with Spring Boot, Docker, and CI/CD.

## Author
    Name:Noah
    Student_ID:2023901706

## How to run

### Local development
1. Install Java 11 and Maven
2. Run: `mvn spring-boot:run`
3. Access API at: http://localhost:8080

### With Docker
1. Install Docker and Docker Compose
2. Copy .env.example to .env and configure
3. Run: `docker-compose up --build`
4. Access API at: http://localhost:8080

## API Endpoints
- GET /api/movies - Get all movies
- POST /api/movies - Create a movie
- GET /api/movies/{id} - Get movie by ID
- PUT /api/movies/{id} - Update movie
- DELETE /api/movies/{id} - Delete movie

## Testing
Run tests with: `mvn test`

## CI/CD Pipeline
The pipeline includes:
1. Build - Compile the application
2. Test - Run all JUnit tests
3. Package - Build Docker image


