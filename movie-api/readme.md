# 🎬 Movie Rating API — Production Ready

2023901565 Yogafire
## Overview

This project transforms the **Movie Rating API (Lab 9)** into a **production-ready application** with:

* Automated tests (JUnit 5)
* Containerized deployment (Docker & Docker Compose)
* CI/CD pipeline (Gitea Actions)

The goal is to demonstrate professional DevOps practices: **test, containerize, automate**.

---

## 🧱 Tech Stack

* **Java 21**, **Spring Boot**, **Maven**
* **JUnit 5**, **Mockito**
* **Docker**, **Docker Compose**
* **PostgreSQL** (production), **H2** (tests)
* **Gitea Actions** (CI/CD)

---

## 📁 Project Structure

```
movie-api/
├── src/
│   ├── main/
│   │   ├── java/com/movies/...
│   │   └── resources/
│   │       ├── application.properties        # Dev (H2)
│   │       └── application-prod.properties   # Prod (env vars)
│   └── test/
│       └── java/com/movies/
│           ├── service/
│           └── controller/
├── Dockerfile
├── docker-compose.yml
├── .env.example
├── .gitignore
├── pom.xml
└── README.md
```

---

## ✅ Running Tests Locally

All tests use **H2 in-memory database**.

```bash
cd movie-api
mvn test
```

Tests included:

* `MovieService`: unit tests
* `RatingService`: unit tests
* `MovieController`: integration tests
* Error/exception scenarios

---

## 🐳 Running with Docker (Production-like)

### 1. Prepare environment variables

Create a `.env` file (do **not** commit it):

```env
DB_HOST=db
DB_PORT=5432
DB_NAME=moviedb
DB_USER=your_username
DB_PASSWORD=your_password
```

A template is provided in `.env.example`.

### 2. Build & start containers

```bash
cd movie-api
docker compose up --build
```

* API: [http://localhost:8080](http://localhost:8080)
* Database: PostgreSQL (data persisted via Docker volume)

---

## 🔄 CI/CD Pipeline (Gitea Actions)

Pipeline runs **on every push** to the student branch.

### Stages

1. **Build** — compile the project
2. **Test** — run `mvn test`
3. **Package** — build Docker image

Pipeline fails immediately if tests fail.

Workflow file:

```
.gitea/workflows/<student-id>.yaml
```

---

## 🔐 Configuration & Secrets

* No credentials hardcoded in code
* All secrets loaded via environment variables
* `.env` is excluded via `.gitignore`

---

## 🧼 Code Quality

* Clear naming and structure
* No commented-out or dead code
* Meaningful commit messages
* Tests are independent and readable

---

## 📝 Assumptions & Decisions

* H2 is used only for testing; PostgreSQL for production
* Docker Compose is the single entry point for production runs
* CI validates build, tests, and Docker packaging (no registry push)

---

## 🚀 How to Submit

* Work on your **student ID branch**
* Ensure pipeline is green
* Push to Gitee before the deadline

---

**Result:** a tested, containerized, and automatically validated Movie Rating API — ready for production.
