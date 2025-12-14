# Setup Checklist for Professor's Computer

This checklist ensures the project will run correctly on any machine, including the professor's computer.

## ✅ Pre-Submission Checklist

### 1. Required Files
- [x] `pom.xml` - Maven project configuration
- [x] `Dockerfile` - Multi-stage Docker build
- [x] `docker-compose.yml` - Application + PostgreSQL setup
- [x] `.env.example` - Environment variables template
- [x] `.gitignore` - Excludes `.env` and `target/`
- [x] `README.md` - Complete setup instructions

### 2. Source Code
- [x] All Java source files in `src/main/java/com/movies/`
- [x] All test files in `src/test/java/com/movies/`
- [x] Application properties for dev and prod
- [x] No hardcoded paths or personal information

### 3. Configuration
- [x] Environment variables use `.env` file (not hardcoded)
- [x] Database connection uses environment variables
- [x] Ports are configurable (default 8080)
- [x] `.env.example` has placeholder values

### 4. Documentation
- [x] README.md includes:
  - How to run tests locally
  - How to start with Docker Compose
  - CI/CD pipeline description
  - Assumptions and decisions

## 🚀 Quick Start for Professor

### Prerequisites
- Docker Engine 20.10+
- Docker Compose 2.0+
- Java 21 (for local testing, optional)

### Steps to Run

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd lab12_-gitea
   cd movie-api
   ```

2. **Create environment file**
   ```bash
   cp .env.example .env
   # Edit .env with actual values (or use defaults)
   ```

3. **Start the application**
   ```bash
   docker compose up --build
   ```

4. **Verify it works**
   - API: http://localhost:8080
   - Health: http://localhost:8080/actuator/health

5. **Run tests (optional)**
   ```bash
   mvn test
   ```

## 🔍 Verification

Run the verification script:
```bash
cd movie-api
./verify-setup.sh
```

This will check:
- All required files exist
- No hardcoded paths
- Configuration is correct
- Documentation is complete

## ⚠️ Common Issues

### Port Already in Use
If port 8080 is busy, modify `docker-compose.yml`:
```yaml
ports:
  - "8081:8080"  # Change to 8081
```

### Database Connection Fails
1. Check `.env` file exists and has correct values
2. Verify PostgreSQL container is healthy: `docker compose ps`
3. Check logs: `docker compose logs db`

### Docker Build Fails
1. Ensure Docker is running
2. Check internet connection (needs to pull images)
3. Verify Dockerfile syntax

## 📝 Notes

- All paths are relative (no absolute paths)
- No personal information in code
- Environment variables are used for all configuration
- Default values work out of the box
- README provides complete instructions

