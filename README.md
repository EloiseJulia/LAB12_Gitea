# Movie Rating API - Production Ready

Jacob 2023905317

This project upgrades the Movie Rating API from Lab 9 into a production-ready application, integrating JUnit automated testing, Docker containerized deployment, and a robust Gitea Actions Continuous Integration (CI) pipeline.

-----

## 🎯 Objective and Technology Stack

| Component | Technology Stack | Description |
| :--- | :--- | :--- |
| **Application** | Spring Boot 3, Java 17, Maven | Core service for the Movie Rating API. |
| **Testing** | JUnit 5, H2 Database | Unit and Integration tests for Service and Controller layers. |
| **Production DB** | PostgreSQL/MySQL | The persistent relational database used for containerized deployment. |
| **Containerization** | Docker, Docker Compose | Orchestration of the application and database services. |
| **CI/CD** | Gitea Actions | Automated workflow for Build, Test, and Package stages. |

-----

## 📁 Expected Repository Structure

The following structure is maintained within the `lab12-gitea` repository, clearly isolating the exam project (`movie-api/`) from the infrastructure setup:

```
├── .gitea/workflows
│   └── 2023905317.yaml
├── movie-api
│   ├── .mvn
│   ├── src
│   │   ├── main
│   │   │   ├── java/com/movies
│   │   │   │   ├── controller
│   │   │   │   │   ├── MovieController.java
│   │   │   │   │   └── RatingController.java
│   │   │   │   ├── dto
│   │   │   │   │   ├── AddRatingRequest.java
│   │   │   │   │   ├── MovieResponse.java
│   │   │   │   │   └── RatingResponse.java
│   │   │   │   ├── exception
│   │   │   │   │   ├── ErrorResponse.java
│   │   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   │   ├── InvalidRatingException.java
│   │   │   │   │   ├── MovieException.java
│   │   │   │   │   └── MovieNotFoundException.java
│   │   │   │   ├── model
│   │   │   │   │   ├── Movie.java
│   │   │   │   │   └── Rating.java
│   │   │   │   ├── repository
│   │   │   │   │   ├── MovieRepository.java
│   │   │   │   │   └── RatingRepository.java
│   │   │   │   ├── service
│   │   │   │   │   ├── MovieService.java
│   │   │   │   │   └── RatingService.java
│   │   │   │   └── MovieApplication.java
│   │   │   └── resources
│   └── test/java/com/movies
│       ├── controller
│       │   ├── MovieControllerTest.java
│       │   └── RatingControllerTest.java
│       └── service
│           ├── MovieServiceTest.java
│           └── RatingServiceTest.java
├── ApplicationTests.java
├── target
├── .env
├── .env.example
├── .gitattributes
├── .gitignore
├── api-tests.http
├── docker-compose.yml
├── Dockerfile
├── HELP.md
├── mvnw
├── mvnw.cmd
├── pom.xml
├── PLAN.md
└── README.md
```
-----

## 🛠️ Local Setup and Testing

### 1. Running JUnit Tests Locally

All Unit and Integration tests run on an **H2 in-memory database** to ensure fast, isolated, and reliable testing.

**Execution Command:**

```
mvn test
```

### 2\. Running the Application with Docker (Production Environment)

This deployment uses **PostgreSQL/MySQL** as the production database.

#### Prerequisites:

1.  Ensure you have a file named `.env` in the `movie-api/` directory.
2.  Populate this `.env` file with your actual database credentials based on the `.env.example` template. (The `.env` file is safely excluded from Git via `.gitignore`).

**Execution Command:**

Run the following command in the `movie-api/` directory to build the application image and start the application and database services:

```
docker compose up --build
```

**Access:**

The API service will be available at **`http://localhost:8080`**.

-----

## 🚀 CI/CD Pipeline (Gitea Actions)

**Workflow File:** `.gitea/workflows/2023905317.yaml`

The CI pipeline is triggered automatically upon every push to the `2023905317` branch and executes the following three logical stages:

| Stage | Goal | Validation Check |
| :--- | :--- | :--- |
| **Build** | Compile the Spring Boot source code. | Ensures the project compiles successfully. |
| **Test** | Run all JUnit Unit and Integration tests. | Ensures all application logic and data access layers pass validation. **(The pipeline will fail if any tests fail)**. |
| **Package** | Build the application's Docker image using the `Dockerfile`. | Ensures the containerization configuration is correct for deployment. |

-----

## 💡 Key Assumptions and Decisions

This section documents critical engineering decisions and assumptions made to ensure the stability and successful execution of the CI/CD pipeline.

1.  **Runner Network Resolution Fix (Core Decision):**

      * **Assumption:** The dedicated workflow container launched by Act Runner cannot resolve the Docker Compose service name `gitea`.
      * **Decision:** The pipeline was modified to abandon the standard `actions/checkout@v4` and instead, all steps were consolidated into a **single `run` block**. We then **hardcoded the host machine's NAT IP address (`10.0.2.15`)** to manually execute `git clone`. This successfully bypassed the internal Docker DNS resolution failure.

2.  **Working Directory Management:**

      * **Decision:** To resolve file system "resource busy" errors, the pipeline uses `rm -rf ${WORK_DIR}/*` (removing contents only) instead of deleting the mounted work directory, ensuring that `mvn` and `docker build` execute correctly.

3.  **Configuration Separation:**

      * **Decision:** Production configuration relies entirely on **environment variables** passed through `docker-compose.yml`, eliminating hardcoded credentials in the codebase.

-----

## 📚 Code Quality and Git Standards

### Professional Git History

Professional commit hygiene is maintained throughout the project development:

  * **Clear Commit Messages:** Messages describe the logical change (e.g., `Fix: Hardcode Gitea IP for reliable git clone.`).
  * **Atomic Commits:** Each commit represents a single, cohesive change.
  * **Security:** Sensitive files (`.env`) are correctly listed in `.gitignore` to prevent commitment to the repository.

<!-- end list -->

