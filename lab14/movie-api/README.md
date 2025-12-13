# Movie Rating API

author：Camellia--2023902790

## Overview
A production-ready REST API for managing movies and ratings, built with Spring Boot, Docker, and PostgreSQL.

## Tech Stack
- Java 21
- Spring Boot 3.2.0
- PostgreSQL 16
- Docker & Docker Compose
- JUnit 5
- Gitea Actions (CI/CD)

## How to Run
1. Ensure Docker is running.
2. Run the application:
   ```bash
   docker compose up --build
   ```
3. API Access: http://localhost:8080/api/movies

## CI/CD
This project uses Gitea Actions for automated build, test, and packaging.
