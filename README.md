
# Gitea Deployment
```
**Student:** Ray  
**Student ID:** 2023900901  
**Date:** 2025-11-24
```
## Project Description
```
This project deploys a self-hosted Git server using Gitea and PostgreSQL via Docker Compose. Gitea is an open-source alternative to GitHub/Gitee that provides web-based repository management, user accounts, and SSH-based Git operations. The deployment demonstrates core DevOps skills including container orchestration, persistent storage, secure networking, and infrastructure documentation.
```
## Architecture
```
The setup consists of two services: `gitea` (application) and `db` (PostgreSQL database). Gitea uses the official `gitea/gitea:latest` image with built-in SSH server; PostgreSQL uses `postgres:15-alpine`. Ports are mapped as follows: host `3000` → container `3000` (web UI), host `2222` → container `22` (SSH Git). PostgreSQL is only accessible internally via Docker network (`db:5432`). Two named volumes persist data: `gitea_data` stores repositories and configs (`/data`), and `postgres_data` stores database files (`/var/lib/postgresql/data`). Both services run on a custom bridge network `gitea-net`.
```
## Deployment Instructions

### Prerequisites
```
- Docker Engine (v20.10+) and Docker Compose V2 installed
- Git CLI
- Basic SSH knowledge
```

### Step 1: Clone and Setup

```bash
git clone https://gitee.com/professor_baptiste/lab12-exercise2-gitea.git
cd lab12-exercise2-gitea
git checkout 2023123456
```

### Step 2: Configuration

```bash
cp .env.example .env
nano .env
```

Set matching credentials in `.env`:
```env
POSTGRES_PASSWORD=my_secure_password_123
GITEA_DB_PASSWORD=my_secure_password_123
```

### Step 3: Deploy

```bash
docker compose up -d
```

Wait ~30 seconds for services to initialize.

### Step 4: Initial Setup

1. Open `http://localhost:3000` in a web browser  
2. On the installation page:
   - Database Type: `PostgreSQL`
   - Host: `db:5432`
   - User / Password / Database Name: values from `.env` (auto-filled)
   - Application URL: `http://localhost:3000/`
3. Set a site title and create an admin account  
4. Click **Install Gitea**

### Step 5: SSH Configuration

1. Generate an SSH key pair (if you don’t have one):
   ```bash
   ssh-keygen -t ed25519 -C "your_email@example.com"
   ```
2. Display and copy your public key:
   ```bash
   cat ~/.ssh/id_ed25519.pub
   ```
3. In Gitea Web UI:
   - Go to **Settings** → **SSH / GPG Keys** → **Add Key**
   - Paste the entire public key and click **Add Key**
4. Test SSH authentication:
   ```bash
   ssh -T git@localhost -p 2222
   ```

## Testing

### Test Web Access

```bash
curl -s http://localhost:3000 | head -n 3
```
Expected output includes HTML with `<title>Gitea: Git with a cup of tea</title>`.

### Test SSH Access

```bash
ssh -T git@localhost -p 2222
```
Expected output:  
`Hi there, ray! You've successfully authenticated...`

### Test Git Operations

```bash
git clone ssh://git@localhost:2222/ray/test-repo.git
cd test-repo
echo "# Test Repository" > README.md
git add README.md
git commit -m "Initial commit"
git push origin main
```
Expected: Push succeeds without password prompt.

## Troubleshooting

### Problem 1: `git@localhost: Permission denied (publickey)`

**Symptom:**  
`Permission denied (publickey)` when running `ssh -T git@localhost -p 2222`.

**Cause:**  
The public key was not added through the Gitea Web UI. Gitea wraps each key in a `command="..."` directive for authentication, so manual edits to `authorized_keys` are not sufficient.

**Solution:**  
Logged into Gitea, navigated to **Settings → SSH Keys**, and pasted the public key from `~/.ssh/id_ed25519.pub`.

### Problem 2: Container name conflict on `docker compose up`

**Symptom:**  
`Error response from daemon: Conflict. The container name "/gitea-db" is already in use...`

**Cause:**  
Previous containers were not fully removed after a failed `docker compose down`, leaving containers with fixed names.

**Solution:**  
Ran `docker compose down` to cleanly remove all resources, then re-ran `docker compose up -d`.

### Problem 3: Empty environment variables in Compose

**Symptom:**  
Warnings like `The "POSTGRES_USER" variable is not set. Defaulting to a blank string`.

**Cause:**  
Forgot to create `.env` from `.env.example`. Docker Compose could not resolve `${VAR}` placeholders.

**Solution:**  
Created `.env` using `cp .env.example .env` and filled in all required values.

## Security Considerations

- Secrets (database passwords) stored in `.env` and excluded from Git via `.gitignore`
- Gitea runs as non-root user (UID/GID 1000) to reduce privilege escalation risk
- PostgreSQL is isolated within Docker network and not exposed to host
- SSH key authentication enforces cryptographic identity verification with no password transmission
- Strong, randomly generated passwords used for database credentials

## What I Learned

This lab provided deep, hands-on experience with production-grade container orchestration. I learned how to design a resilient multi-service architecture using Docker Compose, including proper dependency management with `healthcheck` and `depends_on`, data persistence with named volumes, and secure inter-container communication via custom networks. Most importantly, I understood why services must use Docker service names (e.g., `db`) instead of `localhost`—a fundamental concept in microservices that ensures reliable communication in dynamic environments.

I gained valuable insight into how modern Git platforms implement SSH authentication. Unlike traditional SSH, Gitea dynamically generates `authorized_keys` entries with `command="gitea serv..."` wrappers that delegate authentication to its internal system. This explains why keys must be added through the Web UI: Gitea reads them into its database and regenerates the `authorized_keys` file with the correct command bindings. This mechanism enables secure, user-specific Git operations over a single `git` system account while preventing shell access.

Finally, I significantly improved my systematic debugging approach. By leveraging `docker compose config` for syntax validation, `docker compose logs` for runtime diagnostics, and incremental testing (ports → web → SSH → Git), I was able to isolate and resolve issues efficiently. This structured methodology is essential for real-world DevOps work, where infrastructure failures can have significant operational impact. I now feel confident deploying and managing any containerized application from official images—a core competency in modern infrastructure engineering.
```