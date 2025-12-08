# Movie Rating API

A production-ready RESTful API for managing movies and ratings, built with Spring Boot, containerized with Docker, and automated with CI/CD pipelines.

## Table of Contents

- [Project Overview](#project-overview)
- [Features](#features)
- [Prerequisites](#prerequisites)
- [Running Tests Locally](#running-tests-locally)
- [Running with Docker](#running-with-docker)
- [API Endpoints](#api-endpoints)
- [CI/CD Pipeline](#cicd-pipeline)
- [Configuration](#configuration)
- [Project Structure](#project-structure)
- [Assumptions & Decisions](#assumptions--decisions)
- [Bonus Features](#bonus-features)

## Project Overview

This Movie Rating API provides endpoints to:
- Retrieve movies with aggregated rating information
- Add ratings to movies
- Calculate average ratings
- User authentication with JWT tokens
- Interactive API documentation with Swagger

The application is fully containerized, tested, and integrated with a CI/CD pipeline for automated testing and deployment.

## Features

- **RESTful API**: Clean REST endpoints for movies and ratings
- **JWT Authentication**: Secure API endpoints with token-based authentication
- **React Frontend**: Modern, responsive web interface for interacting with the API
- **Database Migrations**: Flyway for version-controlled database schema
- **API Documentation**: Swagger/OpenAPI integration for interactive API exploration
- **Test Coverage**: Comprehensive JUnit tests with JaCoCo coverage reports
- **Docker Support**: Multi-container deployment with Docker Compose
- **CI/CD Pipeline**: Automated testing and building with Gitea Actions

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- Docker and Docker Compose
- PostgreSQL 15+ (when running with Docker)

## Running Tests Locally

To run all JUnit tests:

```bash
cd movie-api
mvn test
```

Expected output:
```
[INFO] Tests run: 15, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
```

Tests use H2 in-memory database and run independently. Test coverage report is generated in `target/site/jacoco/index.html`.

## Running with Docker

### Step 1: Configure Environment Variables

```bash
cd movie-api
cp .env.example .env
# Edit .env with your database credentials
```

**Important**: Change the `DB_PASSWORD` and `JWT_SECRET` in `.env` file. Never commit `.env` to version control.

### Step 2: Start Services

```bash
docker compose up --build
```

This will:
1. Build the Spring Boot application Docker image
2. Build the React frontend Docker image
3. Start PostgreSQL database container
4. Run Flyway migrations to create database schema
5. Start the API application container
6. Start the frontend application container

### Step 3: Verify Application

- Frontend is accessible at: `http://localhost:3000`
- API is accessible at: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- API Docs: `http://localhost:8080/v3/api-docs`

### Step 4: Test API

```bash
# Get all movies
curl http://localhost:8080/api/movies

# Register a user
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"password123","email":"test@example.com"}'

# Login and get JWT token
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"password123"}'

# Use token to access protected endpoints
curl http://localhost:8080/api/movies \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### Data Persistence

Database data persists in Docker volume `postgres-data`. To reset:

```bash
docker compose down -v  # Removes volumes
docker compose up --build
```

## API Endpoints

### Authentication Endpoints

- `POST /api/auth/register` - Register a new user
- `POST /api/auth/login` - Login and receive JWT token

### Movie Endpoints (Protected)

- `GET /api/movies` - Get all movies with ratings
- `GET /api/movies/{id}` - Get movie by ID
- `GET /api/movies/{id}/average` - Get average rating for a movie

### Rating Endpoints (Protected)

- `POST /api/ratings` - Add a new rating
- `GET /api/ratings/movie/{movieId}` - Get all ratings for a movie

**Note**: All movie and rating endpoints require JWT authentication. Include token in `Authorization: Bearer <token>` header.

## Frontend Application

The React frontend provides a user-friendly interface for interacting with the Movie Rating API.

### Features

- **User Authentication**: Register and login with JWT token management
- **Movie Browsing**: View all movies with ratings in a responsive grid layout
- **Movie Details**: View detailed information about each movie
- **Rating System**: Add ratings (1-5 stars) with optional comments
- **Rating Display**: View all ratings for each movie with user information

### Running Frontend Locally (Development)

To run the frontend in development mode:

```bash
cd movie-api/frontend
npm install
npm run dev
```

The frontend will be available at `http://localhost:5173` (Vite default port).

**Note**: For local development, the frontend connects to `http://localhost:8080/api`. Make sure the backend API is running.

### Frontend Configuration

The frontend uses environment variables for API configuration:

- `VITE_API_URL`: API base URL (default: `http://localhost:8080/api`)
- In Docker, the frontend automatically connects to the API container via `http://app:8080/api`

### Frontend Project Structure

```
frontend/
├── src/
│   ├── components/        # React components
│   │   ├── Login.jsx
│   │   ├── Register.jsx
│   │   ├── MovieList.jsx
│   │   ├── MovieCard.jsx
│   │   ├── MovieDetail.jsx
│   │   ├── RatingForm.jsx
│   │   ├── RatingList.jsx
│   │   └── Navbar.jsx
│   ├── services/          # API service layer
│   │   └── api.js
│   ├── context/           # React context
│   │   └── AuthContext.jsx
│   ├── App.jsx            # Main app component
│   └── main.jsx           # Entry point
├── Dockerfile             # Multi-stage build
├── nginx.conf             # Nginx configuration
└── package.json           # Dependencies
```

### Frontend Technologies

- **React 19**: Modern UI library
- **Vite**: Fast build tool and dev server
- **React Router**: Client-side routing
- **Axios**: HTTP client for API calls
- **Tailwind CSS**: Utility-first CSS framework
- **Nginx**: Production web server (Docker)

## CI/CD Pipeline

The Gitea Actions workflow (`.gitea/workflows/2023900907.yaml`) runs automatically on every push to branch `2023900907`.

### Pipeline Stages

1. **Build Stage**: Compiles Java code with Maven
   ```bash
   mvn clean compile
   ```

2. **Test Stage**: Runs all JUnit tests
   ```bash
   mvn test
   ```

3. **Coverage Stage**: Generates JaCoCo test coverage report
   ```bash
   mvn jacoco:report
   ```

4. **Package Stage**: Builds Docker image
   ```bash
   docker build -t movie-api:latest .
   ```

### Pipeline Triggers

- Triggers on push to branch `2023900907`
- Only runs when files in `movie-api/**` change
- Fails if any stage fails (ensures code quality)

## Configuration

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `DB_HOST` | Database hostname | `db` |
| `DB_PORT` | Database port | `5432` |
| `DB_NAME` | Database name | `moviedb` |
| `DB_USER` | Database username | `movieuser` |
| `DB_PASSWORD` | Database password | (required) |
| `JWT_SECRET` | JWT signing key | (required, min 256 bits) |

### Application Profiles

- **Default**: Uses H2 in-memory database (development)
- **prod**: Uses PostgreSQL with Flyway migrations (production)

Set profile with: `SPRING_PROFILES_ACTIVE=prod`

## Project Structure

```
movie-api/
├── src/
│   ├── main/
│   │   ├── java/com/movies/
│   │   │   ├── controller/     # REST controllers
│   │   │   ├── service/         # Business logic
│   │   │   ├── repository/      # Data access
│   │   │   ├── model/           # Entity classes
│   │   │   ├── dto/             # Data transfer objects
│   │   │   ├── exception/       # Exception handling
│   │   │   └── security/        # JWT authentication
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── application-prod.properties
│   │       └── db/migration/    # Flyway migrations
│   └── test/
│       └── java/com/movies/     # JUnit tests
├── frontend/                    # React frontend application
│   ├── src/
│   ├── Dockerfile
│   ├── nginx.conf
│   └── package.json
├── Dockerfile                    # Multi-stage build
├── docker-compose.yml           # Container orchestration
├── .env.example                 # Environment template
├── .gitignore                   # Git ignore rules
├── pom.xml                      # Maven dependencies
└── README.md                    # This file
```

## Assumptions & Decisions

### Why PostgreSQL over MySQL?

- PostgreSQL offers better JSON support and advanced features
- Strong community support and active development
- Better performance for complex queries
- Native support for array types and full-text search

### Why Multi-stage Docker Build?

- Reduces final image size (excludes Maven and build tools)
- Faster container startup (smaller image)
- Better security (fewer dependencies in runtime image)
- Industry best practice for production deployments

### Test Strategy Choices

- **H2 for Tests**: Fast, in-memory database for unit tests
- **PostgreSQL for Production**: Real database for integration testing
- **MockMvc for Integration Tests**: Tests HTTP layer without starting full server
- **JaCoCo for Coverage**: Industry-standard coverage tool

### Security Decisions

- **JWT over Session**: Stateless authentication, scalable
- **BCrypt for Passwords**: Industry-standard hashing algorithm
- **Environment Variables**: No hardcoded secrets in code
- **Protected Endpoints**: All movie/rating operations require authentication

## Bonus Features

### 1. JWT Authentication

- User registration and login endpoints
- JWT token generation and validation
- Protected API endpoints
- Token-based stateless authentication

### 2. API Documentation (Swagger/OpenAPI)

- Interactive API documentation at `/swagger-ui.html`
- OpenAPI 3.0 specification
- Try-it-out functionality
- Schema documentation

### 3. Database Migrations (Flyway)

- Version-controlled database schema
- Automatic migration on application startup
- SQL-based migrations in `src/main/resources/db/migration/`
- Baseline support for existing databases

### 4. Test Coverage Report (JaCoCo)

- Automatic coverage report generation
- HTML reports in `target/site/jacoco/index.html`
- Integrated into CI/CD pipeline
- Coverage metrics for all classes

### 5. React Frontend Application

- Modern, responsive user interface built with React
- User authentication with JWT token management
- Movie browsing and rating functionality
- Containerized with Docker and Nginx
- Clean component architecture with separated concerns
- Tailwind CSS for modern, responsive styling

## Troubleshooting

### Database Connection Issues

```bash
# Check database container logs
docker compose logs db

# Verify database is healthy
docker compose ps
```

### Application Won't Start

```bash
# Check application logs
docker compose logs app

# Verify environment variables
docker compose config
```

### Tests Failing

```bash
# Run tests with verbose output
mvn test -X

# Check test coverage report
open target/site/jacoco/index.html
```

### Frontend Issues

```bash
# Check frontend container logs
docker compose logs frontend

# Rebuild frontend container
docker compose up --build frontend

# Run frontend locally for debugging
cd frontend
npm install
npm run dev
```

### API Connection Issues

If the frontend cannot connect to the API:

1. Verify the API container is running: `docker compose ps`
2. Check API logs: `docker compose logs app`
3. Verify network connectivity: Frontend uses `http://app:8080/api` in Docker
4. For local development, ensure API is running on `http://localhost:8080`

## License

This project is part of a System Administration course assignment.

## Author

Student ID: 2023900907

# Test trigger
