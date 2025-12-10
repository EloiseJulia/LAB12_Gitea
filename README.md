# LAB12 Gitea Deployment

**Student:** Charles  
**Student ID:** 2023900902

## Overview
Docker Compose deployment of Gitea with PostgreSQL, persistent volumes, and custom SSH/web ports. Demonstrates infrastructure-as-code for a multi-container service.

## Architecture
- **Services**
  1) `gitea-app`: Gitea web & git server  
  2) `gitea-db`: PostgreSQL backend
- **Networking**
  - Network: `gitea-net` (bridge)
  - Web: host `3000` -> container `3000`
  - SSH: host `2222` -> container `22` (avoids host SSH conflict)
- **Persistence**
  - `postgres-data` (DB)
  - `gitea-data` (repos & config)

## Setup
1) Clone
```bash
git clone https://gitee.com/professor_baptiste/lab12_-gitea.git
cd lab12_-gitea
```
2) Environment
```bash
cp .env.example .env   # .env is git-ignored; fill in secrets
```
3) Start
```bash
docker compose up -d
```

## Initial Configuration
1) Open `http://localhost:3000`  
2) Click **Install Gitea** (DB settings come from env)  
3) Create first admin user (`admin`)

## SSH Access
```bash
ssh-keygen -t ed25519
# add ~/.ssh/id_ed25519.pub to Gitea: Settings -> SSH / GPG Keys
```

## Clone Examples
- HTTP: `git clone http://localhost:3000/admin/test-repo.git`
- SSH:  `git clone ssh://git@localhost:2222/admin/test-repo.git`

## Connectivity Check
```bash
curl -I http://localhost:3000
ssh -T git@localhost -p 2222
```

## Known Fix
If container crash-looped on SSH port conflict: set `GITEA__server__START_SSH_SERVER=false` in `docker-compose.yml` to use the existing SSH server inside the container.