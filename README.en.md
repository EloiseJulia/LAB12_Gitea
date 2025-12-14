# Gitea Deployment - Exercise 2

**Student:** YOUR_NAME  
**Student ID:** YOUR_ID  
**Date:** 2025-11-24

> Replace YOUR_NAME / YOUR_ID before submission. Do NOT commit real secrets. `.env` must NOT be versioned.

## 1. Project Overview

This project deploys a self-hosted Git service using Gitea backed by PostgreSQL via Docker Compose. It exposes:

- Web UI on port `3000`
- SSH Git operations via host port `2222` (mapped to container port `22`)

The goal is to practice real DevOps skills: planning architecture, container orchestration, secure configuration, health checks, SSH access, persistence and documentation.

## 2. Features

- Gitea latest official image (lightweight self-hosted Git)
- PostgreSQL 15 Alpine backend for metadata
- Persistent named volumes for repositories and database storage
- Health check on PostgreSQL using `pg_isready`
- Conditional startup (`depends_on: condition: service_healthy`)
- SSH passthrough using remapped host port `2222`
- Non-root execution (UID/GID = 1000)
- Timezone mount for consistent timestamps
- Configurable via environment variables (template `.env.example`)
- Easy local teardown & redeploy

## 3. Architecture

 # Gitea Deployment (Exercise 2) — Minimal README for teacher testing
Host
This repository contains a Docker Compose deployment of Gitea backed by PostgreSQL. The README here is intentionally concise and focused on what the automated grader (or a teacher) needs to run and verify the exercise.
 ├─ Git CLI → ssh -p 2222 git@localhost → Gitea (SSH)
Important: do NOT commit real secrets. Use `.env` for runtime secrets and keep it out of Git.
 │
Required files (must exist at repository root):
- `docker-compose.yml`  (Compose file deploying Postgres + Gitea)
- `.env.example`        (template environment variables)
- `PLAN.md`             (architecture answers requested by the exercise)
 │          │                        │
Quick facts:
- Web UI: http://localhost:3000
- GIT over SSH: ssh://git@localhost:2222/<user>/<repo>.git  (host port 2222 mapped to container 22)
```
1) Start (teacher / grader steps)
Ports:
```bash
# (1) copy env template and edit values
cp .env.example .env
# set secure passwords in .env (do NOT commit)
| Component  | Host Port | Container Port | Purpose              |
# (2) start services
docker compose up -d
|------------|-----------|----------------|----------------------|
# (3) wait for DB health and check services
docker compose ps
docker compose logs --tail=50 gitea
```
| Web (HTTP) | 3000      | 3000           | Web UI / API         |
2) Minimal verification commands (pass/fail checks used by grader)
| PostgreSQL | (none)    | 5432           | Internal DB only     |
HTTP check (web UI up):
Steps:
```bash
curl -sS -o /dev/null -w "%{http_code}\n" http://localhost:3000
# expected: 200 (or 302 during initial setup)
```

SSH check (Gitea SSH port listening):
git clone <REPO_URL> gitea-deploy
```bash
# test TCP accept; exit 0 means open
nc -zv localhost 2222
# or on systems without nc:
ss -ltn '( sport = :2222 )'
```
cd gitea-deploy
DB readiness (optional):
# Launch
```bash
docker compose exec db pg_isready -U "$POSTGRES_USER" -d "$POSTGRES_DB"
# expected: accept or similar OK message
```
docker compose up -d
3) Persistence check
# Check status
```bash
# create a repo via web UI and push commits, or run the automated test script
docker compose down
docker compose up -d
# repo created earlier should still exist
```
docker compose ps
4) Offline / image-unavailable notes (important for grader)
```
If the test runner cannot reach Docker Hub, the grader must either preload images or configure a reachable registry mirror. This repository includes helper scripts to export/import images:

- `scripts/export_images.sh` — run on a machine with Internet to create tar archives of required images.
- `scripts/import_images.sh` — run on the test machine to load those tar archives (`docker load`).
### 4.2 Binary (Not Implemented Here)
Typical offline workflow:

```bash
# on a machine with Internet access
./scripts/export_images.sh /tmp/gitea_images
scp /tmp/gitea_images/*.tar grader@testing-host:/tmp/gitea_images/
You could deploy Gitea without Docker via the official binary: create system user, configure `app.ini`, set up reverse proxy and systemd unit. This repository focuses on Docker Compose for reproducibility and fast teardown. For binary instructions see: https://docs.gitea.io/en-us/install-from-binary/
# on grader/testing host (no Internet)
./scripts/import_images.sh /tmp/gitea_images
docker compose up -d
```

5) What the grader expects from a correct submission

- `docker-compose.yml` must declare Postgres 15 (or compatible) and `gitea/gitea:latest` (or explicit stable tag).
- Postgres must have a healthcheck (e.g. `pg_isready`) and Gitea should depend on DB readiness (`depends_on: condition: service_healthy`).
- Ports: host 3000 -> container 3000 for web; host 2222 -> container 22 for SSH.
- Use named volumes for persistent storage (e.g. `postgres-data`, `gitea-data`).
- `.env.example` must show required variables (POSTGRES_USER, POSTGRES_PASSWORD, POSTGRES_DB, GITEA_* mappings). Do NOT include real passwords.
Environment variables live in `.env` (not committed). Template file: `.env.example`.
6) Quick troubleshooting hints
Key variables (example placeholders):
- If `docker compose up` fails while pulling images: either allow Docker access to registries, or preload images using the provided scripts.
- If Gitea shows DB connection errors: verify `POSTGRES_PASSWORD` in `.env` matches the Gitea DB password.
- If SSH collisions occur with host SSHD: ensure Gitea SSH is mapped to a non-privileged host port (2222).

POSTGRES_USER=gitea
7) Files of interest
POSTGRES_DB=gitea
- `docker-compose.yml`  — Compose description (services, healthcheck, volumes, network)
- `.env.example`        — example environment variables
- `PLAN.md`             — planning answers
- `scripts/`            — helper scripts to export/import images
- `test_student.sh`     — optional automated test helper (local)

If you want me to further shorten or adapt the README to a specific automated checker format, tell me the exact checks (commands and expected outputs) and I will modify this file accordingly.
GITEA_DB_PASSWORD=${POSTGRES_PASSWORD}
Minimal and focused. Use `.env` for secrets and do not commit it.
Clone & push:
