Movie API & Gitea Deployment
Student: Danny

Student ID: 2023905333

Date: 2025-12-09

1. 🎬 Project Overview: Movie API
This repository contains a containerized Spring Boot RESTful API for managing movie data, utilizing PostgreSQL for persistence.

Core Technologies
Backend: Spring Boot 3.x (Java)

Persistence: PostgreSQL

Containerization: Docker & Docker Compose

API Endpoints
| HTTP Method | Endpoint | Description | Request Body Example |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/movies` | Creates a new movie entry. | `{"title": "Inception", "director": "...", "release_year": 2010, "genre": "Sci-Fi"}` |
| `GET` | `/api/movies/{id}` | Retrieves a movie by ID. | N/A |
| `GET` | `/api/movies` | Retrieves all movies. | N/A |
