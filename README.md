# System Administration & DevOps Final Exam (2025)

## 👤 Student Information
*   **Student ID**: 2023905496
*   **Course**: System Administration & DevOps
*   **Date**: 2025-12-12

---

## 🎬 Movie Rating API (Exam Project)
The core exam project is located in the **`movie-api/`** directory.

👉 **[Go to Movie API Documentation](movie-api/README.md)**

Please refer to the README inside `movie-api/` for detailed instructions on:
*   Running Unit & Integration Tests (`mvn test`)
*   Deploying with Docker Compose (`docker compose up`)
*   CI/CD Pipeline details

---

## 📂 Repository Structure
*   **`movie-api/`**: **(MAIN EXAM SUBMISSION)** Spring Boot Application, Dockerfile, Tests.
*   **`.gitea/workflows/`**: CI/CD Pipelines configuration.
*   **`docker-compose.yml`** (in `movie-api/`): Production deployment orchestration.
*   *(Legacy/Lab 12 files may exist in root but are superseded by exam work)*

---

## ✅ Deliverables Checklist
*   [x] **Source Code**: Spring Boot API with Movie & Rating features.
*   [x] **Tests**: JUnit 5 Unit & Integration tests covering Service and Controller layers.
*   [x] **Docker**: `Dockerfile` (Multi-stage) and `docker-compose.yml` (App + Postgres).
*   [x] **CI/CD**: Gitea Actions workflow (`2023905496.yaml`) with Build, Test, Package stages.
*   [x] **Documentation**: Comprehensive README in project folder.
