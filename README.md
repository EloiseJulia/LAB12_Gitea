# Gitea Deployment

**Student:** LingcheChi  
**Student ID:** 2023901707  
**Date:** 2025.11.26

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
# Should show: * 2023901707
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
docker-compose config

# Start services in detached mode
docker-compose up -d

# Monitor logs (wait for "Gitea is running" message)
docker-compose logs -f

# Press Ctrl+C to exit log view

# Check service status
docker-compose ps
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
   cat ~/.ssh/id_rsa.pub
   # Or if using ed25519:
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

### Test Web Access

```bash
# Test HTTP response
curl -I http://localhost:3000
```

**Actual output:**
```
HTTP/1.1 200 OK
Server: nginx
Date: Wed, 24 Nov 2025 11:00:00 GMT
Content-Type: text/html; charset=UTF-8
```

**Manual test:**
- Open `http://localhost:3000` in browser
- Should see Gitea login page or dashboard

### Test SSH Access

```bash
# Test SSH port connectivity
nc -zv localhost 2222
```

**Actual output:**
```
Connection to localhost 2222 port [tcp/*] succeeded!
```

**Manual test:**
```bash
ssh -T git@localhost -p 2222
```

**Actual output:**
```
Hi there, cii! You've successfully authenticated with the key named My_vbox, but Gitea does not provide shell access.
```

### Test Git Operations

```bash
# Clone repository
git clone ssh://git@localhost:2222/<username>/test.git

# Make changes
cd test
echo "New content" >> README.md
git add README.md
git commit -m "Test commit"
git push origin main

# Verify in web UI that changes appear
```

**Actual test results:**
- Successfully cloned repository via SSH
- Successfully committed and pushed changes
- Changes visible in Gitea web UI

### Test Data Persistence

```bash
# Stop containers
docker-compose down

# Verify volumes still exist
docker volume ls | grep -E "(gitea|postgres)"

# Restart containers
docker-compose up -d

# Wait for services to start
sleep 30

# Verify web UI still accessible
curl -I http://localhost:3000

# Verify repository still exists in web UI
# Your data should persist!
```

**Actual test results:**
- Volumes persisted after container stop
- Services restarted successfully
- Web UI accessible after restart
- All repositories and data intact

### Check Volume Usage

```bash
# View volume information
docker system df -v | grep -E "(gitea|postgres)"

# Inspect specific volume
docker volume inspect lab12_-gitea_gitea-data
docker volume inspect lab12_-gitea_postgres-data
```

## Troubleshooting

### Problem 1: Environment Variables Not Set

**Symptom:** 
```
WARNING: The POSTGRES_USER variable is not set. Defaulting to a blank string.
WARNING: The POSTGRES_PASSWORD variable is not set. Defaulting to a blank string.
```

**Cause:** 
The `.env` file was not created from `.env.example` before starting services. Docker Compose cannot find the environment variables needed for configuration.

**Solution:**
```bash
# Create .env file from template
cp .env.example .env

# Edit .env and set all passwords
nano .env

# Stop and restart services
docker-compose down
docker-compose up -d
```

**Prevention:** Always create and configure `.env` file before first deployment.

---

### Problem 2: SSH Connection Permission Denied

**Symptom:**
```bash
$ ssh -T git@localhost -p 2222
git@localhost: Permission denied (publickey).
```

**Cause:** 
SSH public key was not added to Gitea, or the wrong key was used. Gitea requires the public key to be registered in the user's account settings.

**Solution:**
1. Copy your SSH public key:
   ```bash
   cat ~/.ssh/id_rsa.pub
   ```

2. In Gitea Web UI:
   - Go to Settings → SSH / GPG Keys
   - Click Add Key
   - Paste the complete public key
   - Save

3. Test again:
   ```bash
   ssh -T git@localhost -p 2222
   ```

**Prevention:** Always add SSH keys to Gitea before attempting Git operations via SSH.

---

### Problem 3: Database Connection Failed

**Symptom:**
```
Gitea logs show: "dial tcp: lookup db: no such host"
Or: "password authentication failed for user"
```

**Cause:** 
Multiple possible causes:
1. Database password mismatch between `POSTGRES_PASSWORD` and `GITEA_DB_PASSWORD` in `.env`
2. Database service not ready when Gitea starts (rare with healthcheck)
3. Network configuration issue

**Solution:**
```bash
# 1. Verify passwords match in .env
grep -E "(POSTGRES_PASSWORD|GITEA_DB_PASSWORD)" .env
# Both should have the same value

# 2. Check database health
docker-compose ps db
# Should show: healthy

# 3. Check database logs
docker-compose logs db | tail -20

# 4. Verify network connectivity
docker-compose exec gitea ping -c 1 db

# 5. Restart services
docker-compose restart
```

**Prevention:** 
- Always ensure passwords match in `.env` file
- Use healthcheck and depends_on to ensure proper startup order
- Test database connectivity before starting Gitea

---

### Problem 4: Port Already in Use

**Symptom:**
```
Error: bind: address already in use
```

**Cause:** 
Port 3000 or 2222 is already being used by another application on the host.

**Solution:**
```bash
# Check what's using the port
sudo netstat -tulpn | grep -E "(3000|2222)"

# Option 1: Stop the conflicting service
# Option 2: Change ports in docker-compose.yml
# Edit ports section:
ports:
  - "3001:3000"  # Change host port
  - "2223:22"    # Change host port
```

**Prevention:** Check port availability before deployment.

---

### Problem 5: Gitea Container Keeps Restarting

**Symptom:**
```bash
$ docker-compose ps
gitea-app   Restarting (1) 2 seconds ago
```

**Cause:** 
Gitea cannot connect to database or configuration error.

**Solution:**
```bash
# Check Gitea logs
docker-compose logs gitea

# Common issues:
# 1. Database not ready - wait for db to be healthy
# 2. Wrong database credentials - check .env
# 3. Permission issues - check volume mounts

# Verify database is healthy first
docker-compose ps db

# Then check Gitea configuration
docker-compose exec gitea env | grep GITEA
```

**Prevention:** 
- Ensure database healthcheck is working
- Verify all environment variables are correct
- Check logs immediately after deployment

## Security Considerations

1. **Strong Passwords:**
   - Use strong, unique passwords in `.env` file
   - Never commit `.env` file to Git (it's in `.gitignore`)
   - Rotate passwords periodically
   - Generated password using: `openssl rand -base64 32`

2. **Non-root User:**
   - Gitea runs as UID 1000 (non-root) for security
   - Reduces risk if container is compromised
   - Configured via `USER_UID` and `USER_GID` environment variables

3. **Network Isolation:**
   - PostgreSQL not exposed to host (internal only)
   - Services communicate on private Docker network
   - Only necessary ports (3000, 2222) exposed
   - Custom network `gitea-network` for isolation

4. **SSH Key Authentication:**
   - Use SSH keys instead of passwords for Git operations
   - Store private keys securely (never share or commit)
   - Public keys stored in Gitea user settings

5. **Volume Security:**
   - Named volumes for data persistence
   - Proper permissions via UID/GID mapping
   - Data encrypted at rest (if host filesystem supports it)

6. **Regular Updates:**
   - Keep Docker images updated: `docker-compose pull`
   - Monitor Gitea security advisories
   - Update base images regularly

7. **Backup Strategy:**
   - Regularly backup volumes
   - Test restore procedures
   - Document backup and recovery process

## What I Learned

This exercise provided valuable hands-on experience with production-grade container orchestration. I learned how to design multi-container applications with proper service dependencies, health checks, and networking. The most challenging aspect was understanding Docker's networking model - specifically how services communicate using service names rather than localhost or IP addresses. This fundamental concept is crucial for building distributed containerized applications.

The SSH port mapping requirement (2222:22) taught me the importance of understanding port conflicts and how to resolve them. Initially, I tried mapping to port 22 on the host, which failed because the system SSH daemon was already using it. This real-world problem-solving experience is exactly what DevOps engineers face daily. I learned to always check port availability and understand the difference between container ports and host ports.

Working with Gitea's environment variable format (GITEA__section__KEY) was initially confusing, but reading the official documentation clarified the double underscore convention. This reinforced the critical DevOps skill of reading and understanding official documentation rather than relying solely on tutorials or Stack Overflow. The documentation-first approach saved significant debugging time.

The healthcheck and depends_on configuration demonstrated how to ensure proper startup order in distributed systems. Without these mechanisms, Gitea would attempt to connect to PostgreSQL before it was ready, causing connection failures. This pattern is essential for any production deployment and taught me the importance of service orchestration in containerized environments.

Finally, the data persistence requirements highlighted the importance of volumes in containerized applications. Understanding that containers are ephemeral but volumes persist across container lifecycles is fundamental to container orchestration. The exercise made me appreciate how Docker Compose simplifies what would otherwise require complex volume management scripts. This hands-on experience with volumes, networking, and service dependencies has significantly improved my understanding of container orchestration and production deployment practices.

Overall, this lab successfully bridged the gap between theoretical Docker knowledge and practical deployment skills. I now feel confident deploying similar applications and troubleshooting common containerization issues. The emphasis on reading documentation and solving problems independently has been particularly valuable for developing real-world DevOps capabilities.
