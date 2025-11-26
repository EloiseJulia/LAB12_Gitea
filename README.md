# Gitea Deployment

**Student:** Eve 
**Student ID:** 2023902043 
**Date:** $(date +%Y-%m-%d)

## Project Description

This project deploys a self-hosted Gitea Git server with PostgreSQL database. Gitea provides GitHub-like functionality including repository management, user authentication, and web-based Git operations.

## Architecture

- **Gitea**: Git server with web UI (port 3000) and SSH access (port 2222)
- **PostgreSQL**: Database for storing metadata (internal only)
- **Volumes**: Persistent storage for repositories and database
- **Network**: Internal bridge network for service communication

## Deployment Instructions

### Prerequisites

- Docker and Docker Compose installed
- Ports 3000 and 2222 available on host

### Step 1: Clone and Setup

```bash
# Clone the repository (replace with actual repo URL)
git clone <repository-url>
cd lab12-exercise2-gitea

# Switch to your branch
git checkout <your-student-id>
```

### Step 2:
```bash
# Create environment file from template
cp .env.example .env

# Edit with secure passwords
nano .env
# Change all 'changeme_secure_password' to strong passwords
```

### Step 3: Deploy
```bash
# Start services in background
docker compose up -d

# Check status
docker compose ps

# Monitor logs
docker compose logs -f
```

### Step 4: Initial Setup
1. Open browser: http://localhost:3000
2.Complete Gitea installation wizard:
    Database settings should be pre-configured
    Set site title: "My Gitea Server"
    Create admin account
    Complete installation

### Step 5: SSH Configuration
```bash
# Generate SSH key (if you don't have one)
ssh-keygen -t ed25519 -C "your_email@example.com"

# Copy public key
cat ~/.ssh/id_ed25519.pub

# Add to Gitea: User Profile → Settings → SSH Keys → Add Key
```

## Testing

### Test Web Access
```bash
# Test web UI
curl -I http://localhost:3000
# Expected: HTTP 200 OK or 302 Found
```

### Test SSH Access

```bash
# Test SSH connection
ssh -T git@localhost -p 2222
# Expected: "Hi there, username! You've successfully authenticated..."
```

### Test Git Operations
```bash
# Create test repository in web UI, then:
git clone ssh://git@localhost:2222/username/test.git
cd test
echo "# Test Repository" > README.md
git add README.md
git config user.email "test@example.com"
git config user.name "Test User"
git commit -m "Initial commit"
git push origin main
```

## Troubleshooting
Problem 1: Gitea fails to start - database connection refused
Symptom: Gitea logs show "dial tcp: lookup db: no such host"
Cause: Gitea starting before PostgreSQL is ready
Solution: Added healthcheck and depends_on condition in docker-compose.yml

Problem 2: SSH clone fails with permission denied
Symptom: "Permission denied (publickey)" when cloning via SSH
Cause: SSH key not properly added to Gitea
Solution: Verify public key is correctly copied to Gitea SSH keys settings

Problem 3: Port 2222 already in use
Symptom: Docker Compose fails with "port is already allocated"
Cause: Another service using port 2222
Solution: Stop the conflicting service or change port mapping in docker-compose.yml

Problem 4: Data lost after container restart
Symptom: Repositories disappear after docker compose down/up
Cause: Volumes not properly configured
Solution: Ensure named volumes are defined and mounted correctly

## Security Considerations
PostgreSQL port not exposed to host (internal only)
Strong passwords in .env file (not committed to Git)
Gitea runs as non-root user (UID 1000)
SSH on non-standard port (2222) to avoid conflict with system SSH
Environment variables for all sensitive configuration

## What I Learned
This exercise taught me how to deploy a complex multi-container application with proper service dependencies. I learned the importance of health checks to ensure services start in the correct order, and how Docker Compose networking allows containers to communicate using service names.
The port mapping concept was particularly valuable - understanding why we map container port 22 to host port 2222 to avoid conflicts with the system SSH daemon. This is a common pattern in production deployments where multiple services need SSH-like functionality.
Data persistence with Docker volumes was another key learning. I now understand how named volumes provide reliable storage that survives container restarts and recreations, which is essential for database and repository data.
Overall, this exercise strengthened my Docker Compose skills and gave me confidence in deploying production-ready applications with proper architecture patterns for scalability and maintainability.