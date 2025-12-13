# 🎬 Movie Rating API

This project is a Spring Boot RESTful API for managing movies and ratings.
It is developed as part of **Lab 12 – CI/CD with Gitea Actions**.

---

## 📦 Tech Stack

- Java 21
- Spring Boot
- Spring Data JPA
- H2 Database (in-memory)
- Maven
- Docker
- Gitea Actions (CI)

---

## 🚀 Features

- CRUD operations for Movies
- Add and retrieve Ratings for Movies
- Calculate average rating of a Movie
- Global exception handling with proper HTTP status codes
- Fully tested with JUnit
- CI pipeline with build, test, and Docker image build

---

## 📡 API Endpoints

### Movie APIs

| Method | Endpoint | Description |
|------|--------|-------------|
| GET | `/api/movies` | Get all movies |
| GET | `/api/movies/{id}` | Get movie by ID |
| POST | `/api/movies` | Create a new movie |
| PUT | `/api/movies/{id}` | Update a movie |
| DELETE | `/api/movies/{id}` | Delete a movie |
| GET | `/api/movies/{id}/average-rating` | Get average rating |

---

## 🧪 Running Tests Locally

```bash
mvn clean test
````

All unit and controller tests should pass successfully.

---

## 🐳 Build Docker Image

```bash
docker build -t movie-api .
```

---

## ⚙️ CI/CD

This project uses **Gitea Actions** for Continuous Integration.

The workflow performs:

1. Checkout source code
2. Set up JDK 21
3. Cache Maven dependencies
4. Run Maven build
5. Execute JUnit tests
6. Build Docker image

CI is automatically triggered on push to the specified branch.

---

## 👤 Author

* Student NAME: Zora
* Student ID: 2023901703
* Course: System Administration / DevOps

````

---