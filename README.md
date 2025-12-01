# Gitea Deployment

**Student:** Summer  
**Student ID:** 2023903692  
**Date:** 2025-11-27

## Project Description

This project deploys a self-hosted Git server using Gitea with PostgreSQL database. Gitea is a lightweight, open-source Git service similar to GitHub/Gitee that you can run on your own infrastructure.

**What this deploys:**
- Gitea web interface for browsing repositories
- Git server for push/pull operations
- User management system
- SSH access for Git operations
- PostgreSQL database for metadata storage

**Why Gitea?**
- Self-hosted alternative to GitHub/Gitee
- Full control over your Git repositories
- No coding required - pure DevOps infrastructure skills
- Real-world application used in production environments

## Architecture

### Components

```
┌────────────────────────────────────────┐
│       Your Computer (Host)             │
│                                        │
│  Browser → :3000 → Gitea Web UI       │
│  Git CLI → :2222 → Git Push/Pull      │
└─────────────┬──────────────────────────┘
              │
     ┌────────┴────────┐
     ▼                 ▼
┌──────────┐      ┌──────────┐
│  Gitea   │─────→│PostgreSQL│
│          │      │          │
└──────────┘      └──────────┘
     │                  │
     ▼                  ▼
gitea-data      postgres-data
(repos)         (metadata)
```

### Services

- **Gitea**: Git server and web interface (port 3000 for web, port 2222 for SSH)
- **PostgreSQL**: Database for storing Gitea metadata (internal only, not exposed)

### Port Mappings

| Service    | Container Port | Host Port | Purpose           |
|------------|----------------|-----------|-------------------|
| Gitea Web  | 3000           | 3000      | Web interface     |
| Gitea SSH  | 22             | 2222      | Git operations    |
| PostgreSQL | 5432           | (none)    | Internal only     |

**Why port 2222 for SSH?** Port 22 on the host is used by system SSH. Mapping container port 22 to host port 2222 avoids conflicts.

## Deployment Instructions

### Prerequisites

- Docker installed (version 20.10+)
- Docker Compose installed (version 2.0+)
- At least 2GB free disk space
- Ports 3000 and 2222 available

---

### Step 1: Clone and Setup

```bash
# Clone the repository
git clone https://gitee.com/professor_baptiste/lab12_-gitea.git
cd lab12_-gitea

# Checkout your branch
git checkout 2023903692  # Replace with your student ID
```

### Step 2: Configuration

```bash
# Create .env file from template
cp .env.example .env

# Edit .env and set a strong password
nano .env
# Change POSTGRES_PASSWORD to a strong password
# Example: openssl rand -base64 32
```

> **Important:** Use a strong password! The default password is for testing only.

---

### Step 3: Deploy

```bash
# Start all services
docker compose up -d

# Monitor logs (wait for "Gitea is running" message)
docker compose logs -f gitea
# Press Ctrl+C to exit

# Check service status
docker compose ps
# Both services should show "Up" status
```

---

### Step 4: Initial Setup

1. **Open browser:** http://localhost:3000

2. **Gitea installation page will appear:**
   - Database settings are pre-configured from environment variables
   - Most fields should be auto-filled
   - Verify database connection shows "Connected"

3. **Configure site:**
   - Site Title: Your choice (e.g., "My Gitea Server")
   - Repository Root Path: `/data/git/repositories` (default)
   - Git LFS Root Path: `/data/git/lfs` (default)
   - Run As Username: `git` (default)

4. **Create admin account:**
   - Username: Choose your admin username
   - Password: Set a strong password
   - Email: Your email address

5. **Complete installation**

---

### Step 5: SSH Configuration

1. **Generate SSH key (if you don't have one):**
   ```bash
   ssh-keygen -t ed25519 -C "your_email@example.com"
   # Press Enter to accept default location
   # Optionally set a passphrase
   ```

2. **Add public key to Gitea:**
   - Log in to Gitea web interface
   - Go to Settings → SSH / GPG Keys
   - Click "Add Key"
   - Paste your public key: `cat ~/.ssh/id_ed25519.pub`
   - Click "Add Key"

3. **Test SSH connection:**
   ```bash
   ssh -T git@localhost -p 2222
   # Should show: "Hi there, username! You've successfully authenticated..."
   ```

4. **Create and clone a test repository:**
   ```bash
   # In Gitea web UI: Create a new repository (e.g., "test-repo")
   
   # Clone via SSH
   git clone ssh://git@localhost:2222/username/test-repo.git
   cd test-repo
   
   # Make a test commit
   echo "# Test Repository" > README.md
   git add README.md
   git commit -m "Initial commit"
   git push origin main
   ```

---

## Testing

### Test Web Access

```bash
# Check if web UI is accessible
curl -I http://localhost:3000
# Expected: HTTP 200 or 302

# Or open in browser
open http://localhost:3000  # macOS
```

### Test SSH Access

```bash
# Check if SSH port is accessible
nc -zv localhost 2222
# Expected: Connection succeeded

# Test SSH authentication
ssh -T git@localhost -p 2222
# Expected: "Hi there, username! You've successfully authenticated..."
```

### Test Git Operations

```bash
# Clone repository
git clone ssh://git@localhost:2222/username/repo.git

# Make changes and push
cd repo
echo "test" >> file.txt
git add file.txt
git commit -m "Test commit"
git push origin main
```

### Test Data Persistence

```bash
# Stop containers
docker compose down

# Restart containers
docker compose up -d

# Wait for services to start
sleep 30

# Verify data is still there
curl http://localhost:3000
# Your repositories and users should still exist!
```

---

## Docker Commands

```bash
# Start services
docker compose up -d

# Stop services
docker compose down

# View logs
docker compose logs -f

# View logs for specific service
docker compose logs -f gitea
docker compose logs -f db

# Check service status
docker compose ps

# Restart services
docker compose restart

# Stop and remove everything including volumes
docker compose down -v
```

---

## Troubleshooting

### Problem 1: Port 3000 or 2222 already in use

**Symptom:** Error: "port is already allocated"

**Solution:**
```bash
# Check what's using the port
lsof -i:3000
lsof -i:2222

# Stop the conflicting service or change ports in docker-compose.yml
```

### Problem 2: Database connection failed

**Symptom:** Gitea shows "Database connection failed" in installation page

**Solution:**
```bash
# Check database logs
docker compose logs db

# Verify environment variables
docker compose exec gitea env | grep GITEA__database

# Ensure POSTGRES_PASSWORD matches in .env and docker-compose.yml
# Restart services
docker compose restart
```

### Problem 3: Gitea container keeps restarting

**Symptom:** Container status shows "Restarting"

**Solution:**
```bash
# Check logs for errors
docker compose logs gitea

# Common causes:
# - Database not ready (wait longer)
# - Wrong database credentials
# - Permission issues with volumes
```

### Problem 4: SSH connection refused

**Symptom:** `ssh -T git@localhost -p 2222` fails

**Solution:**
```bash
# Verify port mapping
docker compose ps | grep 2222

# Check Gitea SSH configuration
docker compose exec gitea cat /data/gitea/conf/app.ini | grep SSH

# Ensure SSH key is added to Gitea web UI
```

### Problem 5: Data lost after container restart

**Symptom:** Repositories or users disappeared

**Solution:**
```bash
# Check if volumes exist
docker volume ls | grep gitea

# Verify volumes are mounted
docker compose ps
docker inspect gitea | grep -A 10 Mounts

# If volumes are missing, recreate them
docker compose down -v
docker compose up -d
```

---

## Security Considerations

1. **Strong Passwords:**
   - Use strong passwords for PostgreSQL and Gitea admin account
   - Generate with: `openssl rand -base64 32`

2. **Environment Variables:**
   - Never commit `.env` file to Git
   - Use `.env.example` as template only

3. **Network Isolation:**
   - PostgreSQL is not exposed to host (internal only)
   - Only Gitea web UI (3000) and SSH (2222) are exposed

4. **Non-root User:**
   - Gitea runs as UID/GID 1000 (non-root)
   - Reduces security risk if container is compromised

5. **Regular Updates:**
   - Keep Gitea and PostgreSQL images updated
   - Pull latest images: `docker compose pull`

---

## What I Learned

### Technical Skills

1. **Multi-container Orchestration:**
   - Learned how to coordinate multiple services with Docker Compose
   - Understanding service dependencies and startup order
   - Health checks ensure services are ready before dependent services start

2. **Port Mapping Strategy:**
   - Understanding why port 22 can't be used on host (system SSH conflict)
   - Mapping container ports to different host ports (2222:22)
   - Web and SSH services need different port mappings

3. **Environment Variable Management:**
   - Gitea uses double underscore format: `GITEA__section__KEY`
   - Ensuring database credentials match between services
   - Using `.env` files for configuration management

4. **Data Persistence:**
   - Understanding Docker volumes and why they're essential
   - Different volumes for different data types (repos vs database)
   - Data survives container restarts and deletions

### DevOps Practices

1. **Infrastructure as Code:**
   - `docker-compose.yml` defines entire application stack
   - Version controlled, reproducible deployments
   - Easy to share and collaborate

2. **Documentation:**
   - Comprehensive README for deployment and troubleshooting
   - Architecture planning before implementation (PLAN.md)
   - Clear instructions for others to follow

3. **Security:**
   - Not exposing database to host network
   - Using non-root users in containers
   - Managing secrets through environment variables

### Real-world Application

This exercise taught me how to deploy a production-ready application. Gitea is used by many organizations as a self-hosted Git solution. The skills learned here apply to deploying any multi-container application:
- Web applications with databases
- Microservices architectures
- CI/CD pipeline infrastructure

The experience of reading official documentation, understanding architecture, and troubleshooting issues is exactly what DevOps engineers do daily. This lab provided hands-on practice with real-world scenarios.

---

## Technologies Used

- **Gitea**: Self-hosted Git service
- **PostgreSQL 15**: Relational database
- **Docker**: Containerization platform
- **Docker Compose**: Multi-container orchestration

## References

- [Gitea Docker Installation](https://docs.gitea.io/en-us/install-with-docker/)
- [Gitea Configuration Cheat Sheet](https://docs.gitea.io/en-us/config-cheat-sheet/)
- [PostgreSQL Docker Hub](https://hub.docker.com/_/postgres)
- [Docker Compose Documentation](https://docs.docker.com/compose/)

---

**Project completed as part of Lab 12 - Exercise 2: Gitea Deployment**
