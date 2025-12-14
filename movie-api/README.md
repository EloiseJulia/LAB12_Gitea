# Movie Rating API - Production Ready
This project is a production-ready Movie Rating API built with Spring Boot.

## 📋 Requirements
- Java 21
- Maven
- Docker & Docker Compose

## 🧪 Running Tests Locally
To run all unit and integration tests:
```bash
cd movie-api
mvn test
```

## 🐳 Running with Docker Compose
1. Create a `.env` file based on the template:
   ```bash
   cp .env.example .env
   # Edit .env if you want to change credentials (optional)
   ```
2. Start the application and database:
   ```bash
   cd movie-api
   docker compose up --build
   ```
3. The API will be available at `http://localhost:8080`.

## 🔄 CI/CD Pipeline
The Gitea Actions pipeline (`2023905419.yaml`) consists of three stages:
- **Build**: Compiles the Java source code.
- **Test**: Executes all JUnit tests. The pipeline will fail if any test fails.
- **Package**: Packages the application into a JAR file and builds a Docker image to validate the Dockerfile.

The pipeline is triggered automatically on every push to the `2023905419` branch.

## 📂 Assumptions & Decisions
- **Database**: Selected PostgreSQL as the production database due to its robustness, open-source nature, and widespread adoption in production environments.
- **Profile**: Utilized a dedicated `prod` profile (`application-prod.properties`) to separate production configuration from the default (H2) development configuration.
- **Security**: Database credentials are managed via environment variables and a `.env` file, which is excluded from Git to prevent sensitive information exposure.
- **Testing**: Employed `@WebMvcTest` for controller tests to focus exclusively on the web layer, and `@MockBean` to isolate service logic during testing.

---

### **Final Directory Structure**
Place all the above files in your repository, resulting in the following structure:
```
lab12_-gitea/
├── movie-api/
│   ├── src/
│   │   └── ... (your existing source code)
│   ├── src/test/java/com/movies/movie_api/service/MovieServiceTest.java
│   ├── src/test/java/com/movies/movie_api/service/RatingServiceTest.java
│   ├── src/test/java/com/movies/movie_api/controller/MovieControllerTest.java
│   ├── src/main/resources/application-prod.properties
│   ├── Dockerfile
│   ├── docker-compose.yml
│   ├── .env.example
│   ├── .gitignore
│   └── README.md
├── .gitea/
│   └── workflows/
│       └── 2023905419.yaml
└── ... (your other Lab 12 files)
```