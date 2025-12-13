# Gitea Deployment

**Student:** Michale  
**Student ID:** 2023905325  
**Date:** 

## Project Description

This project deploys a self-hosted Gitea Git server using Docker Compose. Gitea is a lightweight code hosting solution similar to GitHub or Gitee, but runs entirely on your own infrastructure. The deployment includes:

- **Gitea Application**: Web-based Git repository manager with SSH support
- **PostgreSQL Database**: Stores Gitea metadata, users, and repository information
- **Persistent Storage**: Volumes ensure data survives container restarts
- **SSH Access**: Git operations via SSH on port 2222
- **Web UI**: Browser-based interface on port 3000

After deployment, you can:
- Browse repositories via web UI at `http://localhost:3000`
- Clone repositories via SSH: `ssh://git@localhost:2222/username/repo.git`
- Clone repositories via HTTP: `http://localhost:3000/username/repo.git`
- Manage users, organizations, and permissions
- Create and manage Git repositories

## Architecture

### Services

1. **PostgreSQL Database (db)**
   - Image: `postgres:15-alpine`
   - Port: 5432 (internal only, not exposed to host)
   - Volume: `postgres-data` → `/var/lib/postgresql/data`
   - Healthcheck: Uses `pg_isready` to verify database readiness

2. **Gitea Application (gitea)**
   - Image: `gitea/gitea:latest`
   - Web UI Port: `3000:3000` (host:container)
   - SSH Port: `2222:22` (host:container)
   - Volume: `gitea-data` → `/data`
   - Depends on: PostgreSQL (waits for healthy database)

### Networking

- Custom bridge network: `gitea-network`
- Services communicate via service names (DNS resolution)
- Gitea connects to PostgreSQL using hostname `db:5432`

### Data Persistence

- **postgres-data**: Stores all database files and metadata
- **gitea-data**: Stores Git repositories, user uploads, and configuration
- Both volumes persist data outside container lifecycle

## Deployment Instructions

### Prerequisites

- Docker Engine installed and running
- Docker Compose v2.0+ installed
- At least 2GB free disk space
- Ports 3000 and 2222 available on host
- Git client installed (for testing)
- SSH client installed (for testing)

### Step 1: Clone and Setup

```bash
# Clone the repository
git clone <repository-url>
cd lab12_-gitea

# Verify you're on your branch
git branch
# Should show: * 2023000000 (your student ID)
```

### Step 2: Configuration

Create environment file from template:

```bash
# Copy template
cp .env.example .env

# Edit .env file (use your preferred editor)
nano .env
# or
notepad .env  # Windows
```

**Important**: Change all passwords in `.env` file!

Generate secure password:
```bash
# Linux/Mac
openssl rand -base64 32

# Windows PowerShell
-join ((48..57) + (65..90) + (97..122) | Get-Random -Count 32 | ForEach-Object {[char]$_})
```

Update these values in `.env`:
- `POSTGRES_PASSWORD`: Strong password for database
- `GITEA_DB_PASSWORD`: Must match `POSTGRES_PASSWORD`

### Step 3: Deploy

Start the services:

```bash
# Start containers in detached mode
docker compose up -d

# Monitor logs
docker compose logs -f

# Wait for "Gitea is running" message
# Press Ctrl+C to exit log view
```

Verify containers are running:

```bash
docker compose ps
# Both containers should show "running" status
```

### Step 4: Initial Setup

1. Open browser: `http://localhost:3000`

2. You'll see Gitea installation page. Configure:

   - **Database Type**: PostgreSQL (should be pre-selected)
   - **Database Host**: `db:5432` (should be pre-filled)
   - **Database Name**: `gitea` (should be pre-filled)
   - **Database User**: `gitea` (should be pre-filled)
   - **Database Password**: (enter your password from `.env`)
   - **Site Title**: Your choice (e.g., "My Gitea Server")
   - **Repository Root Path**: `/data/git/repositories` (default)
   - **Git LFS Root Path**: `/data/git/lfs` (default)
   - **Run As Username**: `git` (default)
   - **SSH Server Domain**: `localhost`
   - **SSH Port**: `2222`
   - **HTTP Port**: `3000`
   - **Application URL**: `http://localhost:3000/`

3. Create admin account:
   - Username: Your choice
   - Password: Strong password
   - Email: Your email

4. Click "Install Gitea"

5. After installation, you'll be redirected to the dashboard

### Step 5: SSH Configuration

#### Generate SSH Key (if you don't have one)

```bash
# Generate SSH key pair
ssh-keygen -t ed25519 -C "your_email@example.com"

# On Windows, you may need:
ssh-keygen -t rsa -b 4096 -C "your_email@example.com"

# Press Enter to accept default location
# Optionally set a passphrase
```

#### Add Public Key to Gitea

1. Copy your public key:
   ```bash
   # Linux/Mac
   cat ~/.ssh/id_ed25519.pub
   
   # Windows PowerShell
   Get-Content $env:USERPROFILE\.ssh\id_ed25519.pub
   ```

2. In Gitea web UI:
   - Click your profile icon (top right)
   - Go to "Settings" → "SSH / GPG Keys"
   - Click "Add Key"
   - Paste your public key
   - Give it a title (e.g., "My Laptop")
   - Click "Add Key"

#### Test SSH Authentication

```bash
# Test SSH connection
ssh -T git@localhost -p 2222

# Expected output:
# Hi there, username! You've successfully authenticated...
```

#### Create Test Repository

1. In Gitea web UI:
   - Click "+" icon → "New Repository"
   - Repository Name: `test`
   - Description: "Test repository"
   - Choose visibility (Private/Public)
   - Click "Create Repository"

2. Clone via SSH:
   ```bash
   git clone ssh://git@localhost:2222/username/test.git
   cd test
   ```

3. Make a test commit:
   ```bash
   echo "# Test Repository" > README.md
   git add README.md
   git commit -m "Initial commit"
   git push origin main
   ```

## Testing

### Test Web Access

```bash
# Test web UI accessibility
curl -I http://localhost:3000

# Expected: HTTP/1.1 200 OK or 302 Found
```

### Test SSH Access

```bash
# Test SSH port (Linux/Mac)
nc -zv localhost 2222

# Expected: Connection succeeded

# Windows PowerShell alternative
Test-NetConnection -ComputerName localhost -Port 2222
```

### Test Git Operations

```bash
# Clone repository
git clone ssh://git@localhost:2222/username/test.git

# Make changes
cd test
echo "Test content" >> file.txt
git add file.txt
git commit -m "Test commit"
git push origin main

# Verify push succeeded
```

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

# Your repositories and data should still exist!
```

### Check Volumes

```bash
# List volumes
docker volume ls | grep gitea

# Inspect volume details
docker volume inspect lab12_-gitea_postgres-data
docker volume inspect lab12_-gitea_gitea-data

# Check volume disk usage
docker system df -v | grep gitea
```

## Troubleshooting

### Problem 1: Containers fail to start

**Symptom:** 
```
Error: Container gitea-app exited with code 1
```

**Cause:** 
- Database not ready when Gitea starts
- Environment variables misconfigured
- Port conflicts

**Solution:**
```bash
# Check logs
docker compose logs gitea
docker compose logs db

# Verify environment variables
docker compose config

# Check if ports are in use
# Windows: netstat -ano | findstr :3000
# Linux: lsof -i :3000

# Restart with fresh state
docker compose down -v
docker compose up -d
```

### Problem 2: Cannot connect to database

**Symptom:**
```
Gitea logs show: "dial tcp: lookup db: no such host"
```

**Cause:**
- Services not on same network
- Service name mismatch
- Database not healthy

**Solution:**
```bash
# Verify network configuration
docker compose config | grep -A 5 networks

# Test connectivity from Gitea container
docker compose exec gitea ping db

# Check database health
docker compose ps db
# Should show "healthy" status

# Verify service names match
docker compose config | grep -A 2 "depends_on"
```

### Problem 3: SSH connection refused

**Symptom:**
```
ssh: connect to host localhost port 2222: Connection refused
```

**Cause:**
- Port mapping incorrect
- SSH service not started in container
- Firewall blocking port

**Solution:**
```bash
# Verify port mapping
docker compose ps
# Should show: 0.0.0.0:2222->22/tcp

# Check if port is listening
# Windows: netstat -ano | findstr :2222
# Linux: ss -tlnp | grep 2222

# Check Gitea SSH configuration
docker compose exec gitea cat /data/gitea/conf/app.ini | grep SSH

# Restart Gitea container
docker compose restart gitea
```

### Problem 4: Web UI shows "502 Bad Gateway" or connection timeout

**Symptom:**
- Browser cannot connect to `http://localhost:3000`
- Connection timeout

**Cause:**
- Gitea container not running
- Port 3000 not mapped correctly
- Gitea service crashed

**Solution:**
```bash
# Check container status
docker compose ps

# Check Gitea logs
docker compose logs gitea --tail 50

# Verify port mapping
docker compose ps | grep 3000

# Restart services
docker compose restart gitea
```

### Problem 5: Data lost after container restart

**Symptom:**
- Repositories disappear
- Users cannot log in
- All data reset

**Cause:**
- Volumes not configured
- Volumes removed with `docker compose down -v`
- Volume paths incorrect

**Solution:**
```bash
# Check volumes exist
docker volume ls

# Verify volume mounts
docker compose config | grep -A 3 volumes

# Inspect volume data
docker volume inspect lab12_-gitea_gitea-data

# Never use -v flag unless you want to delete data!
# Use: docker compose down (keeps volumes)
```

### Problem 6: Git push fails with permission denied

**Symptom:**
```
Permission denied (publickey)
```

**Cause:**
- SSH key not added to Gitea
- Wrong SSH key used
- SSH port incorrect in clone URL

**Solution:**
```bash
# Verify SSH key is added in Gitea web UI
# Settings → SSH / GPG Keys

# Test SSH connection
ssh -T git@localhost -p 2222

# Use correct port in clone URL
git clone ssh://git@localhost:2222/username/repo.git
# NOT: git clone ssh://git@localhost:22/username/repo.git
```

## Security Considerations

1. **Strong Passwords**: All passwords in `.env` should be strong and unique
   - Use password generator: `openssl rand -base64 32`
   - Never commit `.env` file to Git (already in `.gitignore`)

2. **Non-root User**: Gitea runs as UID/GID 1000, not root
   - Reduces security risk if container is compromised

3. **Database Isolation**: PostgreSQL port not exposed to host
   - Only accessible from within Docker network
   - Prevents external database access

4. **SSH Port Separation**: SSH on port 2222, not 22
   - Avoids conflict with system SSH
   - Allows both system SSH and Gitea SSH to coexist

5. **Network Isolation**: Custom Docker network
   - Services communicate internally only
   - No direct external access to database

6. **Volume Permissions**: Volumes owned by appropriate users
   - Prevents permission issues
   - Maintains data integrity

## What I Learned

This exercise provided valuable hands-on experience with production-grade containerized application deployment. I learned how to configure multi-container applications with proper service dependencies, health checks, and networking.

The most important lesson was understanding Docker Compose service discovery. Initially, I tried using `localhost` to connect Gitea to PostgreSQL, which failed because each container has its own network namespace. Learning that Docker Compose creates DNS entries for service names was a breakthrough moment. This concept applies to all container orchestration platforms.

Another key learning was the importance of health checks and service dependencies. Without `depends_on` with `condition: service_healthy`, Gitea would attempt to connect to PostgreSQL before it was ready, causing connection failures. The `pg_isready` health check ensures the database is actually accepting connections, not just that the container started.

The SSH port mapping challenge taught me about port conflicts and how to resolve them. Using port 2222 for Gitea SSH while keeping system SSH on port 22 demonstrates practical problem-solving in infrastructure management.

Finally, this exercise reinforced the DevOps principle of "infrastructure as code." The `docker-compose.yml` file documents the entire deployment, making it reproducible and maintainable. This approach is essential for real-world DevOps work where consistency and documentation are critical.
