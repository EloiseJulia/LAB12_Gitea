# Gitea Deployment (Lab 12 - Exercise 2)

**Student:** Camellia
**Student ID:** 2023902790
**Date:** 2025.11.26

## Project Description

This project deploys a self-hosted Gitea Git server backed by a PostgreSQL database using Docker Compose. It simulates a production-grade environment where the application service depends on a database service, using persistent storage volumes and a custom internal network. It supports Git operations via both HTTP (port 3000) and SSH (port 2222).

## Architecture

*   **Services**:
    *   `db`: PostgreSQL 15 (Alpine version) for storing Gitea metadata.
    *   `gitea`: The Gitea web application and Git server.
*   **Networking**:
    *   Custom bridge network `gitea-network` ensures isolated communication between Gitea and DB.
    *   Gitea connects to the database via the hostname `db`.
*   **Volumes**:
    *   `gitea-db-data`: Persists PostgreSQL database files.
    *   `gitea-data`: Persists Git repositories, user avatars, and SSH keys.
*   **Ports**:
    *   **3000:3000**: Web UI access.
    *   **2222:22**: Mapped SSH port. We use host port 2222 to avoid conflict with the system's default SSH port (22).

## Deployment Instructions

### Prerequisites
*   Docker & Docker Compose installed.
*   Git installed on the host machine.
*   SSH keys generated (`id_ed25519` or similar).

### Step 1: Clone and Setup

```bash
git clone https://gitee.com/professor_baptiste/lab12_-gitea

# Enter the project directory
cd lab12-exercise2-gitea
```

### Step 2: Configuration
Create the environment configuration file from the template:

```bash
cp .env.example .env

# Generate strong passwords in .env
# Important: Ensure POSTGRES_PASSWORD matches GITEA__database__PASSWD
nano .env
```

### Step 3: Deploy
Start the services

```bash
docker compose up -d
```

### Step 4: Initial Setup
1.  Open `http://localhost:3000` in the browser.
2.  The database configuration is automatically pre-filled from `.env`.
3.  Set "SSH Server Port" to **2222**.
4.  Set "Gitea Base URL" to `http://localhost:3000/`.
5.  Click "Install Gitea".

### Step 5: SSH Configuration
1.  Generate an SSH key on the host : `ssh-keygen -t ed25519 -C "gitea_lab"`
2.  Copy the public key: `cat ~/.ssh/id_ed25519.pub`
3.  Log in to Gitea Web UI -> Add Key.
4.  Paste the public key.

## Testing

### Test Web Access
```bash
curl -I http://localhost:3000
# Expected Output: HTTP/1.1 200 OK
```

### Test SSH Access
```bash
ssh -p 2222 git@localhost
# Expected Output: "Hi there, [User]! You've successfully authenticated..."
```

### Test Git Operations
```bash
# Clone a repository via SSH
git clone ssh://git@localhost:2222/HYUK/test-repo.git

# Test pushing changes
cd test-repo
echo "Testing Gitea" > README.md
git add .
git commit -m "First commit"
git push origin main
```

## Troubleshooting

### Issue 1: Empty .env Configuration
**Symptom:** During the first run, the logs showed `WARNING: The POSTGRES_USER variable is not set. Defaulting to a blank string.` The database failed to initialize correctly.
**Cause:** I created the `.env` file but it was either empty or not saved correctly before running `docker compose up`.
**Solution:**
1.  Stopped containers: `docker compose down -v` (Removed volumes to clear bad database initialization).
2.  Edited `.env` to ensure all variables were populated.
3.  Restarted: `docker compose up -d`.

### Issue 2: KeyError 'ContainerConfig'
**Symptom:** When trying to restart containers after a failed configuration, Docker Compose crashed with a Python traceback error `KeyError: 'ContainerConfig'`.
**Cause:** The old containers were in a corrupted state that the older version of Docker Compose (1.29.2) could not handle during recreation.
**Solution:**
Manually forced removal of the containers using Docker native commands:
```bash
docker rm -f gitea-db gitea-web
docker compose up -d
```

## What I Learned

In this lab, I learned how to orchestrate a multi-container application where one service depends on another.I also gained practical experience with **SSH keys**. I learned why we use `ed25519` (it's more secure and compact than RSA) and how to map Docker container ports (22) to non-standard host ports (2222) to avoid conflicts with the system SSH daemon.
