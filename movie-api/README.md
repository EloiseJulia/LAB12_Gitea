# 🎬 Movie Rating API – Production Ready

## 1. Project Description

This project is a **Movie Rating API** designed to manage movie information and associated ratings. It is implemented as a **production-ready Spring Boot application** and demonstrates best practices in backend development, containerization, and CI/CD automation.

The application provides full **CRUD operations** for movies and ratings, and is complemented by a **Docker-based deployment** and an automated **Gitea Actions CI/CD pipeline**. The main objective of this project is not only functional correctness, but also to showcase a clean DevOps workflow: automated builds, testing, and reproducible deployments.

---

## 2. Tech Stack

* **Java 21** with **Spring Boot 3**
* **JUnit 5** for unit and integration testing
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
mvn test
```

Expected output:

```
[INFO] BUILD SUCCESS
```

4. **Start the application with Docker**

```bash
docker compose up --build
```

This command starts two containers:

* `movie-api`: Spring Boot REST API
* `db`: PostgreSQL database

5. **Access the API**

Once running, the API is available at:

* **Get all movies**: `GET http://localhost:8080/api/movies`
* **Create a movie**: `POST http://localhost:8080/api/movies`
* **Get a movie by ID**: `GET http://localhost:8080/api/movies/{id}`

API testing can be done using tools such as **Postman** or **curl**.

---

### 3.2 Running with Docker Compose

The project includes a ready-to-use Docker Compose configuration for deploying both the API and its database.

1. **Start the services**

```bash
docker compose up --build
```

2. **Database Access (Development & Testing)**

* H2 Console: `http://localhost:8080/h2-console`
* JDBC URL: `jdbc:h2:mem:testdb`
* Username: `sa`
* Password: *(empty)*

---

## 4. CI/CD Pipeline

### 4.1 Pipeline Overview

The project uses **Gitea Actions** to automate the CI/CD process. On each push to the repository, the pipeline executes the following stages:

1. **Build** – Compile the project using Maven
2. **Test** – Execute all JUnit tests
3. **Package** – Build and run the Docker containers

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

### 4.2 Pipeline Behavior

* Each stage depends on the success of the previous one.
* If **Build** or **Test** fails, the pipeline stops immediately.
* Only validated code is packaged into Docker containers.

---

## 5. Project Structure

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

## 6. Assumptions and Design Decisions

* **Database Strategy**: H2 is used for development/testing; PostgreSQL is used in production.
* **CI/CD Tooling**: Gitea Actions was selected to match the self-hosted Git environment.
* **Security**: Authentication (JWT, OAuth) is intentionally omitted for simplicity.
* **Frontend**: No frontend is included; the API is designed to be frontend-agnostic.

---

## 7. Additional Notes

* Ensure compatibility between H2 and PostgreSQL schemas.
* Git commits follow an atomic and incremental strategy.

---

## 8. Conclusion

This project demonstrates a complete workflow for building, testing, containerizing, and deploying a RESTful API. By combining **Spring Boot**, **Docker**, and **Gitea Actions**, it provides a solid foundation for production-ready backend services.

---

## 9. Final Thoughts

The Movie Rating API is fully prepared for deployment with automated testing and containerization in place. Future enhancements may include authentication, monitoring, and frontend integration, but the current implementation already fulfills all exam requirements and reflects real-world DevOps practices.
