# Movie Rating API

A production-ready RESTful API for movie ratings built with Spring Boot, with a Vue.js frontend.

## 📋 Overview

This project is a complete Movie Rating application that includes:

- **RESTful API** for movies and ratings management
- **Vue.js Frontend** for user interaction
- **JWT authentication** for secure API access
- **Docker containerization** with PostgreSQL database
- **CI/CD pipeline** using Gitea Actions
- **API documentation** with Swagger/OpenAPI
- **Database migrations** with Flyway
- **Test coverage reports** with JaCoCo

## 🚀 Quick Start

### Prerequisites

- Java 17+
- Maven 3.6+
- Docker & Docker Compose
- Node.js 18+ (for frontend development)

### Run Tests Locally

```bash
cd movies-api
mvn test
```

This will:
- Run all unit and integration tests
- Generate JaCoCo coverage report at `target/site/jacoco/index.html`

### Start Application with Docker

1. **Create environment file:**

```bash
cp .env.example .env
```

2. **Edit `.env` with your values:**

```env
DB_HOST=db
DB_PORT=5432
DB_NAME=moviedb
DB_USER=movieuser
DB_PASSWORD=your_secure_password
JWT_SECRET=your_jwt_secret_key_at_least_32_characters_long
```

3. **Start all services:**

```bash
docker compose up --build
```

4. **Access the application:**
   - **Frontend**: http://localhost:3000
   - **API**: http://localhost:8080
   - **Swagger UI**: http://localhost:8080/swagger-ui.html
   - **API Docs**: http://localhost:8080/api-docs

## 🎨 Frontend Application

The Vue.js frontend provides a modern, responsive user interface for:

- Browsing all movies
- Viewing movie details and ratings
- User registration and login
- Adding ratings (requires authentication)

### Frontend Development

```bash
cd movies-api/frontend
npm install
npm run dev
```

Development server runs at http://localhost:3000

### Frontend Build

```bash
npm run build
```

Production files are generated in `dist/` folder.

## 🔧 Backend Development Setup

For local development without Docker:

```bash
cd movies-api
mvn spring-boot:run
```

This uses H2 in-memory database. Access H2 console at http://localhost:8080/h2-console.

## 📚 API Endpoints

### Authentication

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/api/auth/register` | Register new user | No |
| POST | `/api/auth/login` | Login and get JWT token | No |

### Movies

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/api/movies` | Get all movies | No |
| GET | `/api/movies/{id}` | Get movie by ID | No |
| GET | `/api/movies/{id}/average` | Get average rating | No |

### Ratings

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/api/ratings/movie/{movieId}` | Get ratings for movie | No |
| POST | `/api/ratings` | Add new rating | **Yes** |

## 🔐 Authentication

This API uses JWT (JSON Web Token) for authentication.

### Register a new user:

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"password123","email":"test@example.com"}'
```

### Login:

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"password123"}'
```

### Use token for protected endpoints:

```bash
curl -X POST http://localhost:8080/api/ratings \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{"movieId":1,"userName":"testuser","stars":5,"comment":"Great movie!"}'
```

## 🔄 CI/CD Pipeline

The Gitea Actions pipeline runs on every push with three stages:

```
┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│    Build    │───▶│    Test     │───▶│   Package   │
│  (compile)  │    │ (mvn test)  │    │(docker build)│
└─────────────┘    └─────────────┘    └─────────────┘
```

### Stage 1: Build
- Compiles the Java source code
- Downloads dependencies

### Stage 2: Test
- Runs all JUnit tests
- Generates JaCoCo coverage report

### Stage 3: Package
- Builds the JAR file
- Builds Docker image with tags:
  - `movie-api:latest`
  - `movie-api:{commit-sha}`

## 🏗️ Project Structure

```
movies-api/
├── src/
│   ├── main/
│   │   ├── java/com/movies/movies/
│   │   │   ├── config/         # Configuration classes
│   │   │   ├── controller/     # REST controllers
│   │   │   ├── dto/            # Data Transfer Objects
│   │   │   ├── exception/      # Exception handling
│   │   │   ├── model/          # JPA entities
│   │   │   ├── repository/     # Spring Data repositories
│   │   │   ├── security/       # JWT & Security config
│   │   │   └── service/        # Business logic
│   │   └── resources/
│   │       ├── application.properties      # Dev config
│   │       ├── application-prod.properties # Prod config
│   │       └── db/migration/               # Flyway migrations
│   └── test/
│       └── java/com/movies/movies/
│           ├── controller/     # Integration tests
│           └── service/        # Unit tests
├── frontend/                   # Vue.js frontend application
│   ├── src/
│   │   ├── components/        # Reusable Vue components
│   │   ├── views/             # Page components
│   │   ├── services/          # API service layer
│   │   ├── App.vue            # Root component
│   │   └── main.js            # Application entry
│   ├── Dockerfile
│   ├── nginx.conf
│   └── package.json
├── Dockerfile
├── docker-compose.yml
├── .env.example
├── pom.xml
└── README.md
```

## 📊 Technologies Used

### Backend
| Technology | Purpose |
|------------|---------|
| Spring Boot 3.5 | Application framework |
| Spring Security | Authentication & authorization |
| Spring Data JPA | Database access |
| PostgreSQL | Production database |
| H2 Database | Development/testing database |
| JWT (jjwt) | Token-based authentication |
| Flyway | Database migrations |
| JaCoCo | Test coverage reporting |
| Swagger/OpenAPI | API documentation |

### Frontend
| Technology | Purpose |
|------------|---------|
| Vue.js 3 | Frontend framework |
| Vue Router | Client-side routing |
| Axios | HTTP client |
| Vite | Build tool |
| Nginx | Production web server |

### DevOps
| Technology | Purpose |
|------------|---------|
| Docker | Containerization |
| Docker Compose | Multi-container orchestration |
| Gitea Actions | CI/CD pipeline |
| Maven | Backend build tool |

## 🎯 Design Decisions

1. **Multi-profile configuration**: Separate configs for dev (H2) and prod (PostgreSQL)
2. **Flyway migrations**: Database schema versioning for production
3. **JWT stateless auth**: Scalable authentication without server-side sessions
4. **Multi-stage Docker build**: Smaller production images
5. **Comprehensive testing**: Unit tests with mocks + integration tests with real context
6. **Component-based frontend**: Modular Vue.js architecture for maintainability
7. **Nginx reverse proxy**: Frontend serves as gateway, proxying API requests

## 🔒 Security Features

- Password encryption with BCrypt
- JWT token expiration (24 hours default)
- CORS configuration
- Protected endpoints require authentication
- Input validation on all endpoints

## 📝 License

This project is created for educational purposes as part of the System Administration course final exam.

---

**Student ID:** 2023903991  
**Course:** System Administration & DevOps  
**Deadline:** Sunday December 14, 2024


