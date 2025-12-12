# Movie Rating API
## Author: Eve    Student ID: 2023902043

A production-ready REST API for managing movie ratings, built with Spring Boot, PostgreSQL, and Docker.

## Features

- CRUD operations for movies and ratings
- Input validation and error handling
- Unit and integration tests
- Containerized deployment with Docker
- CI/CD pipeline with Gitea Actions
- Production-ready configuration

## Technologies

- Java 17
- Spring Boot 3.2.0
- Spring Data JPA
- PostgreSQL (production) / H2 (testing)
- Docker & Docker Compose
- JUnit 5 for testing

## Prerequisites

- Java 17+
- Maven 3.8+
- Docker & Docker Compose
- Git

## Getting Started

### Running Tests Locally

```bash
# Navigate to project directory
cd movie-api

# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=MovieServiceTest