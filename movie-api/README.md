📚 **README: Movie API & Gitea CI/CD Deployment**
**Student:** Danny
**Student ID:** 2023905333
**Date:** 2025-12-09

---

### 1. 🎬 Project Overview & Scope
This project features a containerized Spring Boot RESTful API for movie data management, integrated with Gitea Actions for Continuous Integration and Continuous Deployment (CI/CD).

#### **Core Functionality (CRUD)**
The API provides **full CRUD** (Create, Read, Update, Delete) capabilities for managing a movie catalog.

#### **Core Technology Stack**
* **Backend:** Spring Boot 3.x (Java 21)
* **Persistence:** PostgreSQL
* **Containerization:** Docker & Docker Compose
* **CI/CD Platform:** Gitea Actions (using Act Runner)

---

### 2. 🌐 Movie API Endpoints
The following table details the key RESTful endpoints provided by the Movie API:

| HTTP Method | Endpoint           | Description                                | Request Body Example                                         |
| :---------- | :----------------- | :----------------------------------------- | :----------------------------------------------------------- |
| `POST`      | `/api/movies`      | **Creates** a new movie entry.             | `{"title": "Inception", "director": "...", "release_year": 2010, "genre": "Sci-Fi"}` |
| `GET`       | `/api/movies/{id}` | **Retrieves** a single movie by ID.        | *N/A*                                                        |
| `GET`       | `/api/movies`      | **Retrieves** a list of all movies.        | *N/A*                                                        |
| `PUT`       | `/api/movies/{id}` | **Updates** an existing movie entry by ID. | (Same as POST request body format)                           |
| `DELETE`    | `/api/movies/{id}` | **Deletes** a movie entry by ID.           | *N/A*                                                        |

---

### 3. ⚙️ Local Deployment and Execution
The project utilizes Docker Compose to orchestrate two services: `movie-api-app` (Spring Boot) and `movie-api-db` (PostgreSQL).

#### **Prerequisites**
* Docker Engine & Docker Compose v2 (using the `docker compose` command)
* Git client
* Maven (for initial packaging)

#### **Deployment Steps**
1.  **Clone and Configure Environment** (within the project root):
    ```bash
    git clone <repo-url>
    cd movie-api
    cp .env.example .env
    # Edit .env file to set database credentials
    ```

2.  **Package the Application**:
    ```bash
    mvn clean package
    ```

3.  **Start Services**:
    ```bash
    docker compose up -d --build
    ```

---

### 4. ✅ API Functional Verification
After successful service startup, verify functionality on port `8080` using `curl`:

1.  **Check Application Health** (Expected status: `UP`):
    ```bash
    curl http://localhost:8080/actuator/health
    ```

2.  **Test Movie Creation** (`POST` - Expected status: **201 Created**):
    ```bash
    curl -X POST http://localhost:8080/api/movies \
      -H 'Content-Type: application/json' \
      -d '{"title": "Inception", "director": "Christopher Nolan", "release_year": 2010, "genre": "Sci-Fi"}'
    ```

3.  **Test Movie Retrieval** (`GET` - Expected: Movie with ID 1 details):
    ```bash
    curl http://localhost:8080/api/movies/1
    ```

---

### 5. 🚀 Gitea Actions CI/CD Pipeline
The project implements a Gitea Actions pipeline to automate code validation and build processes.

* **Trigger Condition (`on`)**: Any push to the dedicated testing branch, `2023905333`.
* **Pipeline Name**: `Movie API CI/CD` (Run name: `Testing branch 2023905333 with Java 21`).
* **Pipeline Steps**:
    1.  `Check out repository code`
    2.  `Install Docker CLI`
    3.  `Run Tests with Java 21`: Executes project tests using Maven (Java 21) by copying the source code into a runner container.
    4.  `Build Docker Image`: Builds the final `movie-api` container image and tags it with the commit SHA.

#### **Verification of CI/CD Execution**

![](C:\Users\lenovo\Desktop\image-20251214022603490.png)

The successful completion of the pipeline demonstrates that the CI/CD configuration is robust and fully functional:

**Pipeline Success Proof:**
* All steps executed successfully (green checkmarks).
* Final logs confirm `Job succeeded`.

---

### 6. 🛑 Cleanup
To stop and **completely remove** all containers, networks, and persistent database volumes, run the following command from the project root:
```bash
docker compose down -v
