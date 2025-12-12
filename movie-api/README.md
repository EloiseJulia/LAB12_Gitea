# Movie API - Movie Management System (Spring Boot)

**Student ID**: 2023905940  
**Author**: Enzo
**Course**: System-adminstration
**Gitea Server**: http://localhost:3000 

## Project Overview

A RESTful movie management system built with Spring Boot 3 + MyBatis + MySQL, providing complete CRUD operations, pagination, conditional search, unit testing, Docker packaging, and fully automated CI/CD via self-hosted Gitea Actions.

## Technology Stack

| Technology       | Version       | Description                     |
|-------------------|---------------|---------------------------------|
| Java              | 17            |                                 |
| Spring Boot       | 3.2+          |                                 |
| Maven             | 3.9+          | Build tool                      |
| MyBatis           | 3.x           | Persistence framework           |
| MySQL             | 8.0           | Database                        |
| Docker            | 24+           | Container packaging             |
| Gitea Actions     | act-runner    | Self-hosted CI/CD               |

## Project Structure

```
.
├── src
│   ├── main
│   │   ├── java/com/example/movie
│   │   │   ├── controller
│   │   │   ├── service
│   │   │   ├── mapper
│   │   │   ├── entity
│   │   │   └── MovieApplication.java
│   │   └── resources
│   │       ├── application.yml
│   │       └── mapper/*.xml
│   └── test/java/com/example/movie        # Unit tests
├── Dockerfile
├── pom.xml
├── .gitea/workflows/ci.yml                # Gitea Actions pipeline
└── README.md                              # This file
```

## Quick Start (Local Development)

### 1. Start MySQL (Docker recommended)

```bash
docker run -d --name mysql-movie \
  -e MYSQL_ROOT_PASSWORD=123456 \
  -e MYSQL_DATABASE=movie_db \
  -p 3306:3306 \
  mysql:8.0
```

### 2. Modify database configuration

Edit `src/main/resources/application.yml` (default: root/123456)

### 3. Run the application

```bash
./mvnw spring-boot:run
# Or run MovieApplication.java directly in VSCode
```

Application will be available at: http://localhost:8080

## Run with Docker (Production)

```bash
# Build JAR and Docker image (automatically done by CI)
./mvnw clean package -DskipTests

# Build image
docker build -t movie-api:latest .

# Run container
docker run -d -p 8080:8080 --name movie-api \
  --link mysql-movie:mysql \
  movie-api:latest
```

## Gitea Actions CI/CD Pipeline (Fully Automated)

The project has integrated self-hosted Gitea Actions.  
Every push to branch `2023905940` automatically triggers:

```
Build → Test → Package → Build Docker Images (latest + commit-sha)
```

Pipeline file: `.gitea/workflows/ci.yml`  
Runner: self-hosted virtualbox-runner (label: ubuntu-latest:docker)  
View status: Gitea repository → Actions tab  

After success, the following images are built locally:

- movie-api:latest
- movie-api:<commit-sha>

---

## Project Construction Ideas and Key Points

### Construction Ideas

1. **Layered Architecture**: The project adopts a layered architecture design, including the controller layer, service layer, and data access layer (mapper). This separation of concerns makes the code more modular and easier to maintain.
2. **Database Design**: The database is designed to meet the needs of movie management, including tables for movies, genres, directors, etc. The relationships between tables are clearly defined to ensure data integrity.
3. **CRUD Operations**: Complete CRUD operations are implemented for movies, allowing users to create, read, update, and delete movie information.
4. **Pagination and Conditional Search**: The system supports pagination and conditional search functions, enabling users to easily find the movies they are interested in.
5. **Unit Testing**: Unit tests are written for key functions to ensure code quality and reliability.
6. **Docker Packaging**: The project is packaged into a Docker container, making it easy to deploy and run in different environments.
7. **CI/CD Pipeline**: A fully automated CI/CD pipeline is set up using Gitea Actions, enabling automatic building, testing, packaging, and image building upon code push.

### Key Points

1. **Spring Boot and MyBatis Integration**: The integration of Spring Boot and MyBatis is a core part of the project. Spring Boot provides a convenient way to build and manage Spring applications, while MyBatis is used for database operations.
2. **Database Connection Configuration**: The database connection configuration in `application.yml` is crucial for the application to connect to the MySQL database. Ensure that the database URL, username, and password are correctly configured.
3. **Mapper XML Files**: The MyBatis mapper XML files define the SQL statements and their mappings to Java objects. These files play a vital role in data access.
4. **Service Layer Logic**: The service layer encapsulates the business logic of the application. It interacts with the data access layer to perform CRUD operations and other business-related tasks.
5. **Controller Layer Design**: The controller layer handles HTTP requests and responses. It receives requests from the client, calls the service layer to process the data, and returns the results to the client.
6. **Pagination Implementation**: Pagination is implemented using Spring Data JPA or custom SQL queries. It involves calculating the offset and limit based on the page number and page size.
7. **Conditional Search Implementation**: Conditional search is implemented by dynamically constructing SQL queries based on the search conditions provided by the user.
8. **Unit Testing Importance**: Unit tests are essential for verifying the correctness of the code. They help catch bugs early in the development process and ensure that the application behaves as expected.
9. **Dockerfile Configuration**: The Dockerfile defines the steps to build the Docker image. It includes instructions to copy the application JAR file, set the entry point, and expose the necessary ports.
10. **Gitea Actions Configuration**: The Gitea Actions pipeline file (`ci.yml`) defines the steps for the CI/CD process. It includes jobs for building the project, running tests, packaging the application, and building Docker images.
