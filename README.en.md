# LAB12_Gitea Deployment (Full English Version)
Student: Alex (xiang Yin)  
Student ID: 2023905319  
Date: 2025-11-29  

## Project Description
Deploy a self-hosted Gitea Git server with PostgreSQL using Docker Compose.  
Gitea is a lightweight alternative to GitHub/Gitee, supporting:

- Web UI for repository, user and organization management  
- SSH for Git operations  
- Data persistence and container orchestration  

## System Architecture

| Service | Image | Purpose | Port Mapping |
|---|---|---|---|
| db | postgres:15-alpine | Stores Gitea metadata | 5432 (internal) |
| gitea | gitea/gitea:latest | Provides Web UI & SSH | 3000, 2222 |

- **Network**: `gitea-net` (isolated bridge)  
- **Volumes**:  
  - `postgres-data`: PostgreSQL data  
  - `gitea-data`: Git repositories and config  

## Deployment Instructions
Prerequisites
Docker and Docker Compose installed
Git (for cloning and testing)
SSH client (for SSH key generation)
Step 1: Clone and Setup
# Clone the repository
git clone https://gitee.com/professor_baptiste/lab12_-gitea.git
cd lab12_-gitea

# Checkout your branch (replace with your student ID)
git checkout 2023905315
Step 2: Configuration
# Create .env file from template
cp .env.example .env

# Replace the placeholder password values with strong, unique ones
Step 3: Deploy
# Start services in detached mode
docker compose up -d

# Monitor logs until Gitea is ready
docker compose ps
docker compose logs -f
# Look for: "Gitea is running" (press Ctrl+C to exit)
Step 4: Initial Setup
Open http://localhost:3000 in a browser
Verify database settings (auto-populated from .env): - Database Type: PostgreSQL - Host: db:5432 - Database Name: gitea - Username: postgres
Set "Site Title" (e.g., "My Gitea Server")
Create an admin account (username: admin, password: secure password)
Click "Install Gitea"
Step 5: SSH Configuration
# Generate SSH key (if none exists)
ssh-keygen -t ed25519 -C "your_email@example.com"
# Press Enter to accept defaults

# Start SSH agent and add key
eval "$(ssh-agent -s)"
ssh-add ~/.ssh/id_ed25519

# Copy public key
cat ~/.ssh/id_ed25519.pub
# Copy the output

# Add key to Gitea:
# 1. Log in to Gitea web UI
# 2. Click your profile → "Settings" → "SSH / GPG Keys"
# 3. Click "Add Key", paste the public key, and save

# Test SSH authentication:
ssh -T git@localhost -p 2222
# Expected: "Hi there, <username>! You've successfully authenticated..."
Testing
Test Web Access
curl -I http://localhost:3000
# Expected: HTTP/1.1 200 OK or 302 Found
Test SSH Access
nc -zv localhost 2222
# Expected: "Connection to localhost 2222 port [tcp/*] succeeded!"
Test Git Operations
# Create a test repo via Gitea web UI (name: "test-repo")

# Clone via SSH
git clone ssh://git@localhost:2222/<your-username>/test-repo.git
cd test-repo

# Make changes
echo "Hello Gitea" > README.md
git add README.md
git commit -m "Initial commit"
git push origin main
Test Data Persistence
# Stop services
docker compose down

# Restart services
docker compose up -d

# Verify repo still exists
# Check web UI: http://localhost:3000/<your-username>/test-repo
Troubleshooting
If containers fail to start and ports 3000/2222 are already in use, stop/remove the conflicting containers first:
docker ps --format 'table {{.Names}}\t{{.Image}}\t{{.Ports}}'
# Stop/remove any container binding 3000 or 2222 before running compose
If Gitea cannot connect to DB: ensure .env credentials match and DB container is healthy (docker compose logs db).
If data appears lost: ensure named volumes gitea-data and postgres-data are mounted; do not use anonymous volumes.
Security Considerations
Secrets management: .env is excluded from Git via .gitignore to prevent credential leaks.
Container privileges: In this lab setup, Gitea runs as root (user: "0:0") to avoid initialization issues with volume permissions. In production, prefer running as non-root UID/GID (e.g., 1000) by:
Pre-creating and chown-ing the data volume to the target UID/GID
Setting USER_UID / USER_GID environment variables accordingly
Database isolation: PostgreSQL port is not exposed to the host, limiting direct access.
Secure passwords: Use strong, unique passwords in .env for both DB and Gitea.
Files in this repository
docker-compose.yml — Compose file for Gitea + PostgreSQL
.env.example — Template for environment variables (do NOT store real secrets in repo)
PLAN.md — Architecture plan and rationale
README.md — This document