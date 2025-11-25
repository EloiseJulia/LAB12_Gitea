# Lab 12 Exercise 2: Gitea Deployment

**Student:** Joker  
**Student ID:** 2023905496  
**Date:** 2025-11-25

## Project Description

This project deploys a self-hosted Git service using **Gitea** and **PostgreSQL**. It demonstrates orchestrating multi-container applications via Docker Compose, persisting state with named volumes, and handling network exposure for both HTTP and SSH traffic (including a non-standard SSH port).

## Architecture

- **Services**
  - `gitea`: Web UI and Git SSH service using `gitea/gitea:latest`.
  - `db`: PostgreSQL database backend using `postgres:15-alpine`.
- **Networking**
  - Custom bridge network `gitea_net` with Docker DNS so Gitea reaches PostgreSQL via hostname `db`.
- **Port Mapping**
  - Web UI → `3000:3000`
  - SSH → `2222:22` (host 22 reserved for macOS SSH).
- **Volumes**
  - `gitea_data` mounted at `/data` for repositories/config.
  - `postgres_data` mounted at `/var/lib/postgresql/data` for metadata and WAL.

## Deployment Instructions

### Prerequisites

- Docker & Docker Compose
- Git command-line client

### Step 1: Clone and Setup

```bash
git clone <repository_url>
cd <repository_directory>
git checkout 2023905496
```

### Step 2: Configuration

```bash
cp .env.example .env
# Edit .env to set secure values (POSTGRES_PASSWORD, GITEA_DB_PASSWORD, etc.)
```

### Step 3: Deploy

```bash
docker compose up -d
```

### Step 4: Initial Setup

1. Visit `http://localhost:3000`.
2. Database settings auto-populate from environment variables.
3. Scroll down, optionally set admin credentials, and click **Install Gitea**.
4. Register the first user (admin) if not auto-created.

### Step 5: SSH Configuration

```bash
ssh-keygen -t ed25519 -C "gitea-lab"
cat ~/.ssh/id_ed25519.pub
```

1. Go to Gitea → avatar → **Settings** → **SSH / GPG Keys**.
2. Click **Add Key**, paste the public key, and save.

## Testing

### Test Web Access

Web UI reachable at `http://localhost:3000` after installation (verified manually in browser).

### Test SSH Clone

```bash
(base) huigu@liuguanyideMacBook-Air /tmp % git clone ssh://git@localhost:2222/Joker/lab12-test.git
Cloning into 'lab12-test'...
The authenticity of host '[localhost]:2222 ([::1]:2222)' can't be established.
ED25519 key fingerprint is SHA256:c0KEBJapr6nCZyOLVSz2JDOE5oOU7fxNrbZEthNI1gM.
This key is not known by any other names.
Are you sure you want to continue connecting (yes/no/[fingerprint])? yes
Warning: Permanently added '[localhost]:2222' (ED25519) to the list of known hosts.
warning: You appear to have cloned an empty repository.
```

### Test SSH Push

```bash
(base) huigu@liuguanyideMacBook-Air lab12-test % git push origin main
Enumerating objects: 3, done.
Counting objects: 100% (3/3), done.
Writing objects: 100% (3/3), 243 bytes | 243.00 KiB/s, done.
Total 3 (delta 0), reused 0 (delta 0), pack-reused 0 (from 0)
remote: . Processing 1 references
remote: Processed 1 references in total
To ssh://localhost:2222/Joker/lab12-test.git
 * [new branch]      main -> main
```

## Troubleshooting

### Problem 1: SSH "Connection Refused"

- **Symptom:** `ssh: connect to host localhost port 2222: Connection refused` during `git push`.
- **Cause:** Containers stopped via `docker compose down`, so Gitea SSH server unavailable.
- **Solution:** Restart stack with `docker compose up -d` and wait for healthchecks.

### Problem 2: Port Conflict on Startup

- **Symptom:** Docker error indicating host port 3000 already in use.
- **Cause:** A local Node.js app still bound to port 3000.
- **Solution:** Release port using `lsof -i :3000` to find/kill the process, or adjust mapping to `3001:3000`.

### Problem 3: Database Connection Latency

- **Symptom:** Gitea immediately crashes complaining the database is unreachable.
- **Cause:** PostgreSQL requires extra time to initialize; Gitea started too soon.
- **Solution:** Added `pg_isready` healthcheck to `db` and `depends_on: condition: service_healthy` for `gitea`.

## What I Learned

**Multi-Container Orchestration:** Managing two interdependent services forced me to master Docker Compose healthchecks and dependency ordering. Without them, Gitea’s startup would repeatedly fail because the database was not ready.

**Networking and SSH Port Forwarding:** Mapping container port 22 to host 2222 clarified how host and container ports differ. Updating Git SSH URLs to include the mapped port made the workflow seamless while avoiding conflicts with macOS SSH.

**Security and Configuration Management:** Keeping secrets in `.env` (ignored by Git) instead of hardcoding them mirrors real production practices. Centralizing credentials ensures PostgreSQL and Gitea always share consistent passwords.

---

### ✅ 最终提交 Checklist

- [ ] **目录结构**：`docker-compose.yml`, `.env.example`, `.gitignore`, `README.md`, `PLAN.md` 位于分支根目录。
- [ ] **敏感信息**：`.env` 未被提交（通过 `.gitignore` 排除）。
- [ ] **文件齐全**：`docker-compose.yml` 包含 healthcheck 与端口映射；`README.md` 为此文档；`PLAN.md` 已填写；`.env.example` 只有变量名。
- [ ] **正确分支**：当前分支为 `2023905496`。
- [ ] **功能验证**：`git clone` / `git push` 日志均成功并记录在本 README。
