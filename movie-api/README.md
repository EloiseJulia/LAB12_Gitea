# Movie Rating API (Final Exam)

A production-ready REST API for movie ratings, built with Spring Boot, Docker, and CI/CD.

## 🏗 Architecture
- **Framework**: Spring Boot 3
- **Database**: PostgreSQL (Prod) / H2 (Test)
- **Containerization**: Docker & Docker Compose
- **CI/CD**: Gitea Actions

## 🚀 How to Run

### 1. Prerequisites
- Docker & Docker Compose
- Java 17+ (optional, for local dev)

### 2. Configure Environment
Copy the example environment file:
```bash
cp .env.example .env
# (Optional) Edit .env to set your database password
