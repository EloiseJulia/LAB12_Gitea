# Gitea Deployment

**Student:** Luke
**Student ID:** 2023905941
**Date:** 2025.11.29

## Project Description

This project deploys a self-hosted Gitea Git server using Docker Compose. Gitea provides Git repository hosting with web interface, similar to GitHub or Gitee, but running on your own infrastructure.

## Architecture

- **Gitea**: Git server with web UI (port 3000) and SSH access (port 2222)
- **PostgreSQL**: Database for storing metadata (internal only)
- **Volumes**: Persistent storage for repositories and database
- **Network**: Internal network for service communication

## Deployment Instructions

### Prerequisites

- Docker and Docker Compose installed
- Git client installed
- Ports 3000 and 2222 available on host

### Step 1: Clone and Setup

```bash
# Create working directory
mkdir -p ~/lab12-gitea-work
cd ~/lab12-gitea-work
```

### Step 2: Configuration

```bash
# Copy the environment template
cp .env.example .env

# Edit the .env file to set secure passwords
nano .env
```

Make sure to change the default passwords in the .env file to secure ones.

### Step 3: Deploy

```bash
# Start the services
docker-compose up -d

# Check the status of services
docker-compose ps
```

### Step 4: Initial Setup

1. Open your browser and navigate to http://localhost:3000
2. You will see the Gitea installation page
3. Most settings are pre-configured from environment variables
4. Set your site title (e.g., "My Gitea Server")
5. Create an admin account with a strong password
6. Click "Install Gitea" to complete the setup

### Step 5: SSH Configuration

```bash
# Generate SSH key (if you don't have one)
ssh-keygen -t ed25519 -C "your_email@example.com"

# Add your public key to Gitea
# 1. Copy your public key:
cat ~/.ssh/id_ed25519.pub

# 2. In Gitea web UI:
#    - Go to Settings > SSH Keys
#    - Add your public key with a name
```

Test SSH connection:
```bash
ssh -T git@localhost -p 2222
```

## Testing

### Test Web Access

```bash
curl -I http://localhost:3000
```
Expected: HTTP 200 or 302 response

### Test SSH Access

```bash
nc -zv localhost 2222
```
Expected: Connection succeeded

### Test Git Operations

```bash
# Create a test repository in Gitea web UI first
# Then clone it:
git clone ssh://git@localhost:2222/username/test.git
cd test
echo "# Test" >> README.md
git add README.md
git commit -m "Test commit"
git push origin main
```

## Troubleshooting

### Problem 1: Database Connection Failed

**Symptom:** Gitea container keeps restarting with database connection errors
**Cause:** Environment variables in .env file don't match between PostgreSQL and Gitea settings
**Solution:** Verify that POSTGRES_USER/POSTGRES_DB/POSTGRES_PASSWORD match GITEA_DB_USER/GITEA_DB_NAME/GITEA_DB_PASSWORD

### Problem 2: SSH Connection Refused

**Symptom:** SSH connection to port 2222 fails
**Cause:** Gitea container not running or port mapping incorrect
**Solution:** Check container status with `docker-compose ps` and verify port mapping in docker-compose.yml

### Problem 3: Permission Denied on Volumes

**Symptom:** Gitea or PostgreSQL fails to write data
**Cause:** Wrong user permissions on volume mounts
**Solution:** Ensure USER_UID and USER_GID in .env match your host user ID

## Security Considerations

- All sensitive data is stored in environment variables, not in the code
- PostgreSQL is not exposed to external networks
- Gitea runs as non-root user (UID 1000, GID 1000)
- SSH access requires key-based authentication
- HTTPS should be used in production (not configured in this example)

## What I Learned

This exercise taught me how to deploy a complete multi-container application using Docker Compose. I learned about service dependencies, health checks, and networking between containers. Understanding how to configure environment variables properly was crucial for making the services communicate correctly.

Working with Gitea specifically helped me understand how Git hosting platforms work under the hood. Configuring SSH access was challenging but taught me about port mapping and service isolation. The importance of data persistence through volumes became clear when I tested container restarts.

I also learned the importance of proper documentation for DevOps tasks. Having a clear README with step-by-step instructions makes it much easier for others (or future me) to deploy and maintain the application. Troubleshooting the various issues that arose during deployment helped improve my problem-solving skills in a containerized environment.