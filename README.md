# Gitea Deployment Project

**Student:** Leo
**Student ID:** 2023905932 **Date:** 2025-11-28

## Project Description
This project demonstrates the deployment of a self-hosted Git service (Gitea) using Docker Compose. The setup includes a PostgreSQL database backend, secure environment configuration, and custom port mappings to support both HTTP and SSH Git operations.

## Architecture
- **Application:** Gitea (Latest)
- **Database:** PostgreSQL 15 Alpine
- **Network:** Isolated bridge network (`gitea-net`)
- **Port Strategy:**
  - Web UI: Host `:3000` -> Container `:3000`
  - SSH: Host `:2222` -> Container `:22` (Mapped to avoid conflict with host SSH)

## Deployment Instructions

### Prerequisites
- Docker & Docker Compose installed
- Git installed on host

### Step 1: Clone and Preparation
```bash
# Clone the repository and checkout student branch
git checkout 2023905932
```

### Step 2: Configuration
Create the environment file from the template:

```bash
cp .env.example .env
nano .env
# Updated POSTGRES_PASSWORD and GITEA__database__PASSWD with strong passwords.
```

### Step 3: Deplpy Services
```bash
docker compose up -d
# Wait for "healthy" status on database
docker compose ps
```

### Step 4: Initial Setup
1.Accessed http://localhost:3000.

2.Verified database settings (Auto-filled from .env).

3.Completed installation and created admin user.

### Step 5: SSH Configuration
1.Generated SSH key: `ssh-keygen -t ed25519`

2.Added public key to Gitea Settings.

3.Verified connection: `ssh -T git@localhost -p 2222`

## Testing

### 1.Web Access Test
```bash
curl -I http://localhost:3000
# Result: HTTP/1.1 200 OK
```

### 2.SSH Access Test
```bash
ssh -T git@localhost -p 2222
# Result: Hi there, wolfsbane! You've successfully authenticated...
```

### 3.Git Operations Test
```bash
# Successfully cloned via SSH port 2222
git clone ssh://git@localhost:2222/wolfsbane/test.git
cd test
echo "Deployment Success" > README.md
git add .
git commit -m "Test commit"
git push
```

## Troubleshooting
### Issue 1: Database Configuration Mismatch
**Symptom**: During installation, the database connection failed, or the installer showed the wrong username (`gitea_user` instead of `test`) despite me updating the `.env` file. **Cause**: I modified the `.env` file after the containers had already been created once. Docker volumes (`postgres_data`) persisted the old database initialization data (with the old user/password). **Solution**: I had to completely wipe the containers and the volumes to force a re-initialization:
```bash
docker compose down -v  # The -v flag was critical here
docker compose up -d
```

### Issue 2: SSH Port Confusion
**Symptom**: Running `git clone git@localhost...` failed with "Connection refused". **Cause**: I forgot that the container's SSH port (22) is mapped to port 2222 on the host. **Solution**: Used the correct URL format specifying the port: `ssh://git@localhost:2222/...`

## Security Considerations
**Secrets**: Passwords are stored in `.env` which is added to `.gitignore.`

**User Permissions**: Gitea container runs as non-root user (UID 1000).

**Network**: Database port 5432 is not exposed to the outside world, only to the internal Docker network.

## What I Learned
Through this exercise, I learned the importance of **Docker Volumes**. Simply restarting a container doesn't reset the database data; `docker compose down -v` is necessary when changing initial database credentials. I also gained a better understanding of port mapping, specifically how to handle SSH traffic on a custom port (2222) to coexist with the host system's SSH service.
