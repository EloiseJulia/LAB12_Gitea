# Movie Rating API — Production Ready

Spring Boot REST API that allows users to create movies and submit ratings.  
Built for the “System Administration & DevOps” final exam.

---

## 1. Tech Stack

| Layer        | Technology            |
|--------------|-----------------------|
| Language     | Java 17               |
| Framework    | Spring Boot 3.2.x     |
| Build Tool   | Maven 3.9+            |
| Test DB      | H2 (in-memory)        |
| Prod DB      | PostgreSQL 15-alpine  |
| Container    | Docker & Docker Compose |
| CI/CD        | Gitea Actions (act runner) |

---

## 2. Quick Start

### 2.1 Run Unit & Integration Tests
```bash
cd movie-api
mvn clean test
```
### 2.2 Run the Full Stack Locally
```bash
# 1. Copy the template
cp .env.example .env          # fill real values in .env
# 2. Start app + postgres
docker compose up --build
# 3. Check health
curl http://localhost:8080/actuator/health
```