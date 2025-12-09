# Movie API (exam scaffold)

This is a minimal scaffold for the Movie Rating API exam.

How to build and run locally:

1. Copy `.env.example` to `.env` and edit credentials.

```bash
cp .env.example .env
# Edit .env to set strong passwords
```

2. (Optional - Docker) Build and run with Docker Compose — skipped in this guide per request.

3. Run locally (recommended for offline / quick testing):

```bash
# Build and run tests
mvn -B test

# Build the package
mvn -B -DskipTests package

# Run the jar
nohup java -jar target/demo-0.0.1-SNAPSHOT.jar > movie-api.log 2>&1 &
tail -n 200 movie-api.log

# Verify API
curl -sS http://localhost:8080/api/movies | jq .
```

Notes:
- This scaffold produces `target/demo-0.0.1-SNAPSHOT.jar` when packaged with the current `pom.xml`.
- CI workflow is available at `.gitea/workflows/2023000000.yaml` which runs Build → Test → Package on push (no docker steps).

