# Lab 12 - Final Exam Project

**Student:** Horace  
**Student ID:** 2023903991  
**Course:** System Administration & DevOps  
**Date:** 2025-12-10

---

## 🎬 Final Exam: Movie Rating API

This repository contains my final exam project - a **production-ready Movie Rating API** with complete CI/CD pipeline, Docker containerization, and Vue.js frontend.

### Quick Links

| Component | Description |
|-----------|-------------|
| [📦 Movie API Project](./movies-api/README.md) | Complete Movie Rating API with all features |
| [🔧 Gitea Server Setup](#gitea-deployment) | Lab 12 Exercise 2 - Gitea deployment |

### Project Highlights

- ✅ **Spring Boot REST API** with JWT authentication
- ✅ **JUnit 5 Tests** with JaCoCo coverage reports
- ✅ **Docker Compose** deployment (App + PostgreSQL + Frontend)
- ✅ **Gitea Actions CI/CD** pipeline (Build → Test → Package)
- ✅ **Vue.js Frontend** for user interaction
- ✅ **Swagger/OpenAPI** documentation
- ✅ **Flyway** database migrations

👉 **[View Full Movie API Documentation](./movies-api/README.md)**

---

# Gitea Deployment

**Student:** Horace  
**Student ID:** 2023903991  
**Date:** 2025-11-25

## Project Description

This project deploys a self-hosted Git server using Gitea with PostgreSQL as the database backend. Gitea is a lightweight code hosting solution similar to GitHub or Gitee, but can be run on your own infrastructure. This deployment includes:

- Gitea web interface for browsing repositories
- Git server for push/pull operations
- User management system
- SSH access for Git operations
- PostgreSQL database for metadata storage

After deployment:
- Web UI: `http://localhost:3000`
- SSH clone: `ssh://git@localhost:2222/username/repo.git`
- HTTP clone: `http://localhost:3000/username/repo.git`

## Architecture

The deployment consists of two Docker containers:

**Services:**
- **PostgreSQL (db)**: Database server storing Gitea metadata
  - Image: `postgres:15-alpine`
  - Port: 5432 (internal only, not exposed to host)
  - Volume: `postgres-data` for data persistence

- **Gitea (gitea)**: Git server application
  - Image: `gitea/gitea:latest`
  - Ports: 3000 (web UI), 2222:22 (SSH for Git operations)
  - Volume: `gitea-data` for repositories and configuration
  - Depends on PostgreSQL being healthy before starting

**Networking:**
- Custom bridge network: `gitea-network`
- Services communicate using service names (db, gitea)

**Data Persistence:**
- Two named volumes ensure data survives container restarts
- PostgreSQL data: `/var/lib/postgresql/data`
- Gitea data: `/data`

## Deployment Instructions

### Prerequisites

- Docker Engine installed and running
- Docker Compose v2 (install separately if needed)
- Git client installed
- SSH client installed (usually included with Git)

### Step 1: Clone and Setup

```bash
# Navigate to project directory
cd ~/lab12_-gitea

# Verify you're on your branch
git branch
# Should show: * 2023903991
```

### Step 2: Configuration

1. Copy the environment template:
```bash
cp .env.example .env
```

2. Edit `.env` file and replace all `changeme_secure_password_here` with strong passwords:
```bash
# Open in your preferred editor
nano .env
```

**Important:** Ensure these passwords match:
- `POSTGRES_PASSWORD` must equal `GITEA_DB_PASSWORD`
- `POSTGRES_USER` must equal `GITEA_DB_USER`
- `POSTGRES_DB` must equal `GITEA_DB_NAME`

### Step 3: Deploy

1. Validate docker-compose.yml syntax:
```bash
docker compose config
```

2. Start services in detached mode:
```bash
docker compose up -d
```

3. Monitor logs to ensure services start correctly:
```bash
docker compose logs -f
```
Wait for "Gitea is running" message, then press `Ctrl+C`.

4. Check service status:
```bash
docker compose ps
```
Both containers should show "running" status.

### Step 4: Initial Setup

1. Open browser and navigate to: `http://localhost:3000`

2. You'll see Gitea installation page. Most database settings should be pre-configured from environment variables.

3. Complete the installation:
   - Database settings: Usually auto-filled (verify they match your .env)
   - Site title: Enter your preferred title
   - Server domain: `localhost`
   - Gitea base URL: `http://localhost:3000/`
   - Log path: `/data/gitea/log` (default)
   - Create admin account:
     - Username: Choose an admin username
     - Email: Your email address
     - Password: Strong password for admin account
   - Click "Install Gitea"

4. After installation, you'll be logged in and can start using Gitea.

### Step 5: SSH Configuration

1. **Generate SSH key** (if you don't have one):
```bash
ssh-keygen -t ed25519 -C "2195127014@qq.com"
```
Press Enter to accept default location. Optionally set a passphrase.

2. **View your public key**:
```bash
cat ~/.ssh/id_ed25519.pub
```
Copy the entire output.

3. **Add SSH key to Gitea**:
   - Log in to Gitea web UI
   - Click your avatar (top right) → Settings
   - Click "SSH / GPG Keys" in left menu
   - Click "Add Key"
   - Paste your public key
   - Give it a title (e.g., "My Laptop")
   - Click "Add Key"

4. **Test SSH connection**:
```bash
ssh -T git@localhost -p 2222
```
Expected output: "Hi there, [username]! You've successfully authenticated..."

5. **Create and test a repository**:
   - In Gitea web UI, click "+" → "New Repository"
   - Name: `test`
   - Click "Create Repository"
   - Clone via SSH:
   ```bash
   git clone ssh://git@localhost:2222/your-username/test.git
   cd test
   echo "# Test Repository" > README.md
   git add README.md
   git commit -m "Initial commit"
   git push origin main
   ```

## Testing

### Test Web Access

```bash
# Test HTTP response
curl -I http://localhost:3000
```
**Expected:** HTTP/1.1 200 OK or 302 Found

**Manual test:** Open `http://localhost:3000` in browser - should show Gitea login or dashboard.

### Test SSH Access

```bash
# Test SSH port connectivity
nc -zv localhost 2222
```
**Expected:** Connection to localhost 2222 port [tcp/*] succeeded!

**Manual test:**
```bash
ssh -T git@localhost -p 2222
```
**Expected:** "Hi there, [username]! You've successfully authenticated..."

### Test Git Operations

```bash
# Clone a repository
git clone ssh://git@localhost:2222/your-username/test.git

# Make changes
cd test
echo "New content" >> README.md
git add README.md
git commit -m "Test commit"
git push origin main
```
**Expected:** Changes pushed successfully, visible in Gitea web UI.

### Test Data Persistence

```bash
# Stop containers
docker compose down

# Restart containers
docker compose up -d

# Wait for services to start
sleep 30

# Verify web UI still accessible
curl http://localhost:3000

# Check that your repositories still exist in web UI
```
**Expected:** All data (repositories, users, settings) should still be present after restart.

## Troubleshooting

### Problem 1: Containers fail to start

**Symptom:** `docker compose ps` shows containers as "Exited" or "Restarting"

**Cause:** Common causes include:
- Invalid docker-compose.yml syntax
- Environment variables not set correctly
- Port conflicts (3000 or 2222 already in use)
- Database connection issues

**Solution:**
1. Check logs: `docker compose logs`
2. Validate syntax: `docker compose config`
3. Check port availability: `ss -tuln | grep -E ":(3000|2222)"` or `netstat -tuln | grep -E ":(3000|2222)"`
4. Verify .env file exists and passwords match
5. Ensure Docker daemon is running: `sudo systemctl status docker`

### Problem 2: Cannot connect to database

**Symptom:** Gitea logs show "dial tcp: lookup db: no such host" or "connection refused"

**Cause:** 
- Gitea started before PostgreSQL was ready
- Network configuration incorrect
- Database credentials don't match

**Solution:**
1. Verify `depends_on` with `condition: service_healthy` is configured
2. Check PostgreSQL healthcheck: `docker compose ps` - db should show "healthy"
3. Verify network: `docker network ls` and `docker network inspect lab12_-gitea_gitea-network`
4. Check environment variables match between services
5. Restart services: `docker compose restart`

### Problem 3: SSH connection fails

**Symptom:** `ssh -T git@localhost -p 2222` times out or connection refused

**Cause:**
- Port 2222 not mapped correctly
- Gitea SSH service not running
- Firewall blocking port 2222

**Solution:**
1. Verify port mapping: `docker compose ps` should show "0.0.0.0:2222->22/tcp"
2. Check Gitea logs: `docker compose logs gitea | grep -i ssh`
3. Verify SSH_PORT environment variable: `docker compose exec gitea env | grep SSH`
4. Check firewall settings: `sudo ufw status` (if using UFW) or `sudo iptables -L`
5. Test port: `nc -zv localhost 2222` or `telnet localhost 2222`

## Security Considerations

1. **Strong Passwords:** All passwords in .env file use strong, randomly generated values. Never commit .env to Git.

2. **Non-root User:** Gitea runs as UID/GID 1000 instead of root, reducing security risk if container is compromised.

3. **Internal Database:** PostgreSQL port (5432) is not exposed to host, only accessible within Docker network.

4. **SSH Key Authentication:** SSH access uses public key authentication, more secure than passwords.

5. **Environment Variables:** Sensitive data stored in .env file, which is excluded from Git via .gitignore.

6. **Network Isolation:** Services communicate on isolated Docker network, not exposed to external networks.

## What I Learned

This exercise provided valuable hands-on experience with Docker Compose and multi-container application deployment. I learned how to configure service dependencies, health checks, and proper startup ordering to ensure reliable deployments.

Understanding the networking concepts was particularly important - learning that containers have their own network namespaces and must use service names (not localhost) to communicate was a key insight. The port mapping strategy for SSH (using 2222 instead of 22) demonstrated practical problem-solving when dealing with port conflicts.

The exercise reinforced the importance of data persistence through volumes. Without volumes, all data would be lost when containers restart, which is unacceptable for production applications. Configuring health checks and service dependencies ensures that services start in the correct order and only when dependencies are ready.

Working with Gitea's environment variable format (using double underscores like `GITEA__database__HOST`) was initially confusing, but reading the documentation clarified this is how Gitea maps environment variables to its configuration structure. This taught me the importance of carefully reading official documentation rather than guessing.

Overall, this exercise built confidence in deploying complex applications using Docker Compose and understanding the relationships between services, networks, volumes, and environment variables. These skills are directly applicable to real-world DevOps work.
