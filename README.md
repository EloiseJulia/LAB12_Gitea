# Gitea Deployment

**Student:** Adam
**Student ID:** 2023903992
**Date:** 2025-11-28

## Project Description

This project deploys a self-hosted Git service using Gitea with PostgreSQL database backend. It provides a private, GitHub-like platform for code repository management, allowing complete control over your Git server, user data, and repositories in your own environment.

## Architecture

The deployment consists of two main services:
- **Gitea Application**: Web interface accessible on port 3000, SSH Git operations on port 2222
- **PostgreSQL Database**: Internal database service running on port 5432 (not exposed to host)
- **Data Volumes**: gitea-data volume for Git repositories and attachments, postgres-data volume for database storage
- **Network**: Custom gitea-network for secure internal service communication

## Deployment Instructions

### Prerequisites

- Docker and Docker Compose installed
- Git client for version control operations
- SSH client for authentication
- Web browser for accessing Gitea web interface
- Basic knowledge of Docker and Git operations

### Step 1: Clone and Setup

```bash
# Create working directory
mkdir -p ~/lab12-work
cd ~/lab12-work

# Create all required files
touch docker-compose.yml .env.example .gitignore README.md PLAN.md

### Step 2: Configuration

# Copy environment template
cp .env.example .env

# Edit environment file with secure passwords
nano .env

# Generate strong passwords if needed
openssl rand -base64 32 | head -c 16

### Step 3: Deploy
# Start all services in detached mode 

docker-compose up -d

# Monitor service logs
docker-compose logs -f

# Check service status
docker-compose ps
### Step 4: Initial Setup
Open web browser to http://localhost:3000

Complete Gitea installation wizard:

Database settings are automatically configured from environment variables

Set site title to your preferred name (e.g., "My Git Server")

Create administrator account with username, email, and secure password

Click "Install Gitea" to complete the setup process

### Step 5: SSH Configuration

# Generate SSH key pair if not exists
ssh-keygen -t rsa -b 4096 -C "your_email@example.com"

# Start SSH agent and add private key
eval "$(ssh-agent -s)"
ssh-add ~/.ssh/id_rsa

# Display public key for Gitea configuration
cat ~/.ssh/id_rsa.pub

## Testing

### Test Web Access

curl -I http://localhost:3000
# Expected: HTTP/1.1 200 OK or 302 Found

### Test SSH Access
ssh -T git@localhost -p 2222
# Expected: Hi there, username! You've successfully authenticated...

### Test Git Operations
# Create repository via web UI first, then clone via SSH
git clone ssh://git@localhost:2222/username/test-repo.git

# Navigate to repository and make changes
cd test-repo
echo "# Test Repository" >> README.md

# Configure Git user if not already set
git config user.email "you@example.com"
git config user.name "Your Name"

# Commit and push changes
git add README.md
git commit -m "Add test content to README"
git push origin main

## Troubleshooting
###Problem 1: Docker Compose Command Not Found
Symptom: docker: unknown command: docker compose
Cause: Using older Docker version that doesn't support Compose V2 syntax
Solution: Use docker-compose (with hyphen) command instead of docker compose

###Problem 2: PostgreSQL Connection Refused
Symptom: Gitea fails to start with database connection errors in logs
Cause: Database service not ready or password mismatch in environment variables
Solution: Check database health status, verify all passwords match in .env file, and ensure healthcheck passes before Gitea starts

###Problem 3: SSH Connection Refused on Port 2222
Symptom: ssh: connect to host localhost port 2222: Connection refused
Cause: Gitea container not running or port mapping incorrect in docker-compose.yml
Solution: Verify container status with docker-compose ps and check port configuration in docker-compose.yml

###Problem 4: Permission Denied for Git Operations
Symptom: Permission denied (publickey) when cloning repositories
Cause: SSH key not properly configured or not added to Gitea
Solution: Verify SSH key is added to Gitea account and test SSH connection separately

## Security Considerations
Used strong, randomly generated passwords for all database authentication

PostgreSQL database port not exposed to host network for internal-only access

Running containers as non-root user (UID 1000) to reduce privilege escalation risks

Implemented named volumes for data isolation and protection

Configured SSH service on non-standard port (2222) to avoid conflicts with system SSH

Utilized environment variables for secure configuration management

Excluded .env file with sensitive data from version control via .gitignore

Implemented health checks to ensure service reliability

Used custom Docker network for service isolation
##What I Learned
Through this Gitea deployment project, I gained comprehensive experience in containerized application deployment using Docker Compose. I learned how to properly configure multi-service applications with dependencies, health checks, and appropriate startup ordering. The project taught me the importance of service discovery in Docker networks and how containers communicate using service names rather than IP addresses, which is crucial for dynamic environments.

I developed a deeper understanding of environment variable management and configuration security practices. Working with Gitea's double-underscore environment variable format was particularly educational, demonstrating how complex applications can be efficiently configured through environment variables. The hands-on experience with PostgreSQL health checks and service dependencies reinforced the importance of ensuring services are truly ready before dependent services start, preventing runtime issues and improving overall system reliability.

This project emphasized the critical nature of documentation, testing procedures, and security considerations in DevOps practices. Creating clear, tested instructions and comprehensive troubleshooting guides proved essential for reproducible deployments. The security measures implemented throughout the project provided practical experience in securing containerized applications, from network isolation to proper credential management. Overall, this exercise significantly built my confidence in deploying and managing production-like services while adhering to industry best practices.
