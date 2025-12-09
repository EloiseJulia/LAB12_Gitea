# Movie Rating API

A production-ready Movie Rating API built with Spring Boot, containerized with Docker, automated with CI/CD pipeline, and featuring JWT authentication.

## ✨ Bonus Features Implemented

| Feature | Status |
|---------|--------|
| JWT Authentication | ✅ Login/Register endpoints, protected routes |
| Swagger/OpenAPI | ✅ Interactive API documentation |
| JaCoCo Coverage | ✅ Test coverage reports |
| Flyway Migration | ✅ Database schema versioning |
| Vue.js Frontend | ✅ SPA with dark theme |

## 📋 Requirements

- Docker & Docker Compose
- (Optional) Java 21 + Maven 3.9+ for local development

## 🚀 Quick Start with Docker

```bash
# Start all services (API + Database + Frontend)
docker compose up --build

# Access:
# - Frontend: http://localhost:3000
# - API: http://localhost:8080
# - Swagger UI: http://localhost:8080/swagger-ui.html
```

## 🔐 JWT Authentication

### Register a new user
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username": "testuser", "password": "password123"}'
```

### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "testuser", "password": "password123"}'
```

### Use token for protected routes
```bash
curl -X POST http://localhost:8080/api/ratings \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{"movieId": 1, "userName": "John", "stars": 5, "comment": "Great!"}'
```

## 📡 API Endpoints

### Public Endpoints
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | Login, get JWT |
| GET | `/api/movies` | Get all movies |
| GET | `/api/movies/{id}` | Get movie by ID |
| GET | `/api/movies/{id}/average` | Get average rating |
| GET | `/api/ratings/movie/{id}` | Get ratings for movie |

### Protected Endpoints (Require JWT)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/ratings` | Add a new rating 🔒 |

## 📚 API Documentation

Access Swagger UI at: http://localhost:8080/swagger-ui.html

## 🧪 Running Tests

```bash
# With Docker
docker run --rm -v $(pwd):/app -w /app maven:3.9-eclipse-temurin-21 mvn test

# With JaCoCo coverage report
docker run --rm -v $(pwd):/app -w /app maven:3.9-eclipse-temurin-21 mvn test jacoco:report

# Coverage report at: target/site/jacoco/index.html
```

## 🎨 Frontend

The Vue.js frontend runs in its own container at http://localhost:3000

Features:
- Movie list with ratings
- Login/Register forms
- Add ratings (requires login)
- Dark theme with modern UI

### Frontend Structure
```
frontend/
├── src/
│   ├── components/
│   │   └── MovieCard.vue
│   ├── services/
│   │   └── api.js
│   ├── views/
│   │   ├── MovieList.vue
│   │   └── Login.vue
│   ├── App.vue
│   ├── main.js
│   └── style.css
├── Dockerfile
├── nginx.conf
└── package.json
```

## 📁 Project Structure

```
movie-api/
├── src/main/java/com/movies/
│   ├── controller/     # REST controllers
│   ├── config/         # OpenAPI config
│   ├── dto/            # DTOs
│   ├── exception/      # Exception handling
│   ├── model/          # JPA entities
│   ├── repository/     # Data access
│   ├── security/       # JWT auth
│   └── service/        # Business logic
├── src/main/resources/
│   ├── db/migration/   # Flyway SQL files
│   ├── application.properties
│   └── application-prod.properties
├── frontend/           # Vue.js app
├── Dockerfile
├── docker-compose.yml
└── pom.xml
```

## 🔄 CI/CD Pipeline

Gitea Actions workflow runs on push to `2023901701` branch:

1. **Build** - Compile project
2. **Test** - Run JUnit tests with coverage
3. **Package** - Build Docker image

## 👤 Author

Student ID: 2023901701
