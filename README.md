
# Gitea Deployment

**Student:** Zora
**Student ID:** 2023901703
**Date:** 2025-11-27

---

## Project Description

This project deploys **Gitea** with a **PostgreSQL** backend using Docker Compose.  
It demonstrates a containerized Git server with web UI, SSH access, and persistent storage.

---

## Architecture

- **Services**:
  - `gitea-app`: Gitea web and SSH server
  - `gitea-postgres`: PostgreSQL database
- **Ports**:
  - Web UI: `3000`
  - SSH: `2222`
- **Volumes**:
  - `lab12-work_gitea-data`: stores Gitea data (repositories, attachments, config)
  - `lab12-work_postgres-data`: stores PostgreSQL database data

---

## Step 1: Clone Repository and Setup Environment

```bash
# Clone the repository
git clone <your-repo-url> ~/lab12-work
cd ~/lab12-work

# Copy .env template and edit it
cp .env.example .env
nano .env  # Fill in database credentials and Gitea settings
````

* Set **POSTGRES_USER**, **POSTGRES_PASSWORD**, **POSTGRES_DB**
* Set **GITEA_DB_TYPE**, **GITEA_DB_HOST**, **GITEA_DB_NAME**, **GITEA_DB_USER**, **GITEA_DB_PASSWORD**
* Set **GITEA_ROOT_URL** and **GITEA_APP_NAME**

---

## Step 2: Deploy Containers

```bash
docker compose up -d
```

* Wait for containers to start
* Check container status:

```bash
docker compose ps
```

---

## Step 3: Initial Setup (Web UI)

1. Open browser: `http://localhost:3000`
2. Fill in installation form:

   * **Database:** PostgreSQL (host: `db:5432`, user/password/db as in `.env`)
   * **Site Title:** My Gitea Server
   * **Admin Account:** Name: zora  Password:gitea
3. Complete installation

---

## Step 4: SSH Configuration

### 4.1 Generate SSH Key (if not existing)

```bash
ssh-keygen -t ed25519 -C "your_email@example.com"
eval "$(ssh-agent -s)"
ssh-add ~/.ssh/id_ed25519
```

### 4.2 Add SSH Public Key to Gitea

```bash
cat ~/.ssh/id_ed25519.pub
```

* Paste in **Gitea → User Settings → SSH Keys**

### 4.3 Test SSH Connection

```bash
ssh -T git@localhost -p 2222
# Expected: "Hi there, <username>! You've successfully authenticated..."
```

---

## Step 5: Git Operations via SSH

1. Create a repository in Gitea web UI (e.g., `test-repo`)
2. Clone via SSH:

```bash
git clone ssh://git@localhost:2222/<username>/test-repo.git
cd test-repo
echo "Test content" > file.txt
git add file.txt
git commit -m "Test commit"
git push origin main
```

---

## Step 6: Testing

### Test 1: Web UI accessibility

```bash
curl -I http://localhost:3000
# Expected HTTP status: 200 or 302
```

### Test 2: SSH port accessibility

```bash
nc -zv localhost 2222
# Expected: Connection succeeded
```

### Test 3: Data persistence

```bash
docker compose down -v
docker compose up -d
curl -I http://localhost:3000
# Repository and data should still exist
```

### Test 4: Check volumes

```bash
docker volume ls | grep gitea
docker system df -v | grep gitea
```

---

## Step 7: Troubleshooting

### Problem 1: Cannot connect via SSH

**Symptom:** `ssh: connect to host localhost port 2222: Connection refused`
**Cause:** SSH port not mapped or container not restarted after changing `docker-compose.yml`
**Solution:** Uncomment `- "2222:22"` in docker-compose, then run:

```bash
docker compose down
docker compose up -d
```

---

## Security Considerations

* `.env` file is in `.gitignore` to prevent leaking passwords
* Use strong passwords for DB and admin account
* Limit SSH key usage to authorized users

---

## What I Learned

During this Gitea deployment exercise, I gained the following key insights:

1. **Environment & Configuration Management**  
   I learned how to properly use a `.env` file to configure environment variables for Docker containers, and understood how these variables directly impact service startup and database connections.

2. **SSH Setup & Port Mapping**  
   I gained experience setting up SSH access to a containerized Gitea instance, including generating SSH keys, adding the public key to the web UI, and configuring port mapping correctly to avoid connection issues.

3. **Docker Volumes & Data Persistence**  
   I learned how to use Docker volumes to ensure that repository data persists across container restarts, which is essential for maintaining project continuity.

4. **Troubleshooting & Debugging Skills**  
   I improved my ability to debug issues by analyzing container logs, checking service health, testing network connectivity, and verifying Git operations to identify and resolve problems effectively.

---
