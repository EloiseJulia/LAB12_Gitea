Movie API - Production Ready Application
📋 Overview
A complete Movie Rating API built with Spring Boot, featuring automated testing, Docker containerization, and CI/CD pipeline. This project demonstrates production-ready deployment practices.

🚀 Quick Start
Prerequisites
Java 17+

Maven 3.6+

Docker & Docker Compose

Git

1. Clone and Setup
bash
git clone https://gitee.com/professor_baptiste/lab12_-gitea.git
cd lab12_-gitea/movie-api

# Switch to your branch (use your student ID)
git checkout 2023000000

# Configure environment
cp .env.example .env
# Edit .env with your configuration
2. Run with Docker Compose
bash
docker-compose up --build -d
API will be available at: http://localhost:8080

3. Test API
bash
# Get all movies
curl http://localhost:8080/api/movies

# Create a movie
curl -X POST http://localhost:8080/api/movies \
  -H "Content-Type: application/json" \
  -d '{"title":"Inception","director":"Christopher Nolan","releaseYear":2010,"description":"A mind-bending thriller"}'

# Add rating
curl -X POST http://localhost:8080/api/movies/1/ratings \
  -H "Content-Type: application/json" \
  -d '{"score":9,"comment":"Amazing movie!","reviewerName":"John"}'
🧪 Testing
bash
# Run all tests
mvn test

# Run with coverage report
mvn test jacoco:report
🐳 Docker Commands
bash
# Start services in background
docker-compose up -d

# Stop services
docker-compose down

# Stop and remove volumes
docker-compose down -v

# View logs
docker-compose logs -f app
🔄 CI/CD Pipeline
The Gitea Actions pipeline automatically runs on every push:

Build: Compile project with Maven

Test: Run JUnit tests

Package: Build Docker image

Integration: Test with Docker Compose (main branch)

Pipeline file: .gitea/workflows/<your-student-id>.yaml

📁 Project Structure
text
movie-api/
├── src/main/java/com/movies/   # Source code
├── src/test/java/com/movies/   # Tests
├── src/main/resources/         # Configuration files
├── Dockerfile                  # Multi-stage Docker build
├── docker-compose.yml          # App + PostgreSQL
├── .env.example                # Environment variables template
└── pom.xml                     # Maven dependencies
⚙️ Configuration
Development: H2 in-memory database (for tests)

Production: PostgreSQL (with Docker)

Environment variables: Used for sensitive data (see .env.example)

🎯 Features Implemented
✅ Complete REST API for movies and ratings

✅ JUnit tests for services and controllers

✅ Docker containerization with PostgreSQL

✅ CI/CD pipeline with Gitea Actions

✅ Multi-stage Docker build

✅ Environment-based configuration

📝 Notes
All tests must pass before Docker image builds

Pipeline fails automatically if tests fail

Environment variables are mandatory for production

Database data persists via Docker volumes

🔧 Troubleshooting
If Docker build fails:

bash
# Clean and rebuild
docker-compose down -v
docker-compose up --build

# Check logs
docker-compose logs -f
If tests fail:

bash
# Run tests locally
mvn clean test

