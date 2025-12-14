
# Movie Rating API - Final Exam Project

**Course:** System Administration & DevOps  
**Student ID:** [YOUR_STUDENT_ID]  
**Date:** December 14, 2024

---

## 📋 Project Overview

This is a production-ready **Movie Rating System** built with **Spring Boot 3.3.5** and **Vue.js**. It features a fully containerized architecture, automated CI/CD pipeline, and strict security implementation.

### 🌟 Key Features & Bonuses Implemented
This project implements **ALL** recommended bonus features:

- ✅ **Core API**: RESTful endpoints for Movies and Ratings.
- ✅ **Security (Bonus)**: **JWT Authentication** (Login/Register) + Role-based protection.
- ✅ **Frontend (Bonus)**: **Vue.js 3** Single Page Application served via **Nginx** container.
- ✅ **Database Migration (Bonus)**: Schema managed via **Flyway**.
- ✅ **API Documentation (Bonus)**: Integrated **Swagger / OpenAPI** UI.
- ✅ **Test Coverage (Bonus)**: **JaCoCo** report generation included in the pipeline.
- ✅ **CI/CD Optimization**: Gitea-native pipeline optimized for domestic network environment.

---

## 🏗️ Architecture

The application runs as a multi-container Docker application:

| Service | Technology | Internal Port | Exposed Port | Description |
| :--- | :--- | :--- | :--- | :--- |
| **frontend** | Vue.js + Nginx | 80 | **80** | Web User Interface |
| **app** | Spring Boot 3 | 8080 | **8080** | Backend API |
| **db** | PostgreSQL 15 | 5432 | **5433** | Production Database |

---

## 🚀 Quick Start (Docker Compose)

This is the recommended way to run the project for grading.

### Prerequisites
- Docker & Docker Compose installed.

### Steps

1. **Clone the repository** (switch to your student branch):
   ```bash
   git checkout [YOUR_STUDENT_ID]
   ````

2.  **Navigate to the project directory**:

    ```bash
    cd movie-api
    ```

3.  **Configure Environment**:
    Duplicate the example file to create your local secrets.

    ```bash
    cp .env.example .env
    ```

    *(Note: The default password in `.env.example` works out-of-the-box for local testing)*

4.  **Start the Application**:

    ```bash
    docker compose up -d --build
    ```

5.  **Access the Application**:

      - 🖥️ **Frontend (UI):** [http://localhost](https://www.google.com/search?q=http://localhost)
      - 📄 **API Docs (Swagger):** [http://localhost:8080/swagger-ui.html](https://www.google.com/search?q=http://localhost:8080/swagger-ui.html)
      - 📡 **API Endpoint:** [http://localhost:8080/api/movies](https://www.google.com/search?q=http://localhost:8080/api/movies)

### 🔐 Default Credentials

To test the JWT Authentication and Frontend login:

  - **Username:** `admin`
  - **Password:** `password`

-----

## 🧪 Development & Testing

### Running Tests Locally

The project uses **H2 In-Memory Database** for testing, ensuring isolation from the production DB and fast execution.

```bash
cd movie-api
mvn test
```

**Test Scope:**

  - **Unit Tests:** `MovieService`, `RatingService` (using Mockito).
  - **Integration Tests:** `MovieController` (using `@SpringBootTest`, `@AutoConfigureMockMvc`).
  - **Security Tests:** Uses `@WithMockUser` to bypass JWT during testing.
  - **Coverage:** Runs JaCoCo to verify code coverage.

### Generating Coverage Report

After running tests, the HTML report is generated at:
`target/site/jacoco/index.html`

-----

## ⚙️ CI/CD Pipeline

The project uses **Gitea Actions** for continuous integration.  
**Config File:** `.gitea/workflows/[YOUR_STUDENT_ID].yaml`

### Pipeline Stages

1.  **Build**:

      - Compiles the Java code using Maven.
      - Uses `docker.1panel.live` Maven image for speed optimization.

2.  **Test**:

      - Runs all JUnit tests.
      - Generates JaCoCo reports.
      - **Gatekeeper**: If tests fail, the pipeline stops immediately.

3.  **Package**:

      - Builds the production Docker image.
      - Tags image with the commit SHA (`movie-api:${{ gitea.sha }}`).

### 🇨🇳 Gitea China Optimization

To comply with network restrictions and ensure stability on the `lab12` infrastructure:

  - **No External GitHub Actions**: Replaced `actions/checkout` with native `git clone` commands using `${{ gitea.server_url }}`.
  - **Domestic Mirrors**: `Dockerfile` and Pipeline use `docker.1panel.live` to prevent connection timeouts during image pulls.

-----

## 📝 Design Decisions & Assumptions

1.  **Frontend Deployment**:

      - The Vue.js frontend is decoupled from the backend.
      - It is served via a lightweight **Nginx (Alpine)** container, which acts as a static file server and reverse proxy for the API.

2.  **Database Strategy**:

      - **Dev/Prod**: Uses PostgreSQL for robust data persistence (configured via `application-prod.properties`).
      - **Test**: Uses H2 (In-Memory) for fast, reproducible test runs (configured via `src/test/resources/application.properties`).
      - **Migration**: Flyway controls the schema (`V1__Initial_Schema.sql`), preventing Hibernate from arbitrarily modifying the production DB.

3.  **Security**:

      - `SecurityConfig` allows CORS to enable Frontend communication.
      - Public endpoints: Login, Swagger UI.
      - Protected endpoints: All Movie/Rating operations require a valid `Bearer Token`.

4.  **Environment Variables**:

      - Sensitive data (DB passwords) are extracted to `.env` file and injected into containers at runtime.

-----

## 📂 Project Structure

```
movie-api/
├── .gitea/workflows/       # CI/CD Configuration
├── frontend/               # Vue.js Source Code
│   ├── index.html
│   └── Dockerfile          # Nginx container for Frontend
├── src/                    # Java Backend Source
│   ├── main/java/com/movies/movie_api/
│   │   ├── config/         # Security & OpenAPI Config
│   │   ├── controller/     # API Endpoints
│   │   ├── model/          # JPA Entities
│   │   ├── security/       # JWT Utils & Filters
│   │   └── service/        # Business Logic
│   └── main/resources/
│       └── db/migration/   # Flyway SQL Scripts
├── Dockerfile              # Backend Multi-stage Build
├── docker-compose.yml      # Orchestration (App + DB + Frontend)
├── .env.example            # Environment variables template
├── .gitignore
└── pom.xml                 # Maven Dependencies
```

-----

