# Gitea Deployment

**Student:** Danny  
**Student ID:** 2023905333  
**Date:** 2025-11-25

## Overview
Deployed a self-hosted Git service using Gitea + PostgreSQL via Docker Compose.

## Architecture
- `gitea`: Web UI + Git SSH (`:3000`, `:2222`)
- `db`: PostgreSQL backend (internal only)
- Named volumes for persistence
- Custom Docker network `gitea_net`

## Deployment

### Prerequisites
- Docker Engine & Docker Compose v2
- Git client

### Steps
```bash
git clone <repo-url>
cd lab12-exercise2-gitea
git checkout 2023905333

cp .env.example .env
# Edit .env: replace 'changeme_...' with strong passwords

docker compose up -d
