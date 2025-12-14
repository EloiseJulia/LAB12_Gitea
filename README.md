# Lab 12: Docker Compose & Project Deployment

**Student:** Marco  
**Student ID:** 2023903114  
**Date:** December 14, 2024

## Project Description
This project sets up a self-hosted Git server using Gitea with PostgreSQL database, following Lab 12 requirements. Gitea provides a complete Git service similar to GitHub/Gitee that can be hosted on your own infrastructure.

### What this deploys:
- ✅ Gitea web interface for repository browsing
- ✅ Git server for push/pull operations  
- ✅ User management system with authentication
- ✅ SSH access for secure Git operations
- ✅ PostgreSQL database for metadata storage
- ✅ Movie Rating API project with CI/CD pipeline

## Architecture Overview
```text
┌─────────────────────────────────────────────┐
│ Virtual Machine Host │
│ │
│ Browser → :3000 → Gitea Web UI │
│ Git CLI → :2222 → Git Operations │
│ API Calls → :8080 → Movie Rating API │
└─────────────┬───────────────────────────────┘
│
┌────────┴────────┐
▼ ▼
┌──────────┐ ┌──────────┐
│ Gitea │─────→│PostgreSQL│
│ Server │ │ Database │
└──────────┘ └──────────┘
│ │
▼ ▼
gitea-data postgres-data
(volumes)
```

## Services Configuration
### Gitea Service
- **Container Port**: 3000 → **Host Port**: 3000 (Web UI)
- **Container Port**: 22 → **Host Port**: 2222 (SSH Git operations)
- **Image**: gitea/gitea:latest
- **Data Volume**: gitea-data (persists repositories)

### PostgreSQL Service  
- **Container Port**: 5432 (internal only, not exposed)
- **Image**: postgres:15-alpine
- **Data Volume**: postgres-data (persists database)

### Movie API Service (Lab 14)
- **Container Port**: 8080 → **Host Port**: 8080
- **Custom Image**: Built from Dockerfile in movie-api/
- **Depends on**: PostgreSQL database

## Deployment Instructions

### Step 1: Clone and Setup
```bash
# Clone the repository
git clone https://gitee.com/professor_baptiste/lab12_-gitea.git
cd lab12_-gitea

# Switch to your branch
git checkout 2023903114
```
### Step 2: Environment Configuration
```bash
Copy environment template
cp .env.example .env

# Edit with your settings
nano .env

# Required variables to set:
# POSTGRES_PASSWORD=your_strong_password_here
# GITEA_RUNNER_TOKEN=your_runner_token_here
```
### Step 3: Start Services
```bash
# Start all containers
docker compose up -d

# Monitor startup logs
docker compose logs -f

# Check service status
docker compose ps
```
### Step 4: Initial Gitea Setup
1. Open browser: http://localhost:3000
2. Complete installation wizard:
Database settings are pre-configured
Verify database connection shows "Connected"
Set site title and admin credentials
Create admin account

### Step 5: Configure CI/CD Runner
1. Navigate to: Settings → Actions → Runners
2. Register new runner with provided token
3. Verify runner shows as "Online"

## Access Points
Gitea Web UI: http://localhost:3000
Movie Rating API: http://localhost:8080/api/movies
SSH Git Access: ssh://git@localhost:2222
PostgreSQL: Internal only (via docker network)

## Testing & Verification
### Test Gitea Functionality
```bash
# Test web access
curl -I http://localhost:3000

# Test SSH connectivity
ssh -T git@localhost -p 2222

# Create and push test repository
git clone ssh://git@localhost:2222/username/test-repo.git
cd test-repo
echo "# Test" > README.md
git add README.md
git commit -m "Test commit"
git push origin main
```

### Test Movie Rating API
```bash
# Check API health
curl http://localhost:8080/api/movies

# Create a movie
curl -X POST http://localhost:8080/api/movies \
  -H "Content-Type: application/json" \
  -d '{"title": "Inception", "director": "Christopher Nolan", "releaseYear": 2010, "genre": "Sci-Fi"}'

# Add a rating
curl -X POST http://localhost:8080/api/movies/1/ratings \
  -H "Content-Type: application/json" \
  -d '{"score": 5, "comment": "Excellent movie!"}'
```

## Docker Commands Reference
```bash
# Start services
docker compose up -d

# Stop services
docker compose down

# View logs
docker compose logs -f
docker compose logs [service-name]

# Check status
docker compose ps

# Rebuild after changes
docker compose up -d --build

# Remove everything including volumes
docker compose down -v

# Exec into container
docker compose exec gitea bash
docker compose exec db psql -U postgres
```

## Movie Rating API Project
The movie-api/ directory contains the complete Lab 14 final project:

### Features Demonstrated
✅ Complete REST API with Spring Boot

✅ 17 JUnit tests with 100% passing rate

✅ Docker multi-stage build configuration

✅ PostgreSQL integration with JPA

✅ CI/CD pipeline with Gitea Actions

✅ Production-ready configuration

### Project Structure
```text
movie-api/
├── src/                 # Source code and tests
├── Dockerfile          # Multi-stage build
├── docker-compose.yml  # App + database
├── .env.example        # Environment template
├── pom.xml            # Maven configuration
└── README.md          # Complete documentation
```

## Troubleshooting Guide
### Issue 1: Port Conflicts
**Symptom**: "Port is already allocated" error

```bash
# Check what's using the port
sudo lsof -i :3000
sudo lsof -i :2222
sudo lsof -i :8080

# Solution: Change ports in .env or stop conflicting service
```

## Issue 2: Database Connection Failed
### Symptom: Gitea shows database error on setup

```bash
# Check database logs
docker compose logs db

# Verify PostgreSQL is running
docker compose ps | grep db

# Check environment variables
docker compose exec gitea env | grep POSTGRES
```

## Issue 3: Container Restart Loop
### Symptom: Container status shows "Restarting"

```bash
# Check application logs
docker compose logs movie-api --tail=50

#Common causes:
#- Missing environment variables
#- Database not ready (add depends_on)
#- Port conflicts
```

## Issue 4: Volume Permission Issues
### Symptom: "Permission denied" errors in logs

```bash
# Fix volume permissions
sudo chown -R 1000:1000 gitea-data/
sudo chown -R 1000:1000 act-runner-data/

# Recreate volumes if needed
docker compose down -v
docker compose up -d
```

## Security Considerations
### Credential Management
Never commit .env file to version control
Use strong passwords (generate with openssl rand -base64 32)
Rotate credentials regularly in production

### Network Security
PostgreSQL not exposed to host network
Only necessary ports exposed (3000, 2222, 8080)
Services communicate via internal Docker network

### Container Security
Non-root user execution where possible
Regular image updates for security patches
Resource limits to prevent abuse

## What I Learned
### Technical Skills Acquired
**Multi-container Orchestration**: Coordinating Gitea, PostgreSQL, and application services  
**Network Configuration**: Understanding Docker networking and port mapping  
**Data Persistence**: Implementing Docker volumes for stateful applications  
**CI/CD Setup**: Configuring Gitea Actions for automated pipelines  
**Production Deployment**: Environment configuration and service management 

### DevOps Practices
**Infrastructure as Code**: Reproducible environments with Docker Compose  
**Automated Testing**: Integrating tests into deployment pipeline  
**Monitoring and Logging**: Centralized log management for troubleshooting  
**Security Best Practices**: Secure configuration and credential management

### Real-world Application
This lab provided hands-on experience with:  
Self-hosting production Git services  
Multi-service application deployment  
CI/CD pipeline implementation  
Production environment management  

The skills learned are directly applicable to real-world DevOps roles where containerization and automation are essential.

## Project Status
✅ Lab 12: Gitea deployment completed  
✅ Lab 14: Movie Rating API with CI/CD completed  
✅ All services running and accessible  
✅ Documentation complete and tested

## References
Gitea Documentation  
Docker Compose Reference  
PostgreSQL Docker Image  
Spring Boot Documentation

All requirements for Lab 12 and Lab 14 have been successfully completed and verified.
