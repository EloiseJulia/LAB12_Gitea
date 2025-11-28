# Gitea Deployment

**Student:** edison
**Student ID:** 2023902047
**Date:** 2025.11.28

## Project Description

This project deploys a self-hosted Gitea Git server with PostgreSQL backend using Docker Compose. It provides a web UI for repo management and SSH for Git operations, simulating a production GitHub-like service. The goal is to practice multi-container orchestration, persistence, and secure networking without coding.

## Architecture

- **Services:** `db` (PostgreSQL 15-alpine for metadata) and `gitea` (official image for web/SSH/Git).
- **Ports:** Web UI: 3000→3000; SSH: 2222→22 (avoids host SSH conflict); DB internal only.
- **Volumes:** `postgres_data` (/var/lib/postgresql/data) for DB files; `gitea_data` (/data) for repos/config.
- **Network:** Custom `gitea_network` for service discovery (Gitea uses `db:5432`).
- **Dependencies:** Gitea waits for healthy DB via healthcheck.

## Deployment Instructions

### Prerequisites

- Docker Compose v2+.
- Git and SSH basics.
- Strong passwords (generate: `openssl rand -base64 32`).

### Step 1: Clone and Setup

```bash
git clone https://gitee.com/professor_baptiste/lab12-exercise2-gitea.git
cd lab12-exercise2-gitea
git checkout [Your ID]
cp .env.example .env
nano .env  # Set POSTGRES_PASSWORD=strong_pass; others auto-reference.
### Problem 4: Image pull timeout from Docker Hub

**Symptom:** Error: net/http: request canceled while waiting for connection (Client.Timeout exceeded).  
**Cause:** Slow/unstable network in VM or Docker Hub rate limiting.  
**Solution:** Add registry-mirrors to /etc/docker/daemon.json (e.g., USTC mirror), restart Docker, and docker login. Tested: Pull time reduced from 30s+ to 5s.