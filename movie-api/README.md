```markdown
📚 **README: Movie API & Gitea Deployment**  
**Student:** Danny  
**Student ID:** 2023905333  
**Date:** 2025-12-09  

---

### 1. 🎬 Project Overview: Movie API  
This repository contains a containerized Spring Boot RESTful API for managing movie data, utilizing PostgreSQL for persistence.  

#### **Core Technologies**  
- **Backend:** Spring Boot 3.x (Java)  
- **Persistence:** PostgreSQL  
- **Containerization:** Docker & Docker Compose  

#### **API Endpoints**  
| HTTP Method | Endpoint             | Description                     | Request Body Example                                                                 |
|-------------|----------------------|---------------------------------|--------------------------------------------------------------------------------------|
| `POST`      | `/api/movies`        | Creates a new movie entry.      | `{"title": "Inception", "director": "...", "release_year": 2010, "genre": "Sci-Fi"}` |
| `GET`       | `/api/movies/{id}`   | Retrieves a movie by ID.        | *N/A*                                                                                |
| `GET`       | `/api/movies`        | Retrieves all movies.           | *N/A*                                                                                |

---

### 2. ⚙️ Deployment & Running Locally  
The project uses Docker Compose to manage two services: `movie-api-app` (Spring Boot) and `movie-api-db` (PostgreSQL).  

#### **Prerequisites**  
- Docker Engine & Docker Compose v2  
- Git client  
- Maven (for initial build)  

#### **Deployment Steps**  
1. **Clone the Repository** (if needed):  
   ```bash
   git clone <repo-url>
   cd movie-api
   ```

2. **Configure Environment Variables**:  
   ```bash
   cp .env.example .env
   # Edit .env: Set strong passwords for DB_USER and DB_PASSWORD
   ```

3. **Build and Start Services**:  
   ```bash
   mvn clean package
   docker compose up -d --build
   ```

> **ℹ️ Running Gitea (Optional Context)**  
> The project structure supports a separate Gitea deployment for version control history (as demonstrated in previous steps).  

---

### 3. ✅ Verification (API Functional Check)  
After running `docker compose up -d`, verify functionality on port `8080`:  

1. **Check Application Health** (Should return status `UP`):  
   ```bash
   curl http://localhost:8080/actuator/health
   ```

2. **Test Movie Creation** (`POST`):  
   ```bash
   curl -X POST http://localhost:8080/api/movies \
     -H 'Content-Type: application/json' \
     -d '{"title": "Inception", "director": "Christopher Nolan", "release_year": 2010, "genre": "Sci-Fi"}'
   ```
   **Expected Output:**  
   Returns the created JSON object with a unique ID (e.g., `"id": 1`).  

3. **Test Movie Retrieval** (`GET`):  
   ```bash
   curl http://localhost:8080/api/movies/1
   ```
   **Expected Output:**  
   Returns details for the movie with ID `1` (e.g., `{"id":1, "title":"Inception", ...}`).  

---

### 4. 🛑 Cleanup  
To stop and **completely remove** containers, networks, and database volumes:  
```bash
docker compose down -v
