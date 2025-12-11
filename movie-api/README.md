# 🎬 Movie API — Spring Boot + Docker + CI/CD

This project implements a simple **Movie Rating REST API** using **Spring Boot**, supporting movie listing, rating, searching, and to review aggregation.
It includes full **JUnit service/controller tests**, **Docker deployment**, and a full **CI/CD pipeline** using **Gitea Actions**.

---

# 📁 Project Structure

```
lab12_-gitea/
├── movie-api/                       
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/movies/...         ← Source code
│   │   │   └── resources/
│   │   │       ├── application.properties  ← Dev config (H2 database)
│   │   │       └── application-prod.properties ← Prod config (PostgreSQL env vars)
│   │   └── test/
│   │       └── java/com/movies/            ← JUnit Tests
│   │           ├── service/
│   │           │   ├── MovieServiceTest.java
│   │           │   └── RatingServiceTest.java
│   │           └── controller/
│   │               └── MovieControllerTest.java
│   ├── Dockerfile                          ← Build production container
│   ├── docker-compose.yml                  ← App + PostgreSQL
│   ├── .env.example                        ← Template for production environment
│   ├── .gitignore                          ← Ensures .env not committed
│   ├── pom.xml                             ← Maven dependencies and build
│   └── README.md                           ← Project documentation
│
├── .gitea/
│   └── workflows/
│       └── 2023905931.yaml                 ← CI/CD pipeline (Java 21)
│
└── Additional Lab 12 files (PLAN.md, etc.)
```

---

# 🚀 Features

### Movie API supports:

* Create/Get/List movies
* Add ratings to movies
* Calculate average rating
* Controller + Service unit tests (JUnit 5 + Mockito)

### Infrastructure:

* **H2** for development (no setup required)
* **PostgreSQL** for production (via Docker Compose)
* **Dockerfile** for building the application image
* **Gitea Actions CI/CD pipeline**:

  * Build (mvn compile)
  * Test (mvn test)
  * Package (docker build)

---

# 🛠 Technologies Used

| Component        | Technology                           |
| ---------------- | ------------------------------------ |
| Backend          | Spring Boot 3, Java 21               |
| Build            | Maven                                |
| Tests            | JUnit 5, Mockito                     |
| Dev Database     | H2                                   |
| Prod Database    | PostgreSQL                           |
| Containerization | Docker                               |
| CI/CD            | Gitea Actions                        |
| Config           | `.env` + application-prod.properties |

---

# ⚙️ Development Setup (Local)

### 1️⃣ Run with H2 (development mode)

```bash
cd movie-api
mvn spring-boot:run
```

App runs at:

```
http://localhost:8080
```

H2 Console:

```
http://localhost:8080/h2-console
```

---

# 🧪 Run Tests

The project includes full service/controller tests.

```bash
cd movie-api
mvn test
```

---

# 🐳 Docker Deployment (Production Mode)

### 1️⃣ Copy `.env.example → .env`

(don’t commit `.env`)

```bash
cd movie-api
cp .env.example .env
```

Fill your PostgreSQL settings:

```
POSTGRES_USER=movies
POSTGRES_PASSWORD=movies123
POSTGRES_DB=movies_db
SPRING_PROFILES_ACTIVE=prod
```

---

### 2️⃣ Start Containers

```bash
docker-compose up --build
```

Services:

* Spring Boot API → `http://localhost:8080`
* PostgreSQL → port `5432`

---

# 🔧 CI/CD Pipeline (Gitea Actions)

The pipeline file:

```
.gitea/workflows/2023905931.yaml
```

### Pipeline stages:

```
Build (mvn compile)
        ↓
Test (mvn test)
        ↓
Package (docker build)
```

### Pipeline triggers on:

* Every push to any branch

### What it does:

* Installs Java 21
* Compiles project
* Runs all JUnit tests (fails if any fail)
* Builds Docker image (`movie-api:latest`)

The pipeline ensures your code is **buildable**, **testable**, and **deployable**.

---

# 📦 Build JAR manually (optional)

```bash
cd movie-api
mvn clean package
```

Jar output:

```
movie-api/target/movie-api-*.jar
```

---

# 🧾 Environment Files

### `.env.example`

Template for production — safe to commit.

### `.env`

NOT committed (ignored by `.gitignore`)
Stores real passwords for Docker Compose.

---

# 🎯 Summary

This project demonstrates:

* A complete Spring Boot movie rating API
* JUnit tests for services and controllers
* Docker deployment (with PostgreSQL)
* A fully working CI/CD pipeline using Gitea Actions
* Clean project structure following industry best practices

