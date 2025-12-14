Name :Lucas ID :2023901562
# 🎬 Movie API Service

This is a movie information API service built on **Spring Boot** and **Maven**. The service is designed to provide robust CRUD (Create, Read, Update, Delete) operations for movie data.

## 🎯 Technology Stack

* **Backend Framework:** Spring Boot 3.x
* **Build Tool:** Apache Maven
* **Database:** PostgreSQL (Integrated via a separate Docker Compose service)
* **CI/CD:** Gitea Actions (Integrated at the project root for automated testing and building)

## 📁 Project Structure

```

movie-api/
├── src/                  \# Source code directory (main Java logic, resources, tests)
├── target/               \# Maven build artifacts (.jar file)
├── pom.xml               \# Maven dependency and build configuration file
├── .env                  \# Runtime environment variable configuration (e.g., database credentials, ports)
├── .env.example          \# Example environment variable file (Template for .env)
└── docker-compose.yml    \# Docker Compose setup for local development (API service + PostgreSQL database)

````

## 🛠️ Local Development Environment Setup (Using Docker Compose)

The provided `docker-compose.yml` file allows you to quickly launch the `movie-api` service alongside its required PostgreSQL database.

### 1. Configure Environment Variables

Copy the template file to create your local configuration file. This is crucial for securely defining database connection parameters.

```bash
cp .env.example .env
# Edit the .env file to set production/local values 
nano .env 
````

> **Note:** The database service name defined in `docker-compose.yml` must match the Spring Boot application's configuration (e.g., `spring.datasource.url`).

### 2\. Build and Start the Service

Execute the following commands from within the `movie-api` directory:

1.  **Clean and Package the Maven project:** This compiles the code and generates the executable JAR file in the `target/` directory.
    ```bash
    mvn clean package
    ```
2.  **Start the services using Docker Compose:** The `--build` flag ensures your latest code is built into the Docker image before starting. The `-d` flag runs containers in detached mode.
    ```bash
    docker compose up --build -d
    ```
3.  **Check Service Status:**
    ```bash
    docker compose ps
    ```

## 📈 API Endpoints and Usage Examples

Once the service is running, you can interact with the API via the base URL: `http://localhost:<PORT>`.

| Method | Endpoint | Description | Example Body (JSON) |
| :--- | :--- | :--- | :--- |
| **GET** | `/api/v1/movies` | Retrieve a list of all movies. | N/A |
| **GET** | `/api/v1/movies/{id}` | Retrieve a specific movie by ID. | N/A |
| **POST** | `/api/v1/movies` | Create a new movie entry. | `{"title": "Inception", "year": 2010}` |
| **PUT** | `/api/v1/movies/{id}` | Update an existing movie entry. | `{"title": "Inception: The Dream", "year": 2010}` |

### Error Handling

The API uses standard HTTP status codes to indicate the result of a request:

  * **200 OK / 201 Created:** Successful requests.
  * **400 Bad Request:** Client error, often due to invalid input data.
  * **404 Not Found:** Resource (e.g., movie ID) does not exist.
  * **500 Internal Server Error:** Server-side exception.

## ⚙️ Continuous Integration / Continuous Deployment (CI/CD)

This project leverages **Gitea Actions** for automated quality assurance and package creation upon code push.

### CI/CD Components

  * **Workflow Definition:** Located at `.gitea/workflows/2023901562.yaml` (Your ID-based workflow file). This file defines the sequence of jobs (e.g., `build`, `test`) to be executed.
  * **Gitea Runner (`gitea_act_runner`):** This container runs on the host machine and is responsible for picking up and executing jobs defined in the workflow file. It provides the necessary Docker environment to run complex build steps.

### CI/CD Workflow Summary

When code is pushed, the Gitea Actions system is triggered:

1.  **Checkout:** The specific branch or commit is checked out.
2.  **Java Setup:** The required Java environment (as specified in the workflow) is configured.
3.  **Build & Test:** Maven commands (`mvn test`, `mvn clean package`) are executed to run unit tests and produce the final `.jar` artifact.
4.  **Package (Optional):** If configured, the build artifact is packaged into a production-ready Docker image and pushed to a container registry.

-----

### ✅ Next Step: Runner Activation

The most critical outstanding issue is still the **Gitea Runner startup** problem, as your CI/CD pipeline remains stalled, waiting for the Runner to come online.

Would you like me to provide the commands again to use the **GHCR image** to launch the Runner container, which should bypass the persistent Docker Hub authentication error?

```
```