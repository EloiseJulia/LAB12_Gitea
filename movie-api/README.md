Sure! Here's the **README.md** in English, following the exam requirements and structure:

---

# 🎬 Movie Rating API - Production Ready

## 1. Project Description

This is a Movie Rating API that manages movie information and related ratings. The project includes a **complete Spring Boot application** that implements CRUD operations for movies and ratings, and integrates **Docker and CI/CD workflows** to make the entire application easy to deploy and automatically tested.

## 2. Tech Stack

* **Java 21** + **Spring Boot 3**
* **JUnit 5** (for unit testing)
* **H2** (for in-memory database for development and testing)
* **PostgreSQL** (for production database)
* **Docker** (for containerized deployment)
* **Gitea Actions** (for CI/CD pipeline)

## 3. Running the Project

### 3.1. Running Locally

1. **Clone the project**

   ```bash
   git clone https://gitee.com/professor_baptiste/lab12_-gitea.git
   cd lab12_-gitea
   ```

2. **Navigate to the `movie-api` directory**

   ```bash
   cd movie-api
   ```

3. **Run tests**

   Before running the application, make sure all unit tests pass:

   ```bash
   mvn test
   ```

   After running the tests, you should see output like this:

   ```
   [INFO] BUILD SUCCESS
   ```

4. **Start the application**

   To start the application and the PostgreSQL database using Docker, run the following command:

   ```bash
   docker compose up --build
   ```

   This will build and start two containers:

   * `movie-api` (the Spring Boot app)
   * `db` (PostgreSQL database)

5. **Access the API**

   After the application starts, you can access the following API endpoints:

   * **Get all movies**: `http://localhost:8080/api/movies`
   * **Add a movie**: `POST http://localhost:8080/api/movies`
   * **Get a single movie**: `GET http://localhost:8080/api/movies/{id}`

   You can also use tools like [Postman](https://www.postman.com/) to test the API.

---

### 3.2. Running with Docker Compose

The project is already configured with Docker Compose to quickly deploy both the application and its database (PostgreSQL). Follow these steps:

1. **Start Docker Compose**

   ```bash
   docker-compose up --build
   ```

   This command will build and start both containers:

   * `movie-api`: The Spring Boot app container
   * `db`: The PostgreSQL database container

2. **Access the Database**

   * H2 console for debugging: [http://localhost:8080/h2-console](http://localhost:8080/h2-console)
   * Database connection: `jdbc:h2:mem:testdb`
   * Username: `sa`
   * Password: empty

---

## 4. CI/CD Pipeline

### 4.1. CI Pipeline Description

This project uses **Gitea Actions** to implement a CI/CD pipeline. The pipeline will automatically execute the following stages when code is pushed to Gitea:

1. **Build**: The project is compiled using Maven.
2. **Test**: All JUnit tests are executed to ensure they pass.
3. **Package**: The Docker image is built for the application.

The specific workflow file is located in `.gitea/workflows/2023000000.yaml`:

```yaml
name: Build and Deploy Movie API

on:
  push:
    branches:
      - main

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
    - name: Checkout code
      uses: actions/checkout@v2
    - name: Set up JDK
      uses: actions/setup-java@v2
      with:
        java-version: '21'
    - name: Build project
      run: mvn clean install

  test:
    runs-on: ubuntu-latest
    needs: build
    steps:
    - name: Checkout code
      uses: actions/checkout@v2
    - name: Set up JDK
      uses: actions/setup-java@v2
      with:
        java-version: '21'
    - name: Run tests
      run: mvn test

  docker:
    runs-on: ubuntu-latest
    needs: test
    steps:
    - name: Checkout code
      uses: actions/checkout@v2
    - name: Set up Docker Buildx
      uses: docker/setup-buildx-action@v1
    - name: Cache Docker layers
      uses: actions/cache@v2
      with:
        path: /tmp/.buildx-cache
        key: ${{ runner.os }}-build-${{ github.sha }}
    - name: Build and push Docker image
      run: docker-compose -f movie-api/docker-compose.yml up --build
```

### 4.2. Pipeline Stages

1. **Build**: Compile the Java project using `mvn clean install`.
2. **Test**: Run all JUnit tests to ensure no failures.
3. **Package**: Build the Docker image and start the container.

### 4.3. Pipeline Failure

If any stage (Build, Test, Package) fails, the CI pipeline will stop immediately and show the corresponding error message.

---

## 5. Project Structure

Here is the directory structure of the project:

```
lab12_-gitea/
├── movie-api/                           ← Main project folder
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/movies/...
│   │   │   └── resources/
│   │   │       ├── application.properties  ← Development configuration (H2)
│   │   │       ├── application-prod.properties ← Production configuration (PostgreSQL)
│   │   │       └── application-test.properties ← Test configuration (H2)
│   ├── Dockerfile                       ← Spring Boot Dockerfile
│   ├── docker-compose.yml              ← App + PostgreSQL
│   ├── .env.example                    ← Example environment configuration
│   ├── .gitignore                      ← Git ignore configuration
│   ├── pom.xml                          ← Maven configuration file
│   └── README.md
├── .gitea/
│   └── workflows/
│       └── 2023000000.yaml              ← CI/CD pipeline
└── (Lab 12 files remain unchanged)
```

---

## 6. Assumptions and Decisions

* **Database**: H2 is used for development and testing, and PostgreSQL is used for production.
* **CI/CD**: Gitea Actions is used for CI/CD automation.
* **API Security**: No JWT or authentication is implemented in this version. This could be extended in the future if needed.
* **Frontend**: No frontend is included, but the project could integrate with a frontend using Vue.js or React if required.

---

## 7. Notes

* **Test Database**: The application uses H2 for development and testing, and PostgreSQL for production. Make sure the two are compatible.
* **Git Commits**: All code changes are committed in atomic commits to maintain a clean Git history.

---

## 8. Conclusion

This project demonstrates how to containerize a RESTful API application and automate its deployment. It uses **Docker** for the Spring Boot application and PostgreSQL database, and **Gitea Actions** to automate the build, test, and deploy pipeline.

---

## 9. Final Thoughts

This API is ready for production deployment with containerization and automated testing in place. If needed, the project can be extended to include features like JWT authentication, frontend integration, and more.
