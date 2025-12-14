# Project Plan

## Goal
Setup a self-hosted Gitea environment and implement a CI/CD pipeline for the Movie API application.

## Milestones
1.  **Environment Setup**
    - [x] Configure Docker and Docker Compose.
    - [x] Deploy Gitea server using Docker.
    - [x] Verify Gitea accessibility.

2.  **Movie API Development**
    - [x] Initialize Spring Boot project.
    - [x] Implement Entity, Service, Controller, and Repository.
    - [x] Configure PostgreSQL database connection.
    - [x] Write Unit and Integration tests.

3.  **Containerization & CI/CD**
    - [x] Create Dockerfile for the application.
    - [x] Define Gitea Actions workflow.
    - [x] Verify pipeline execution (Build -> Test -> Package).

## Future Improvements
- Add monitoring with Prometheus and Grafana.
- Implement more comprehensive security checks in the pipeline.