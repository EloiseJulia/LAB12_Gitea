# 🎯 Gitea Deployment

**Student:** Peggy <br>
**Student ID:** 2023903694 <br>
**Date:** 2025.11.25

## 📋 Project Description

This project deploys a self-hosted Gitea Git server with PostgreSQL database using Docker Compose. Gitea provides Git repository hosting with web interface, similar to GitHub but self-hosted.

## 🗂️ Architecture

- **Gitea**: Git server with web UI on port 3000 and SSH on port 2222
- **PostgreSQL**: Database for storing metadata, not exposed to host
- **Volumes**: Persistent storage for repositories and database
- **Custom Network**: Isolated network for service communication

## 🚀 Deployment Instructions

### Prerequisites

- Docker and Docker Compose installed
- Git client
- SSH client

### Step 1: Clone and Setup

```bash
git clone git@gitee.com:professor_baptiste/lab12_-gitea.git

cd lab12-exercise2-giteag
```

### Step 2: Configuration
```bash
# Copy environment template
cp .env.example .env

# Edit with secure passwords
nano .env
```

### Step 3: Deploy
```bash
# Start services
docker compose up -d

# Check status
docker compose ps

# View logs
docker compose logs -f
```
### Step 4: Initial Setup
1.Open http://localhost:3000 in browser

2.Complete installation wizard

3.Create admin account

4.Configure site settings

### Step 5: SSH Configuration
```bash
# Generate SSH key (if needed)
ssh-keygen -t ed25519 -C "your_email@example.com"

# Add public key to Gitea
cat ~/.ssh/id_ed25519.pub
# Copy output and add to Gitea Settings → SSH Keys

# Test connection
ssh -T git@localhost -p 2222
```

## 🧪 Testing
1.Test Web Access
```bash
curl -I http://localhost:3000
# Expected: HTTP/1.1 200 OK or 302 Found
```
2.Test SSH Access
```bash
nc -zv localhost 2222
# Expected: Connection to localhost port 2222 [tcp/*] succeeded!
```
3.Test Git Operations
```bash
git clone ssh://git@localhost:2222/admin/test-repo.git
cd test-repo
echo "Test content" > test.txt
git add test.txt
git commit -m "Add test file"
git push origin main
```

## ✅ Troubleshooting

### Problem 1: Database Connection Failed
**Symptom:**  Gitea fails to start with database connection errors

**Cause:** PostgreSQL not ready when Gitea starts

**Solution:** Added healthcheck and depends_on condition in docker-compose.yml

### Problem 2: SSH Clone Fails
**Symptom:** git clone over SSH fails with permission denied

**Cause:** SSH key not properly added to Gitea

**Solution:** Regenerated SSH key and carefully copied entire public key to Gitea

### Problem 3: Repository Not Found Error

**Symptom:** `error: Cannot find repository: admin/test-repo`

**Cause:** Using wrong username in repository URL. Actual username was 'peggy' not 'admin'

**Solution:** Used correct repository URL: `ssh://git@localhost:2222/peggy/test-repo.git`

**Lesson:** Always verify the actual username in Gitea when cloning repositories

### Problem 4: Port Already in Use
**Symptom:** Docker Compose fails to start due to port conflicts

**Cause:** Other services using ports 3000 or 2222

**Solution:** Stopped conflicting services or changed port mappings

## 📚 Security Considerations
- Used non-root user (UID=1000) for Gitea container

- PostgreSQL port not exposed to host

- Strong passwords in .env file

- SSH on non-standard port (2222) to avoid conflict with system SSH

- Environment variables for sensitive data

## 💡 What I Learned
This project taught me how to deploy complex multi-container applications with proper service dependencies and health checks. I learned the importance of planning the architecture before implementation, especially for networking and data persistence.

I gained practical experience with Docker Compose service dependencies and health checks, ensuring that Gitea only starts after PostgreSQL is fully ready. The port mapping strategy for SSH was particularly educational, understanding why we map container port 22 to host port 2222.

Debugging connection issues between containers helped me understand Docker networking better. The experience of reading official documentation for Gitea and PostgreSQL Docker images was valuable for real-world DevOps work.

Overall, this exercise reinforced the importance of proper planning, documentation, and testing in infrastructure deployment projects.