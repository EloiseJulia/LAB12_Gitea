#  :movie_camera:  Movie Rating API

##  :muscle: Student Information

- Name: Katie

- Student ID: 2023905318

- Submission Date: 2025.12.14

A scalable, containerized backend service developed with Spring Boot, dedicated to movie metadata management and user-generated rating/review processing. The system integrates end-to-end security mechanisms and automated CI/CD workflows to ensure stable deployment across environments.

##  :incoming_envelope:  Project Overview

This project serves as a high-performance backend foundation for movie database applications, focusing on secure and efficient handling of movie data storage, user rating submission, and data aggregation. Unlike generic data management systems, it is tailored to the specific needs of film-related platforms, emphasizing data integrity for user reviews and real-time calculation of movie rating metrics.

Core capabilities include:

- Retrieval of movie catalogs with real-time aggregated rating statistics (average score, review count, etc.)

- User-submitted numerical ratings (1-5 stars) and text reviews with timestamp tracking

- Stateless user authentication and authorization via JWT (JSON Web Token) mechanism

- Auto-generated interactive API documentation (OpenAPI standard) for developer-friendly integration

The application adopts a cloud-native design philosophy, utilizing Docker for environment consistency and Gitea Actions for automated testing, building, and deployment, ensuring high availability and easy scalability.

##  :beer: Core Feature Set

The API is designed with production-grade standards, featuring the following key characteristics:

- **RESTful API Design**: Follows resource-oriented principles with consistent endpoint naming conventions and HTTP method usage (GET for retrieval, POST for creation, etc.)

- **Interactive API Docs**: Integrates Swagger UI to provide visual endpoint exploration, request parameter validation, and one-click API testing

- **Container-Optimized Architecture**: Implements multi-stage Docker builds to minimize image size, separating build dependencies (JDK, Maven) from runtime environments (JRE)

- **Automated DevOps Pipeline**: Leverages Gitea Actions to automate unit/integration testing, Docker image building, and environment deployment, reducing manual intervention

## :snowboarder:  Technology Stack & Dependencies

The project is constructed using industry-standard technologies to balance performance, maintainability, and security:

- Backend Framework: Java 17, Spring Boot 3.2 (Spring Web, Spring Security, Spring Data JPA)

- Build Automation: Apache Maven 3.8+

- Database Solutions: PostgreSQL 15 (production environment, for persistent data storage), H2 Database (testing environment, in-memory for fast test execution)

- Containerization: Docker 24+, Docker Compose 2.20+ (for multi-container orchestration)

- Auxiliary Tools: Flyway (database schema migration), JWT (authentication), JaCoCo (test coverage), Swagger/OpenAPI 3.0 (API documentation)

##  :heartpulse: Deployment & Setup Guide

### Prerequisites Check

Ensure the following tools are installed and configured before setup:

- Java Development Kit (JDK): Version 17 or later (for local development and testing)

- Apache Maven: Version 3.8 or later (for building the project)

- Docker Engine & Docker Compose: Latest stable versions (for containerized deployment)

- Git: For version control and CI/CD pipeline integration

### Local Testing Execution

To run unit and integration tests locally (using H2 in-memory database):
```bash
cd movie-api
mvn test 
```
Upon successful execution
```
[INFO] Tests run: 14, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
```

### Containerized Deployment (Recommended)

The recommended deployment approach uses Docker Compose to orchestrate the complete stack (PostgreSQL database, backend API, and frontend application):

#### Step 1: Environment Configuration
```bash
cd movie-api

cp .env.example .env
```
#### Step 2: Start the Service Stack
```bash
docker compose up -d --build
```
#### Step 3: Service Validation

| Service Name | Access URL | Description |
| :--- | :--- | :--- |
| React Frontend | http://localhost:3000 | User-facing interface for browsing movies and submitting reviews |
| Backend API | http://localhost:8080 | Root endpoint for all API requests |
| Swagger UI | http://localhost:8080/swagger-ui/index.html | Interactive API documentation and testing interface |

##  :fist: Data Persistence & Reset
```bash
docker compose down -v
```

##  :v: API Usage Guide & Workflow

### Step 1: User Registration

First, register a new user account to gain access to the system:
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"film_lover","password":"StrongPass@2025","email":"lover@filmexample.com"}'
``` 


### Step 2: Obtain JWT Authentication Token

Authenticate with the registered credentials to get a JWT token:
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"film_lover","password":"StrongPass@2025"}'
```).

### Step 3: Access Protected API Resources

Use the obtained JWT token to access protected endpoints (e.g., list all movies):
```bash
# Replace <YOUR_ACCESS_TOKEN> with the actual token from Step 2
curl http://localhost:8080/api/movies \
  -H "Authorization: Bearer <YOUR_ACCESS_TOKEN>"
```

### Key API Endpoints Summary

1. Public Routes:
* POST /api/auth/register: Create a new user account.
* POST /api/auth/login: Authenticate credentials and retrieve a token.
2. Protected Routes (Requires Token):
* GET /api/movies: Retrieve a list of all movies and their aggregate ratings.
* GET /api/movies/{id}: Fetch detailed information for a specific movie.
* POST /api/ratings: Submit a new rating for a movie.
* GET /api/ratings/movie/{movieId}: List all individual ratings for a given movie


## :dolphin:  System Configuration

### Environment Variables

The application relies on environment variables for critical configurations (database connection, security settings, etc.). The following variables are required or optional:

| Variable Name | Purpose | Default Value | Required |
| :--- | :--- | :--- | :--- |
| DB_HOST | PostgreSQL database server hostname | db | No |
| DB_PORT | PostgreSQL database connection port | 5432 | No |
| DB_NAME | Name of the target database | film_rating_db | No |
| DB_USER | Database user account | film_user | No |
| DB_PASSWORD | Password for the database user | - | Yes |
| JWT_SECRET | Secret key for JWT token signing | - | Yes |
| JWT_EXPIRATION | JWT token expiration time (in milliseconds) | 86400000 (24 hours) | No |

##  :ribbon: Architecture Design & Project Structure

### Project Directory Structure
movie-api/

├── src/

│   ├── main/java/com/movies/

│   │   ├── controller/  
│   │   ├── service/     
│   │   ├── repository/  
│   │   ├── model/       
│   │   └── dto/         
│   └── test/java/com/movies/

|    |     ├── controller/ 

│    |     └── service/     
├── Dockerfile          
├── docker-compose.yml  
└── pom.xml             
### Key Design Decisions & Rationale

- **PostgreSQL Selection**: Chosen for its robust support for complex queries (critical for rating aggregation), transactional integrity, and scalability. It outperforms lighter databases like SQLite for production-grade movie platforms with large user review volumes.

- **Multi-Stage Docker Build**: Implemented to reduce the final Docker image size by excluding build tools (Maven, JDK) from the runtime image. This improves deployment speed and enhances security by minimizing the attack surface.


- **JWT Authentication**: Adopted for stateless authentication, which simplifies scaling the application across multiple servers (no need for shared session storage). BCrypt password hashing is used to securely store user passwords.

## :mortar_board:  Extended Features & Value-Added Capabilities

- **Database Schema Migration with Flyway**: Automatically applies SQL migration scripts on application startup, ensuring consistent database schemas across development, testing, and production environments. This eliminates manual schema updates and reduces deployment errors.

- **Global Exception Handling**: Implements a centralized exception handler to return consistent, user-friendly error responses (with HTTP status codes and error messages) for all API endpoints.

- **Request Validation**: Uses Spring Validation to validate request parameters (e.g., ensuring rating scores are between 1-5, required fields are present) before processing, improving data quality.

- **Test Coverage Reporting**: Integrates JaCoCo to generate detailed test coverage reports, helping identify untested code paths and ensuring comprehensive test coverage.

##  :love_letter: Troubleshooting & Common Issues

### 1. Container Startup Failures or Database Connection Errors

Possible Causes: Incorrect environment variables, database container not ready, or port conflicts.

Solutions:

- Check service logs: `docker compose logs app` (for API) or `docker compose logs db` (for database).

- Verify `.env` file: Ensure DB_PASSWORD and other required variables are set correctly.

- Check container status: `docker compose ps` (ensure the database container is in "healthy" state).

- Resolve port conflicts: If ports 8080 (API) or 3000 (frontend) are in use, modify the `ports` section in `docker-compose.yml`.

### 2. Local Test Failures

Possible Causes: Missing JDK 17, incorrect Maven configuration, or untested code paths.

Solutions:

- Run tests with verbose logging: `mvn test -X` to identify specific failure points.

- Check Java version: `java -version` (ensure it's 17 or later).

- Review JaCoCo report: Identify untested code paths that may contain bugs.
