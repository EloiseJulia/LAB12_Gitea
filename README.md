# Gitea Deployment - Lab 12

## Overview
This project deploys a self-hosted Gitea Git server with a PostgreSQL backend using Docker Compose.

## Files
- `docker-compose.yml` - compose file for Gitea + PostgreSQL
- `.env.example` - template for environment variables (do NOT store real secrets in repo)
- `PLAN.md` - architecture plan
- `README.md` - this file

## Quick start (local test)

1. Copy .env.example and edit secrets

```bash
cp .env.example .env
# Edit .env and set strong passwords
```

2. Start services

```bash
docker compose up -d
```

3. Check status

```bash
docker compose ps
docker compose logs -f gitea
```

4. Open web UI: http://localhost:3000

5. SSH for Git operations: ssh://git@localhost:2222/username/repo.git

## Testing
- Validate compose: `docker compose config`
- Test web: `curl -I http://localhost:3000`
- Test SSH port: `nc -zv localhost 2222`

## Troubleshooting (common)
- If Gitea cannot connect to DB: ensure `.env` credentials match and DB container is healthy (`docker compose logs db`).
- If SSH port 2222 already in use: pick another host port and update `docker-compose.yml` and instructions.
- Data lost after container removal: ensure volumes `gitea-data` and `postgres-data` exist and are mounted.

## Security
- Do not commit `.env` with real passwords.
- Use strong passwords for DB credentials.
- Optionally run Gitea behind a reverse proxy with TLS in production.
