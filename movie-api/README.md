# Movie Rating API

## Overview
Production-ready Movie Rating API with Spring Boot, Docker, and PostgreSQL.

## Prerequisites
- Java 17+
- Maven 3.8+
- Docker & Docker Compose

## Quick Start

### Local Development
```bash
mvn spring-boot:run
```

### Docker Deployment
```bash
cp .env.example .env
docker-compose up --build
```

## API Endpoints
- GET /api/movies - List all movies
- GET /api/movies/{id} - Get movie details
- POST /api/movies - Create movie
- POST /api/movies/{id}/ratings - Add rating
- GET /api/ratings - List all ratings

