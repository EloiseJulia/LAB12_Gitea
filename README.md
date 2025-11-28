```markdown
# Gitea Deployment

**Student:** alger  
**Student ID:** 2023903988  
**Date:** 2025.11.27

## Project Description

This project deploys a self-hosted Gitea Git server with a PostgreSQL backend using Docker Compose. It provides a web UI for repository management and SSH access for Git operations, simulating a lightweight, production-ready alternative to services like GitHub. The goal is to practice multi-container orchestration, data persistence, secure internal networking, and dependency management without custom coding.

## Architecture

- **Services:** `db` (PostgreSQL 15-alpine for metadata storage) and `gitea` (official image for web UI, SSH, and Git hosting).
- **Ports:** Web UI: 3000→3000; SSH: 2222→22 (avoids conflict with host SSH); DB internal only (no host exposure).
- **Volumes:** `postgres_data` (/var/lib/postgresql/data) for database files; `gitea_data` (/data) for repositories and configurations.
- **Network:** Custom `gitea_network` for reliable service discovery (Gitea connects to `db:5432` internally).
- **Dependencies:** Gitea waits for a healthy DB startup via healthchecks to prevent connection failures.

## Deployment Instructions

### Prerequisites

- Docker Compose v2+ installed and running.
- Basic knowledge of Git and SSH key setup.
- Generate strong passwords (e.g., via `openssl rand -base64 32`).

### Step 1: Clone and Setup

```bash
git clone https://gitee.com/professor_baptiste/lab12_-gitea.git
cd lab12_-gitea
git checkout 2023903988
cp .env.example .env
nano .env  # Update POSTGRES_PASSWORD with a strong value; other vars auto-reference.
```

### Step 2: Deploy

```bash
docker compose up -d
docker compose logs -f  # Monitor startup (expect DB healthcheck, then Gitea init).
```

### Step 3: Access and Verify

- Web UI: Open http://localhost:3000 and complete initial setup (admin user).
- SSH Git: `git clone git@localhost:2222/user/repo.git` (use SSH key).
- Verify persistence: Create a repo, restart with `docker compose restart`, and confirm data intact.

### Troubleshooting

#### Problem 4: Image pull timeout from Docker Hub

**Symptom:** Error: `net/http: request canceled while waiting for connection (Client.Timeout exceeded)`.  
**Cause:** Slow/unstable network in the VM or Docker Hub rate limiting/firewall issues.  
**Solution:** Configure registry mirrors in `/etc/docker/daemon.json` (e.g., add `"registry-mirrors": ["https://docker.mirrors.ustc.edu.cn"]`), restart Docker service (`sudo systemctl restart docker`), and run `docker login` if needed. Tested: Pull times reduced from 30s+ to under 5s.

#### Common Issues

- **Permission errors on volumes:** Ensure host UID/GID 1000 exists (`id -u`); adjust if needed.
- **DB connection fails:** Check logs (`docker compose logs db`); verify env vars match.
- **SSH not working:** Generate SSH key (`ssh-keygen`), add public key in Gitea UI under user settings.

### Teardown

```bash
docker compose down -v
```
