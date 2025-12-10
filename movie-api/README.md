# Movie Rating API 🎬

Production-ready REST API for managing movies and ratings, built with Spring Boot, Docker, and Gitea Actions CI/CD.

---

## 👤 Student Information

| Field | Details |
| :--- | :--- |
| **Student Name** | Victor |
| **Student ID** | 2023905933 |

---

## 📋 Project Overview

This project transforms a basic Spring Boot application into a fully DevOps-compliant system. It demonstrates automated testing, containerized deployment, and continuous integration pipelines.

**Tech Stack:**
- **Language:** Java 21 (Spring Boot 3)
- **Build Tool:** Maven
- **Database:** H2 (Test/Dev), PostgreSQL 15 (Production)
- **Containerization:** Docker & Docker Compose
- **CI/CD:** Gitea Actions

---

### 🚀 Execution & Deployment Guide

### 1. Production Mode (Docker Compose)

This method launches the entire ecosystem (Spring Boot API + PostgreSQL) in isolated containers, simulating a real production environment.

```bash
cd movie-api
docker compose up -d --build
```
- API Access: http://localhost:8080/api/movies
- Data Persistence: Data remains intact even after restart, stored in a managed Docker volume.

### 2. Development Mode (Local Testing)
Recommended for rapid feedback during coding.

Executes the JUnit test suite using the embedded H2 database to ensure logic correctness without external dependencies.
```bash
cd movie-api
mvn test
```
---

## 🔄 CI/CD Pipeline Stages
The project implements a robust pipeline definition located at `.gitea/workflows/2023905933.yaml`. It is designed to strictly enforce quality gates before any code is packaged

The pipeline consists of three distinct phases:

1. Compilation Phase (build-phase)

- Objective: Ensure source code is syntactically correct and compilable.
- Env: `maven:3.9-eclipse-temurin-21` container.
- Action: Runs `mvn compile` to validate structure.

2. Verification Phase (test-phase)

- Objective: Validate business logic and integrity.
- Env: Reuse Maven container for consistency.
- Action: Executes `mvn test`. The pipeline terminates immediately if any unit test fails.

3. Container Packaging (package-phase)

- Objective: Generate deployable artifacts.
- Env: `docker:24-cli` container.
- Action: Builds a Docker image tagged with the specific git commit SHA (`movie-api:${{ gitea.sha }}`).

---

## 🛠️ Architectural Decisions & Assumptions

### 1. Dynamic Network Discovery Strategy
**Assumption:** The CI/CD pipeline must run reliably on any host machine without manual network configuration or hardcoded IP addresses.  
**Decision:** Instead of relying on static DNS names (which failed in the isolated container environment), I implemented a dynamic gateway discovery mechanism (`hostname -i`). This ensures the pipeline automatically detects the correct host address for Git operations, regardless of the underlying network infrastructure.

### 2. Database Environment Strategy
**Assumption:** Development speed requires fast feedback, while production requires data persistence.  
**Decision:** I adopted a dual-database strategy:  
* **Testing:** Utilizes **H2 (In-Memory)** to ensure unit tests are transient, fast, and dependency-free.
* **Production:** Utilizes **PostgreSQL** via Docker Compose to guarantee data persistence and reliability in the deployment environment.

### 3. Build Efficiency (Docker-out-of-Docker)
**Decision:** For the packaging stage, I chose to mount the host's Docker socket (`/var/run/docker.sock`) rather than using "Docker-in-Docker" (dind).  
**Reasoning:** This approach reduces overhead, speeds up the build process by utilizing the host's layer cache, and simplifies the security model.

### 4. Security & Configuration
**Decision:** Adhering to the **12-Factor App** methodology, all sensitive production configurations (database credentials) are decoupled from the source code. They are injected via environment variables (`.env`) rather than being hardcoded in `application.properties`.