# 🎬 Movie API Service

> A **modern RESTful Movie Information API** built with **Spring Boot 3.5.8**, fully containerized with Docker Compose and ready for development, testing, and production environments.

---

## ✨ Introduction

This project is a **Movie Information API Service** developed using the **Spring Boot** framework. It exposes a set of **RESTful endpoints** that allow clients to perform full CRUD (Create, Read, Update, Delete) operations on movie data.

The application is deployed using **Docker Compose**, which orchestrates a **Spring Boot application container** and a **PostgreSQL database container**. This setup ensures strong environment consistency across **local development, testing, and production**, following modern DevOps best practices.

Typical use cases include:
- Backend course projects or assignments
- RESTful API design practice
- Spring Boot + Docker hands-on learning
- A clean starter template for microservices

---

## ⚙️ Tech Stack

| Domain | Technology / Tool | Version | Description |
|------|------------------|---------|-------------|
| Backend Framework | Spring Boot | **3.5.8** | Production-ready Spring application framework |
| Programming Language | Java | 21 | Modern, secure, high-performance language |
| ORM | Spring Data JPA / Hibernate | - | Object–Relational Mapping |
| Database | PostgreSQL | 15-alpine | Powerful open-source relational database |
| Containerization | Docker | Latest | Application containerization |
| Orchestration | Docker Compose | 3.8 | Multi-container application management |

---

## 🚀 Quick Start

### 1️⃣ Prerequisites

Make sure the following tools are installed and properly configured on your system:

- ✅ Git
- ✅ Java Development Kit (**JDK 21**)
- ✅ Docker & Docker Compose (latest version recommended)

---

### 2️⃣ Environment Configuration (`.env` file)

Create a `.env` file in the project root directory to configure database credentials and application port:

```ini
# --- PostgreSQL Database Configuration ---
DB_HOST=app-db        # Docker Compose service name
DB_PORT=5432
DB_NAME=movie_db
DB_USER=movie_user
DB_PASSWORD=movie_password

# --- Application Configuration ---
SERVER_PORT=8080
```

> ⚠️ The `.env` file is typically ignored by Git and should not be committed to version control.

---

### 3️⃣ Deployment & Running the Application

Start both the **Spring Boot API** and **PostgreSQL database** using Docker Compose:

```bash
# Stop and remove existing containers (optional)
docker compose down --volumes

# Build images and start containers in detached mode
docker compose up --build -d

# Verify running containers
docker ps
```

Once all services show an `Up` status, the application is ready to use 🚀

---

## 🌐 API Endpoints

Base URL (default):

```
http://localhost:8080
```

### 🎯 Movie Resource Endpoints

| Method | Endpoint | Description | Example Request Body |
|------|---------|-------------|----------------------|
| GET | `/api/v1/movies` | Retrieve all movies | N/A |
| GET | `/api/v1/movies/{id}` | Retrieve a movie by ID | N/A |
| POST | `/api/v1/movies` | Create a new movie | `{ "title": "Inception", "releaseYear": 2010 }` |
| PUT | `/api/v1/movies/{id}` | Update an existing movie | `{ "title": "Inception 2.0" }` |
| DELETE | `/api/v1/movies/{id}` | Delete a movie by ID | N/A |

---

### ✅ Health Check Example

Test whether the API is running correctly:

```bash
curl http://localhost:8080/api/v1/movies
```

Expected response when the database is empty:

```json
[]
```

---

## 📚 Project Structure

```text
movie-api/
├── src/main/java/
│   └── com/movies/movie_api/
│       ├── controller/    # REST controllers
│       ├── service/       # Business logic layer
│       ├── repository/    # Data access layer (JPA repositories)
│       └── model/         # JPA entity models
├── src/main/resources/
│   ├── application.properties
│   └── application-prod.properties   # Docker / production configuration
├── Dockerfile             # Spring Boot Docker image definition
├── docker-compose.yml     # Container orchestration file
├── .env                   # Environment variables (local)
└── README.md              # Project documentation
```

---

## 🧠 Design Notes

- Clean **layered architecture** (Controller / Service / Repository)
- Simplified persistence with **Spring Data JPA**
- RESTful API design following industry conventions
- Docker-based deployment for portability and consistency

---

## 📌 Summary

This project demonstrates a complete backend API solution using **Spring Boot 3.5.8**, **PostgreSQL**, and **Docker Compose**. It is well-structured, easy to deploy, and highly extensible.

It is suitable for:
- University backend assignments
- Spring Boot & Docker practice projects
- RESTful API learning and demonstrations

Future enhancements can easily include:
- Swagger / OpenAPI documentation
- Authentication & Authorization (JWT)
- Pagination, sorting, and filtering

🚀 **Happy Coding!**

