# Movie Rating API - Final Exam Submission

Author: Student ID 2023903989

Course: System Administration & DevOps

This is a production-ready REST API for rating movies, built with Spring Boot. This project has been containerized (Docker), covered by automated tests, and configured with a CI/CD pipeline following System Administration & DevOps best practices.

## ✅ Core Features Implemented

This project has fully implemented all requirements specified in the exam instructions:

1. **Containerized Deployment (Docker Compose)**:
   - Orchestrated the Java application and MySQL 8.0 database using Docker Compose.
   - Implemented database persistence using Docker Volumes.
   - Configured Healthcheck mechanisms to ensure correct service startup order.
2. **Secrets Management**:
   - Strictly followed security standards by using `.env` files to inject sensitive environment variables (e.g., database passwords).
   - Provided a `.env.example` template for development collaboration.
3. **CI/CD Pipeline (Gitea Actions)**:
   - Configured a complete automated workflow: `Build` -> `Test` -> `Package`.
   - Automatically triggers on every code push to ensure build quality.
4. **Automated Testing (JUnit 5)**:
   - Includes Service layer unit tests and Controller layer integration tests.
   - Uses H2 in-memory database for the test environment, isolating it from production.
5. **🎁 Bonus: API Documentation (Swagger/OpenAPI)**:
   - Integrated Swagger UI to provide a visual interface for API debugging and testing.

## ⚙️ 1. Configuration

This project relies on environment variables to manage sensitive information. Before starting, please ensure a `.env` file exists in the project root directory.

**Quick Setup:**

```
# Copy configuration from template
cp .env.example .env
```

Default configuration (can be modified in `.env`):

- `DB_HOST=mysqldb` (Docker Service Name)
- `DB_PORT=3306`
- `DB_NAME=moviedb`
- `DB_USER=root`

## 🚀 2. Running the App

### Using Docker (Recommended)

This is the production mode, allowing you to start all services with a single command.

```
# Build images and start services
docker-compose up -d --build

# View running logs
docker-compose logs -f
```

- **API Base URL**: `http://localhost:8080`
- **Swagger Documentation**: `http://localhost:8080/swagger-ui/index.html` (Bonus Feature)

### Stopping Services

```
docker-compose down
```

## 🧪 3. Testing

The project includes a comprehensive unit test suite. Tests automatically use the H2 in-memory database and do not require Docker MySQL to be running.

```
# Run all tests
mvn test
```

## ⛓️ 4. CI/CD Pipeline Architecture

The automated pipeline configuration file is located at `.gitea/workflows/2023903989.yaml`.

| **Stage**   | **Description**                                              |
| ----------- | ------------------------------------------------------------ |
| **Build**   | Compiles Java source code and checks for syntax errors.      |
| **Test**    | Runs `mvn test`, executing unit and integration tests. Any failure will terminate the pipeline. |
| **Package** | Executes `docker build` to verify that the Docker image can be successfully built. |

## 💡 5. Design Decisions & Architecture

1. **Database Strategy**
   - **Production**: Uses **MySQL 8.0**. This simulates real-world production data persistence needs, leveraging MySQL's strong consistency and wide support.
   - **Testing**: Uses **H2 Database**. Leverages its in-memory characteristics to speed up test execution and ensure zero external dependencies in the Continuous Integration (CI) environment.
2. **Architecture Pattern**
   - Adopted the **DTO (Data Transfer Object)** pattern to decouple internal entities from external API responses, improving system flexibility and security.
   - Utilized a **Service Layer** to encapsulate business logic, keeping the Controller layer lightweight.
3. **Security**
   - Removed hardcoded passwords from `docker-compose.yml`, switching to the `env_file` directive to load environment variables, complying with enterprise-level security standards.