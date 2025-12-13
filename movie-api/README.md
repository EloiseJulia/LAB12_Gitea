Movie Rating API — DevOps Final Exam
Student Name: [John]

Student ID: [2023902040]

Course: System Administration & DevOps

Date: December 2025

📖 Project Overview
This project is a production-ready RESTful API for managing movies and ratings. It is designed to demonstrate a complete DevOps workflow, moving from development to deployment using industry-standard tools.

The application allows users to:

List all movies.

View details of a specific movie (including its average rating).

Add new movies to the database.

Rate existing movies (1-5 stars).

🛠 Tech Stack
Language: Java 21

Framework: Spring Boot 3

Build Tool: Maven

Database:

Development/Test: H2 In-Memory Database (fast, isolated).

Production: PostgreSQL 16 (persistent, robust).

Containerization: Docker & Docker Compose

CI/CD: Gitea Actions

⚙️ Configuration & Setup
Before running the application, you must configure the environment variables for security and database connection.

1. Environment Variables
The project uses a .env file to manage sensitive secrets. Do not commit the actual .env file to Git.

Navigate to the project directory:

Bash

cd movie-api
Create your .env file from the example template:

Bash

cp .env.example .env
(Optional) Edit .env to set your own passwords:

POSTGRES_USER: Database username (default: gitea)

POSTGRES_PASSWORD: Database password (secure password)

POSTGRES_DB: Database name (default: moviedb)

🏃 How to Run the Application
You can run the application in two modes: Local (Development) or Docker (Production).

Option A: Running with Docker (Recommended)
This simulates the production environment with a real PostgreSQL database.

Build and Start Services:

Bash

docker compose up --build
This command will compile the Java code, build the Docker image, and start both the API and PostgreSQL containers.

Verify Running Status: The application will be accessible at http://localhost:8080.

API Health Check: docker compose ps

Stop Services:

Bash

docker compose down
(Note: Data is persisted in the db_data volume even after stopping)

Option B: Running Locally (Development)
This uses the in-memory H2 database.

Run with Maven Wrapper:

Bash

./mvnw spring-boot:run
Access H2 Console (Optional):

URL: http://localhost:8080/h2-console

JDBC URL: jdbc:h2:mem:moviesdb

User: sa

Password: (empty)

🔌 API Documentation
Once the application is running (Local or Docker), you can interact with the API using curl or Postman.

1. Get All Movies
URL: GET /movies

Response: List of movies.

Example:

Bash

curl http://localhost:8080/movies
2. Create a Movie
URL: POST /movies

Body: JSON

Example:

Bash

curl -X POST http://localhost:8080/movies \
     -H "Content-Type: application/json" \
     -d '{"title": "Inception", "director": "Christopher Nolan", "releaseYear": 2010, "genre": "Sci-Fi"}'
3. Add a Rating
URL: POST /ratings

Body: JSON (Stars must be 1-5)

Example:

Bash

curl -X POST http://localhost:8080/ratings \
     -H "Content-Type: application/json" \
     -d '{"movieId": 1, "userName": "JohnDoe", "stars": 5, "comment": "Masterpiece!"}'
🧪 Testing
The project ensures code quality through comprehensive automated tests.

Running Tests
To execute the full test suite (Unit + Integration):

Bash

./mvnw test
Test Scope
Unit Tests: Verify business logic in MovieService and RatingService using Mockito to isolate dependencies.

Integration Tests: Verify REST endpoints in MovieController using @WebMvcTest to ensure HTTP requests/responses handle JSON correctly.

Exception Handling: Verifies that invalid inputs (e.g., negative ratings) or missing resources return the correct HTTP 400/404 status codes.

🚀 CI/CD Pipeline & Submission
The Continuous Integration pipeline is hosted on the local Gitea server.
**Pipeline URL:** [http://localhost:3000/john/movie-api.git]Branch 2023902040
This project includes a Gitea Actions workflow to automate the Build, Test, and Package process.

Workflow Structure
The pipeline is defined in .gitea/workflows/2023902040.yaml and consists of three stages:

Build: Compiles the Java source code to ensure no syntax errors.

Test: Runs mvn test. If tests fail, the pipeline stops.

Package: Builds the Docker image to ensure the application is container-ready.

📤 How to Trigger the Pipeline (Submission Guide)
To submit your work and trigger the CI/CD pipeline on the Gitea server:

Switch to your Branch: Ensure you are working on the branch named after your Student ID.

Bash

git checkout 2023902040
Commit Your Changes: Stage and commit your latest work.

Bash

git add .
git commit -m "feat: Final submission for Movie API exam"
Push to Gitea: Push your code to the configured Gitea remote repository. (Assuming your remote is named gitea or origin pointing to the exam server)

Bash

git push origin <2023902040>
Verify Pipeline:

Log in to the Gitea Web UI.

Navigate to the repository and click the Actions tab.

You should see a new workflow run triggered by your push. Verify that all steps (Build, Test, Package) turn Green (Success).

💡 Design Decisions
Multi-Stage Docker Build: The Dockerfile uses a multi-stage process. It builds the JAR file using a Maven image (Stage 1) and then copies only the JAR to a lightweight JRE Alpine image (Stage 2). This reduces the final image size and improves security.

Database Health Check: The docker-compose.yml includes a healthcheck for PostgreSQL. The API service waits (depends_on: service_healthy) until the database is fully ready to accept connections, preventing startup crashes.

Separation of Concerns:

Secrets: Managed via .env (not hardcoded).

Configuration: application.properties for Dev (H2), application-prod.properties for Prod (Postgres).