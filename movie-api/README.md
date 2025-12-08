# Movie API
Student ID: 2023901705

## How to run
1. Test: `mvn test`
2. Run: `cp .env.example .env` then `docker compose up --build`

## 🎁 Bonus Features Implemented

### 1. API Documentation (Swagger UI)
I have implemented OpenAPI 3 documentation.
- Access the UI here: `http://localhost:8080/swagger-ui/index.html`
- Allows interactive testing of endpoints directly from the browser.

### 2. Test Coverage Report (JaCoCo)
I have integrated the JaCoCo Maven plugin.
- It automatically generates a code coverage report during the `test` phase.
- Report location: `target/site/jacoco/index.html`
- The CI pipeline automatically verifies that this report is generated.

### 3. Database Migration (Flyway)
I use Flyway to manage database schema changes.
- Migration file: `src/main/resources/db/migration/V1__init.sql`
- Hibernate DDL is set to `validate`.