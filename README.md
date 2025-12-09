
# Gitea Deployment

**Student:** tom
**Student ID:** 2023901699
**Date:** 2025-11-26

## Project Overview

This project demonstrates deploying a self-hosted Gitea instance using Docker Compose. Gitea is a lightweight Git hosting solution with a web UI, SSH support, and repository management. The deployment uses PostgreSQL for metadata storage and configures persistent volumes to keep data across restarts.

## Architecture

- Services:
   - Gitea (web interface and Git server)
   - PostgreSQL (database backend)
- Ports:
   - Gitea web UI: host 3000 → container 3000
   - Gitea SSH: host 2222 → container 22
- Volumes:
   - `gitea-data`: repository data and configuration
   - `postgres-data`: database files
- Network:
   - Custom Docker network `gitea-network` for inter-service communication

## Prerequisites

- Docker and Docker Compose installed on the host
- Basic familiarity with Docker and SSH

## Quick Start

1. Open a terminal and change to the project directory:

```bash
cd ~/桌面/lab12-2/lab12_-gitea
```

2. Copy the example environment file and edit it:

```bash
cp .env.example .env
nano .env
```

3. Start the services in the background:

```bash
docker compose up -d
```

4. Follow the logs if needed:

```bash
docker compose logs -f
```

5. Open the web UI at http://localhost:3000 and complete the initial setup (database, admin account).

## SSH Setup and Testing

1. Generate an SSH key for use with Gitea (if you don't already have one):

```bash
ssh-keygen -t rsa -b 4096 -C "your_email@example.com" -f ~/.ssh/id_rsa_gitea
```

2. Add the public key (`~/.ssh/id_rsa_gitea.pub`) to your Gitea user account.

3. Test SSH access to the Gitea server:

```bash
ssh -T git@localhost -p 2222
```

4. Create a new repository via the web UI, then clone and push over SSH:

```bash
git clone ssh://git@localhost:2222/yourusername/yourrepo.git
cd yourrepo
echo "# Test" >> README.md
git add README.md
git commit -m "Test push"
git push
```

## Useful Tests

- Test web access:

```bash
curl -I http://localhost:3000
```

Expected: HTTP 200 or 302

- Test SSH port is open:

```bash
nc -zv localhost 2222
```

Expected: connection succeeded

## Troubleshooting

- Gitea cannot connect to the database
   - Symptom: database connection errors in logs
   - Cause: PostgreSQL not ready or misconfigured
   - Fix: ensure the PostgreSQL container is healthy and environment variables in `.env` match the database settings

- SSH authentication fails
   - Symptom: Permission denied when pushing
   - Cause: wrong SSH key or wrong port
   - Fix: confirm the public key is added to your Gitea account and use port 2222 for SSH

- Data is not persistent after restart
   - Symptom: repositories or settings lost after container restart
   - Cause: volumes not mounted
   - Fix: ensure `gitea-data` and `postgres-data` volumes are defined and mounted in `docker-compose.yml`

## Security Notes

- Use strong passwords for Gitea and the PostgreSQL user
- Restrict PostgreSQL access to the internal Docker network only
- Use a non-standard SSH port (we use 2222 here) to avoid accidental conflicts

## Notes and Lessons Learned

1. Docker networking and Compose are convenient for multi-service deployments.
2. Environment files (`.env`) make it easy to manage configuration and secrets for local development.
3. Deploying Gitea teaches how to configure Git hosting, SSH access, and persistent storage for services.

---

If you want, I can also update `README.en.md` or add a short CONTRIBUTING or RUNNING section with example commands for Windows users.
