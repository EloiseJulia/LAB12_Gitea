# Gitea Deployment

**Student:** 张沐阳
**Student ID:** 2023903693
**Date:** $(date +%Y-%m-%d)

## Project Description

This project deploys a self-hosted Gitea Git server with PostgreSQL database using Docker Compose. Gitea provides Git repository hosting with web UI, similar to GitHub/Gitee but running on your own infrastructure.

## Architecture

- **Gitea**: Git server with web interface (port 3000) and SSH access (port 2222)
- **PostgreSQL**: Database for storing metadata, users, and repository information
- **Volumes**: Persistent storage for database and Git repositories
- **Network**: Internal network for service communication

## Deployment Instructions

### Prerequisites

- Docker and Docker Compose installed
- Git for version control
- SSH client for Git operations

### Step 1: Clone and Setup

```bash
git clone https://gitee.com/professor_baptiste/lab12_-gitea.git
cd lab12_-gitea
git checkout 2023903693
```

### Step 2: Configuration

```bash
# Create environment file from template
cp .env.example .env

# Edit with secure passwords
nano .env
```
Important: Change changeme_secure_password to a strong password!

### Step 3: Deploy
```bash

# Start all services
docker compose up -d

# Check status
docker compose ps

# View logs
docker compose logs -f
```
Wait for both services to show "healthy" status.

### Step 4: Initial Setup

    1.Open browser: http://localhost:3000

    2.Complete the installation form:

        Database settings should be pre-filled

        Set site title: "My Gitea Server"

        Create admin account (username: admin, email: admin@example.com)

        Click "Install Gitea"

### Step 5: SSH Configuration
```bash
# Generate SSH key (if you don't have one)
ssh-keygen -t rsa -b 4096 -C "jamesjames0816@qq.com"

# View public key
cat ~/.ssh/id_rsa.pub
```
1.In Gitea web UI: Settings → SSH/GPG Keys → Add Key

2.Paste your public key

3.Test SSH connection:
```bash
ssh -T git@localhost -p 2222
```
## Testing
### Test Web Access
```bash
curl -I http://localhost:3000
# Expected: HTTP 200 OK or 302 Found
```
### Test SSH Access
```bash
# Test SSH port
nc -zv localhost 2222
# Expected: Connection succeeded

# Test Git SSH authentication
ssh -T git@localhost -p 2222
# Expected: Hi there, admin! You've successfully authenticated...
```
### Test Git Operations
```bash
# Create repository in web UI, then:
git clone ssh://git@localhost:2222/admin/test-repo.git
cd test-repo
echo "# Test Repository" > README.md
git add README.md
git config user.email "admin@example.com"
git config user.name "admin"
git commit -m "Initial commit"
git push origin main
```
## Troubleshooting
### Problem 1: Database Connection Failed

Symptom: Gitea shows "Database connection failed" on first setup
Cause: PostgreSQL not ready or wrong credentials
Solution:

   - Wait for database healthcheck: docker compose logs db

   - Verify .env file has correct passwords

   - Check database is running: docker compose ps

### Problem 2: SSH Connection Refused

Symptom: ssh -T git@localhost -p 2222 fails
Cause: Port 2222 not mapped or Gitea not running
Solution:

   - Check port mapping: docker compose ps | grep 2222

   - Restart services: docker compose restart

### Problem 3: Port 3000 Already in Use

Symptom: docker compose up fails with port binding error
Cause: Another service using port 3000
Solution:

   - Change port in docker-compose.yml: "3001:3000"

   - Or stop the other service

## Security Considerations

   - Used strong, unique passwords in .env file

   - PostgreSQL port not exposed to host (internal only)

   - Running containers as non-root user (UID 1000)

   - SSH on non-standard port (2222) to avoid conflict with system SSH

   - Secrets stored in .env file (excluded from Git)

## What I Learned

This exercise taught me how to deploy complex multi-container applications using Docker Compose. I learned about service dependencies, health checks, and proper networking configuration between containers.

The most challenging part was understanding how Gitea connects to PostgreSQL using service names instead of localhost. This helped me understand Docker's internal DNS system and how containers communicate within the same network.

I also learned the importance of data persistence with volumes. Without volumes, all repositories and user data would be lost when containers restart. This is critical for production deployments.

The SSH port mapping was another valuable lesson. I now understand why we map container port 22 to host port 2222 - to avoid conflict with the system's SSH service while still providing Git operations over SSH.

Overall, this exercise gave me practical experience with real-world DevOps tasks like configuring environment variables, setting up health checks, and documenting deployment processes.