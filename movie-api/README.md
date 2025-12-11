# Movie Rating API - Final Exam Project

## 🚀 Quick Start

### Prerequisites

- Java 11 or higher
- Maven 3.6+
- Docker and Docker Compose
- Git

### 1. Clone the Project

```bash
git clone https://gitee.com/professor_baptiste/lab12_-gitea.git
cd lab12_-gitea
git checkout 2023902791
```

### 2. Local Development Run

```bash
# Enter the project directory
cd movie-api

# Compile the project
mvn clean compile

# Run tests
mvn test

# Start the application (development environment, uses H2 in-memory database)
mvn spring-boot:run

# The application will start at http://localhost:8080
# H2 console: http://localhost:8080/h2-console
```

## 🐳 Docker Deployment

### 1. Start Movie API (Using Docker Compose)

```bash
# Enter the movie-api directory
cd movie-api

# Copy the environment variable template
cp .env.example .env

# Edit the .env file to set the database password
nano .env  # Modify DB_PASSWORD=your_password

# Clean up and build the project
mvn clean package -DskipTests

# Build and start
docker compose up --build

# Or run in the background
docker compose up -d
```

## 🗂️ Project Structure

```
lab12_-gitea/
├── movie-api/                       # Main directory for exam project
│   ├── src/                         # Source code
│   │   ├── main/java/com/movies/    # Main code
│   │   │   ├── controller/          # REST controllers
│   │   │   ├── service/             # Business logic layer
│   │   │   ├── repository/          # Data access layer
│   │   │   ├── model/               # Entity classes
│   │   │   ├── dto/                 # Data Transfer Objects
│   │   │   └── exception/           # Custom exceptions
│   │   └── test/java/com/movies/    # Test code
│   │       ├── service/             # Service layer tests
│   │       └── controller/          # Controller tests
│   ├── docker-compose.yml           # Movie API + PostgreSQL
│   ├── Dockerfile                   # Application container configuration
│   ├── .env.example                 # Environment variable template
│   ├── pom.xml                      # Maven configuration
│   └── README.md                    # Project documentation
├── .gitea/                          # Gitea configuration
│   └── workflows/                   # CI/CD workflows
│       └── 2023902791.yaml          # Workflow
├── docker-compose.yml               # Gitea server configuration
├── .env.example                     # Gitea environment variable template
├── PLAN.md                          # Lab 12 plan document
└── .gitignore                       # Git ignore file
```