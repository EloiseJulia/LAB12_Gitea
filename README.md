# 🎬 Movie Rating API

**Student**: Theodore  
**Student ID**: 2023903113  
**Course**: System Administration & DevOps  
**Project**: Movie Rating System API  

## 📋 Project Overview

This is a complete Movie Rating System API built with Spring Boot, supporting movie management and rating functionalities. The project includes comprehensive unit testing, Docker containerization, and a CI/CD pipeline.

## 🚀 Features

### Movie Management
- ✅ Create new movies
- ✅ Retrieve a list of movies
- ✅ Query movie details by ID
- ✅ Update movie information
- ✅ Delete movies
- ✅ Search movies (by title)

### Rating Management
- ✅ Add ratings (1-5 stars) for movies
- ✅ View all ratings for a movie
- ✅ Update ratings
- ✅ Delete ratings
- ✅ Automatic average score calculation

### Tech Stack
- **Backend**: Spring Boot 3.2, Java 17
- **Database**: H2 (development), PostgreSQL (production)
- **Testing**: JUnit 5, Mockito
- **Containerization**: Docker, Docker Compose
- **CI/CD**: Gitea Actions

## 📁 Project Structure

```
movie-api/
├── src/main/java/com/theo/movies/
│   ├── entity/          # Entity classes (Movie, Rating)
│   ├── repository/      # Data Access Layer
│   ├── service/         # Business Logic Layer
│   └── controller/      # REST API Controllers
├── src/test/           # Unit Tests
├── docker/             # Docker configuration files
└── config/             # Configuration files
```

## 🛠️ Quick Start

### Prerequisites
- Java 17 or higher
- Maven 3.8+
- Docker & Docker Compose (optional)

### 1. Local Run (Development Environment)

```bash
# Clone the project
git clone <repository-url>
cd movie-api

# Run tests
mvn test

# Start the application
mvn spring-boot:run
```

The application will start at `http://localhost:8080` using the H2 in-memory database.

### 2. Using Docker Compose (Production Environment)

```bash
# 1. Prepare environment variables
cp .env.example .env
# Edit the .env file to set your database password

# 2. Start all services
docker-compose up --build

# 3. Stop services
docker-compose down

# 4. View logs
docker-compose logs -f app
```

## 📡 API Documentation

### Movie Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/movies` | Get all movies |
| GET | `/api/movies/{id}` | Get a specific movie |
| POST | `/api/movies` | Create a new movie |
| PUT | `/api/movies/{id}` | Update a movie |
| DELETE | `/api/movies/{id}` | Delete a movie |
| GET | `/api/movies/search?keyword={keyword}` | Search movies |

### Rating Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/movies/{movieId}/ratings` | Add a rating for a movie |
| GET | `/api/movies/{movieId}/ratings` | Get all ratings for a movie |

### Example Requests

**Create a movie:**
```bash
curl -X POST http://localhost:8080/api/movies \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Inception",
    "director": "Christopher Nolan",
    "releaseYear": 2010,
    "genre": "Sci-Fi"
  }'
```

**Add a rating:**
```bash
curl -X POST http://localhost:8080/api/movies/1/ratings \
  -H "Content-Type: application/json" \
  -d '{
    "reviewer": "Theo",
    "score": 5,
    "comment": "Mind-blowing movie!"
  }'
```

## 🧪 Testing

The project includes comprehensive unit and integration tests:

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=MovieServiceTest

# Generate test coverage report
mvn jacoco:report
# Report location: target/site/jacoco/index.html
```

### Test Coverage Requirements
- ✅ MovieService: 3+ unit tests
- ✅ RatingService: 3+ unit tests  
- ✅ MovieController: 2+ integration tests
- ✅ Exception handling: 2+ error scenario tests

## 🐳 Docker Deployment

### Build Image
```bash
# Build application image
docker build -t movie-api:latest .

# View images
docker images movie-api
```

### Docker Compose Configuration
The project uses Docker Compose to orchestrate two services:
1. **app**: Spring Boot application (port 8080)
2. **db**: PostgreSQL database (port 5432)

Persistent storage:
- Database data stored in `postgres_data` volume
- Application logs can be mounted to host directory

### Health Checks
- Database container has health check configured
- Application waits for database readiness before starting
- Use `docker-compose ps` to check status

## 🔄 CI/CD Pipeline

The project is configured with a complete Gitea Actions pipeline containing three stages:

### 1. Build
- Code checkout
- Maven compilation
- Dependency download

### 2. Test
- Run all JUnit tests
- Generate test reports
- Stop pipeline on failure

### 3. Package
- Build JAR package
- Build Docker image
- Tag images (commit SHA + latest)

### Trigger Conditions
- Push to any branch
- Manual trigger via Gitea web interface

## 🔒 Security Configuration

### Environment Variable Management
- Sensitive information stored in `.env` file
- `.env` is included in `.gitignore`
- `.env.example` template provided

### Database Security
- PostgreSQL used in production environment
- Connection configured via environment variables
- Passwords not hardcoded in source code

## 📊 Monitoring & Logging

### Application Logging
```properties
# Development: detailed logging
logging.level.com.theo.movies=DEBUG

# Production: concise logging  
logging.level.com.theo.movies=INFO
```

### Health Check Endpoints
```
GET /actuator/health     # Application health status
```

## 🐛 Troubleshooting

### Common Issues

**1. Database Connection Failure**
```bash
# Check database container status
docker-compose ps

# View database logs
docker-compose logs db

# Verify environment variables
cat .env
```

**2. Application Fails to Start**
```bash
# View application logs
docker-compose logs app

# Check port usage
netstat -tuln | grep 8080

# Restart services
docker-compose restart app
```

**3. CI/CD Pipeline Failure**
- Check `.gitea/workflows/2023903113.yaml` syntax
- Verify Gitea Runner status
- View pipeline execution logs

### Debug Commands
```bash
# Enter application container
docker-compose exec app sh

# Access database
docker-compose exec db psql -U theo moviedb

# Clean all containers and volumes
docker-compose down -v
```

## 📝 Development Notes

### Design Decisions
1. **Database Selection**: H2 for easy testing in development, PostgreSQL for stability in production
2. **Error Handling**: Unified JSON error response format
3. **Testing Strategy**: Unit tests with Mockito, integration tests with @SpringBootTest
4. **CI/CD**: Uses Gitea Actions instead of GitHub Actions to avoid network issues

### Important Notes
- Rating range limited to 1-5 stars
- Movie title cannot be empty
- Reviewer name cannot be empty
- Database migration handled automatically (hibernate.ddl-auto=update)

## 📈 Improvement Suggestions

### Possible Enhancements
1. **User Authentication**: Add JWT authentication
2. **Caching**: Use Redis to cache popular movies
3. **API Documentation**: Integrate Swagger/OpenAPI
4. **Frontend Interface**: Add Vue.js/React frontend
5. **Email Notifications**: Send notification emails for ratings

### Performance Optimization
- Database index optimization
- Paginated movie list queries
- Query result caching

## 👥 Contribution Guidelines

1. Fork the project repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Create a Pull Request

## 📄 License

This project is for educational purposes only.

## 🙏 Acknowledgments

- Thanks to the professor for project guidance
- Spring Boot and Docker documentation
- Teaching assistants for technical support

---

**Last Updated**: January 2024  
**Status**: ✅ Production Ready  
**Test Coverage**: >85%  
**Build Status**: ![Gitea Actions](https://your-gitea-server/api/badges/student/movie-api/status.svg)