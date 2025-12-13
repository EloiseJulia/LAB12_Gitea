Movie Rating API
Production-ready Spring Boot API for movie rating management with Docker containerization and CI/CD automation.

# Tools
1. Docker & Docker Compose
2. Java 21
3. Gitea with runner

# Procedure
1. Configure Environment
```bash
cp .env.example .env
```
# Edit .env with your PostgreSQL credentials

2. Run Tests Locally
```bash
mvn test
```

3. Run with Docker
```bash
cd movie_api
docker compose up --build
```
# API: http://localhost:8080

4. Test with gitea
```bash
cd ..
docker compose up --build
```
# API: http://localhost:3000

Push your project and .gitea/workflows/2023901697.yaml to Gitea repository, test with action until success.
Precondition: Have lab12_2 basic gitea repository and Gitea Runner(self-hosted)

5. Stop Application
```bash
docker compose down
```

# Key Features
1. REST endpoints for movies/ratings management
2. PostgreSQL (prod) / H2 (test) database support
3. Automated testing via JUnit 5
4. CI/CD pipeline (Gitea Actions): Build → Test → Docker Build
5. Persistent database storage with Docker volumes
6. Secure env var configuration (no hardcoded secrets and with .gitignore)

# CI/CD Pipeline
Pipeline triggers on push to student ID branch, executing:
1. Build: Compile source code
2. Test: Run all unit/integration tests
3. Package: Build Docker image 

# API Endpoints
Endpoint	                        Method	          Description
/api/movies	                        GET/POST	      List/create movies
/api/movies/{id}	                GET/PUT/DELETE	  Get/update/delete movie
/api/movies/{id}/ratings	        GET/POST	      List/add ratings
/api/movies/{id}/ratings/average	GET	              Get average rating

# Project Structure
1. movie_api:
    src/: Source code (Spring Boot app) + tests
    Dockerfile: Multi-stage build for Spring Boot
    docker-compose.yml: App + PostgreSQL deployment
    .env.example: Docker environment variables
    .gitignore: Ignore files for safety
    pom.xml: Java Project settings
    
2. .gitea/workflows/2023902047.yaml: CI/CD pipeline configuration