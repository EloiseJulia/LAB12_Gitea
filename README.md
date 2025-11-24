# Gitea Deployment Project

**Student:** Rock
**Student ID:** [2023905330]
**Date:** 2025-11-24

## Project Description

This project involves deploying a self-hosted Git service (Gitea) paired with a PostgreSQL database using Docker Compose. The goal is to understand container orchestration, service dependencies, persistent storage, and SSH port mapping strategies in a virtualized environment.

## Architecture

- **Services:**
  - `gitea`: The web application and Git server (Image: `gitea/gitea:latest`).
  - `db`: The backend database (Image: `postgres:15-alpine`).
- **Networking:**
  - Custom bridge network `gitea-net` for internal communication.
  - Host Port `3000` mapped to Container Port `3000` (Web UI).
  - Host Port `2222` mapped to Container Port `22` (SSH).
- **Persistence:**
  - `postgres_data`: Stores database records.
  - `gitea_data`: Stores Git repositories and configuration.

## Deployment Instructions

### Prerequisites

- Ubuntu VM with Docker and Docker Compose installed.
- Basic understanding of Git and SSH.

### Step 1: Setup Workspace

```bash
# Create necessary configuration files
touch docker-compose.yml .env.example .gitignore
# (Files are included in the repository)
```

### Step 2: Configuration
Copy the example environment file:

```bash
cp .env.example .env
Edit .env to set strong passwords for POSTGRES_PASSWORD and GITEA__database__PASSWD.
```

### Step 3: Deploy
Start the services in detached mode:

```Bash
docker compose up -d
```

### Step 4: Initial Setup
Access http://localhost:3000 in the browser.

The database configuration is automatically loaded from environment variables.

Set the SSH Server Port to 2222.

Created an administrator account and completed installation.

### Step 5: SSH Configuration
Generated/Located SSH public key on the host machine (~/.ssh/id_ed25519.pub).

Added the public key to Gitea via Settings > SSH / GPG Keys.

Verified connection:

```Bash
ssh -T git@localhost -p 2222
```
Testing Results
Test Web Access
Command: curl -I http://localhost:3000 Result: HTTP/1.1 200 OK (Service is reachable).

Test SSH Access
Command: ssh -T git@localhost -p 2222 Result: Authenticated successfully as user rock.

Test Git Operations
Successfully performed the following workflow:

```Bash

git clone ssh://git@localhost:2222/rock/test-repo.git
cd test-repo
echo "Testing push" > README.md
git add .
git commit -m "Test commit"
git push origin main
```

## Troubleshooting
### Problem 1: SSH Connection Refused
Symptom: Running git clone ssh://git@localhost/rock/repo.git failed. Cause: By default, SSH uses port 22, but Gitea is mapped to port 2222 on the host to avoid conflict with the system SSH. Solution: Specified the port explicitly using ssh://git@localhost:2222/....

### Problem 2: Database Connection Error on Startup
Symptom: Gitea container kept restarting or failing to connect to DB initially. Cause: The Gitea application started faster than the PostgreSQL database initialization. Solution: Added a healthcheck to the db service and configured depends_on: condition: service_healthy in gitea service to ensure correct startup order.

### Problem 3: Git Push Permission Denied (Public Key)
Symptom: Gitea asked for a password when cloning, instead of using the SSH key. Cause: I hadn't added the id_ed25519.pub key to the Gitea user settings yet. Solution: Copied the content of ~/.ssh/id_ed25519.pub and added it to the web UI under SSH Keys.

## Security Considerations
Secrets Management: Used .env file to store sensitive passwords and added it to .gitignore to prevent accidental checks-in.

User Privileges: Configured Gitea to run as a non-root user (USER_UID=1000) to minimize security risks.

Network Isolation: The database port (5432) is not exposed to the host, only accessible within the Docker network.

# What I Learned
Through this exercise, I gained a deeper understanding of microservices architecture. I learned that service dependency management (waiting for the DB to be ready) is crucial in Docker Compose.

I also clarified the confusion between Container Ports vs. Host Ports, especially why we need to map port 2222 to 22 for SSH. Finally, configuring the environment variables manually taught me how backend services authenticate with each other in a containerized environment.
