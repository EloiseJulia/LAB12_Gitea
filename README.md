```markdown
# Gitea Self-Hosted Git Server Deployment  
Docker Compose + PostgreSQL + SSH Access

**Student Name:** Mark  
**Student ID:** 2023905418  
**Date:** November 28, 2025  

## Project Description

This project deploys a production-ready self-hosted Gitea instance using Docker Compose with the following features:
- Gitea official image (latest)
- PostgreSQL 15 as the backend database
- Persistent storage for repositories and database metadata
- Web UI on port 3000
- SSH Git access via host port 2222 → container port 22
- Proper service health checks and startup ordering
- Runs Gitea as non-root user (UID/GID 1000)
- Timezone synchronization with the host

After deployment you can access:
- Web interface: http://localhost:3000
- Git over SSH: `ssh://git@localhost:2222/username/repo.git`

## Architecture Overview

```
┌────────────────────────────┐
│         Host Machine        │
│  Browser  ← :3000 (Web UI) │
│  Git CLI  ← :2222 (SSH)    │
└────────────┬───────────────┘
             │
   ┌─────────▼─────────┐
   ▼                   ▼
┌─────────┐         ┌──────────┐
│  gitea  │  ────→  │    db    │
│(1000:1000)        │(postgres)│
└─────────┘         └──────────┘
    │                   │
gitea_data        postgres_data
 (named volumes)   (named volumes)
```

## Deployment Instructions

### Prerequisites
- Docker ≥ 20.10
- Docker Compose v2
- Git installed

### Step 1 – Prepare environment variables

```bash
cp .env.example .env
nano .env        # Edit and set strong passwords
```

Content of `.env` (example – change the passwords!):

```env
# PostgreSQL
POSTGRES_USER=gitea
POSTGRES_PASSWORD=SuperStrongPassword2025!32chars
POSTGRES_DB=gitea

# Gitea database connection (must match above)
GITEA_DB_USER=gitea
GITEA_DB_PASSWORD=SuperStrongPassword2025!32chars
GITEA_DB_NAME=gitea
```

### Step 2 – Start the services

```bash
docker compose up -d

# Follow logs until Gitea is fully started
docker compose logs -f gitea
# Look for: "Starting new HTTP server" and "Listening on ..."
```

### Step 3 – Initial Gitea setup (only required the very first time)

Open in browser: http://localhost:3000  
Most fields are already pre-filled. Just:
1. Set a site title (e.g., “Mark’s Gitea”)
2. Create an administrator account (recommended username: `mark`)
3. Click “Install Gitea”

### Step 4 – Configure SSH key for password-less Git operations

```bash
# Generate a new SSH key if you don’t have one
ssh-keygen -t ed25519 -C "mark@yourmail.com" -f ~/.ssh/id_ed25519

# Display and copy the public key
cat ~/.ssh/id_ed25519.pub
```

In Gitea web UI:
- Log in → Avatar (top-right) → Settings → SSH / GPG Keys → Add Key
- Paste the public key → Add Key

### Step 5 – Verify SSH authentication

```bash
ssh -T git@localhost -p 2222
# Expected output:
# Hi there, mark! You've successfully authenticated...
```

### Step 6 – Full Git workflow test

```bash
# Create a new repository called "test" via the web UI
git clone ssh://git@localhost:2222/mark/test.git
cd test
echo "# My Test Repo" > README.md
git add .
git commit -m "Initial commit"
git push origin main
# Push should succeed without asking for password
```

## Tests Performed

```bash
# Web UI reachable
curl -I http://localhost:3000 | head -1
# → HTTP/1.1 200 OK (or 302)

# SSH port open
nc -zv localhost 2222

# Data persistence test
docker compose down
docker compose up -d
# → After restart, all repositories and users are still present
```

## Issues Encountered & Solutions (Real troubleshooting)

### Issue 1 – Gitea failed to connect to database on first start
**Symptom:** Logs showed `dial tcp 172.x.x.x:5432: connect: connection refused`  
**Cause:** Gitea started before PostgreSQL was ready  
**Solution:** Added `healthcheck` with `pg_isready` to the `db` service and used `depends_on: service_healthy` for Gitea.

### Issue 2 – SSH push: Permission denied (publickey)
**Symptom:** `git push` failed with publickey error  
**Cause:** Forgot to use port 2222 (tried default port 22)  
**Solution:** Always use `git@localhost:2222` and added the public key correctly in Gitea UI.

### Issue 3 – Commit timestamps were 8 hours off
**Symptom:** All Git commits showed UTC+0 instead of local time  
**Cause:** Container had no timezone information  
**Solution:** Mounted `/etc/localtime` and `/etc/timezone` as read-only volumes.

## Security Measures Implemented

- Secrets stored only in `.env` (added to `.gitignore`)
- Gitea runs as non-root user `1000:1000`
- PostgreSQL port not exposed to the host
- Strong random passwords used
- SSH key authentication (no password login)
- Read-only timezone mounts

