# Lab12 - Self-Hosted Gitea

**Student:** Michael Yu  
**Student ID:** 2023902046  
**Date:** 2025-11-24

---

## Overview

This repository contains my final deliverable for Lab 12 Exercise 2. The stack deploys the official rootless Gitea image plus PostgreSQL 15 on a custom Docker network with persistent volumes. Ports `3000` (HTTP) and `2222` (SSH) are exposed on the host, while PostgreSQL stays private inside the Compose network.

---

## Architecture

| Component | Image | Purpose | Notes |
| --------- | ----- | ------- | ----- |
| PostgreSQL | `postgres:15-alpine` | Stores users/repos metadata | Healthchecked with `pg_isready`, data persisted in `postgres-data` |
| Gitea | `gitea/gitea:1.22-rootless` | Web UI + SSH Git server | Runs as UID/GID 1000, depends_on DB health |
| Network | `gitea-net` | Service discovery | Gitea reaches DB via hostname `db` |
| Volumes | `postgres-data`, `gitea-data` | Persistence | Keeps database files and Git repositories across restarts |

---

## Deployment Guide

### Prerequisites

- Docker Desktop (or Docker Engine + Compose v2)
- Git, curl, nc, OpenSSH client
- 4 GB RAM and stable internet

### Steps

```bash
git clone https://gitee.com/professor_baptiste/lab12_-gitea.git
cd lab12_-gitea
git checkout 2023902046

cp env.example env
nano env          # replace secrets + tweak ports if needed

docker compose config
docker compose up -d
docker compose ps
```

Open `http://localhost:3000`, finish the Gitea onboarding wizard (site title, admin account, SMTP optional). Add your SSH public key under **Settings → SSH / GPG Keys**.

---

## SSH + Git Workflow

```bash
ssh-keygen -t ed25519 -C "you@example.com"
ssh -T git@localhost -p 2222

git clone ssh://git@localhost:2222/<username>/hello-gitea.git
cd hello-gitea
echo "# hello" > README.md
git add README.md
git commit -m "hello"
git push origin main
```

---

## Validation Checklist

- `curl -I http://localhost:3000` → HTTP 200/302  
- `nc -zv localhost 2222` → connection succeeded  
- `docker compose down && docker compose up -d` → repos persist  
- `docker volume ls | grep gitea` → both named volumes exist  
- `ssh -T git@localhost -p 2222` → welcome banner from Gitea

---

## Troubleshooting Notes

1. **`pg_isready` failed** because PostgreSQL port changed to 5433. Fix: add `-p ${POSTGRES_PORT}` in the healthcheck and in `GITEA_DB_HOST`.
2. **YAML indentation error** in `depends_on`. Fix: reformat with two-space indentation and validate using `docker compose config`.
3. **SSH auth failure**. Fix: add personal public key to Gitea UI and force `ssh -T git@localhost -p 2222`.

---

## Security Considerations

- `.env` excluded from Git to avoid leaking credentials
- Gitea rootless image with UID/GID 1000 reduces attack surface
- Database port stays internal; only HTTP/SSH exposed
- Timezone files mounted read-only for accurate audit timestamps

---

## Reflection

- Learned how healthchecks and `depends_on` conditions drastically improve startup reliability for multi-container apps.
- Practiced SSH passthrough concepts (host 2222 → container 22) and documented the exact clone URL to avoid student confusion.
- Reinforced the value of documentation-first workflows: PLAN.md + README act as living runbooks for both deployment and grading.

---

## Cleanup

```bash
docker compose down
docker compose down -v   # remove data as well
```

Feel free to follow this README to reproduce the deployment on a clean workstation. Happy hacking! 🚀
