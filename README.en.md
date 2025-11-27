# Gitea Self-Hosted Git Server Deployment

**Student:** Michelle  
**Student ID:** 2023905942 
**Date:** November 27, 2025  
**Course:** CHU DevOps & System Administration 2025-2026

---

## 📋 Project Description

This project deploys a production-ready Gitea Git server using Docker Compose. Gitea is a lightweight, self-hosted Git service similar to GitHub or Gitee, but running on your own infrastructure.

**What this deployment includes:**
- **Gitea Application**: Web UI for repository management, user authentication, and Git operations
- **PostgreSQL Database**: Stores user accounts, repository metadata, issues, and pull requests
- **Persistent Storage**: Data survives container restarts and updates
- **SSH Access**: Full Git operations via SSH protocol on port 2222
- **HTTP Access**: Web-based Git operations via port 3000

**Use cases:**
- Learning how Git servers work internally
- Understanding multi-container application deployment
- Practicing Docker networking and volume management
- Deploying production applications from official images

---

## 🏗️ Architecture

### Components Overview

```
┌─────────────────────────────────────────┐
│          Host Machine                   │
│                                         │
│  Browser → :3000 → Gitea Web UI        │
│  Git CLI → :2222 → Git Push/Pull       │
└────────────┬────────────────────────────┘
             │
    Docker Network: gitea-network
             │
    ┌────────┴─────────┐
    ▼                  ▼
┌──────────┐      ┌──────────┐
│  Gitea   │─────→│PostgreSQL│
│Container │      │Container │
│          │      │          │
└─────┬────┘      └────┬─────┘
      │                │
      ▼                ▼
  gitea-data    postgres-data
  (volume)       (volume)
```

### Services

**1. PostgreSQL (`db` service):**
- Image: `postgres:15-alpine`
- Purpose: Stores all Gitea metadata
- Network: Internal only (no external ports)
- Healthcheck: `pg_isready` command ensures database is accepting connections
- Volume: `postgres-data` → `/var/lib/postgresql/data`

**2. Gitea (`gitea` service):**
- Image: `gitea/gitea:latest`
- Purpose: Git server with web UI
- Ports: 
  - 3000 (web UI) → http://localhost:3000
  - 22 (SSH) → host port 2222
- Volume: `gitea-data` → `/data`
- Depends on: PostgreSQL (waits for healthy status)

### Port Mappings

| Service | Container Port | Host Port | Purpose |
|---------|---------------|-----------|---------|
| Gitea Web | 3000 | 3000 | Web interface access |
| Gitea SSH | 22 | 2222 | Git operations over SSH |
| PostgreSQL | 5432 | (none) | Internal database access only |

**Important:** Port 22 on the host is reserved for system SSH. Gitea SSH runs on port 2222 to avoid conflicts.

### Data Persistence

**Volumes:**
- `gitea-app-data`: Stores Git repositories, configuration, user uploads
- `gitea-postgres-data`: Stores database files

**What persists:**
- All Git repositories and their history
- User accounts and permissions
- SSH keys and authentication data
- Issues, pull requests, wikis
- Application settings

---

## 🚀 Deployment Instructions

### Prerequisites

**Required:**
- Docker Engine 20.10+ installed
- Docker Compose 2.0+ installed
- At least 2GB free disk space
- Ports 3000 and 2222 available (not in use)

**Verify prerequisites:**
```bash
# Check Docker version
docker --version
# Should show: Docker version 20.10.x or higher

# Check Docker Compose version
docker compose version
# Should show: Docker Compose version v2.x.x or higher

# Check available ports
sudo netstat -tuln | grep -E ':(3000|2222)'
# Should return nothing (ports are free)

# Check disk space
df -h
# Should show at least 2GB available
```

### Step 1: Clone and Setup

```bash
# Clone the repository
git clone https://gitee.com/professor_baptiste/lab12_-gitea.git
cd lab12_-gitea

# Checkout YOUR branch (replace with your student ID)
git checkout 2023000000

# Verify files are present
ls -la
# Should show: docker-compose.yml, .env.example, .gitignore, README.md, PLAN.md
```

### Step 2: Configuration

**Create environment file:**
```bash
# Copy template
cp .env.example .env

# Generate strong password
SECURE_PASSWORD=$(openssl rand -base64 32 | tr -d '/+=' | cut -c1-32)

# Replace all placeholders with secure password
sed -i "s/changeme_postgres_use_strong_password_here/$SECURE_PASSWORD/g" .env

# Verify configuration
cat .env
# Should show same password in all three password fields
```

**Manual configuration alternative:**
```bash
# Edit manually if sed command doesn't work
nano .env

# Change these lines:
# POSTGRES_PASSWORD=your_strong_password_here
# GITEA_DB_PASSWORD=your_strong_password_here
# 
# CRITICAL: Both passwords MUST match!
```

**Validate configuration:**
```bash
# Check docker-compose syntax
docker compose config

# Should display the configuration without errors
# If errors appear, check your docker-compose.yml syntax
```

### Step 3: Deploy

**Start services:**
```bash
# Start in detached mode
docker compose up -d

# Expected output:
# [+] Running 3/3
#  ✔ Network gitea-network       Created
#  ✔ Container gitea-db          Started
#  ✔ Container gitea-app         Started
```

**Monitor startup:**
```bash
# Watch logs in real-time
docker compose logs -f

# Wait for these messages:
# gitea-db   | database system is ready to accept connections
# gitea-app  | Starting new Web server: tcp:0.0.0.0:3000

# Press Ctrl+C to exit log view
```

**Verify services are running:**
```bash
# Check container status
docker compose ps

# Expected output:
# NAME       IMAGE               STATUS          PORTS
# gitea-app  gitea/gitea:latest  Up (healthy)    0.0.0.0:2222->22/tcp, 0.0.0.0:3000->3000/tcp
# gitea-db   postgres:15-alpine  Up (healthy)    5432/tcp
```

### Step 4: Initial Setup

**Access web interface:**
1. Open browser: `http://localhost:3000`
2. You'll see Gitea installation page

**Database configuration (auto-filled from environment):**
- Database Type: PostgreSQL ✅ (pre-configured)
- Host: db:5432 ✅ (pre-configured)
- Username: gitea ✅ (pre-configured)
- Password: ••• ✅ (pre-configured)
- Database Name: gitea ✅ (pre-configured)

**Server configuration:**
- Site Title: [Choose your own, e.g., "My Gitea Server"]
- Server Domain: localhost ✅ (pre-configured)
- SSH Server Port: 2222 ✅ (pre-configured)
- HTTP Port: 3000 ✅ (pre-configured)
- Base URL: http://localhost:3000/ ✅ (pre-configured)

**Administrator account:**
- Username: admin (or your choice)
- Password: [Choose strong password]
- Email: your_email@example.com
- Confirm password: [Same as above]

**Click "Install Gitea"** → Wait 10-20 seconds → You'll be redirected to login page

### Step 5: SSH Configuration

**Generate SSH key (if you don't have one):**
```bash
# Check if key exists
ls -la ~/.ssh/id_rsa.pub

# If not exists, generate new key
ssh-keygen -t rsa -b 4096 -C "your_email@example.com"
# Press Enter for default location
# Enter passphrase (optional but recommended)

# Display public key
cat ~/.ssh/id_rsa.pub
# Copy the entire output (starts with "ssh-rsa ...")
```

**Add SSH key to Gitea:**
1. Log in to Gitea web UI
2. Click profile icon → Settings → SSH / GPG Keys
3. Click "Add Key"
4. Paste your public key
5. Give it a name (e.g., "My Laptop")
6. Click "Add Key"

**Test SSH authentication:**
```bash
# Test connection
ssh -T git@localhost -p 2222

# Expected output:
# Hi there, admin! You've successfully authenticated, but Gitea does not provide shell access.
# If this is unexpected, please log in with password and setup Gitea under another user.

# If it asks "Are you sure you want to continue connecting?", type "yes"
```

**If authentication fails:**
```bash
# Debug with verbose output
ssh -Tv git@localhost -p 2222

# Check if SSH agent is running
eval "$(ssh-agent -s)"
ssh-add ~/.ssh/id_rsa

# Try again
ssh -T git@localhost -p 2222
```

---

## 🧪 Testing

### Test 1: Web UI Accessibility

```bash
# Test HTTP response
curl -I http://localhost:3000

# Expected output:
# HTTP/1.1 200 OK
# (or HTTP/1.1 302 Found if redirecting to login)

# Test in browser
firefox http://localhost:3000
# Should show Gitea web interface
```

### Test 2: SSH Port Accessibility

```bash
# Test port connectivity
nc -zv localhost 2222

# Expected output:
# Connection to localhost 2222 port [tcp/*] succeeded!

# Alternative test
telnet localhost 2222
# Should connect (press Ctrl+] then 'quit' to exit)
```

### Test 3: Create Repository via Web UI

**Steps:**
1. Log in to Gitea
2. Click "+" icon → "New Repository"
3. Fill in:
   - Repository Name: `test-repo`
   - Description: "Test repository"
   - Visibility: Private
   - Initialize: ✅ Add README
4. Click "Create Repository"
5. Verify repository appears in your profile

### Test 4: Clone Repository via SSH

```bash
# Clone the test repository
git clone ssh://git@localhost:2222/admin/test-repo.git
cd test-repo

# Verify clone succeeded
ls -la
# Should show: .git/ directory and README.md
```

### Test 5: Push Changes

```bash
# Create test file
echo "# Test Content" >> test.txt
git add test.txt

# Commit changes
git commit -m "Add test file"

# Push to Gitea
git push origin main

# Expected output:
# Enumerating objects: 4, done.
# Writing objects: 100% (3/3), done.
# To ssh://localhost:2222/admin/test-repo.git
#    abc1234..def5678  main -> main
```

**Verify in web UI:**
- Open `http://localhost:3000/admin/test-repo`
- File `test.txt` should be visible

### Test 6: Data Persistence

```bash
# Stop all containers
docker compose down

# Verify containers stopped
docker compose ps
# Should show no running containers

# Restart services
docker compose up -d

# Wait 30 seconds
sleep 30

# Check web UI
curl -I http://localhost:3000
# Should return HTTP 200

# Verify repository still exists
firefox http://localhost:3000/admin/test-repo
# Repository and all commits should still be there
```

### Test 7: Volume Inspection

```bash
# List volumes
docker volume ls | grep gitea

# Expected output:
# local     gitea-app-data
# local     gitea-postgres-data

# Inspect Gitea volume
docker volume inspect gitea-app-data

# Check disk usage
docker system df -v | grep gitea

# Verify volume contents (from inside container)
docker compose exec gitea ls -la /data
# Should show: git/, gitea/, ssh/, lfs/ directories
```

---

## 🐛 Troubleshooting

### Problem 1: Containers Won't Start

**Symptom:**
```bash
$ docker compose up -d
Error response from daemon: driver failed programming external connectivity on endpoint gitea-app: 
Bind for 0.0.0.0:3000 failed: port is already allocated
```

**Cause:**
Port 3000 or 2222 is already in use by another application.

**Solution:**
```bash
# Find what's using port 3000
sudo lsof -i :3000
# Or
sudo netstat -tulpn | grep :3000

# If another service is using it, either:
# Option 1: Stop that service
sudo systemctl stop <service_name>

# Option 2: Change Gitea port in docker-compose.yml
# Change "3000:3000" to "3001:3000"
# Access Gitea at http://localhost:3001

# Restart Gitea
docker compose down
docker compose up -d
```

### Problem 2: Gitea Shows "Database Connection Error"

**Symptom:**
- Web UI shows "500 Internal Server Error"
- Logs show: `Failed to connect to database: pq: password authentication failed`

**Cause:**
Password mismatch between PostgreSQL and Gitea configuration.

**Debugging steps:**
```bash
# Check environment variables
docker compose exec gitea env | grep -E 'GITEA__database__|POSTGRES'

# Check PostgreSQL logs
docker compose logs db | tail -20

# Verify database accepts connections
docker compose exec db psql -U gitea -d gitea -c "SELECT 1;"
# Should return "1" if connection works
```

**Solution:**
```bash
# Stop services
docker compose down -v  # WARNING: -v deletes volumes!

# Verify .env file passwords match
cat .env | grep PASSWORD

# CRITICAL: These must be identical:
# POSTGRES_PASSWORD=xxx
# GITEA_DB_PASSWORD=xxx

# Fix passwords in .env if needed
nano .env

# Restart with clean slate
docker compose up -d
```

### Problem 3: SSH Authentication Fails

**Symptom:**
```bash
$ ssh -T git@localhost -p 2222
Permission denied (publickey).
```

**Cause:**
SSH key not added to Gitea or SSH agent issues.

**Debugging:**
```bash
# Verbose SSH connection
ssh -Tv git@localhost -p 2222 2>&1 | grep -i "offer\|accept"

# Check SSH keys loaded
ssh-add -l
# If "no identities", add your key:
ssh-add ~/.ssh/id_rsa

# Verify public key format
cat ~/.ssh/id_rsa.pub
# Should start with "ssh-rsa AAAA..." or "ssh-ed25519 AAAA..."
```

**Solution:**
1. Copy entire public key: `cat ~/.ssh/id_rsa.pub`
2. Gitea Web UI → Settings → SSH Keys → Add Key
3. Paste key (including "ssh-rsa" prefix and email suffix)
4. Save and test again

### Problem 4: "Service Unhealthy" Status

**Symptom:**
```bash
$ docker compose ps
NAME       STATUS
gitea-db   Up (unhealthy)
```

**Cause:**
PostgreSQL healthcheck failing, usually during initial startup.

**Debugging:**
```bash
# Check healthcheck command
docker compose exec db pg_isready -U gitea -d gitea

# Check PostgreSQL logs
docker compose logs db --tail 50

# Manually test connection
docker compose exec db psql -U gitea -d gitea
```

**Solution:**
```bash
# Give it more time (healthcheck has start_period: 30s)
sleep 30
docker compose ps

# If still unhealthy after 1 minute:
docker compose restart db

# Check logs for errors
docker compose logs db | grep -i error
```

### Problem 5: Data Lost After Restart

**Symptom:**
After `docker compose down` and `up`, all repositories are gone.

**Cause:**
Used `docker compose down -v` which deletes volumes.

**Prevention:**
```bash
# Correct way to restart (preserves data):
docker compose restart

# Or
docker compose down    # Without -v flag!
docker compose up -d

# NEVER use unless you want to delete everything:
docker compose down -v  # ⚠️ DELETES ALL DATA
```

**Solution (if data already lost):**
Unfortunately, data cannot be recovered. Redeploy and restore from backup if available.

**Implement backups:**
```bash
# Backup Gitea data volume
docker run --rm \
  -v gitea-app-data:/data \
  -v $(pwd):/backup \
  alpine tar czf /backup/gitea-backup-$(date +%Y%m%d).tar.gz /data

# Backup PostgreSQL
docker compose exec db pg_dump -U gitea gitea > backup-$(date +%Y%m%d).sql
```

---

## 🔒 Security Considerations

### Implemented Security Measures

**1. Non-root user execution:**
```yaml
environment:
  - USER_UID=1000
  - USER_GID=1000
```
- Gitea runs as regular user, not root
- Prevents privilege escalation attacks
- Limits damage if container is compromised

**2. Network isolation:**
- Custom bridge network isolates containers
- PostgreSQL has NO external ports exposed
- Only Gitea can reach database
- Database inaccessible from host or internet

**3. Secret management:**
- Passwords stored in `.env` file (not in Git)
- `.env` in `.gitignore` prevents accidental commits
- Strong passwords generated: `openssl rand -base64 32`

**4. Persistent storage:**
- Named volumes prevent data loss
- Volumes persist across container updates
- Easy backup and restore capability

**5. Healthchecks:**
- PostgreSQL healthcheck ensures database is ready
- Prevents Gitea from starting before database is available
- Automatic recovery if database fails

### Additional Security Recommendations

**For production deployment:**

1. **Use HTTPS:**
```bash
# Add reverse proxy (Nginx/Traefik) with SSL certificate
# Let's Encrypt for free SSL certificates
```

2. **Restrict SSH keys:**
```bash
# In Gitea settings, disable password authentication
# Require SSH keys only
```

3. **Enable 2FA:**
- Settings → Security → Two-Factor Authentication
- Require for all admin accounts

4. **Regular backups:**
```bash
# Automate daily backups with cron
0 2 * * * /path/to/backup-script.sh
```

5. **Update regularly:**
```bash
# Pull latest images weekly
docker compose pull
docker compose up -d
```

6. **Firewall rules:**
```bash
# Only allow ports 3000 and 2222
sudo ufw allow 3000/tcp
sudo ufw allow 2222/tcp
sudo ufw enable
```

---

## 📚 What I Learned

### Understanding Multi-Container Applications

Before this exercise, I knew Docker basics but didn't fully understand how containers communicate. The Gitea deployment taught me that containers are isolated by default—even "localhost" means something different inside each container. Using Docker networks with service names for DNS resolution was a revelation. Now I understand why we use service names like `db:5432` instead of IP addresses: Docker's internal DNS automatically resolves these names, and they remain consistent even when containers restart with new IPs.

The healthcheck and `depends_on` configuration was another key learning. I initially tried deploying without healthchecks, and Gitea would crash because it tried to connect to PostgreSQL before the database was ready. Learning to use `condition: service_healthy` showed me how to properly orchestrate startup order in multi-container applications. This is critical for production deployments where timing issues can cause cascading failures.

### SSH and Port Mapping Complexity

The SSH port mapping was initially confusing. I didn't understand why we couldn't just use port 22 on both sides. After reading the documentation and testing, I realized that port 22 on the host is already used by the system SSH daemon. If we tried to bind Gitea's SSH to host port 22, we'd lock ourselves out of our own server! The solution—mapping container port 22 to host port 2222—makes perfect sense now. When cloning repositories, we use `ssh://git@localhost:2222/repo.git`, and Docker forwards that to port 22 inside the Gitea container.

This also taught me about the difference between container ports and host ports in Docker. Containers can all use the same internal ports (like multiple containers listening on port 80 internally), but only the host port mappings need to be unique. This is why PostgreSQL can use its standard port 5432 inside the container without any conflicts—we simply don't expose it to the host.

### Real-World DevOps Skills

This exercise forced me to read documentation instead of just copying commands. The Gitea documentation, Docker Compose reference, and PostgreSQL Docker Hub page became essential resources. I learned that official documentation is always more reliable than random StackOverflow answers. When I encountered the database connection error, the documentation showed me the exact environment variable format: `GITEA__database__PASSWD` with double underscores, not single underscores.

Debugging was another major learning area. Instead of giving up when things didn't work, I learned to use `docker compose logs`, `docker compose ps`, and `docker compose exec` to investigate problems. Reading logs taught me to look for patterns like "connection refused" (service not ready) versus "authentication failed" (wrong password). The ability to exec into containers and test connectivity (`ping`, `psql`, `pg_isready`) transformed debugging from guesswork into systematic problem-solving.

Finally, I appreciate the importance of data persistence. My first deployment used the `-v` flag when stopping containers, and I lost everything. That painful lesson taught me to distinguish between `docker compose down` (safe) and `docker compose down -v` (destructive). Understanding volumes—both named volumes and bind mounts—is essential for any production deployment. Now I know that volumes are the bridge between ephemeral containers and persistent data, making containerized applications practical for real-world use.

---

## 📖 References

**Official Documentation:**
- Docker Compose: https://docs.docker.com/compose/compose-file/
- Gitea Installation: https://docs.gitea.io/en-us/install-with-docker/
- Gitea Configuration: https://docs.gitea.io/en-us/config-cheat-sheet/
- PostgreSQL Docker: https://hub.docker.com/_/postgres

**Troubleshooting Resources:**
- Docker Networking: https://docs.docker.com/compose/networking/
- Gitea SSH Setup: https://docs.gitea.io/en-us/install-with-docker/#ssh-container-passthrough
- SSH Key Generation: https://docs.github.com/en/authentication/connecting-to-github-with-ssh/generating-a-new-ssh-key-and-adding-it-to-the-ssh-agent

---

## 🎓 Conclusion

This deployment demonstrates a production-ready, self-hosted Git server with proper architecture, security, and data persistence. All services are containerized, configuration is externalized, and the system is ready for real-world use.

**Deployment status:** ✅ Complete and tested  
**Data persistence:** ✅ Verified through restart cycles  
**SSH access:** ✅ Fully functional on port 2222  
**Web interface:** ✅ Accessible at http://localhost:3000  

For questions or issues, refer to the Troubleshooting section or consult the official documentation.