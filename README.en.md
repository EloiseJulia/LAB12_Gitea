# Gitea Git Server Deployment with Docker Compose

**Course:** System Administration & DevOps  
**Lab:** Exercise 2 - Multi-Container Application  
**Student:** Terry  
**Student ID:** 2023900899  
**Date:** December 8, 2025

---

## 📋 Table of Contents

- [Project Description](#project-description)
- [Architecture Overview](#architecture-overview)
- [Prerequisites](#prerequisites)
- [Deployment Instructions](#deployment-instructions)
- [SSH Configuration](#ssh-configuration)
- [Testing and Validation](#testing-and-validation)
- [Troubleshooting](#troubleshooting)
- [Security Considerations](#security-considerations)
- [Service Management](#service-management)
- [What I Learned](#what-i-learned)

---

## 📖 Project Description

This project deploys a **self-hosted Git server (Gitea)** using Docker Compose, demonstrating production-grade multi-container orchestration. Gitea is a lightweight, open-source Git service similar to GitHub or GitLab, but self-hosted and fully under your control.

### What This Deployment Includes

- **Gitea Application:** Web-based Git repository hosting platform
- **PostgreSQL Database:** Persistent storage for user data, repositories, and metadata
- **SSH Access:** Git operations over SSH protocol (clone, push, pull)
- **Web Interface:** User-friendly UI for repository management
- **Data Persistence:** Docker volumes ensure data survives container restarts
- **Health Monitoring:** Automated healthchecks for reliable service startup

### Why This Matters

In modern DevOps practices, self-hosted Git servers provide:
- **Control:** Full ownership of your source code and data
- **Privacy:** No external dependencies or data sharing
- **Customization:** Configure Git workflow to your organization's needs
- **Learning:** Understanding how Git hosting platforms work internally

---

## 🏗️ Architecture Overview

### System Components

```
┌──────────────────────────────────────────────────────────────┐
│                       Host Machine (macOS)                    │
│                                                              │
│   User Interaction:                                         │
│   • Browser → http://localhost:3000 (Web UI)               │
│   • Git CLI → ssh://git@localhost:2222 (Git Operations)    │
│                                                              │
│   ┌────────────────────────────────────────────────────┐   │
│   │         Docker Compose Environment                  │   │
│   │                                                     │   │
│   │  ┌──────────────────┐      ┌──────────────────┐   │   │
│   │  │  Gitea Container │      │ PostgreSQL        │   │   │
│   │  │                  │      │ Container         │   │   │
│   │  │  • Web: :3000   │─────▶│ • Port: 5432     │   │   │
│   │  │  • SSH: :22     │      │ • User: gitea     │   │   │
│   │  │  • User: gitea  │      │ • DB: gitea_db    │   │   │
│   │  │                  │      │                   │   │   │
│   │  └────────┬─────────┘      └─────────┬────────┘   │   │
│   │           │                           │            │   │
│   │           ▼                           ▼            │   │
│   │    gitea_data                 gitea_postgres_data │   │
│   │    (repositories,             (database files)    │   │
│   │     config, logs)                                  │   │
│   └────────────────────────────────────────────────────┘   │
└──────────────────────────────────────────────────────────────┘
```

### Service Communication

1. **External Access:**
   - Port 3000: Web interface (Gitea UI)
   - Port 2222: SSH access (Git operations)

2. **Internal Communication:**
   - Gitea connects to PostgreSQL via Docker network at `db:5432`
   - Services communicate using service names (Docker DNS)
   - PostgreSQL is NOT exposed to host (security best practice)

3. **Data Persistence:**
   - Named volumes store data on host filesystem
   - Data survives container stops, restarts, and updates

### Port Mapping Strategy

| Service | Container Port | Host Port | Purpose | Why This Port? |
|---------|----------------|-----------|---------|----------------|
| Gitea Web | 3000 | 3000 | HTTP interface | Gitea default |
| Gitea SSH | 22 | 2222 | Git operations | Avoid conflict with system SSH |
| PostgreSQL | 5432 | *not exposed* | Database | Internal only (security) |

---

## ✅ Prerequisites

Before starting deployment, ensure you have:

### Required Software

- **Docker:** Version 20.10 or higher
  ```bash
  docker --version
  ```

- **Docker Compose:** Version 2.0 or higher
  ```bash
  docker compose version
  ```

### System Requirements

- **Operating System:** macOS (as used in this deployment)
- **Available Ports:** 3000 (web), 2222 (SSH)
- **Disk Space:** At least 2GB free for images and volumes
- **Memory:** Minimum 2GB RAM recommended

### Verify Port Availability

```bash
# Check if port 3000 is available
lsof -i :3000

# Check if port 2222 is available
lsof -i :2222
```

If ports are in use, either stop conflicting services or modify port mappings in `.env` file.

---

## 🚀 Deployment Instructions

Follow these steps carefully to deploy your Gitea server.

### Step 1: Clone and Setup Repository

```bash
# Clone the repository (if not already done)
git clone https://gitee.com/professor_baptiste/lab12_-gitea.git
cd lab12_-gitea

# Switch to your branch
git checkout 2023900899  # Use YOUR student ID

# Verify you're in the correct directory
pwd
```

### Step 2: Configure Environment Variables

Create your `.env` file from the template:

```bash
# Copy the template
cp .env.example .env

# Edit the file with your preferred editor
nano .env
```

**Important changes to make in `.env`:**

1. **Change the password** (CRITICAL for security):
   ```bash
   # Generate a secure password
   openssl rand -base64 32
   ```

2. **Update this line in `.env`:**
   ```env
   POSTGRES_PASSWORD=YourGeneratedSecurePassword
   ```

3. **Verify other settings:**
   ```env
   POSTGRES_USER=gitea
   POSTGRES_DB=gitea_db
   SSH_PORT=2222
   WEB_PORT=3000
   ```

**Security Note:** Never use the default password in production!

### Step 3: Validate Docker Compose Configuration

```bash
# Check syntax validity
docker compose config

# Verify no errors
docker compose config --quiet && echo "✅ Valid" || echo "❌ Errors"
```

### Step 4: Deploy Services

```bash
# Pull images and start containers
docker compose up -d

# Expected output:
# [+] Running 3/3
#  ✔ Network lab12_-gitea_default     Created
#  ✔ Container gitea_db                Started
#  ✔ Container gitea_app               Started
```

**What happens during startup:**
1. PostgreSQL container starts first
2. Healthcheck runs until PostgreSQL is ready
3. Once database is healthy, Gitea container starts
4. Gitea connects to PostgreSQL and initializes

### Step 5: Monitor Startup Progress

```bash
# Follow logs from both containers
docker compose logs -f

# Press Ctrl+C to exit (containers keep running)
```

**Look for success messages:**

✅ PostgreSQL: `database system is ready to accept connections`  
✅ Gitea: `Listen: http://0.0.0.0:3000`

### Step 6: Verify Container Status

```bash
docker compose ps

# Expected:
# NAME       STATUS
# gitea_app  Up (healthy)
# gitea_db   Up (healthy)
```

### Step 7: Initial Gitea Configuration

1. **Open browser:** `http://localhost:3000`

2. **Verify Database Settings** (should be auto-filled):
   - Database Type: `PostgreSQL`
   - Host: `db:5432`
   - Username: `gitea`
   - Password: (from your .env)
   - Database Name: `gitea_db`

3. **Configure General Settings:**
   - Site Title: Choose a name
   - Server Domain: `localhost`
   - Gitea Base URL: `http://localhost:3000/`
   - SSH Server Port: `2222` ⚠️ Important!

4. **Create Administrator Account:**
   - Admin Username: Your choice
   - Email: Your email
   - Password: Strong password
   - Confirm Password: Re-enter

5. **Click "Install Gitea"**

6. **Wait ~10-30 seconds**

7. **Login** - Your Gitea server is ready! 🎉

---

## 🔐 SSH Configuration

SSH access enables Git operations from command line.

### Step 1: Generate SSH Key Pair (If Needed)

```bash
# Check if you already have SSH keys
ls -la ~/.ssh

# If you see id_ed25519.pub, skip to Step 2

# Generate new SSH key
ssh-keygen -t ed25519 -C "your_email@example.com"

# Press Enter for defaults
```

### Step 2: Copy Your Public Key

```bash
# Display your public key
cat ~/.ssh/id_ed25519.pub

# Copy to clipboard (macOS)
pbcopy < ~/.ssh/id_ed25519.pub
```

**Important:** Copy the `.pub` file (public key), NOT the private key!

### Step 3: Add SSH Key to Gitea

1. Log in to Gitea at `http://localhost:3000`
2. Click avatar → Settings
3. Go to "SSH / GPG Keys" tab
4. Click "Add Key"
5. **Key Name:** Descriptive name (e.g., "MacBook Pro")
6. **Content:** Paste your public key
7. Click "Add Key"

### Step 4: Test SSH Connection

```bash
# Test authentication (use port 2222!)
ssh -T git@localhost -p 2222

# First time: Type "yes" to continue

# Expected success:
# Hi USERNAME! You've successfully authenticated, but Gitea does not provide shell access.
```

✅ **If this works, SSH is configured correctly!**

### Step 5: Configure SSH Port (Optional)

To avoid typing `-p 2222` every time:

```bash
# Edit SSH config
nano ~/.ssh/config

# Add:
Host localhost
    Port 2222
    User git
    IdentityFile ~/.ssh/id_ed25519

# Save and exit
```

---

## 🧪 Testing and Validation

### Test 1: Web UI Accessibility

```bash
curl -I http://localhost:3000

# Expected: HTTP/1.1 200 OK
```

### Test 2: SSH Port Accessibility

```bash
nc -zv localhost 2222

# Expected: Connection succeeded
```

### Test 3: Create Test Repository

1. Log in to Gitea
2. Click + → New Repository
3. Name: `test-repo`
4. Initialize: ✅ Check
5. Click "Create Repository"

### Test 4: Clone Repository via SSH

```bash
mkdir ~/gitea-test && cd ~/gitea-test

# Replace USERNAME with your Gitea username
git clone ssh://git@localhost:2222/USERNAME/test-repo.git

cd test-repo
ls -la  # Should show README.md
```

### Test 5: Push Changes via SSH

```bash
# Create file
echo "# Testing" > TEST.md

# Commit and push
git add TEST.md
git commit -m "Test SSH push"
git push origin main

# Expected: Changes pushed successfully
```

### Test 6: Data Persistence

```bash
# Stop containers
docker compose down

# Restart
docker compose up -d
sleep 30

# Test web UI
curl -I http://localhost:3000

# Login and verify: test-repo still exists!
```

✅ **Success:** Data persisted through restart

### Test 7: Check Docker Volumes

```bash
# List volumes
docker volume ls | grep gitea

# Expected:
# lab12_-gitea_gitea_data
# lab12_-gitea_gitea_postgres_data
```

---

## 🔧 Troubleshooting

Real problems encountered during deployment and their solutions.

### Problem 1: Port Already in Use

**Symptom:**
```bash
Error: Bind for 0.0.0.0:3000 failed: port is already allocated
```

**Cause:** Another application using port 3000.

**Solution:**
```bash
# Find what's using the port
lsof -i :3000

# Kill the process
kill -9 <PID>

# Or change port in .env
WEB_PORT=3001
```

---

### Problem 2: Database Connection Failed

**Symptom:**
```
pq: password authentication failed for user "gitea"
```

**Cause:** Password mismatch between `POSTGRES_PASSWORD` and `DB_PASSWD`.

**Solution:**
```bash
# Stop and remove volumes
docker compose down -v

# Edit .env - ensure passwords match
nano .env

# Verify variable substitution:
DB_PASSWD=${POSTGRES_PASSWORD}

# Restart fresh
docker compose up -d
```

**Why `-v` flag?** Removes old database with wrong password.

---

### Problem 3: Gitea Starts Before Database Ready

**Symptom:**
```
Failed to initialize ORM engine: dial tcp: lookup db: no such host
```

**Cause:** Missing healthcheck condition in docker-compose.yml.

**Solution:**
```yaml
# Ensure in docker-compose.yml:
db:
  healthcheck:
    test: ["CMD-SHELL", "pg_isready -U $$POSTGRES_USER -d $$POSTGRES_DB"]
    
gitea:
  depends_on:
    db:
      condition: service_healthy  # Critical!
```

---

### Problem 4: SSH Push Permission Denied

**Symptom:**
```
Permission denied (publickey)
```

**Cause:** Wrong SSH key being used.

**Solution:**
```bash
# Specify correct key
git config core.sshCommand "ssh -i ~/.ssh/id_ed25519 -p 2222"

# Or add to ~/.ssh/config:
Host localhost
    IdentityFile ~/.ssh/id_ed25519
    IdentitiesOnly yes
```

---

### Problem 5: Data Lost After Restart

**Symptom:** Repositories disappeared after restart.

**Cause:** Accidentally used `docker compose down -v` which deletes volumes.

**Solution:**
```bash
# Safe stop (keeps data):
docker compose down  # ✅

# Dangerous stop (deletes data):
docker compose down -v  # ❌ Only use to reset!
```

**Prevention:** Regular backups!

```bash
# Backup Gitea data
docker run --rm \
  -v lab12_-gitea_gitea_data:/data \
  -v $(pwd):/backup \
  alpine tar czf /backup/gitea-backup.tar.gz /data
```

---

### General Debugging Commands

```bash
# Check status
docker compose ps

# View logs
docker compose logs gitea
docker compose logs db

# Follow logs
docker compose logs -f

# Enter container
docker compose exec gitea sh
docker compose exec db sh

# Test connectivity
docker compose exec gitea ping db
docker compose exec gitea nc -zv db 5432

# Check volumes
docker volume ls
docker volume inspect lab12_-gitea_gitea_data
```

---

## 🔒 Security Considerations

### 1. Secrets Management

**✅ Implemented:**
- `.env` excluded from Git via `.gitignore`
- No hardcoded passwords in docker-compose.yml
- `.env.example` contains no real secrets

**Verify:**
```bash
# Check .env is ignored
git status  # Should NOT show .env

# Verify .gitignore
cat .gitignore | grep .env
```

### 2. Database Isolation

**✅ Implemented:**
- PostgreSQL NOT exposed to host (no port mapping)
- Only accessible within Docker network
- Minimizes attack surface

**Why this matters:**
```bash
# This should FAIL (good!):
psql -h localhost -p 5432 -U gitea

# Only internal access works:
docker compose exec gitea nc -zv db 5432
```

### 3. SSH Security

**✅ Best Practices:**
- SSH keys instead of passwords
- Ed25519 algorithm (modern, secure)
- Non-standard port 2222 (reduces automated attacks)

### 4. Regular Updates

```bash
# Check for updates monthly
docker pull gitea/gitea:latest
docker pull postgres:15-alpine

# Update deployment
docker compose down
docker compose pull
docker compose up -d
```

### 5. Backup Strategy

```bash
# Weekly backups (add to crontab)
0 2 * * 0 cd /path/to/lab12_-gitea && \
  docker run --rm \
    -v lab12_-gitea_gitea_data:/data \
    -v /backup:/backup \
    alpine tar czf /backup/gitea-$(date +\%Y\%m\%d).tar.gz /data
```

### Security Checklist

- [ ] Strong passwords (min 16 characters)
- [ ] `.env` never committed to Git
- [ ] Database not exposed externally
- [ ] SSL/TLS configured for HTTPS (production)
- [ ] Regular backup schedule
- [ ] Container images regularly updated
- [ ] SSH keys rotated periodically

---

## ⚙️ Service Management

### Starting Services

```bash
# Start all
docker compose up -d

# Start specific service
docker compose up -d gitea

# Start in foreground
docker compose up
```

### Stopping Services

```bash
# Stop (keeps data)
docker compose stop

# Stop and remove containers (keeps data)
docker compose down

# Stop and DELETE ALL DATA
docker compose down -v  # ⚠️ Dangerous!
```

### Restarting Services

```bash
# Restart all
docker compose restart

# Restart specific
docker compose restart gitea
```

### Viewing Logs

```bash
# All logs
docker compose logs

# Specific service
docker compose logs gitea

# Follow logs
docker compose logs -f

# Last 50 lines
docker compose logs --tail=50
```

### Updating Services

```bash
# Pull latest images
docker compose pull

# Recreate with new images
docker compose up -d --force-recreate
```

### Backup and Restore

```bash
# Backup Gitea data
docker run --rm \
  -v lab12_-gitea_gitea_data:/data \
  -v $(pwd):/backup \
  alpine tar czf /backup/gitea-backup.tar.gz /data

# Backup database
docker compose exec -T db pg_dump -U gitea gitea_db | \
  gzip > gitea-db-backup.sql.gz

# Restore (if needed)
docker run --rm \
  -v lab12_-gitea_gitea_data:/data \
  -v $(pwd):/backup \
  alpine tar xzf /backup/gitea-backup.tar.gz -C /
```

---

## 📚 What I Learned

### Technical Skills Gained

**1. Docker Compose Orchestration**

Before this lab, I understood basic Docker commands but struggled with multi-container applications. This exercise taught me how services interact through Docker networks and the importance of startup orchestration.

**Key Insight:** The healthcheck mechanism was crucial. I initially had `depends_on` without `condition: service_healthy`, causing race conditions. Understanding that "container running" ≠ "service ready" was fundamental. This prevents deployment failures in production.

**2. Database Connection Architecture**

I learned why we use service names (`db:5432`) instead of `localhost` or IP addresses. Docker DNS automatically resolves service names to container IPs, making configurations portable. This is essential for microservices architecture.

**3. Volume Management**

The concept of ephemeral container storage versus persistent volumes became clear when I accidentally deleted data using `docker compose down -v`. This taught me:
- When to use named volumes vs. bind mounts
- Volume lifecycle differs from container lifecycle
- Why backup strategies are critical for stateful services

### DevOps Practices

**1. Infrastructure as Code (IaC)**

This lab demonstrated IaC through `docker-compose.yml` and `.env` files. The entire infrastructure is reproducible, version-controlled, and documented. I can recreate the stack in minutes with guaranteed consistency.

**Evolution:**
- **Before:** Manual installation, configuration, wiki documentation
- **After:** Declarative configuration, automated deployment
- **Impact:** Reduced deployment time from hours to minutes

**2. Security-First Mindset**

Managing secrets through `.env` files taught me:
- Never commit credentials to version control
- Use environment variables for configuration
- Apply principle of least privilege
- Separate templates from actual secrets

**Mistake:** I initially committed `.env` before realizing the security risk. In production, this requires rotating all credentials and cleaning Git history.

**3. Systematic Troubleshooting**

Debugging Docker issues taught me a methodical approach:
1. Check container status
2. Read logs
3. Verify network connectivity
4. Inspect configuration
5. Test incrementally

This methodology applies to any complex system.

### Broader Context

**1. Understanding Git Hosting**

Using Gitee/GitHub daily, I never considered how these platforms work. Deploying Gitea revealed:
- Database stores metadata (users, permissions)
- File system stores Git repositories
- Web server handles HTTP API
- SSH server handles Git protocol
- All components must orchestrate correctly

**2. Self-Hosting Philosophy**

Benefits:
- Data sovereignty
- No vendor lock-in
- Cost savings at scale
- Compliance

Trade-offs:
- Maintenance burden
- Uptime responsibility
- Scaling challenges
- Backup complexity

**3. Production-Ready Thinking**

The exercise emphasized:
- Healthchecks ensure readiness
- Data persistence planning
- Security minimization
- Monitoring and logging
- Backup/recovery

**Mindset shift:** From "works on my machine" to "works reliably in production."

### Challenges Overcome

**1. Port Conflicts:** Learning to identify port conflicts and understanding network namespaces.

**2. Password Synchronization:** The mismatch debugging taught me about environment variable substitution and configuration management.

**3. Healthcheck Timing:** Understanding interval, timeout, retries parameters required experimentation.

### Future Applications

**What I'll use this for:**
1. Personal projects: Self-hosting Git, CI/CD, databases
2. Team collaboration: Local dev environments mirroring production
3. Job interviews: Demonstrating containerization expertise
4. Career: DevOps/SRE roles requiring infrastructure automation

### Recommendations for Future Students

**1. Read Documentation First:** Official docs contain answers to 90% of problems.

**2. Commit Frequently:** Granular commits make debugging easier.

**3. Test Incrementally:** Start PostgreSQL alone, verify, then add Gitea.

**4. Document as You Go:** Write README during work, not after.

**5. Embrace Mistakes:** Lab mistakes are valuable learning opportunities.

### Conclusion

This exercise transformed my understanding of deployment from theory to hands-on experience. The journey from failures to a production-ready server taught invaluable Docker orchestration and DevOps skills.

Most importantly: system administration is about understanding architecture, reading docs, systematic troubleshooting, and thinking about reliability from the start.

The confidence from successfully deploying a multi-container application translates directly to cloud infrastructure and microservices work.

---

## 📞 Resources

### Official Documentation

- **Gitea:** https://docs.gitea.io/
- **Docker Compose:** https://docs.docker.com/compose/
- **PostgreSQL:** https://www.postgresql.org/docs/

### Quick Reference

```bash
# Deploy
docker compose up -d

# Status
docker compose ps

# Logs
docker compose logs -f

# Stop
docker compose down

# Reset
docker compose down -v && docker compose up -d
```

---

## 👥 Author

**Student:** Terry  
**Student ID:** 2023900899  
**Date:** December 8, 2025

---

**Course:** System Administration & DevOps  
**Institution:** CHU 2025-2026
