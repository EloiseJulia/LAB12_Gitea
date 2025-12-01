# LAB12_Gitea

**Student:** Summer  
**Student ID:** 2023903692  
**Date:** 2025-11-27

---

## Description

This project deploys a self-hosted Git server using Gitea with PostgreSQL database. Gitea is a lightweight, open-source Git service similar to GitHub/Gitee that you can run on your own infrastructure.

**What this deploys:**
- Gitea web interface for browsing repositories
- Git server for push/pull operations
- User management system
- SSH access for Git operations
- PostgreSQL database for metadata storage

---

## Software Architecture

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

---

## Installation

### Prerequisites

- Docker installed (version 20.10+)
- Docker Compose installed (version 2.0+)
- At least 2GB free disk space
- Ports 3000 and 2222 available

### Step 1: Clone and Setup

```bash
# Clone the repository
git clone https://gitee.com/professor_baptiste/lab12_-gitea.git
cd lab12_-gitea

# Checkout your branch
git checkout 2023903690  # Replace with your student ID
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

## Instructions

### SSH Configuration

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

### Docker Commands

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

## Contribution

1. Fork the repository
2. Create `Feat_xxx` branch
3. Commit your code
4. Create Pull Request

---

## Technologies Used

- **Gitea**: Self-hosted Git service
- **PostgreSQL 15**: Relational database
- **Docker**: Containerization platform
- **Docker Compose**: Multi-container orchestration

---

## References

- [Gitea Docker Installation](https://docs.gitea.io/en-us/install-with-docker/)
- [Gitea Configuration Cheat Sheet](https://docs.gitea.io/en-us/config-cheat-sheet/)
- [PostgreSQL Docker Hub](https://hub.docker.com/_/postgres)
- [Docker Compose Documentation](https://docs.docker.com/compose/)

---

## Gitee Features

1. You can use `Readme_XXX.md` to support different languages, such as `Readme_en.md`, `Readme_zh.md`
2. Gitee blog: [blog.gitee.com](https://blog.gitee.com)
3. Explore open source project: [https://gitee.com/explore](https://gitee.com/explore)
4. The most valuable open source project: [GVP](https://gitee.com/gvp)
5. The manual of Gitee: [https://gitee.com/help](https://gitee.com/help)
6. The most popular members: [https://gitee.com/gitee-stars/](https://gitee.com/gitee-stars/)

---

**Project completed as part of Lab 12 - Exercise 2: Gitea Deployment**
