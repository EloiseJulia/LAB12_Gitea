# Gitea Deployment

**Student:** [Your Name]  
**Student ID:** [Your ID]  
**Date:** [Date]

## Project Description

This project deploys a self-hosted Gitea Git server using Docker Compose. Gitea is a lightweight code hosting solution similar to GitHub or Gitee, but runs entirely on your own infrastructure. The deployment includes:

- **Gitea Web UI**: Accessible at `http://localhost:3000` for browsing repositories, managing users, and web-based Git operations
- **Git Server**: Supports both HTTP and SSH protocols for Git operations
- **PostgreSQL Database**: Stores all metadata, user accounts, and repository information
- **SSH Access**: Git operations via SSH on port 2222 (mapped from container port 22)

This is a production-ready deployment suitable for personal or small team use, demonstrating real-world DevOps skills including multi-container orchestration, persistent data management, and complex port mapping.

## Architecture

The deployment consists of two main services:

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

1. **PostgreSQL (db)**: 
   - Image: `postgres:15-alpine`
   - Port: 5432 (internal only, not exposed to host)
   - Volume: `postgres-data` for database persistence
   - Healthcheck: Uses `pg_isready` to verify readiness

2. **Gitea (gitea)**:
   - Image: `gitea/gitea:latest`
   - Ports: 
     - 3000:3000 (Web UI)
     - 2222:22 (SSH for Git operations)
   - Volume: `gitea-data` for repository storage
   - Depends on: PostgreSQL (waits for healthy database)

### Networking

- Custom bridge network: `gitea-network`
- Services communicate using service names as hostnames
- PostgreSQL accessible only within Docker network (security)

### Data Persistence

- **postgres-data**: Stores all database files
- **gitea-data**: Stores all Git repositories and Gitea configuration
- Both volumes persist across container restarts and removals

## Deployment Instructions

### Prerequisites

- Docker Engine installed and running
- Docker Compose v2.0+ installed
- At least 2GB free disk space
- Ports 3000 and 2222 available on host
- Basic understanding of Git and SSH

### Step 1: Clone and Setup

```bash
# Clone the repository (if not already done)
git clone <repository-url>
cd lab12_-gitea

# Verify you're on your branch
git branch
# Should show: * <your-student-id>
```

### Step 2: Configuration

```bash
# Create .env file from template
cp .env.example .env

# Edit .env file with secure passwords
nano .env
# OR
vim .env
```

**Important:** Change ALL `changeme_secure_password_here` values to strong passwords!

**Generate secure password:**
```bash
openssl rand -base64 32 | tr -d '/+=' | cut -c1-32
```

**Critical:** Ensure `POSTGRES_PASSWORD` and `GITEA_DB_PASSWORD` match exactly!

### Step 3: Deploy

```bash
# Validate docker-compose.yml syntax
docker compose config

# Start services in detached mode
docker compose up -d

# Monitor logs (wait for "Gitea is running" message)
docker compose logs -f

# Press Ctrl+C to exit log view

# Check service status
docker compose ps
# Both services should show "running" status
```

**Expected output:**
```
NAME                STATUS
gitea-app           running
gitea-postgres      running (healthy)
```

### Step 4: Initial Setup

1. **Open browser:** Navigate to `http://localhost:3000`

2. **Gitea Installation Page:**
   - Most database settings should be pre-configured from environment variables
   - Verify database connection settings match your `.env` file
   - Set **Site Title** (e.g., "My Gitea Server")
   - Configure **Repository Root Path**: `/data/git/repositories` (default)
   - Configure **Git LFS Root Path**: `/data/git/lfs` (default)
   - Set **SSH Server Domain**: `localhost`
   - Set **SSH Port**: `2222` (host port, not container port)
   - Set **HTTP Port**: `3000`

3. **Create Admin Account:**
   - Username: Choose your admin username
   - Password: Choose a strong password
   - Email: Your email address
   - Click "Install Gitea"

4. **Complete Installation:**
   - Wait for installation to complete
   - You'll be redirected to the Gitea dashboard

### Step 5: SSH Configuration

#### 5.1 Generate SSH Key (if needed)

```bash
# Check if you already have SSH keys
ls -la ~/.ssh/id_*.pub

# If no keys exist, generate new key
ssh-keygen -t ed25519 -C "your_email@example.com"

# Follow prompts (press Enter to accept defaults)
# Optionally set a passphrase for extra security
```

#### 5.2 Add Public Key to Gitea

1. **Copy your public key:**
   ```bash
   cat ~/.ssh/id_ed25519.pub
   # Copy the entire output
   ```

2. **In Gitea Web UI:**
   - Click your profile icon (top right)
   - Go to **Settings** → **SSH / GPG Keys**
   - Click **Add Key**
   - Paste your public key
   - Give it a title (e.g., "My Laptop")
   - Click **Add Key**

#### 5.3 Test SSH Authentication

```bash
# Test SSH connection to Gitea
ssh -T git@localhost -p 2222

# Expected output:
# Hi there, <username>! You've successfully authenticated...
```

#### 5.4 Create Test Repository

1. **In Gitea Web UI:**
   - Click **+** icon (top right) → **New Repository**
   - Repository Name: `test`
   - Description: "Test repository"
   - Choose visibility (Private/Public)
   - Click **Create Repository**

#### 5.5 Clone and Push via SSH

```bash
# Clone repository via SSH
git clone ssh://git@localhost:2222/<username>/test.git
cd test

# Create a test file
echo "# Test Repository" > README.md
git add README.md
git commit -m "Initial commit"
git push origin main

# If using 'master' branch:
# git push origin master
```

**Success indicators:**
- Clone completes without errors
- Push completes successfully
- File appears in Gitea web UI

## Testing

### Quick Automated Testing

**Use the automated test script for quick validation:**

```bash
# Make script executable (if not already)
chmod +x test_deployment.sh

# Run all tests
./test_deployment.sh
```

The script automatically tests:
- ✅ docker-compose.yml syntax
- ✅ Container status
- ✅ Web UI accessibility
- ✅ SSH port accessibility
- ✅ Database connectivity
- ✅ Volume existence
- ✅ Network configuration
- ✅ Service communication

**For detailed manual testing instructions, see [TESTING.md](TESTING.md)**

### Test Web Access

```bash
# Test HTTP response
curl -I http://localhost:3000

# Expected: HTTP/1.1 200 OK or 302 Found
```

**Manual test:**
- Open `http://localhost:3000` in browser
- Should see Gitea login page or dashboard

**If not accessible:**
```bash
# Check container status
docker-compose ps

# Check logs
docker-compose logs gitea | tail -20

# Verify port mapping
docker-compose ps | grep 3000
```

### Test SSH Access

```bash
# Test SSH port connectivity
nc -zv localhost 2222

# Expected: Connection succeeded
```

**Manual test:**
```bash
# Test SSH connection (after adding SSH key to Gitea)
ssh -T git@localhost -p 2222

# Expected: Hi there, <username>! You've successfully authenticated...
```

**If connection fails:**
```bash
# Check port mapping
docker-compose ps | grep 2222

# Check if port is listening
sudo netstat -tulpn | grep 2222
```

### Test Database Connection

```bash
# Check database health
docker-compose ps db
# Should show: healthy

# Test database readiness
docker-compose exec db pg_isready -U gitea

# Test network connectivity from Gitea
docker-compose exec gitea ping -c 1 db
```

### Test Git Operations

**Prerequisites:** Complete Gitea initial setup and add SSH key

```bash
# 1. Create repository in Gitea web UI first
# 2. Clone repository via SSH
git clone ssh://git@localhost:2222/<username>/test.git
cd test

# 3. Make changes
echo "# Test Repository" > README.md
git add README.md
git commit -m "Initial commit"
git push origin main

# 4. Verify in web UI that changes appear
# Open http://localhost:3000/<username>/test in browser
```

**Complete Git workflow test:**
```bash
# Clone
git clone ssh://git@localhost:2222/<username>/test.git
cd test

# Make changes
echo "New content" >> README.md
git add README.md
git commit -m "Test commit"
git push origin main

# Verify push succeeded
git log --oneline
# Should show your commits
```

### Test Data Persistence

```bash
# 1. Create some data (repository, files) via web UI

# 2. Stop containers
docker-compose down

# 3. Verify volumes still exist
docker volume ls | grep -E "(gitea|postgres)"

# 4. Restart containers
docker-compose up -d

# 5. Wait for services to start
sleep 30

# 6. Verify web UI still accessible
curl -I http://localhost:3000

# 7. Verify data still exists
# Check in web UI that your repository is still there
```

### Check Volume Usage

```bash
# View volume information
docker system df -v | grep -E "(gitea|postgres)"

# Inspect specific volumes
docker volume inspect lab12_-gitea_gitea-data
docker volume inspect lab12_-gitea_postgres-data

# Check volume size
docker system df
```

### Complete Test Checklist

Run through this checklist to verify everything works:

- [ ] `docker-compose config` - No syntax errors
- [ ] `docker-compose up -d` - Containers start successfully
- [ ] `docker-compose ps` - Both containers running
- [ ] `curl -I http://localhost:3000` - Web UI accessible
- [ ] `nc -zv localhost 2222` - SSH port accessible
- [ ] Gitea initial setup completed in web UI
- [ ] SSH key added to Gitea
- [ ] `ssh -T git@localhost -p 2222` - SSH authentication works
- [ ] Repository created in web UI
- [ ] `git clone ssh://...` - Clone works
- [ ] `git push` - Push works
- [ ] Data persists after `docker-compose down && docker-compose up -d`

## Troubleshooting

### Problem 1: Containers fail to start

**Symptom:** `docker compose ps` shows containers as "Exited" or "Restarting"

**Cause:** Common causes include:
- Invalid environment variables in `.env` file
- Port conflicts (3000 or 2222 already in use)
- Insufficient disk space
- Database password mismatch

**Solution:**
```bash
# Check logs for errors
docker compose logs db
docker compose logs gitea

# Verify .env file syntax
cat .env

# Check for port conflicts
sudo netstat -tulpn | grep -E "(3000|2222)"

# Verify docker-compose.yml syntax
docker compose config
```

### Problem 2: Gitea cannot connect to database

**Symptom:** Gitea logs show: "dial tcp: lookup db: no such host" or "password authentication failed"

**Cause:** 
- Database not ready when Gitea starts (rare with healthcheck)
- Password mismatch between `POSTGRES_PASSWORD` and `GITEA_DB_PASSWORD`
- Network configuration issue

**Solution:**
```bash
# Verify database is healthy
docker compose ps db
# Should show: healthy

# Check database logs
docker compose logs db

# Verify environment variables match
docker compose exec gitea env | grep GITEA__database
docker compose exec db env | grep POSTGRES

# Restart services
docker compose restart
```

### Problem 3: SSH connection refused on port 2222

**Symptom:** `ssh -T git@localhost -p 2222` fails with "Connection refused"

**Cause:**
- Port mapping not configured correctly
- Gitea SSH service not running
- Firewall blocking port 2222

**Solution:**
```bash
# Verify port mapping
docker compose ps gitea
# Should show: 0.0.0.0:2222->22/tcp

# Check Gitea logs
docker compose logs gitea | grep -i ssh

# Test port from host
nc -zv localhost 2222

# Verify SSH configuration in Gitea web UI
# Settings → Configuration → SSH Server
```

### Problem 4: Web UI not accessible

**Symptom:** Browser shows "Connection refused" or timeout on `http://localhost:3000`

**Cause:**
- Port 3000 not mapped correctly
- Gitea service not running
- Firewall blocking port

**Solution:**
```bash
# Check container status
docker compose ps

# Check Gitea logs
docker compose logs gitea

# Verify port mapping
docker compose ps | grep 3000

# Test from command line
curl -v http://localhost:3000
```

### Problem 5: Data lost after container restart

**Symptom:** Repositories or database data missing after `docker compose down` and `docker compose up`

**Cause:**
- Volumes not configured correctly
- Volumes accidentally removed with `-v` flag
- Data stored in container instead of volume

**Solution:**
```bash
# Verify volumes exist
docker volume ls

# Check volume mounts
docker compose config | grep -A 5 volumes

# Never use -v flag unless intentionally removing data
# docker compose down -v  # This removes volumes!

# Restore from backup if available
```

### Problem 6: Permission denied errors

**Symptom:** Gitea logs show permission errors accessing `/data`

**Cause:**
- UID/GID mismatch between host user and container user
- Volume permissions incorrect

**Solution:**
```bash
# Check your user ID
id -u
id -g

# Update .env file with correct UID/GID
# GITEA_USER_UID=<your-uid>
# GITEA_USER_GID=<your-gid>

# Recreate containers
docker compose down
docker compose up -d
```

## Security Considerations

1. **Strong Passwords:**
   - Use strong, unique passwords in `.env` file
   - Never commit `.env` file to Git (it's in `.gitignore`)
   - Rotate passwords periodically

2. **Non-root User:**
   - Gitea runs as UID 1000 (non-root) for security
   - Reduces risk if container is compromised

3. **Network Isolation:**
   - PostgreSQL not exposed to host (internal only)
   - Services communicate on private Docker network
   - Only necessary ports (3000, 2222) exposed

4. **SSH Key Authentication:**
   - Use SSH keys instead of passwords for Git operations
   - Store private keys securely (never share or commit)

5. **Regular Updates:**
   - Keep Docker images updated: `docker compose pull`
   - Monitor Gitea security advisories

6. **Backup Strategy:**
   - Regularly backup volumes: `docker run --rm -v <volume>:/data -v $(pwd):/backup alpine tar czf /backup/backup.tar.gz /data`
   - Test restore procedures

## What I Learned

This exercise provided valuable hands-on experience with production-grade container orchestration. I learned how to design multi-container applications with proper service dependencies, health checks, and networking. The most challenging aspect was understanding Docker's networking model - specifically how services communicate using service names rather than localhost or IP addresses.

The SSH port mapping requirement (2222:22) taught me the importance of understanding port conflicts and how to resolve them. Initially, I tried mapping to port 22 on the host, which failed because the system SSH daemon was already using it. This real-world problem-solving experience is exactly what DevOps engineers face daily.

Working with Gitea's environment variable format (GITEA__section__KEY) was initially confusing, but reading the official documentation clarified the double underscore convention. This reinforced the critical DevOps skill of reading and understanding official documentation rather than relying solely on tutorials or Stack Overflow.

The healthcheck and depends_on configuration demonstrated how to ensure proper startup order in distributed systems. Without these mechanisms, Gitea would attempt to connect to PostgreSQL before it was ready, causing connection failures. This pattern is essential for any production deployment.

Finally, the data persistence requirements highlighted the importance of volumes in containerized applications. Understanding that containers are ephemeral but volumes persist across container lifecycles is fundamental to container orchestration. The exercise made me appreciate how Docker Compose simplifies what would otherwise require complex volume management scripts.

Overall, this lab successfully bridged the gap between theoretical Docker knowledge and practical deployment skills. I now feel confident deploying similar applications and troubleshooting common containerization issues.
