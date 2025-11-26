# Gitea Deployment

**Student:** Jack ZHang
**Student ID:** 2023900904

## Project Description

Deploy a self-hosted Gitea Git server with PostgreSQL using Docker Compose. Provides web UI on `http://localhost:3000` and SSH git access on port `2222`.

## Files

- `docker-compose.yml` — service definitions
- `.env.example` — environment variable template
- `.gitignore` — ignores secrets
- `PLAN.md` — architecture plan

## Prerequisites

- Docker and Docker Compose
- Clone repository and work on your student branch

## Step 1: Setup

Copy `.env.example` to `.env` and set strong passwords (do NOT commit `.env`):

```bash
cp .env.example .env
# Edit .env and replace changeme values with strong passwords
```

## Step 2: Deploy

```bash
docker compose up -d
```

Validate compose syntax:

```bash
docker compose config --quiet && echo "✅ Valid"
```

## Step 3: Initial Gitea setup

Open `http://localhost:3000` in browser. Create admin account and follow prompts. DB settings are supplied from environment.

## SSH setup and test

Generate SSH key if needed and add public key to your Gitea account. Test:

```bash
ssh -T git@localhost -p 2222
git clone ssh://git@localhost:2222/<youruser>/test.git
```

## Testing

Web UI:

```bash
curl -I http://localhost:3000
# expect HTTP 200 or 302
```

SSH port:

```bash
nc -zv localhost 2222
```

Persistence:

```bash
docker compose down
docker compose up -d
# repositories should persist
```

## Troubleshooting

### Problem 1: Gitea Cannot Connect to Database

**Symptom:** Gitea container restarts repeatedly, logs show `database connection failed`

**Cause:** Password mismatch between `POSTGRES_PASSWORD` and `GITEA_DB_PASSWORD` in `.env`, or DB not ready before Gitea starts

**Solution:** Verify `.env` passwords match exactly. Check DB health with `docker compose ps` and ensure `depends_on: service_healthy` is configured correctly

### Problem 2: SSH Port Already in Use

**Symptom:** `docker compose up` fails with `port 22 already allocated` or cannot bind to port 22

**Cause:** System SSH daemon uses host port 22, conflict with Gitea SSH

**Solution:** Map container port 22 to host port 2222 in docker-compose.yml: `"2222:22"`. Clone using `ssh://git@localhost:2222/`

### Problem 3: Data Loss After Container Restart

**Symptom:** Repositories disappear after `docker compose down` and `up`

**Cause:** No volumes configured, data stored in container filesystem only

**Solution:** Define named volumes in docker-compose.yml and mount to `/data` for Gitea and `/var/lib/postgresql/data` for PostgreSQL

## Security Considerations

- Run Gitea as non-root user (`USER_UID=1000`, `USER_GID=1000`) to limit privilege escalation
- Use strong passwords in `.env` (generate with `openssl rand -base64 32`)
- Never commit `.env` to repository (added to `.gitignore`)
- PostgreSQL port not exposed to host, only accessible via internal network
- Mount timezone files as read-only (`:ro`) to prevent container modification

## What I Learned

This exercise taught me how to deploy a production-ready multi-container application with complex networking and security requirements. Understanding port mapping for SSH was critical - mapping container port 22 to host port 2222 avoids conflicts with system SSH while maintaining Git functionality.

I learned the importance of service dependencies and healthchecks. Without `depends_on: service_healthy`, Gitea attempts to connect before PostgreSQL is ready, causing startup failures. The `pg_isready` healthcheck ensures the database accepts connections before dependent services start.

Volume management for data persistence was another key concept. Named volumes survive container destruction, essential for production deployments where repositories and database state must persist across restarts. This exercise demonstrated why infrastructure-as-code with Docker Compose is superior to manual container management - reproducible, version-controlled, and testable deployments.
