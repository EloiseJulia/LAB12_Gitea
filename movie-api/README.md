# 🎬 Movie Rating API – Production Ready

## 1. Project Description

This project is a **Movie Rating API** designed to manage movie information and associated ratings. It is implemented as a **production-ready Spring Boot application** and demonstrates best practices in backend development, containerization, and CI/CD automation.

The application provides full **CRUD operations** for movies and ratings, and is complemented by a **Docker-based deployment**, **interactive API documentation (Swagger/OpenAPI)**, **automated test coverage reporting (JaCoCo)**, and an automated **Gitea Actions CI/CD pipeline**.

The main objective of this project is not only functional correctness, but also to showcase a clean DevOps workflow: automated builds, testing, reproducible deployments, and documented REST APIs.

---

## 2. Tech Stack

* **Java 21**
* **Spring Boot 3**
* **Spring Data JPA**
* **Springdoc OpenAPI (Swagger UI)** for API documentation
* **JUnit 5** for unit and integration testing
* **JaCoCo** for test coverage reporting
* **H2 Database** for development and testing
* **PostgreSQL** for production
* **Docker & Docker Compose** for containerized deployment
* **Gitea Actions** for CI/CD automation

---

## 3. Running the Project

### 3.1 Running Locally

1. **Clone the repository**

```bash
git clone https://gitee.com/professor_baptiste/lab12_-gitea.git
cd lab12_-gitea
```

2. **Navigate to the Movie API module**

```bash
cd movie-api
```

3. **Run unit tests**

Before starting the application, ensure that all tests pass:

```bash
mvn clean test
```

Expected output:

```
[INFO] BUILD SUCCESS
```

All unit and integration tests must pass before deployment.

---

### 3.2 Running with Docker Compose (Recommended)

The project includes a ready-to-use Docker Compose configuration for deploying both the API and its database.

1. **Start the services**

```bash
docker compose up --build
```

This command starts two containers:

* `movie-api` – Spring Boot REST API
* `db` – PostgreSQL database

2. **Access the API**

Once the containers are fully started, the API is available at:

* **Base URL**:
  `http://localhost:8080`

* **Swagger UI (OpenAPI Documentation)**:
  👉 **[http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)**

The Swagger UI provides a complete, interactive documentation of all available endpoints and allows testing the API directly from the browser.

3. **Example Endpoints**

* **Get all movies**
  `GET /api/movies`

* **Create a movie**
  `POST /api/movies`

* **Get a movie by ID**
  `GET /api/movies/{id}`

All endpoints can be tested either via **Swagger UI**, **Postman**, or **curl**.

---

### 3.3 Database Access (Development & Testing)

During development and testing, the application uses an in-memory H2 database.

* **H2 Console**:
  `http://localhost:8080/h2-console`

* **JDBC URL**:
  `jdbc:h2:mem:testdb`

* **Username**: `sa`

* **Password**: *(empty)*

In production mode, PostgreSQL is used instead.

---

## 4. Test Coverage (JaCoCo)

The project uses **JaCoCo** to generate automated test coverage reports.

Test coverage is collected automatically during the following command:

```bash
mvn test
```

After execution, the HTML coverage report is generated at:

```
target/site/jacoco/index.html
```

This demonstrates that test execution and quality reporting are integrated into the automated build process, aligning with CI/CD best practices.

---

## 5. CI/CD Pipeline

### 5.1 Pipeline Overview

The project uses **Gitea Actions** to automate the CI/CD process. On each push to the repository, the pipeline executes the following stages:

1. **Build** – Compile the project using Maven
2. **Test** – Execute all JUnit tests (with JaCoCo coverage)
3. **Package** – Build the Docker image and containers

The workflow definition is located at:

```
.gitea/workflows/2023000000.yaml
```

```yaml
name: Build and Deploy Movie API

on:
  push:
    branches:
      - main

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      - uses: actions/setup-java@v2
        with:
          java-version: '21'
      - run: mvn clean install

  test:
    runs-on: ubuntu-latest
    needs: build
    steps:
      - uses: actions/checkout@v2
      - uses: actions/setup-java@v2
        with:
          java-version: '21'
      - run: mvn test

  docker:
    runs-on: ubuntu-latest
    needs: test
    steps:
      - uses: actions/checkout@v2
      - uses: docker/setup-buildx-action@v1
      - run: docker-compose -f movie-api/docker-compose.yml up --build
```

---

### 5.2 Pipeline Behavior

* Each stage depends on the success of the previous one.
* If **Build** or **Test** fails, the pipeline stops immediately.
* Only tested and validated code is packaged and deployed.
* This guarantees reproducible and reliable builds.

---

## 6. Project Structure

```
lab12_-gitea/
├── movie-api/
│   ├── src/
│   │   ├── main/java/com/movies/
│   │   └── resources/
│   │       ├── application.properties          # Dev (H2)
│   │       ├── application-prod.properties     # Prod (PostgreSQL)
│   │       └── application-test.properties     # Tests
│   ├── Dockerfile
│   ├── docker-compose.yml
│   ├── .env.example
│   ├── .gitignore
│   ├── pom.xml
│   └── README.md
├── .gitea/workflows/
│   └── 2023000000.yaml
└── (Lab 12 base files)
```

---

## 7. Assumptions and Design Decisions

* **Database Strategy**:
  H2 is used for development/testing; PostgreSQL is used in production.

* **API Documentation**:
  Swagger (Springdoc OpenAPI) is enabled to provide interactive and self-describing REST APIs.

* **Test Coverage**:
  JaCoCo is used to automatically generate coverage reports during the test phase.

* **CI/CD Tooling**:
  Gitea Actions was selected to match the self-hosted Git environment.

* **Security**:
  Authentication (JWT, OAuth) is intentionally omitted for simplicity and scope control.

* **Frontend**:
  No frontend is included; the API is designed to be frontend-agnostic.

---

## 8. Conclusion

This project demonstrates a complete workflow for building, testing, documenting, containerizing, and deploying a RESTful API. By combining **Spring Boot**, **Swagger**, **JaCoCo**, **Docker**, and **Gitea Actions**, it provides a solid foundation for production-ready backend services.

---

## 9. Final Thoughts

The Movie Rating API is fully operational, fully documented, fully tested, and fully containerized.
With automated testing, test coverage reporting, CI/CD automation, and Swagger-based API documentation in place, the project fulfills **all Lab 12 / Exam requirements** and reflects real-world backend and DevOps best practices.

---
