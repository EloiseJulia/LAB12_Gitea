# Movie Rating API (System Admin Exam)

## 📌 Project Overview
This project is a production-ready Movie Rating API built for the **System Administration & DevOps Final Exam**. It demonstrates a complete software delivery lifecycle, including:
- **RESTful API** development with Spring Boot.
- **Automated Testing** with JUnit 5 and Mockito.
- **Containerization** with Docker and Docker Compose.
- **CI/CD Pipeline** automation using Gitea Actions.

**Student ID**: 2023905496

---

## 🛠️ Tech Stack
- **Language**: Java 17
- **Framework**: Spring Boot 3.2.0
- **Build Tool**: Maven
- **Database**:
    - **Dev/Test**: H2 In-Memory Database
    - **Prod**: PostgreSQL 15 (Containerized)
- **DevOps**: Docker, Docker Compose, Gitea Actions

---

## 🚀 How to Run Locally

### 1. Run Unit & Integration Tests
To verify the application logic and ensure all tests pass:

```bash
cd movie-api
mvn test
```

### 2. Run with Docker Compose (Production Simulation)
To start the application and the database in containers:

1.  **Configure Environment**:
    Copy the example environment file:
    ```bash
    cd movie-api
    cp .env.example .env
    ```
    *(Optional: Edit `.env` to change default passwords, but defaults work out-of-the-box for testing)*

2.  **Start Services**:
    ```bash
    docker compose up --build
    ```

3.  **Access the API**:
    The API will be available at: `http://localhost:8080`

---

## 📡 API Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/movies` | List all movies |
| `POST` | `/api/movies` | Create a new movie |
| `POST` | `/api/movies/{id}/ratings` | Add a rating (0-5) to a movie |
| `GET` | `/api/movies/{id}/ratings` | Get all ratings for a movie |

### Example Usage (cURL)

**Create a Movie:**
```bash
curl -X POST http://localhost:8080/api/movies \
  -H "Content-Type: application/json" \
  -d '{"title":"Inception", "director":"Nolan", "year":2010, "genre":"Sci-Fi"}'
```

**Add a Rating:**
```bash
curl -X POST http://localhost:8080/api/movies/1/ratings \
  -H "Content-Type: application/json" \
  -d '{"score": 5, "comment": "Masterpiece!"}'
```

---

## 🔄 CI/CD Pipeline
The pipeline is defined in `.gitea/workflows/2023905496.yaml` and consists of 3 stages:

1.  **Build**: Compiles the Java source code (`mvn compile`).
2.  **Test**: Runs all unit and integration tests (`mvn test`). **The pipeline stops if tests fail.**
3.  **Package**: Builds the Docker image (`docker build`) to verify containerizability.

### ⚙️ Gitea Actions Design Decisions

This CI/CD pipeline is specifically designed for **Gitea Actions with a self-hosted runner**, which differs from standard GitHub Actions in several key ways:

| Design Decision | Reason |
| :--- | :--- |
| `runs-on: self-hosted` | Gitea Actions requires a self-hosted runner, not cloud-based executors |
| `gitea.*` context variables | Gitea uses its own context (e.g., `gitea.ref_name`) instead of `github.*` |
| Manual `git clone` for checkout | Replaces `actions/checkout` which is not available in self-hosted Gitea environments |
| Aliyun Maven mirror configured | Resolves network connectivity issues during Docker builds in China |
| `needs` keyword for job dependencies | Ensures strict Build → Test → Package execution order |

**Key Configuration Example** (from `.gitea/workflows/2023905496.yaml`):
```yaml
# Using Gitea context variables for code checkout
- name: Checkout code
  run: git clone --depth 1 --branch ${{ gitea.ref_name }} ${{ gitea.server_url }}/${{ gitea.repository }}.git .
```

This design fully complies with the self-hosted runner requirements specified in `gitea-china.md`.

---

## 📂 Project Structure
```text
movie-api/
├── src/
│   ├── main/          # Application source code
│   └── test/          # JUnit tests (Service & Controller)
├── Dockerfile         # Multi-stage build definition
├── docker-compose.yml # App + PostgreSQL orchestration
├── mvn-settings.xml   # Maven mirror config (Aliyun) for network reliability
├── .env.example       # Template for environment variables
├── .gitignore         # Secrets and build artifacts exclusion
└── pom.xml            # Maven dependencies
```

## 🎁 Bonus Features

### Test Coverage Report (JaCoCo)
JaCoCo is integrated into the build process. After running tests, a coverage report is generated:
```bash
mvn test
# Report available at: target/site/jacoco/index.html
```

### API Documentation (Swagger/OpenAPI)
Interactive API documentation is available when the application is running:
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON**: `http://localhost:8080/v3/api-docs`

---

## 📝 Design Decisions
- **Database Isolation**: Used H2 for tests to ensure fast, isolated execution, while using PostgreSQL for production to match real-world scenarios.
- **Atomic Commits**: Followed a strict TDD cycle with atomic Git commits for every feature and test.
- **Security**: Database credentials are injected via environment variables (`.env`), ensuring no secrets are hardcoded in the codebase.


