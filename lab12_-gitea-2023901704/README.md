# Gitea Deployment Project
**Student:** Jim
**Student ID:** 2023901704
**Date:** 2025-11-30

## Project Description
This project demonstrates the deployment of a self-hosted Git service (Gitea) paired with a PostgreSQL database using Docker Compose. The setup simulates a production-like environment with strict security practices (non-root users, secrets management) and custom networking.

## Architecture
- **Services**:
  - `gitea`: The web application and Git server (Port 3000 for Web, 2222 for SSH).
  - `db`: PostgreSQL 15 database (Internal network only, not exposed to host).
- **Networking**: A custom bridge network `gitea-network` allows secure communication between containers using internal DNS names.
- **Persistence**: Two named volumes (`gitea_data` and `postgres_data`) ensure data survives container restarts.

## Deployment Instructions

### Prerequisites
- Docker and Docker Compose installed.
- Valid SSH keys generated on the host machine.

### Step 1: Configuration
1. Clone the project files.
2. Create `.env` from the template by running: `cp .env.example .env`
3. Edit `.env` to set strong passwords for `POSTGRES_PASSWORD` and `GITEA__database__PASSWD`.

### Step 2: Deploy
Start the services in detached mode:
```bash
docker-compose up -d
```

### Step 3: Initialization
1. Visit `http://localhost:3000`.
2. Configure the SSH Server Port to **2222**.
3. Create the administrator account (`gitea_admin`).

### Step 4: SSH Setup
1. Copy the public key from the host (`~/.ssh/id_ed25519.pub`).
2. Add it to Gitea Settings -> SSH / GPG Keys.
3. Verify connection: `ssh -T -p 2222 git@localhost`

## Testing Results

### 1. Web Access
Command: `curl -I http://localhost:3000`
Result: Server responds (initially 405 on HEAD requests, but 200/302 on GET).

### 2. SSH Access
Command: `ssh -T -p 2222 git@localhost`
Result: "Hi there, gitea_admin! You've successfully authenticated..."

### 3. Git Operations
Successfully performed the full Git lifecycle:
- Created `test-repo` via Web UI.
- Cloned via SSH: `git clone ssh://git@localhost:2222/gitea_admin/test-repo.git`
- Pushed changes: `git push origin main`

## Troubleshooting

### Issue 1: Curl 405 Method Not Allowed
**Symptom**: When running `curl -I http://localhost:3000`, the server returned HTTP 405.
**Cause**: The Gitea install page does not support the HEAD method used by `curl -I`.
**Solution**: Verified the server was actually running by checking the logs and noticing the `Set-Cookie` header in the response, then proceeded to access it via browser (GET request), which worked perfectly.

### Issue 2: SSH Key Management
**Symptom**: Uncertainty about overwriting existing SSH keys during generation.
**Cause**: I already had an SSH key for other services (linked to my QQ email) and was worried running `ssh-keygen` again would break them.
**Solution**: Checked the existing key (`cat ~/.ssh/id_ed25519.pub`) and realized I could reuse the existing key for Gitea. I added the existing public key to Gitea settings instead of generating a new one.

### Issue 3: Git Clone URL Format
**Symptom**: Standard git clone commands (e.g., `git@localhost...`) failed.
**Cause**: The container's SSH port (22) is mapped to host port 2222, not the default 22.
**Solution**: Used the `ssh://` protocol scheme with the explicit port: `ssh://git@localhost:2222/...`.

## What I Learned
Through this lab, I gained a deeper understanding of **Docker Networking**. I learned that containers should communicate via internal service names (like `db`) rather than `localhost` or IP addresses.

I also learned the importance of **Port Mapping**. Mapping the container's port 22 to the host's 2222 was crucial because port 22 was already taken by the VM's SSH daemon. This distinction between "Host Port" and "Container Port" is vital for avoiding conflicts.

Finally, I practiced **Security Best Practices** by using `.env` files to manage secrets and ensuring that sensitive files are excluded from Git via `.gitignore`.