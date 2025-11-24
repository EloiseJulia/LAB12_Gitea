# Gitea Deployment

**Student:** Baron  
**Student ID:** 2023905332  
**Date:** 2025-11-24  

---

## Project Description

This project deploys a self‑hosted **Gitea** instance using **Docker Compose** with a **PostgreSQL 15** backend.  
The deployment provides a lightweight Git hosting platform similar to GitHub/GitLab, including a web UI, SSH access, persistent data storage, and an isolated Docker environment.  
The goal of the project is to demonstrate multi‑service orchestration, environment variable management, volumes for data persistence, and secure Git operations.

---

## Architecture

### Services
- **PostgreSQL (db)**  
  Stores Gitea metadata including users, issues, repository info.
- **Gitea (gitea)**  
  Provides Git hosting, web UI, SSH server, and repository management.

### Ports
- **3000 → 3000** — Gitea Web UI  
- **2222 → 22** — SSH access for Git operations  

### Volumes
- `postgres_data` → `/var/lib/postgresql/data` (database persistence)  
- `gitea_data` → `/data` (repositories, configs, avatars, attachments)

### Network
- Custom Docker bridge network: `gitea-net`

---

## Deployment Instructions

### Prerequisites
- Docker installed  
- Docker Compose installed  
- Git installed  
- A Linux user with permission to run Docker  
- SSH client tools installed  

---

### Step 1: Clone and Setup

```bash
git clone https://gitee.com/professor_baptiste/lab12-exercise2-gitea.git
cd lab12-exercise2-gitea
git checkout your_student_id_branch
```

---

### Step 2: Configuration

```bash
cp .env.example .env
nano .env
```

Modify:
- `POSTGRES_PASSWORD`
- `GITEA_DB_PASSWORD`  
  (must match PostgreSQL password)
- `GITEA_SSH_PORT=2222`
- `TZ=Asia/Shanghai`

---

### Step 3: Deploy

```bash
docker compose up -d
docker compose ps
```

Expected:
- `gitea-db` → Up (healthy)  
- `gitea-app` → Up  

---

### Step 4: Initial Setup (Web UI)

1. Open browser:  
   `http://localhost:3000`
2. Fill in:
   - **Database Type:** PostgreSQL  
   - **Host:** `db:5432`  
   - **DB Name:** `gitea`  
   - **DB User:** `gitea`  
   - **DB Password:** (from `.env`)
3. Server Settings:
   - **SSH Port:** 2222  
   - **HTTP Port:** 3000  
   - **Root URL:** `http://localhost:3000/`
4. Create admin account.
5. Complete installation.

---

### Step 5: SSH Configuration

#### Generate key
```bash
ssh-keygen -t ed25519 -C "gitea"
```

#### Display key
```bash
cat ~/.ssh/id_ed25519.pub
```

Paste this into:  
**Settings → SSH Keys → Add Key**

#### Test SSH
```bash
ssh -T git@localhost -p 2222
```

---

## Testing

### Test Web Access
```bash
curl -I http://localhost:3000
```
Expected: `HTTP/1.1 200 OK` or `302 Found`

---

### Test SSH Port
```bash
nc -zv localhost 2222
```
Expected: `Connection to localhost port 2222 [tcp/*] succeeded!`

---

### Test SSH Access
```bash
ssh -T git@localhost -p 2222
```
Expected:
```
You've successfully authenticated...
```

---

### Test Repository Creation via Web UI
1. Log into `http://localhost:3000` with the admin account.
2. Click **+ → New Repository**.
3. Name it `test`, keep it public, and click **Create Repository**.
4. The page should show the repository details and an empty default branch.

Document the repository URL (e.g., `http://localhost:3000/<user>/test`) to confirm success.

---

### Test Git Operations (Clone, commit, push)

```bash
git clone ssh://git@localhost:2222/username/test.git
cd test
echo "hello" > hello.txt
git add hello.txt
git commit -m "Test commit"
git push
```
Expected: `Enumerating objects...` followed by `To ssh://git@localhost:2222/...  * [new branch] main -> main`.

---

### Test Data Persistence
```bash
docker compose down
docker compose up -d
sleep 30
curl -I http://localhost:3000
```
- Ensure the previously created `test` repository is still listed in the Gitea UI.
- Optionally re-clone or `git fetch` to verify the history remains intact.

---

### Check Volumes
```bash
docker volume ls | grep gitea
docker system df -v | grep gitea
```
Expected to see both `lab12_-gitea_gitea_data` and `lab12_-gitea_postgres_data` listed with non-zero REF counts/sizes, proving data persistence is volume-backed.

---

## Troubleshooting

### Problem 1: Gitea container keeps restarting

**Symptom:** Container status = *Restarting*  
**Cause:** SSH port conflict (`:22` already in use in container)  
**Solution:**  
Set in `docker-compose.yml`:

```
GITEA__server__START_SSH_SERVER=false
```

---

### Problem 2: Web UI not accessible

**Symptom:** `ERR_CONNECTION_REFUSED`  
**Cause:** Gitea not listening on port 3000  
**Solution:**  
Check:

```bash
docker compose ps
docker compose logs gitea
```

Fix `.env` or port mapping.

### Problem 3: Database health check stays unhealthy

**Symptom:** `docker compose ps` shows `gitea-db` with `State` = `running (unhealthy)` and Gitea never leaves the “starting” phase.  
**Cause:** `pg_isready` command inside the health check fails because `POSTGRES_DB`, `POSTGRES_USER`, or `POSTGRES_PASSWORD` in `.env` do not match what Gitea uses (`GITEA_DB_*` variables).  
**Solution:**  
1. Inspect logs to confirm the authentication failure:
   ```bash
   docker compose logs db | tail -20
   ```
2. Ensure `.env` defines matching credentials for PostgreSQL and Gitea (use the same values for both sets of variables).  
3. Recreate containers after fixing the environment file:
   ```bash
   docker compose down
   docker compose up -d
   ```
   The database should report `healthy` and Gitea will finish booting.

---

## Security Considerations

- `.env` is excluded via `.gitignore` to avoid leaking secrets.
- PostgreSQL is not exposed to the host machine.
- SSH key authentication is used instead of passwords.
- Gitea runs as a non‑root user (UID/GID 1000).
- Strong passwords recommended for both DB and admin account.

---

## What I Learned

​ Through this project, I learned how to orchestrate multiple services using Docker Compose and how to use environment variables to securely configure sensitive components such as databases. I gained a deeper understanding of Docker networking, ensuring that services communicate correctly using service names instead of IP addresses.

​	I also learned how persistence works in containerized environments through the use of volumes. This ensures that data survives container restarts, which is critical for hosting Git repositories. Furthermore, I practiced debugging container failures using `docker compose logs` and health checks, which are valuable real‑world skills for maintaining production systems.

​	Finally, I strengthened my knowledge of Git operations over SSH, understanding how public key authentication integrates with Gitea. This exercise demonstrated the complete lifecycle of deploying, configuring, testing, and securing a real service—skills essential for DevOps and system administration work.

