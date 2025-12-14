# Movie Rating API - Production Ready

## 📋 Project Overview
This is a production-ready Movie Rating REST API built with **Spring Boot 3.x**, **Java 21**, and **PostgreSQL**. The application includes a complete CI/CD pipeline, containerized deployment, and comprehensive testing.

**Author:** Peggy  
**Student ID:** 2023903694  
**Course:** System Administration & DevOps  
**Exam Submission:** December 14, 2025  

## 🚀 Quick Start

### Prerequisites
- Java 21 JDK
- Maven 3.9+
- Docker & Docker Compose
- PostgreSQL (optional for local development)

### Local Development

```bash
# 1. Navigate to the directory
cd lab12_-gitea/movie-api

# 2. Run tests
mvn test

# 3. Start the application (with H2 in-memory database)
mvn spring-boot:run
```

### Docker Deployment

```bash
# 1. Copy environment variable template
cp .env.example .env
# Edit .env file with your database credentials

# 2. Start all services
docker-compose up --build

# 3. Access the application
# API: http://localhost:8080/api/movies
# Health Check: http://localhost:8080/actuator/health
# Swagger UI: http://localhost:8080/swagger-ui.html
```

## 📊 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/movies` | Get all movies with average ratings |
| GET | `/api/movies/{id}` | Get movie details by ID |
| POST | `/api/ratings` | Add a rating to a movie |
| GET | `/api/ratings/movie/{movieId}` | Get all ratings for a movie |
| GET | `/api/movies/{id}/average` | Get average rating for a movie |

### Example Requests

```bash
# Get all movies
curl http://localhost:8080/api/movies

# Get movie by ID
curl http://localhost:8080/api/movies/1

# Add a rating
curl -X POST http://localhost:8080/api/ratings \
  -H "Content-Type: application/json" \
  -d '{"movieId": 1, "userName": "John", "stars": 5, "comment": "Excellent!"}'
```

## 🐳 Docker Configuration

### Services
- **app**: Spring Boot application (port 8080)
- **db**: PostgreSQL 15 database (port 5432)

### Data Persistence
Database data is stored in Docker volume `postgres-data`.



## 🔧 CI/CD Pipeline

The project includes a complete Gitea Actions CI/CD pipeline with three stages:

### Pipeline Stages
1. **Build Stage**: Compile the project with Maven
2. **Test Stage**: Run all JUnit tests
3. **Package Stage**: Build Docker image

### Workflow File
- Location: `.gitea/workflows/2023903694.yaml`
- Triggers on push to the student branch (2023903694)
- Runs on Ubuntu latest with Java 21 and Docker

### Key Features
- ✅ Automatic testing on every push
- ✅ Docker image validation
- ✅ Clear separation of stages
- ✅ Proper error handling (pipeline fails if tests fail)

## 🧪 Testing

### Test Coverage Requirements
- **MovieService**: At least 3 unit tests
- **RatingService**: At least 3 unit tests  
- **MovieController**: At least 2 integration tests
- **Exception Cases**: At least 2 error scenario tests

### Test Environment
- Uses H2 in-memory database for tests
- `@SpringBootTest` for integration tests
- `@MockBean` for unit tests where appropriate
- All tests are independent and pass with `mvn test`

### Running Tests
```bash
# Run all tests
mvn test
```

## 📁 Project Structure

```
movie-api/
├── src/
│   ├── main/java/com/movies/
│   │   ├── controller/     # REST controllers
│   │   ├── service/        # Business logic
│   │   ├── repository/     # Data access layer
│   │   ├── model/          # JPA entities
│   │   ├── dto/            # Data Transfer Objects
│   │   ├── exception/      # Custom exceptions
│   │   └── config/         # Configuration classes
│   └── test/java/com/movies/
│       ├── service/        # Service unit tests
│       ├── controller/     # Controller integration tests
│       └── repository/     # Repository tests
├── src/main/resources/
│   ├── application.properties      # Development config (H2)
│   └── application-prod.properties # Production config (PostgreSQL)
├── Dockerfile              # Multi-stage build
├── docker-compose.yml      # App + PostgreSQL services
├── .env.example            # Environment variables template
├── init.sql               # Database initialization
├── pom.xml                # Maven configuration
└── README.md              # This file
```

## 🛠️ Technology Stack

- **Backend**: Spring Boot 3.2.0, Java 21
- **Database**: PostgreSQL 15, H2 (for testing)
- **Build Tool**: Maven
- **Containerization**: Docker, Docker Compose
- **CI/CD**: Gitea Actions
- **API Documentation**: SpringDoc OpenAPI (Swagger)
- **Testing**: JUnit 5, Mockito, Spring Boot Test

## 📝 Configuration Management

### Profiles
- **Development**: Uses H2 in-memory database
- **Production**: Uses PostgreSQL with environment variables

### Security
- No hardcoded credentials in code
- Environment variables for sensitive data
- `.env` file excluded from Git (see `.gitignore`)

## 🎯 Exam Requirements Fulfillment

### Part 1: JUnit Tests (25%)
- ✅ Minimum 8 meaningful tests implemented
- ✅ Service layer tests with mocking
- ✅ Controller integration tests
- ✅ Error scenario tests
- ✅ All tests pass with `mvn test`

### Part 2: Docker Compose (35%)
- ✅ Dockerfile with multi-stage build
- ✅ docker-compose.yml with app + PostgreSQL
- ✅ Environment variables for configuration
- ✅ Volume persistence for database
- ✅ `.env.example` template provided

### Part 3: CI/CD Pipeline (30%)
- ✅ Gitea Actions workflow file
- ✅ Three clear stages (Build → Test → Package)
- ✅ Triggers on push to student branch
- ✅ Docker image builds successfully
- ✅ Pipeline fails when tests fail

### Part 4: Code Quality (10%)
- ✅ Clean code with meaningful names
- ✅ Complete README documentation
- ✅ Proper `.gitignore` configuration
- ✅ Consistent code formatting
- ✅ No commented-out code

## 🔒 Security Considerations

- Database passwords stored in environment variables
- `.env` file excluded from version control
- Input validation on all API endpoints
- SQL injection protection through JPA
- Error handling without stack trace exposure

## 🚢 Deployment

### Production Deployment
1. Set up a server with Docker and Docker Compose
2. Clone the repository
3. Configure `.env` file with production values
4. Run `docker-compose up -d`
5. Configure reverse proxy (nginx/apache) if needed
6. Set up SSL certificates for HTTPS

### Health Monitoring
- Endpoint: `/actuator/health`
- Database connection health check
- Application status monitoring

## 📈 Monitoring & Logging

- Application logs stored in `./logs/movie-api.log`
- Spring Boot Actuator for health and metrics
- Structured logging with timestamps
- Docker container logs accessible via `docker-compose logs`

## 🐛 Troubleshooting

### Common Issues

1. **Port 8080 already in use**
   ```bash
   # Change server port in .env
   SERVER_PORT=8081
   ```

2. **Database connection failed**
   ```bash
   # Check if PostgreSQL container is running
   docker-compose ps
   
   # Check logs
   docker-compose logs db
   ```

3. **Tests failing locally**
   ```bash
   # Clean and rebuild
   mvn clean test
   
   # Run with more details
   mvn test -Dtest=MovieServiceTest -X
   ```

### Debug Commands
```bash
# Check container status
docker-compose ps

# View application logs
docker-compose logs app

# Enter PostgreSQL container
docker-compose exec db psql -U postgres -d moviedb

# Rebuild and restart
docker-compose down && docker-compose up --build
```

## 📄 License

This project is for educational purposes as part of the System Administration & DevOps course final exam.

## 🙏 Acknowledgments

- Spring Boot framework and community
- PostgreSQL development team
- Docker and containerization ecosystem
- Gitea for providing a self-hosted Git service
- Course instructor for guidance and support

---

**Student:** Peggy (2023903694)  
**Submission Date:** December 2025  
**Repository:** https://gitee.com/professor_baptiste/lab12_-gitea/tree/2023903694/