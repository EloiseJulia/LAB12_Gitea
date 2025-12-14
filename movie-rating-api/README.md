# Movie Rating API

A production-ready RESTful API for managing movies and ratings. This project demonstrates a complete DevOps workflow, including containerization with Docker and a CI/CD pipeline using Gitea Actions.

## 🛠 Tech Stack

* **Language:** Java 21 (Spring Boot 3)
* **Production Database:** PostgreSQL 15
* **Testing Database:** H2 In-Memory Database
* **Containerization:** Docker & Docker Compose
* **CI/CD:** Gitea Actions

---

## 🚀 Local Development

Follow these steps to run the application locally.

### Prerequisites

* Java 21 SDK
* Maven 3.9+
* Docker Desktop / Docker Engine

### 1. Run Tests

The project uses JUnit 5 and an in-memory H2 database for testing.

```bash
mvn test
```

#### Generate Test Coverage Report

The project uses JaCoCo to generate test coverage reports. To generate a coverage report locally:

```bash
mvn test jacoco:report
```

The HTML coverage report will be generated at: `target/site/jacoco/index.html`

Open the HTML file in your browser to view detailed coverage information including:
- Line coverage
- Branch coverage
- Method coverage
- Class coverage

### 2. Run Application with Docker

Before starting the application, configure environment variables:

1. Copy the example environment file:
   ```bash
   cp .env.example .env
   ```

2. Edit `.env` and update the database password (change `POSTGRES_PASSWORD=change_me` to your desired password). The `.env` file is gitignored and will not be committed.

3. Start the full application stack (API + PostgreSQL) using Docker Compose:
   ```bash
   docker compose up --build
   ```

Access the application:

* API: `http://localhost:8080`
* Database: `postgres:5432` (Internal Docker Network)

To stop the application:

```bash
docker compose down
```

## ⚙️ CI/CD Pipeline

The Continuous Integration pipeline is triggered automatically on every push.

### Pipeline Stages

* **Build:** Compiles the Java source code using Maven.
* **Test:** Runs all unit and integration tests and generates JaCoCo coverage report.
* **Package:** Builds the executable JAR and the Docker image.

#### Test Coverage Report

The CI/CD pipeline automatically generates a test coverage report using JaCoCo during the Test stage. The coverage report is available in the pipeline artifacts at `movie-rating-api/target/site/jacoco/index.html`.

## 💡 Architecture Decisions & Assumptions

### Solving VM Network Issues with host-gateway

**The Challenge:** During CI/CD execution in the nested virtualization environment (VMware/VirtualBox), the internal Docker DNS resolution for the Gitea container was often unstable, leading to `Could not resolve host` errors during the git clone step.

**The Solution:** I configured the CI/CD job containers to use the External Service Pattern by adding the following option in the YAML:

```yaml
options: --add-host gitea:host-gateway
```

**Reasoning:** This maps the hostname `gitea` directly to the host machine's gateway IP. This allows the Runner container to reliably connect to the Gitea instance via its host port (e.g., `http://gitea:3000`), bypassing the unstable internal bridge network DNS and ensuring the pipeline runs robustly.