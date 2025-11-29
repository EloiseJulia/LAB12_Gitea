# Gitea Deployment

**Student:** Cao Zikang  
**Student ID:** 2023905938  
**Date:** 2025-11-29

## Project Description

This project deploys a self-hosted Git service using **Gitea** and **PostgreSQL** via Docker Compose. It provides:
- Web UI at `http://localhost:3000`
- Git operations over SSH at `ssh://git@localhost:2222`
- Persistent storage for repositories and database
- Secure non-root execution and proper service dependencies

## Architecture

- **Services**: `gitea` (application), `db` (PostgreSQL 15)
- **Ports**: 
  - Host `3000` → Gitea Web
  - Host `2222` → Gitea SSH (container port 22)
- **Volumes**: 
  - `gitea-data`: Stores Git repos, config, SSH keys
  - `postgres-data`: Stores database files
- **Network**: Custom bridge `gitea-net` for secure internal communication
- **Security**: Runs as UID/GID 1000, no root access

## Deployment Instructions

### Prerequisites

- Docker and Docker Compose installed
- Linux/macOS (Windows WSL2 also works)
- Internet access (to pull images)

### Step 1: Clone and Setup

```bash
git clone https://gitee.com/professor_baptiste/lab12-exercise2-gitea.git
cd lab12-exercise2-gitea
git checkout 2023905938