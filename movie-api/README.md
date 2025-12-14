# Movie Rating API Project Documentation
**Student ID**: 2023905320  
**Name**: Zander  
**Project Type**: Spring Boot RESTful API (Movie Rating Management)  
**Technology Stack**: Java 17, Spring Boot 3.2.0, Spring Data JPA, H2 Database, Docker, Maven  

## Table of Contents
1. [Project Overview](#project-overview)
2. [Project Structure](#project-structure)
3. [Environment Preparation](#environment-preparation)
4. [Common Errors & Solutions](#common-errors--solutions)
5. [Local Deployment & Verification](#local-deployment--verification)
6. [Docker Deployment & Verification](#docker-deployment--verification)
7. [CI/CD Pipeline Configuration](#cicd-pipeline-configuration)
8. [API Reference](#api-reference)
9. [Troubleshooting](#troubleshooting)

## 1. Project Overview
This project implements a RESTful API for movie rating management, supporting core functions:
- Movie CRUD (Create/Read/Update/Delete)
- Rating CRUD for movies
- Rating query by movie ID
- Avoid circular reference in JSON serialization

### Core Features
- Use DTO (Data Transfer Object) to decouple entity and response data
- H2 in-memory database for lightweight data persistence
- Docker containerization for environment consistency
- Input validation with Jakarta Validation
- Exception handling for business logic (e.g., movie not found)

## 2. Project Structure
```
movie-api/
├── src/
│   ├── main/
│   │   ├── java/com/movies/
│   │   │   ├── MovieApiApplication.java       # Entry point
│   │   │   ├── exception/                     # Custom exceptions
│   │   │   │   └── MovieNotFoundException.java
│   │   │   ├── model/                         # JPA Entities
│   │   │   │   ├── Movie.java
│   │   │   │   └── Rating.java
│   │   │   ├── dto/                           # Data Transfer Objects
│   │   │   │   ├── MovieDTO.java
│   │   │   │   ├── RatingDTO.java
│   │   │   │   └── RatingSimpleDTO.java
│   │   │   ├── repository/                    # JPA Repositories
│   │   │   │   ├── MovieRepository.java
│   │   │   │   └── RatingRepository.java
│   │   │   ├── service/                       # Business logic
│   │   │   │   ├── MovieService.java
│   │   │   │   └── RatingService.java
│   │   │   └── controller/                    # REST Controllers
│   │   │       ├── MovieController.java
│   │   │       └── RatingController.java
│   │   └── resources/
│   │       └── application.properties         # Configuration
├── Dockerfile                                 # Docker build config
├── pom.xml                                    # Maven dependencies
└── README.md                                  # Project documentation
```

## 3. Environment Preparation
### Prerequisites
| Tool               | Version       | Installation Guide                                                                 |
|--------------------|---------------|-------------------------------------------------------------------------------------|
| Java               | 17            | [Download](https://www.oracle.com/java/technologies/downloads/#java17)              |
| Maven              | 3.8+          | [Download](https://maven.apache.org/download.cgi)                                   |
| Docker             | 20.10+        | [Download](https://www.docker.com/products/docker-desktop)                          |
| Git                | 2.30+         | [Download](https://git-scm.com/downloads)                                           |
| Postman/Curl       | Latest        | For API testing                                                                     |

### Environment Verification
```bash
# Verify Java version
java -version  # Should output "java version 17.x.x"

# Verify Maven version
mvn -v        # Should output "Apache Maven 3.8.x"

# Verify Docker version
docker -v     # Should output "Docker version 20.10.x"
```

## 4. Common Errors & Solutions
### Error 1: Class Name/File Name Mismatch
- **Error Log**: `interface RatingRepository is public, should be declared in a file named RatingRepository.java`
- **Root Cause**: Public class `RatingRepository` was defined in `MovieRepository.java` (violates Java naming convention)
- **Solution**: 
  - Each public class must be in a separate file with the same name (e.g., `RatingRepository.java` for `RatingRepository` interface)

### Error 2: Missing Jakarta Validation Dependencies
- **Error Log**: `package jakarta.validation does not exist` / `cannot find symbol class Valid`
- **Root Cause**: Spring Boot 3.x removes validation starter from web starter by default
- **Solution**: Add dependency in `pom.xml`:
  ```xml
  <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-validation</artifactId>
  </dependency>
  ```

### Error 3: Circular Reference in JSON Serialization
- **Error Phenomenon**: Infinite nested JSON response (Movie ↔ Rating mutual reference)
- **Root Cause**: Bidirectional JPA association (`@OneToMany`/`@ManyToOne`) causes JSON recursion
- **Solution**:
  - Add `@JsonIgnore` to association fields in entities to block serialization
  - Use DTO to return only basic fields (no entity objects)

### Error 4: Port Conflict in Docker
- **Error Log**: `Bind for 0.0.0.0:8080 failed: port is already allocated`
- **Root Cause**: Port 8080 is occupied by local Spring Boot service or other containers
- **Solution**:
  - Stop the occupied process: `sudo lsof -i :8080 && sudo kill -9 <PID>`
  - Or run Docker with alternative port: `docker run -d -p 8081:8080 --name movie-api-container movie-api:v1`

### Error 5: Missing Getter/Setter Methods
- **Error Log**: `cannot find symbol method getUsername()` / `setUsername()`
- **Root Cause**: Entity/DTO fields lack Getter/Setter methods
- **Solution**:
  - Manually implement Getter/Setter or use Lombok `@Getter`/`@Setter` annotations

### Error 6: JPA Repository Initialization Failure
- **Error Log**: `Failed to initialize JPA EntityManagerFactory`
- **Root Cause**: Missing database configuration (disabled auto-configuration)
- **Solution**: Add H2 database configuration in `application.properties` and include JPA dependency

## 5. Local Deployment & Verification
### Step 1: Clone Project (Optional)
```bash
git clone <your-repo-url>
cd movie-api
```

### Step 2: Compile & Package
```bash
# Clean old build artifacts
mvn clean

# Compile & package (skip tests to avoid interference)
mvn package -DskipTests
```
- **Success Flag**: Output `BUILD SUCCESS` and generate `target/movie-api-1.0.0.jar`

### Step 3: Run Local Service
```bash
# Run with Maven
mvn spring-boot:run

# OR run executable JAR (recommended)
java -jar target/movie-api-1.0.0.jar
```
- **Success Flag**: Console outputs `Started MovieApiApplication in X.X seconds`

### Step 4: Local Verification
#### Verify Service Status
```bash
# Check if port 8080 is occupied
netstat -tulpn | grep 8080

# Test basic connectivity (replace with your IP)
curl http://192.168.43.21:8080/api/movies
```

#### API Verification (Full Test Cases)
| API Endpoint                | Method | Request Body                                                                 | Expected Response                                                                 |
|-----------------------------|--------|------------------------------------------------------------------------------|----------------------------------------------------------------------------------|
| `/api/movies`               | POST   | `{"title":"Inception","releaseYear":2010}`                                   | 201 Created + `{"id":1,"title":"Inception","releaseYear":2010}`                   |
| `/api/movies/1`             | GET    | N/A                                                                          | 200 OK + `{"id":1,"title":"Inception","releaseYear":2010}`                       |
| `/api/movies/1`             | PUT    | `{"title":"Inception: Director's Cut","releaseYear":2010}`                   | 200 OK + Updated movie data                                                      |
| `/api/ratings`              | POST   | `{"score":9,"comment":"Amazing!","username":"zander","movieId":1}`            | 201 Created (no response body)                                                   |
| `/api/ratings/movie/1`      | GET    | N/A                                                                          | 200 OK + `[{"id":1,"score":9,"username":"zander"}]`                              |
| `/api/ratings/1`            | GET    | N/A                                                                          | 200 OK + `{"id":1,"score":9,"username":"zander"}`                                |

#### H2 Database Console Verification
- Access: `http://192.168.43.21:8080/h2-console`
- Configuration:
  - JDBC URL: `jdbc:h2:mem:moviedb`
  - Username: `sa`
  - Password: (empty)
- Verify Data:
  ```sql
  SELECT * FROM movies;   -- Check movie data
  SELECT * FROM ratings;  -- Check rating data
  ```

## 6. Docker Deployment & Verification
### Step 1: Build Docker Image
```bash
# Build image (tag: movie-api:v1)
docker build -t movie-api:v1 .
```
- **Success Flag**: Output `Successfully built <image-id>` and `Successfully tagged movie-api:v1`

### Step 2: Run Docker Container
```bash
# Stop existing container (if any)
docker stop movie-api-container && docker rm movie-api-container

# Run container (map host port 8081 to container port 8080)
docker run -d -p 8081:8080 --name movie-api-container movie-api:v1
```

### Step 3: Docker Verification
#### 1. Check Container Status
```bash
docker ps
# Expected Output: STATUS = Up X seconds, PORTS = 0.0.0.0:8081->8080/tcp
```

#### 2. Check Container Logs
```bash
docker logs movie-api-container
# Expected Output: `Started MovieApiApplication in X.X seconds`
```

#### 3. API Verification (Use Port 8081)
```bash
# Create movie (replace with your IP)
curl -X POST -H "Content-Type: application/json" -d '{"title":"Inception","releaseYear":2010}' http://192.168.43.21:8081/api/movies

# Query movie
curl http://192.168.43.21:8081/api/movies/1
```

#### 4. Stop/Delete Container (Optional)
```bash
# Stop container
docker stop movie-api-container

# Delete container
docker rm movie-api-container

# Delete image
docker rmi movie-api:v1
```

## 7. CI/CD Pipeline Configuration
### GitHub Actions (Example)
Create `.github/workflows/ci-cd.yml` in project root:
```yaml
name: Movie API CI/CD Pipeline
on:
  push:
    branches: [ main ]
  pull_request:
    branches: [ main ]

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - name: Checkout code
        uses: actions/checkout@v4

      - name: Set up JDK 17
        uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'
          cache: maven

      - name: Build with Maven
        run: mvn clean package -DskipTests

      - name: Run tests
        run: mvn test

      - name: Login to Docker Hub
        uses: docker/login-action@v3
        with:
          username: ${{ secrets.DOCKER_HUB_USERNAME }}
          password: ${{ secrets.DOCKER_HUB_TOKEN }}

      - name: Build Docker image
        run: docker build -t ${{ secrets.DOCKER_HUB_USERNAME }}/movie-api:v1 .

      - name: Push Docker image
        run: docker push ${{ secrets.DOCKER_HUB_USERNAME }}/movie-api:v1

  deploy:
    needs: build
    runs-on: ubuntu-latest
    steps:
      - name: Pull Docker image
        run: docker pull ${{ secrets.DOCKER_HUB_USERNAME }}/movie-api:v1

      - name: Run Docker container
        run: docker run -d -p 8080:8080 --name movie-api-container ${{ secrets.DOCKER_HUB_USERNAME }}/movie-api:v1
```

### CI/CD Requirements
1. **Secrets Configuration** (GitHub Repository → Settings → Secrets):
   - `DOCKER_HUB_USERNAME`: Your Docker Hub username
   - `DOCKER_HUB_TOKEN`: Docker Hub access token
2. **Pipeline Workflow**:
   - On push/pull request to `main` branch:
     1. Checkout code
     2. Build & test with Maven
     3. Build & push Docker image to Docker Hub
     4. Deploy container to target server (optional: add SSH step for remote deployment)

## 8. API Reference
### Movie API
| Endpoint         | Method | Description               | Request Body                          | Response Status |
|------------------|--------|---------------------------|---------------------------------------|-----------------|
| `/api/movies`    | GET    | Get all movies            | N/A                                   | 200 OK          |
| `/api/movies/{id}`| GET   | Get movie by ID           | N/A                                   | 200 OK / 500    |
| `/api/movies`    | POST   | Create new movie          | `{"title":"string","releaseYear":int}`| 201 Created     |
| `/api/movies/{id}`| PUT   | Update movie by ID        | `{"title":"string","releaseYear":int}`| 200 OK / 500    |
| `/api/movies/{id}`| DELETE| Delete movie by ID        | N/A                                   | 204 No Content  |

### Rating API
| Endpoint                  | Method | Description               | Request Body                                 | Response Status |
|---------------------------|--------|---------------------------|----------------------------------------------|-----------------|
| `/api/ratings`            | GET    | Get all ratings           | N/A                                          | 200 OK          |
| `/api/ratings/{id}`       | GET    | Get rating by ID          | N/A                                          | 200 OK / 500    |
| `/api/ratings/movie/{movieId}` | GET | Get ratings by movie ID | N/A                                          | 200 OK          |
| `/api/ratings`            | POST   | Create new rating         | `{"score":int,"comment":"string","username":"string","movieId":long}` | 201 Created |
| `/api/ratings/{id}`       | PUT    | Update rating by ID       | `{"score":int,"comment":"string","username":"string","movieId":long}` | 200 OK / 500 |
| `/api/ratings/{id}`       | DELETE | Delete rating by ID       | N/A                                          | 204 No Content  |

## 9. Troubleshooting
### 1. Service Fails to Start
- Check port occupation: `sudo lsof -i :8080`
- Check logs for errors: `cat logs/application.log` (or console output)
- Verify database configuration in `application.properties`

### 2. Docker Container Exits Immediately
- Check logs: `docker logs movie-api-container`
- Ensure JAR file path in `Dockerfile` is correct
- Verify Java version compatibility (use JDK 17 in Dockerfile)

### 3. API Returns Empty Response
- Check if DTO has Getter methods
- Verify entity/DTO mapping in service layer
- Ensure no circular reference (check `@JsonIgnore` annotations)

### 4. CI/CD Pipeline Fails
- Verify Docker Hub credentials (secrets)
- Check Maven build errors in pipeline logs
- Ensure target server has Docker installed and port 8080 is open

## Appendix: Full Command Cheat Sheet
### Local Deployment
```bash
# Clean & build
mvn clean package -DskipTests

# Run
mvn spring-boot:run

# Verify
curl http://192.168.43.21:8080/api/movies
```

### Docker Deployment
```bash
# Build image
docker build -t movie-api:v1 .

# Run container
docker run -d -p 8081:8080 --name movie-api-container movie-api:v1

# Verify
curl http://192.168.43.21:8081/api/movies

# Cleanup
docker stop movie-api-container && docker rm movie-api-container && docker rmi movie-api:v1
```

### CI/CD (GitHub Actions)
- Push code to `main` branch: Pipeline runs automatically
- Check pipeline status: GitHub Repository → Actions tab

---
**Last Updated**: 2025-12-14  
**Contact**: Zander (Student ID: 2023905320)  
**Note**: This project is for educational purposes only. For production use, replace H2 with a persistent database (e.g., MySQL/PostgreSQL) and enable HTTPS.