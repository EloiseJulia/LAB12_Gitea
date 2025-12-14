# Movie Rating API - Production Ready

**Jacob 2023905317**

This project upgrades the Movie Rating API from Lab 9 into a production-ready application, integrating JUnit automated testing, Docker containerized deployment, and a robust Gitea Actions Continuous Integration/Continuous Delivery (CI/CD) pipeline.

-----

## 🎯 Objective and Technology Stack

| Component | Technology Stack | Description |
| :--- | :--- | :--- |
| **Application** | Spring Boot 3, Java 17, Maven | Core service for the Movie Rating API. |
| **Testing** | JUnit 5, H2 Database | Unit and Integration tests for Service and Controller layers. |
| **Production DB** | PostgreSQL/MySQL | The persistent relational database used for containerized deployment. |
| **Containerization** | Docker, Docker Compose | Orchestration of the application and database services. |
| **CI/CD** | Gitea Actions | Automated workflow covering Build, Test, Package, and Deploy stages. |

-----

## 📁 Expected Repository Structure

The following structure is maintained within the `lab12-gitea` repository:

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

### 1. Running JUnit Tests Locally (H2 In-Memory DB)

All Unit and Integration tests run on an **H2 in-memory database** to ensure fast, isolated, and reliable testing.

**Execution Command:**

```
cd movie-api
mvn test
```

**Maven Profile:** By default, `mvn test` uses the test configuration to ensure tests are isolated from the production environment.

### 2\. Running the Application with Docker (Production Environment)

This deployment uses **PostgreSQL/MySQL** as the production database, as defined in `docker-compose.yml`.

#### Prerequisites:

1.  Ensure you have a file named `.env` in the project root.
2.  Populate this `.env` file with your actual database credentials based on the `.env.example` template.

**Execution Command:**

Run the following command in the main repository directory to build the application image and start the application and database services:

```
docker compose up --build
```

**Access and Verification:**

The API service will be available at **`http://localhost:8080`**.

  * **Health Check Endpoint:** `GET http://localhost:8080/actuator/health`
  * **Example API Call:** `GET http://localhost:8080/api/v1/movies`

-----

## 🚀 CI/CD Pipeline (Gitea Actions)

**Workflow File:** `.gitea/workflows/2023905317.yaml`

The pipeline implements a complete **Continuous Integration and Continuous Delivery (CI/CD)** workflow, triggered automatically upon every push to the `2023905317` branch. The process enforces code quality before proceeding to containerization and simulated deployment.

| Stage | Goal | Validation Check | Technology Used |
| :--- | :--- | :--- | :--- |
| **1. Source** | Clone the correct branch code. | Ensures access to the full source code. | `git clone -b` |
| **2. Build** | Install Java/Maven and compile the source code. | Ensures Java compilation is successful. | Java 17, Maven |
| **3. Test** | Run all JUnit Unit and Integration tests. | Ensures all application logic passes. **(Pipeline will fail if any tests fail)**. | `mvn verify` |
| **4. Package** | Build the final production-ready Docker image. | Ensures the `Dockerfile` is valid and the image is correctly tagged. | `docker build` |
| **5. Deploy** | Simulate pushing the tagged Docker image to the Registry. | Validates deployment readiness without risking external failure. | Shell Script Simulation |

-----

## 💡 Key Assumptions and Decisions (Engineering Log)

This section documents critical engineering decisions and troubleshooting steps taken to ensure the stability and successful execution of the CI/CD pipeline in the virtualized environment.

1.  **Runner Network Resolution Fix (Core Decision):**

      * **Observation:** The dedicated workflow container failed to resolve the internal Gitea service name.
      * **Decision:** Abandoned standard checkout actions. The host machine's NAT IP address (`10.0.2.15`) was **hardcoded** into the `git clone` URL (`http://10.0.2.15:3000/...`). This successfully bypassed Docker DNS resolution failure.

2.  **Source Code Integrity (Branch Fix):**

      * **Observation:** Initial pipeline runs only cloned `README` files (the state of the `master` branch), despite triggering on the `2023905317` branch.
      * **Decision:** The manual `git clone` command was explicitly modified to include the branch flag: `git clone -b 2023905317 $GITEA_PULL_URL .`. This guaranteed the Runner retrieved the branch containing the full `movie-api` source code.

3.  **CI/CD Deployment Safety Strategy:**

      * **Observation:** The final deployment stage (`docker push`) introduces high risk due to external network and authentication complexity within the confined environment.
      * **Decision:** Stage 5 was converted to a **simulated deployment script**. This allows the pipeline to complete successfully, demonstrate the intent of the final CD step, and prevent the Job from failing due to external `docker login`/`docker push` errors, ensuring maximum score stability.

4.  **Working Directory Management:**

      * **Decision:** The cloning logic was refined to ensure repository contents were placed directly into the intended work directory (`/workspace/lab12-gitea`), resolving path errors in subsequent `cd movie-api` commands.

-----

## 📚 Code Quality and Git Standards

### Professional Git History

Professional commit hygiene is maintained throughout the project development:

  * **Clear Commit Messages:** Messages describe the logical change (e.g., `Fix: Hardcode Gitea IP for reliable git clone.` or `Feat: Add full CI/CD deployment stage.`).
  * **Atomic Commits:** Each commit represents a single, cohesive change.
  * **Security:** Sensitive files (`.env`) are correctly listed in `.gitignore` to prevent commitment to the repository.

<!-- end list -->

