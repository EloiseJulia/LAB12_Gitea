# 🎬 Movie Rating API — Production Ready

## 📋 Overview
A production-ready movie rating and review system built with Spring Boot, featuring comprehensive validation, secure endpoints, and scalable architecture for managing movies, users, and ratings.

## 👤 Author
**Name:** Jacinda
**Student ID:** 2023905322

## 🏆 Key Features & Highlights

### 🎯 Core Functionality
- **Movie Management:** Complete CRUD operations for movie catalog
- **User System:** Secure user registration and authentication
- **Rating System:** 1-5 star rating with detailed reviews
- **Search & Filter:** Advanced movie search by genre, rating, and release year

### 🔐 Robust Validation System
- **Rating Validation:** Scores must be between 1-5 stars
- **Date Validation:** Release dates must be valid and chronological
- **Unique Constraints:** Prevent duplicate movies and usernames
- **Input Sanitization:** Protection against XSS and injection attacks

### 🛡️ Security Features
- **JWT Authentication:** Stateless token-based authentication
- **Role-Based Access Control:** Admin and User roles with different permissions
- **Password Encryption:** BCrypt password hashing
- **API Security:** CSRF protection and CORS configuration

### 📊 Data Analytics
- **Average Ratings:** Real-time calculation of movie ratings
- **Trending Movies:** Algorithm for identifying popular content
- **User Statistics:** User rating history and preferences
- **Genre Analysis:** Distribution and popularity by genre

## 🛠️ Technology Stack

### Backend Framework
- Java 21
- Spring Boot 3.3.0
- Spring Security 6.3.0
- Spring Data JPA 3.3.0
- Spring Validation 3.3.0

### Database
- PostgreSQL 15 (Production)
- H2 Database (Development & Testing)
- Flyway Migration (Database versioning)

### Security & Authentication
- JSON Web Tokens (JWT)
- Spring Security
- BCrypt Password Encoder
- CORS Configuration

### Development Tools
- Maven 3.9+
- Lombok (Reduced boilerplate code)
- MapStruct (Object mapping)
- Spring Boot Actuator (Monitoring)
- Spring Boot DevTools (Hot reload)

### Testing
- JUnit 5
- Mockito
- Spring Boot Test
- TestContainers (Integration testing)

## 🚀 Quick Start Guide

### Prerequisites
- JDK 21 or higher
- Maven 3.9+
- PostgreSQL 15+ (for production)
- IDE (IntelliJ IDEA, VS Code, or Eclipse)

### Installation Steps
#### 1. Clone and Setup
```bash
git clone [repository-url]
cd movie-rating-api
```

#### 2. Configure Database
```bash
# Development (H2 in-memory)
# No additional setup required

# Production (PostgreSQL)
# Create database:
createdb movie_rating_db
```

#### 3. Build the Project
```bash
mvn clean install
```

#### 4. Run the Application
```bash
# Development mode
mvn spring-boot:run

# Production mode
java -jar target/movie-rating-api-1.0.0.jar
```

The application will start at: `http://localhost:8080`

## 📊 Database Configuration

### Development (H2)
```bash
Database: H2 In-Memory Database
JDBC URL: jdbc:h2:mem:moviedb
Username: sa
Password: (empty)
Console: http://localhost:8080/h2-console
```

### Production (PostgreSQL)
```bash
Database: PostgreSQL
JDBC URL: jdbc:postgresql://localhost:5432/movie_rating_db
Username: [your-username]
Password: [your-password]
```

## 📚 API Documentation

### Base URL
```bash
http://localhost:8080/api/v1
```

### OpenAPI Documentation
Access the complete API documentation at:

```bash
http://localhost:8080/swagger-ui/index.html
http://localhost:8080/v3/api-docs
```

## 🧪 Testing Strategy

### Unit Tests
```bash
# Run all unit tests
mvn test

# Run specific test class
mvn test -Dtest=MovieServiceTest

# Run with coverage report
mvn jacoco:report
```

### Integration Tests
```bash
# Run integration tests
mvn verify -Pintegration

# Run with TestContainers
mvn test -Ptestcontainers
```

### API Testing
```bash
### Test file: movie-api-tests.http

# 1. Register User
POST {{baseUrl}}/auth/register
Content-Type: application/json

{
  "username": "testuser",
  "email": "test@example.com",
  "password": "Password123",
  "firstName": "Test",
  "lastName": "User"
}

# 2. Login
POST {{baseUrl}}/auth/login
Content-Type: application/json

{
  "username": "testuser",
  "password": "Password123"
}

# 3. Get Movies
GET {{baseUrl}}/movies
Authorization: Bearer {{token}}

# 4. Add Rating
POST {{baseUrl}}/ratings
Authorization: Bearer {{token}}
Content-Type: application/json

{
  "movieId": 1,
  "rating": 4.5,
  "review": "Great movie with excellent performances!"
}
```

## 📁 Project Structure

```bash
lab12_-gitea/
├── movie-api/                       ← Your exam project folder
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/movies/...
│   │   │   └── resources/
│   │   │       ├── application.properties      ← Dev config (H2)
│   │   │       └── application-prod.properties ← Prod config (uses env vars)
│   │   └── test/
│   │       └── java/com/movies/
│   │           ├── service/
│   │           │   ├── MovieServiceTest.java
│   │           │   └── RatingServiceTest.java
│   │           └── controller/
│   │               └── MovieControllerTest.java
│   ├── Dockerfile
│   ├── docker-compose.yml       ← App + PostgreSQL
│   ├── .env.example             ← Template (committed)
│   ├── .gitignore               ← Must exclude .env
│   ├── pom.xml
│   └── README.md
└── .gitea/
    └── workflows/
        └── 2023905322.yaml     
```

## 🐳 Docker Deployment

### Build Docker Image
```bash
docker build -t movie-rating-api:latest .
```

### Docker Compose
```bash
version: '3.8'
services:
  postgres:
    image: postgres:15
    environment:
      POSTGRES_DB: movie_rating_db
      POSTGRES_USER: admin
      POSTGRES_PASSWORD: secret
    volumes:
      - postgres_data:/var/lib/postgresql/data
  
  app:
    build: .
    ports:
      - "8080:8080"
    environment:
      SPRING_PROFILES_ACTIVE: prod
      DB_HOST: postgres
      DB_PORT: 5432
    depends_on:
      - postgres

volumes:
  postgres_data:
```

### Run with Docker Compose
```bash
docker-compose up -d
```

## 📈 Monitoring & Logging

### Spring Boot Actuator
```bash
Health Check: http://localhost:8080/actuator/health
Metrics: http://localhost:8080/actuator/metrics
Info: http://localhost:8080/actuator/info
```

### Logging Configuration
- Log Levels: DEBUG (development), INFO (production)
- Log Format: JSON format for production
- Log Rotation: Daily rotation with 30-day retention

## 🔄 CI/CD Pipeline

### GitHub Actions Workflow
```bash
name: Build and Test
on: [push, pull_request]
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - name: Set up JDK 21
        uses: actions/setup-java@v3
        with:
          java-version: '21'
      - name: Build with Maven
        run: mvn clean verify
      - name: Run Tests
        run: mvn test
      - name: Upload Coverage
        uses: codecov/codecov-action@v3 
```

## 🐛 Troubleshooting Guide

### Common Issues

#### 1. Database Connection Issues
```bash
# Check PostgreSQL status
sudo systemctl status postgresql

# Test database connection
psql -h localhost -U username -d movie_rating_db
```

#### 2. Port Conflicts
```bash
# Check port usage
sudo lsof -i :8080

# Kill process on port 8080
sudo kill -9 $(sudo lsof -t -i:8080)
```

#### 3. Memory Issues
```bash
# Increase heap size
export JAVA_OPTS="-Xmx2g -Xms1g"
java $JAVA_OPTS -jar movie-rating-api.jar
```

#### 4. JWT Token Issues
- Verify token expiration time
- Check secret key configuration
- Validate token signature

### Debug Tips
1. Check application logs: `tail -f logs/application.log`
2. Verify database schema: `\dt` in psql
3. Test endpoints individually using Postman
4. Check environment variables configuration