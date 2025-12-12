# Movie Rating API - Final Exam

**Student ID:** 2023902792

## 📋 Overview
A production-ready REST API for managing movies, built with Spring Boot, Docker, and CI/CD.

## 🚀 How to Run

### 1. Run Tests (Local)
```bash
mvn test
```

### 2. Run with Docker (Production)
```bash
cp .env.example .env
docker compose up --build
```
The API will be available at: http://localhost:8080/api/movies

## 🛠 CI/CD Pipeline
My Gitea Actions pipeline (`.gitea/workflows/2023902792.yaml`) has 3 stages:
1. **Checkout**: Gets the latest code.
2. **Test**: Runs `mvn test` to verify business logic.
3. **Package**: Builds the JAR and verifies the Docker image builds successfully.

## ⚙️ Configuration
- **Development**: Uses in-memory H2 database (for tests).
- **Production**: Uses PostgreSQL via Docker (configured in `docker-compose.yml`).
- **Secrets**: Managed via `.env` file (not committed to Git).
