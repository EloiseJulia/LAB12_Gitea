# Movie API Project

This is a RESTful API for managing movies and ratings, developed using
Java Spring Boot. It supports full CRUD operations, user authentication,
and is containerized for production deployment.

## 👤 Student Information

-   **Name:** Link
-   **Student ID:** 2023902039

## 🛠 Technology Stack

-   **Language:** Java 21
-   **Framework:** Spring Boot 3.5.8
-   **Database:** 
    -   **Development/Test:** H2 (In-Memory)
    -   **Production:** PostgreSQL 15 (Docker Container)
-   **Containerization:** Docker & Docker Compose
-   **CI/CD:** Gitea Actions

------------------------------------------------------------------------

## 🚀 How to Run the Application

### 1. Run with Docker (Recommended)

This will start both the Java application and the PostgreSQL database in
isolated containers.

``` bash
cd movie-api
docker compose up -d --build
```

The API will be available at: http://localhost:8080/api/movies

Data is persisted in a Docker volume.

### 2. Run Tests Locally

To execute the JUnit unit and integration tests:

``` bash
cd movie-api
mvn test
```

## 🔄 CI/CD Pipeline Configuration

This project utilizes a Gitea Actions pipeline
(.gitea/workflows/2023902039.yaml) that triggers on every push. It
consists of three sequential stages:

### Build Stage

-   Goal: Compile the Java source code.
-   Environment: Runs inside a maven:3.9-eclipse-temurin-21 container to
    ensure consistent dependency resolution.

### Test Stage

-   Goal: Verify application stability.
-   Action: Executes mvn test. The pipeline halts immediately if any
    test fails.
-   Environment: Shares the same Maven container as the build stage.

### Package Stage

-   Goal: Create a production-ready Docker image.
-   Action: Builds the Docker image using the docker:24-cli container,
    connecting to the host's Docker daemon via /var/run/docker.sock.
-   Artifact: Tags the image with the specific Git Commit SHA (e.g.,
    movie-api:a1b2c3d).

## 💡 Key Assumptions & Design Decisions

### 1. Dynamic Gateway Resolution in CI/CD

-   Challenge: The default Gitea Runner environment could not resolve
    the hostname gitea due to Docker network isolation settings.
-   Decision: Instead of hardcoding the IP (e.g., 172.17.0.1), I
    implemented a dynamic script in the workflow
    (`hostname -i | sed ...`) to automatically detect the Docker Gateway
    IP. This ensures the pipeline works on any machine regardless of the
    specific network subnet.

### 2. Environment Isolation

-   Decision:
    -   Development/Test: Configured to use H2 Database
        (application.properties) for fast, isolated testing without
        external dependencies.
    -   Production: Configured to use PostgreSQL
        (application-prod.properties) injected via environment variables
        in docker-compose.yml. This separates concerns and follows the
        12-Factor App methodology.

### 3. Docker-out-of-Docker (DooD)

-   Decision: For the "Package" stage, instead of using Docker-in-Docker
    (dind) which is slow and privileged, I mounted the host's Docker
    socket (`/var/run/docker.sock`) into the docker:24-cli container.
    This allows the runner to build images directly on the host system
    efficiently.

---

## 🌟 Bonus Features Implemented

I have implemented **4 out of 5** optional bonus requirements to enhance the project quality.

### 1. 🖥️ Frontend Application (Vue.js)
A fully functional Single Page Application (SPA) built with **Vue.js 3** and served via **Nginx** in a separate Docker container.

* **Access URL:** `http://localhost:8081`
* **Default Credentials:**

| Role | Username | Password | Permission |
| :--- | :--- | :--- | :--- |
| **Admin** | `admin` | `admin123` | Add/Delete Movies |
| **User** | `testuser` | `password` | Rate Movies (1-5 ⭐) |

* **Key Features:**
    * **Authentication:** Integrated Login/Logout with JWT storage.
    * **Role-Based UI:**
        * **Guest:** View movies list.
        * **Admin:** Add new movies, Delete movies.
        * **User:** Rate movies (1-5 stars).
    * **Tech Stack:** Vue.js (CDN), CSS3, Nginx, Docker.

### 2. 📚 API Documentation (Swagger/OpenAPI)
Interactive API documentation integrated using `springdoc-openapi`.

* **Access URL:** `http://localhost:8080/swagger-ui/index.html`
* **Usage:** You can explore all endpoints and test them directly in the browser.
    * Click **"Authorize"** button and paste the JWT token (e.g., `Bearer <token>`) to test protected endpoints.

### 3. 🛡️ JWT Authentication
Secured the API with **Stateless JWT Authentication**.
* **Public Endpoints:** `GET /api/movies`, `/api/auth/**`
* **Protected Endpoints:** `POST /api/movies`, `DELETE /api/movies/{id}`, `POST /api/ratings`
* **Implementation:** Custom `JwtAuthenticationFilter`, `SecurityConfig`, and `JwtUtil`.

### 4. 🧪 Test Coverage Report (JaCoCo)
Integrated **JaCoCo** plugin for code coverage analysis.
* **How to generate:**
    ```bash
    cd movie-api
    mvn test jacoco:report
    ```
* **Report Location:** `target/site/jacoco/index.html`