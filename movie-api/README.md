# FilmDB API

A REST API for managing films and reviews, built with Spring Boot and PostgreSQL.

**Student ID:** 2023905328  
**Branch:** 2023905328

---

## Features

- Film management (CRUD operations)
- Review system with 1-5 star ratings
- Automatic average score calculation
- Search films by title or genre
- Input validation with error messages
- Docker containerization

---

## Tech Stack

- Java 17
- Spring Boot 3.2.0
- Spring Data JPA
- PostgreSQL 15 (Production)
- H2 Database (Development/Testing)
- Maven
- Docker

---

## Quick Start

### Development Mode (H2 Database)

```bash
cd movie-api
./mvnw spring-boot:run
```

Access API at: `http://localhost:8080`

### Production Mode (Docker)

```bash
cd movie-api
cp .env.example .env
# Edit .env with your settings
docker compose up -d
```

---

## API Endpoints

### Films

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/films` | Get all films |
| GET | `/api/films/{id}` | Get film by ID |
| POST | `/api/films` | Create new film |
| PUT | `/api/films/{id}` | Update film |
| DELETE | `/api/films/{id}` | Delete film |
| GET | `/api/films/search?title=` | Search by title |
| GET | `/api/films/genre/{genre}` | Get by genre |

### Reviews

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/reviews` | Add review |
| GET | `/api/reviews/film/{filmId}` | Get reviews for film |
| GET | `/api/reviews/film/{filmId}/average` | Get average score |

---

## Example Requests

### Create Film
```bash
curl -X POST http://localhost:8080/api/films \
  -H "Content-Type: application/json" \
  -d '{"title":"Inception","director":"Christopher Nolan","year":2010,"genre":"Sci-Fi"}'
```

### Add Review
```bash
curl -X POST http://localhost:8080/api/reviews \
  -H "Content-Type: application/json" \
  -d '{"filmId":1,"reviewerName":"John","score":5,"comment":"Great film!"}'
```

### Get All Films
```bash
curl http://localhost:8080/api/films
```

---

## Running Tests

```bash
cd movie-api
./mvnw test
```

Generate coverage report:
```bash
./mvnw verify
# Report at: target/site/jacoco/index.html
```

---

## Project Structure

```
movie-api/
├── src/main/java/com/example/filmdb/
│   ├── FilmDbApplication.java
│   ├── config/
│   ├── controller/
│   ├── dto/
│   ├── entity/
│   ├── exception/
│   ├── repository/
│   └── service/
├── src/main/resources/
│   ├── application.properties
│   └── application-prod.properties
├── src/test/
├── Dockerfile
├── docker-compose.yml
└── pom.xml
```

---

## Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| DB_HOST | localhost | Database host |
| DB_PORT | 5432 | Database port |
| DB_NAME | filmdb | Database name |
| DB_USER | filmuser | Database user |
| DB_PASSWORD | changeme | Database password |

---

## License

Educational project - System Administration course.
