# Movie Rating API - Production Ready

## Project Overview
This is a production-ready Movie Rating API for the System Administration & DevOps final exam. The project includes a complete Spring Boot application with Docker containerization and CI/CD pipeline.

## Student Information
- **Student ID**: 2023903114
- **Course**: System Administration & DevOps
- **Deadline**: December 14, 2024

## Features
- RESTful API for movies and ratings
- Unit and integration tests (JUnit 5)
- Docker containerization with PostgreSQL
- CI/CD pipeline with Gitea Actions
- Environment-based configuration

## Tech Stack
- **Backend**: Java 11, Spring Boot 2.7
- **Database**: H2 (Testing), PostgreSQL (Production)
- **Container**: Docker, Docker Compose
- **CI/CD**: Gitea Actions
- **Testing**: JUnit 5, Mockito

## Local Development

### Prerequisites
- Java 11 or higher
- Maven 3.6+
- Docker 20.10+
- Docker Compose 2.0+

### Running Tests
```bash
cd movie-api
mvn test# Trigger CI/CD pipeline
# Trigger CI/CD pipeline
