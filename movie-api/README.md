# Movie API - Movie Management System (Spring Boot)

**Student ID**: 2023905940  
**Author**: Enzo
**Course**: System_adminstration 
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
