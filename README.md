# Gitea Deployment

**Student:** Rick 
**Student ID:** 2023901697  
**Date:** 2025-11-26

## Project Description
This project deploys the self-hosted Git service Gitea using Docker Compose, including PostgreSQL database persistent storage, SSH port mapping, health checks, and service dependency management. It implements:
- Web UI access (http://localhost:3000)
- Git operations via SSH (ssh://git@localhost:2222)
- Data persistence (repositories, users, configurations)
- Secure containerized deployment (non-root user, internal network isolation)

## Architecture
- **Service Components**: Gitea (application) + PostgreSQL (database)
- **Port Mappings**:
  - Gitea Web: 3000 (container) → 3000 (host)
  - Gitea SSH: 22 (container) → 2222 (host)
  - PostgreSQL: 5432 (internal access only)
- **Volumes**:
  - postgres-data: Stores PostgreSQL database data
  - gitea-data: Stores Gitea repositories and configurations
- **Network**: Custom bridge network `gitea-network` for isolated service communication

## Deployment Instructions

### Prerequisites
- Docker & Docker Compose installed
- Basic Git environment
- SSH client (for testing)
- Ports 3000/2222 not occupied

### Step 1: Clone and Setup
```bash
git clone git@gitee.com:professor_baptiste/system_administration-2025.git
cd lab12_-gitea
git checkout -b 2023901697  
```

### Step 2: Configuration
```bash
cp .env.example .env
```

### Step 3: Deploy
```bash
docker compose up -d
docker compose logs -f
docker compose ps
```

### Step 4: Initial Setup
1.Open a browser and visit http://localhost:3000
2.Verify database configuration (auto-populated, no changes needed)
3.Set site title (e.g., "My Gitea Server")
4.Create an admin account (set username/password)
5.Click "Install Gitea" to complete initialization

### Step 5: SSH Configuration
```bash
ssh-keygen -t ed25519 -C "your_email@example.com"
```
# Add public key to Gitea:
 1. Copy public key content: cat ~/.ssh/id_ed25519.pub
 2. Gitea Web UI → Personal Settings → SSH Keys → Add Key
# Test SSH connection
```bash
ssh -T git@localhost -p 2222
```

## Testing
# Test Web Access
```bash
curl -I http://localhost:3000
```
Expected output: HTTP/1.1 200 OK or 302 Found

# Test SSH Access
```bash
nc -zv localhost 2222
```
Expected output: Connection to localhost 2222 port [tcp/*] succeeded!

# Test Git Operations
```bash
git clone ssh://git@localhost:2222/<username>/test.git
cd test
echo "# Test" >> README.md
git add README.md
git commit -m "Test push"
git push origin main
```
Verify push success: Check repository content via Web UI

# Test Data Persistence
```bash
docker compose down
docker compose up -d
```
Verify data exists:
 1. Visit http://localhost:3000 and log in with admin account
 2. Confirm repositories/users are still present

# Test Volumes
```bash
docker volume ls | grep gitea
```
Expected output:
 local     gitea-app-data
 local     gitea-postgres-data

```bash
docker system df -v | grep gitea
```

## Troubleshooting
# Problem 1: Gitea Failed to Connect to Database
Symptom: Gitea logs show "failed to connect to database"Cause: Mismatched database passwords / Database not ready
Solution:
Verify POSTGRES_PASSWORD and GITEA__database__PASSWD are the same in .env
Ensure database health check passes: docker compose ps shows db status as healthy
Restart Gitea container: docker compose restart gitea

# Problem 2: SSH Clone Failed
Symptom: git clone reports "Connection refused"Cause: Incorrect SSH port mapping / Gitea SSH service not started
Solution:
Check port mapping: docker compose ps confirms 2222:22 mapping exists
View Gitea logs: docker compose logs gitea to confirm SSH service startup
Verify firewall is not blocking port 2222

# Problem 3: Data Loss (After Container Restart)
Symptom: Repositories/users disappear after restarting containersCause: Persistent volumes not configured correctly
Solution:
Check volume configuration in docker-compose.yml
Confirm volumes are created: docker volume ls
Re-deploy and verify volume mounts: docker inspect gitea-app to check Mounts section

## Security Considerations
1. Run Gitea with a non-root user (UID/GID=1000) to reduce container escape risks
2. Do not expose PostgreSQL port to the host; only allow internal container access
3. Use strong passwords (generated via openssl) to avoid weak password vulnerabilities
4. Add .env file to .gitignore to prevent sensitive information leakage
5. Isolate services with custom networks to avoid direct interaction between containers and host networks

## What I Learned
# Advanced Docker Compose Configuration
Through this experiment, I mastered core advanced features of Docker Compose:
1. Configuration and usage of health checks to solve service startup order issues
2. Unified management of environment variables (.env file + variable references)
3. Configuration of custom networks and volumes to achieve service isolation and data persistence
4. depends_on conditional judgment to ensure services start after dependencies are ready
# Key Points for Deploying Self-Hosted Git Services
I understood the critical configurations for Gitea deployment:
1. Pitfalls of SSH port mapping (avoiding conflicts with system port 22)
2. Configuration specifications for database connections (using service names as hostnames)
3. Core paths for data persistence (/data volume mount)
4. Security practices for running as a non-root user