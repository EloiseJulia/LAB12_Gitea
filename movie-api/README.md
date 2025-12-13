# Movie Rating API

**Student:** Michale  
**Student ID:** 2023905325  
**Course:** System Administration & DevOps  
**Final Exam Submission**

## Project Description

This is a Movie Rating API built with Spring Boot for the final exam. I started with the code from Lab 9 and added testing, Docker deployment, and CI/CD pipeline. The API allows users to manage movies and their ratings.

**Note**: This project was challenging because I had to learn Docker and CI/CD from scratch. The hardest part was getting the Gitea Actions workflow to work correctly with the movie-api subdirectory.

## Features

- RESTful API for managing movies and ratings
- PostgreSQL database for production
- H2 in-memory database for testing
- JUnit 5 unit and integration tests
- Docker containerization
- CI/CD pipeline with Gitea Actions

## Architecture

### Components

- **Movie Entity**: Represents a movie with title, director, release date, and description
- **Rating Entity**: Represents a rating (1-10) for a movie with optional comment
- **MovieService**: Business logic for movie operations
- **RatingService**: Business logic for rating operations
- **MovieController**: REST endpoints for movie operations
- **RatingController**: REST endpoints for rating operations

### Database

- **Development**: H2 in-memory database (for testing)
- **Production**: PostgreSQL 15 (containerized)

## API Endpoints

### Movies

- `GET /api/movies` - Get all movies
- `GET /api/movies/{id}` - Get movie by ID
- `POST /api/movies` - Create a new movie
- `PUT /api/movies/{id}` - Update a movie
- `DELETE /api/movies/{id}` - Delete a movie
- `GET /api/movies/search?title={title}` - Search movies by title
- `GET /api/movies/search?director={director}` - Search movies by director

### Ratings

- `GET /api/movies/{movieId}/ratings` - Get all ratings for a movie
- `POST /api/movies/{movieId}/ratings` - Create a rating for a movie
- `GET /api/movies/{movieId}/ratings/{ratingId}` - Get rating by ID
- `PUT /api/movies/{movieId}/ratings/{ratingId}` - Update a rating
- `DELETE /api/movies/{movieId}/ratings/{ratingId}` - Delete a rating

## Running Tests Locally

### Prerequisites

- Java 17 or higher (I used Java 17)
- Maven 3.6 or higher

### Run Tests

```bash
cd movie-api
mvn test
```

This will:
- Run all JUnit tests
- Use H2 in-memory database (configured in application-test.properties)
- Execute unit tests for services
- Execute integration tests for controllers

**Tip**: If tests fail, try `mvn clean test` to clear the cache. I had some issues with cached test data at first.

### Test Coverage

- **MovieService**: 10 unit tests covering CRUD operations and validation
- **RatingService**: 9 unit tests covering rating operations and validation
- **MovieController**: 8 unit tests using @WebMvcTest
- **MovieControllerIntegrationTest**: 5 integration tests using @SpringBootTest with real database
- **RatingControllerIntegrationTest**: 3 integration tests using @SpringBootTest with real database
- **Error Scenarios**: Tests for invalid data, missing resources, and edge cases

**Total**: 35+ tests covering unit, integration, and error scenarios

## Starting the Application with Docker

### Prerequisites

- Docker Engine installed and running
- Docker Compose v2.0+ installed

### Step 1: Configure Environment

```bash
cd movie-api
cp .env.example .env
```

Edit `.env` file and set your database credentials. I used these values:

```env
DB_HOST=db
DB_PORT=5432
DB_NAME=moviedb
DB_USER=movieuser
DB_PASSWORD=changeme_secure_password_here
```

**Important**: Use strong passwords! I learned this the hard way when I accidentally committed my .env file (thankfully .gitignore caught it).

### Step 2: Build and Start

```bash
docker compose up --build
```

This will:
- Build the Spring Boot application Docker image (takes a few minutes first time)
- Start PostgreSQL database container
- Start the application container
- Wait for database to be healthy before starting the app

**First time I ran this, the app failed because it tried to connect before PostgreSQL was ready. That's why I added the healthcheck and depends_on in docker-compose.yml.**

### Step 3: Verify

The API will be available at: `http://localhost:8080`

Test the API:

```bash
# Get all movies
curl http://localhost:8080/api/movies

# Create a movie
curl -X POST http://localhost:8080/api/movies \
  -H "Content-Type: application/json" \
  -d '{
    "title": "The Matrix",
    "director": "Wachowski Brothers",
    "releaseDate": "1999-03-31",
    "description": "A computer hacker learns about the true nature of reality"
  }'
```

### Step 4: Stop Services

```bash
docker compose down
```

To remove volumes (delete all data):

```bash
docker compose down -v
```

## CI/CD Pipeline

The project includes a Gitea Actions workflow that runs automatically on every push to your branch.

### Pipeline Stages

1. **Build Stage**
   - Checks out code from Gitea repository
   - Navigates to `movie-api/` subdirectory
   - Compiles the project with Maven (`mvn compile -DskipTests`)
   - Validates project structure and dependencies

2. **Test Stage**
   - Checks out code from Gitea repository
   - Navigates to `movie-api/` subdirectory
   - Runs all JUnit tests (`mvn test`)
   - Executes unit tests (MovieService, RatingService)
   - Executes integration tests (MovieControllerIntegrationTest, RatingControllerIntegrationTest)
   - Pipeline fails if any test fails

3. **Package Stage**
   - Checks out code from Gitea repository
   - Navigates to `movie-api/` subdirectory
   - Builds the JAR file (`mvn package -DskipTests`)
   - Builds Docker image (`docker build`)
   - Tags image with `latest` and commit SHA
   - Validates Docker image can be built successfully

### Workflow File

Located at: `.gitea/workflows/2023905325.yaml` (in repository root)

The pipeline:
- Triggers on push to any branch (`branches: ["*"]`)
- Uses self-hosted runner (`runs-on: self-hosted`)
- Handles `movie-api/` subdirectory correctly
- Each stage checks out code independently
- Stages run sequentially (Build → Test → Package)
- Pipeline fails immediately if any stage fails

### Viewing Pipeline Results

1. Go to your Gitea server (from Lab 12 Exercise 2)
2. Navigate to your repository
3. Click on "Actions" tab
4. View workflow runs and detailed logs for each stage
5. Green checkmark = all stages passed
6. Red X = pipeline failed (check logs for details)

## Assumptions and Decisions

### Database Choice

- **H2 for Testing**: Fast, in-memory database perfect for unit tests. I chose this because it's simple and doesn't require setting up a database for tests.
- **PostgreSQL for Production**: Industry-standard, reliable, and scalable. I used PostgreSQL 15 Alpine because it's smaller and faster than the regular image.

### Validation

- Movie title and director are required
- Rating score must be between 1 and 10
- Reviewer name is required for ratings

### Error Handling

- Returns appropriate HTTP status codes (200, 201, 400, 404)
- Throws `IllegalArgumentException` for invalid input
- Returns 404 for missing resources

### Docker Strategy

- Multi-stage build for smaller final image (learned this from the documentation)
- Separate containers for app and database (easier to manage)
- Health checks ensure database is ready (I had connection issues without this)
- Named volumes for data persistence (so data doesn't disappear when container stops)

### Testing Strategy

- Unit tests for service layer (business logic)
- Integration tests for controller layer (REST endpoints)
- Mock dependencies for isolation
- Independent tests (no order dependency)

## Project Structure

```
movie-api/
├── src/
│   ├── main/
│   │   ├── java/com/movies/
│   │   │   ├── entity/          # Movie and Rating entities
│   │   │   ├── repository/      # JPA repositories
│   │   │   ├── service/         # Business logic
│   │   │   ├── controller/      # REST controllers
│   │   │   └── MovieApiApplication.java
│   │   └── resources/
│   │       ├── application.properties      # Dev config (H2)
│   │       └── application-prod.properties # Prod config (PostgreSQL)
│   └── test/
│       └── java/com/movies/
│           ├── service/         # Service unit tests
│           └── controller/       # Controller integration tests
├── Dockerfile
├── docker-compose.yml
├── .env.example
├── .gitignore
├── pom.xml
└── README.md
```

## Security Considerations

- No hardcoded credentials in code
- Environment variables for sensitive data
- `.env` file excluded from Git
- Input validation on all endpoints
- SQL injection prevention via JPA

## Troubleshooting

### Database Connection Issues

I had this problem several times. If the app cannot connect to PostgreSQL:

1. Check database container is running: `docker compose ps`
2. Verify environment variables in `.env` (make sure DB_USER and DB_PASSWORD match!)
3. Check database logs: `docker compose logs db`
4. Ensure database healthcheck passed (wait a bit longer if needed)

**Common mistake**: I forgot to update DB_PASSWORD in .env to match what I set in docker-compose.yml. The error message wasn't very clear, so it took me a while to figure out.

### Tests Failing

If tests fail (happened to me a few times):

1. Ensure Java 17 is installed (`java -version` to check)
2. Run `mvn clean test` to clear cache - this fixed most of my issues
3. Check test logs for specific errors
4. Verify H2 dependency is present in pom.xml

**My issue**: Some tests were failing because I had leftover data. Using `@Transactional` and clearing data in `@BeforeEach` fixed it.

### Docker Build Fails

If Docker build fails (took me a while to get this right):

1. Check Dockerfile syntax - I had a typo in the COPY command once
2. Verify Maven dependencies download correctly (might be network issue)
3. Check Docker logs: `docker compose logs app`
4. Try building manually: `docker build -t movie-api .` - this helped me debug

**My problem**: The multi-stage build was failing because I didn't copy pom.xml first. Fixed by adding the dependency download step.

## Future Improvements

If I had more time, I would add:
- JWT authentication (mentioned in bonus section)
- Pagination for movie lists (when there are many movies)
- Movie search by genre (currently only by title/director)
- Rating aggregation (average rating per movie)
- API documentation with Swagger (would make testing easier)
- Database migrations with Flyway (better than ddl-auto=update)

But for now, the basic functionality works and all tests pass!

