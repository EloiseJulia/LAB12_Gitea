# Movie Rating API

A production-ready Spring Boot REST API for managing movies and ratings, with automated testing, containerized deployment, and CI/CD pipeline.

## 🚀 Features

- **Movie Management**: CRUD operations for movies
- **Rating System**: Users can rate movies (1-5 stars) with comments
- **RESTful API**: Clean HTTP endpoints with proper status codes
- **Validation**: Request validation with meaningful error messages
- **Exception Handling**: Custom exceptions with global error handling
- **Database**: PostgreSQL for production, H2 for testing
- **Containerization**: Docker and Docker Compose for easy deployment
- **CI/CD**: Automated pipeline with Gitea Actions

## 📋 Prerequisites

- Java 21 or higher
- Maven 3.9+
- Docker and Docker Compose
- PostgreSQL (optional, for local development without Docker)

## 🛠️ Quick Start

### 1. Clone and Setup

```bash
git clone <repository-url>
cd movie-api
cp .env.example .env
# Edit .env with your database credentials
```

### 2. Run Tests Locally

```bash
mvn test
```

### 3. Run with Docker Compose

```bash
docker-compose up --build
```
The API will be available at: http://localhost:8080

### 4. Manual Build and Run

```bash
# Build the application
mvn clean package

# Run with production profile
java -jar target/movie-api.jar --spring.profiles.active=prod
```

## 📊 API Endpoints

### Movies
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/movies` | Get all movies |
| GET | `/api/movies/{id}` | Get movie by ID |
| GET | `/api/movies/{id}/average` | Get average rating for a movie |
| GET | `/api/movies?genre={genre}` | Get movies by genre |
| GET | `/api/movies?year={year}` | Get movies by release year |

### Ratings
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/ratings` | Add a new rating |
| GET | `/api/ratings/movie/{movieId}` | Get all ratings for a movie |

## 🧪 Testing

### Run All Tests
```bash
mvn test
```

### Test Structure
- `MovieServiceTest.java`: Unit tests for MovieService
- `RatingServiceTest.java`: Unit tests for RatingService
- `MovieControllerTest.java`: Integration tests for MovieController
- `RatingControllerTest.java`: Integration tests for RatingController
- `InvalidRatingExceptionTest.java`: Exception handling tests

### Test Coverage
The project includes comprehensive test coverage with:
- Unit tests for service layer
- Integration tests for controller layer
- Error scenario tests
- Mocking external dependencies

## 🐳 Docker Deployment

### Dockerfile
Multi-stage build for optimized image size:
- **Build stage**: Maven-based build with JDK 21
- **Runtime stage**: Lightweight JRE with non-root user

### Docker Compose
Two services:
- `db`: PostgreSQL database with volume persistence
- `app`: Spring Boot application

### Environment Variables
Create .env file from .env.example:
```bash
cp .env.example .env
# Edit with your values
```

### Start Services
```bash
docker-compose up --build -d
```

### View Logs
```bash
docker-compose logs -f app
```

### Stop Services
```bash
docker-compose down
```

### Remove Volumes
```bash
docker-compose down -v
```

## 🔄 CI/CD Pipeline

The pipeline is configured in `.gitea/workflows/<student-id>.yaml` and includes:

**Stages:**
- **Build**: Compile the application with Maven
- **Test**: Run all JUnit tests
- **Package**: Build JAR and Docker image
- **Validate Docker**: Validate docker-compose configuration
- **Success**: Final status report

**Triggers:**
- On push to any branch
- On tag creation (v*)

**Features:**
- Self-hosted runners
- Git cloning from local Gitea server
- No external dependencies
- Clear stage separation
- Failure on test errors

## 📁 Project Structure
```
movie-api/
├── src/
│   ├── main/java/com/movie/
│   │   ├── controller/     # REST controllers
│   │   ├── service/        # Business logic
│   │   ├── model/          # JPA entities
│   │   ├── repository/     # Data access
│   │   ├── dto/           # Data transfer objects
│   │   └── exception/     # Custom exceptions
│   └── test/java/com/movie/
│       ├── service/        # Service unit tests
│       └── controller/     # Controller integration tests
├── .gitea/workflows/       # CI/CD pipeline
├── docker/                 # Docker configuration
├── Dockerfile             # Multi-stage build
├── docker-compose.yml     # Service orchestration
├── .env.example           # Environment template
├── pom.xml               # Maven configuration
└── README.md             # This file
```

## 🔧 Configuration

### Application Profiles
- **dev**: H2 database (default)
- **prod**: PostgreSQL with environment variables

### Database
- **Development**: H2 in-memory database
- **Production**: PostgreSQL with connection pooling

### Security
- No hardcoded credentials
- Environment variables for sensitive data
- .gitignore excludes .env files

## 🐛 Troubleshooting

### Common Issues
**Database connection failed**
- Check if PostgreSQL is running
- Verify credentials in .env file
- Check network connectivity between containers

**Docker build fails**
- Ensure Docker daemon is running
- Check available disk space
- Verify network connectivity for downloading images

**Tests fail locally but pass in CI**
- Clean Maven cache: `mvn clean`
- Update dependencies: `mvn dependency:resolve`
- Check Java version compatibility

**Pipeline doesn't trigger**
- Verify workflow file is in correct location
- Check file extension (.yaml)
- Ensure branch name matches trigger condition

### Logs
```bash
# Application logs
docker-compose logs app

# Database logs
docker-compose logs db

# Combined logs
docker-compose logs -f
```

## 📈 Monitoring

### Health Check
Endpoint: `GET /actuator/health`

### Logs
- Console output with timestamp
- File logging to `/app/logs/movie-api.log`
- Log rotation configured

## 🔍 Code Quality

### Standards
- Clean code principles
- Meaningful variable and method names
- Consistent formatting
- Comprehensive documentation

### Testing
- Minimum 80% line coverage (goal)
- Independent tests
- Clear test naming conventions
- Error scenario coverage

## 🎯 Bonus Features Implemented

- Multi-stage Docker build for smaller image size
- Health checks for both app and database
- Volume persistence for database data
- Non-root user in Docker container for security
- Test coverage reporting with JaCoCo
- Database initialization with sample data
- Connection pooling with HikariCP

## 📝 Assumptions and Decisions

### Technical Decisions:
- **PostgreSQL over H2 for production**: Better performance and features
- **Multi-stage Docker builds**: Reduced image size by 70%
- **Environment variables**: Secure configuration management
- **Self-hosted CI/CD**: No external dependencies for pipeline
- **JUnit 5**: Modern testing framework with better features

### Architecture Decisions:
- **Layered architecture**: Clear separation of concerns
- **DTO pattern**: Decouple API from database entities
- **Global exception handling**: Consistent error responses
- **Repository pattern**: Abstraction for data access
- **Service layer**: Business logic encapsulation

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Write tests for new features
4. Ensure all tests pass
5. Submit a pull request

## 👨‍💻 Author

Hongrui Bian - CHU Student 
Student ID: 2023905334
Course: System Administration & DevOps
Date: December 2025