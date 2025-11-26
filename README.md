
# Gitea Deployment

**Student:** tom
**Student ID:** 2023901699 
**Date:** 2025年11月26日

## Project Description

This project deploys a self-hosted Gitea instance using Docker Compose. Gitea is a lightweight Git hosting solution with a web interface, SSH support, and repository management. The deployment includes a PostgreSQL database for metadata storage and ensures data persistence and secure access.

## Architecture

- **Services:**
  - Gitea (Web UI and Git operations)
  - PostgreSQL (Database backend)
- **Ports:**
  - Gitea Web UI: Host `3000` → Container `3000`
  - Gitea SSH: Host `2222` → Container `22`
- **Volumes:**
  - `gitea-data`: Stores repositories and configuration.
  - `postgres-data`: Stores database metadata.
- **Network:**
  - Custom Docker network `gitea-network` for internal communication.

## Deployment Instructions

### Prerequisites

- Docker and Docker Compose installed.
- Basic knowledge of Docker and SSH.

### Step 1: Clone and Setup

```bash
# Clone the repository
cd ~/桌面/lab12-2/lab12_-gitea
```

### Step 2: Configuration

1. Copy the environment template:
   ```bash
   cp .env.example .env
   ```
2. Edit `.env` to set strong passwords and adjust settings:
   ```bash
   nano .env
   ```

### Step 3: Deploy

1. Start the services:
   ```bash
   docker compose up -d
   ```
2. Monitor logs:
   ```bash
   docker compose logs -f
   ```

### Step 4: Initial Setup

1. Open the browser at [http://localhost:3000](http://localhost:3000).
2. Configure the database connection (auto-filled from `.env`).
3. Set the site title and create an admin account.
4. Complete the installation.

### Step 5: SSH Configuration

1. Generate an SSH key:
   ```bash
   ssh-keygen -t rsa -b 4096 -C "your_email@example.com" -f ~/.ssh/id_rsa_gitea
   ```
2. Add the public key to your Gitea account.
3. Test SSH authentication:
   ```bash
   ssh -T git@localhost -p 2222
   ```
4. Create a test repository, clone it, and push changes.

## Testing

### Test Web Access

```bash
curl -I http://localhost:3000
```
Expected: HTTP 200 or 302

### Test SSH Access

```bash
nc -zv localhost 2222
```
Expected: Connection succeeded

### Test Git Operations

```bash
git clone ssh://git@localhost:2222/username/test.git
cd test
echo "# Test" >> README.md
git add README.md
git commit -m "Test push"
git push
```

## Troubleshooting

### Problem 1: Gitea cannot connect to the database

**Symptom:** Database connection error in logs.  
**Cause:** PostgreSQL service not ready.  
**Solution:** Ensure PostgreSQL is healthy before starting Gitea.

### Problem 2: SSH authentication fails

**Symptom:** Permission denied error.  
**Cause:** Incorrect SSH key or port.  
**Solution:** Verify the SSH key is added to Gitea and use port `2222`.

### Problem 3: Data not persistent

**Symptom:** Data lost after container restart.  
**Cause:** Volumes not configured.  
**Solution:** Ensure `gitea-data` and `postgres-data` volumes are defined.

## Security Considerations

- Used strong passwords for database and Gitea.
- Restricted PostgreSQL access to internal network.
- Configured SSH with a unique port to avoid conflicts.

## What I Learned

1. **Docker Networking:** Learned how to configure custom Docker networks for secure inter-service communication.
2. **Environment Variables:** Understood the importance of using `.env` files for managing secrets and configurations.
3. **Gitea Setup:** Gained experience in deploying and configuring a self-hosted Git service, including SSH setup and repository management.
