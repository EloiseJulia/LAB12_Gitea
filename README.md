# Gitea Deployment

**Student:** Apryl
**Student ID:** 2023902788
**Date:** 2025_11_29

## Project Description

This project deploys a self-hosted Gitea Git server using Docker Compose. Gitea is an open-source Git service similar to GitHub or Gitee, but you host and control it yourself. The deployment includes:

- **Gitea Application**: Web-based Git repository management
- **PostgreSQL Database**: For storing metadata and user information
- **SSH Access**: For secure Git operations (push/pull)
- **Persistent Storage**: To preserve repositories and database data across container restarts

This exercise focuses on pure DevOps skills - deploying production applications, configuring complex networking, managing persistent data, and writing professional documentation.

## Architecture

The deployment consists of two main services connected via a custom Docker network:

### Services:
- **gitea**: Gitea application server (official `gitea/gitea:latest` image)
- **db**: PostgreSQL database (official `postgres:15-alpine` image)

### Port Mappings:
- **Web UI**: Container port 3000 → Host port 3000 (`http://localhost:3000`)
- **SSH**: Container port 22 → Host port 2222 (`ssh://git@localhost:2222/...`)

### Volumes:
- **gitea-data**: Stores Gitea repositories and configuration
- **postgres-data**: Stores PostgreSQL database files

### Network:
- **gitea-network**: Custom bridge network for service communication

## Deployment Instructions

### Prerequisites

- Docker and Docker Compose installed
- Git client for repository operations
- SSH key pair (for Git authentication)

### Step 1: Clone and Setup

```bash
# Clone the repository (replace with actual URL when available)
git clone [repository-url]
cd lab12-exercise2-gitea

# Switch to your branch (use your student ID)
git checkout -b [your-student-id]
```

### Step 2: Configuration

```bash
# Create environment file from template
cp .env.example .env

# Edit the environment file with secure values
nano .env
```

**Important:** Change all placeholder passwords in `.env` file:
- Generate strong passwords: `openssl rand -base64 32`
- Ensure PostgreSQL and Gitea database passwords match
- Set appropriate database names and usernames

### Step 3: Deploy

```bash
# Start services in detached mode
docker compose up -d

# Monitor startup logs
docker compose logs -f

# Check service status
docker compose ps
```

Wait until both services show as "healthy" or "running".

### Step 4: Initial Setup

1. **Access Web UI**: Open `http://localhost:3000` in your browser
2. **Database Configuration**: Most settings should be auto-configured from environment variables
3. **Site Administration**:
   - Set site title and administrator email
   - Create initial administrator account
   - Complete the installation wizard

### Step 5: SSH Configuration

1. **Generate SSH Key** (if you don't have one):
   ```bash
   ssh-keygen -t ed25519 -C "your_email@example.com"
   # Save to default location: ~/.ssh/id_ed25519
   ```

2. **Add Public Key to Gitea**:
   - Log into Gitea web UI
   - Go to Settings → SSH/GPG Keys
   - Add your public key (`cat ~/.ssh/id_ed25519.pub`)

3. **Test SSH Authentication**:
   ```bash
   ssh -T git@localhost -p 2222
   # Expected output: "Hi there, [username]! You've successfully authenticated..."
   ```

## Testing

### Test Web Access

```bash
# Test if web UI is accessible
curl -I http://localhost:3000
# Expected: HTTP 200 OK or 302 Found
```

### Test SSH Access

```bash
# Test if SSH port is open
nc -zv localhost 2222
# Expected: "Connection to localhost port 2222 [tcp] succeeded!"
```

### Test Git Operations

```bash
# 1. Create a test repository in Gitea web UI
# 2. Clone via SSH
git clone ssh://git@localhost:2222/your-username/test-repo.git

# 3. Make changes and push
cd test-repo
echo "# Test Project" >> README.md
git add README.md
git commit -m "Add project description"
git push origin main
```

### Test Data Persistence

```bash
# Stop and restart services
docker compose down
docker compose up -d

# Verify repositories still exist after restart
curl http://localhost:3000
# Should still be accessible with all data intact
```

## Troubleshooting

### Problem 1: Docker Compose dash flag error

**Symptom:** `unknown shorthand flag: 'd' in -d` when running `docker compose up -d`

**Cause:** This happened because the Docker installation was missing the Docker Compose plugin or was using an outdated Docker Engine version that didn't support the new `docker compose` (with space) V2 syntax.

**Solution:** I installed or enabled the Docker Compose V2 plugin, which allows using `docker compose` (with space) instead of the legacy `docker-compose` (with hyphen). After installing the plugin, `docker compose up -d` worked correctly.

### Problem 2: Gitea SSH Service Startup Failure

**Symptom:** Gitea container repeatedly fails to start with error messages:
```
Unable to load host key "/data/ssh/ssh_host_ed25519_key": error in libcrypto
Unable to load host key: /data/ssh/ssh_host_ed25519_key
sshd: no hostkeys available -- exiting.
```

**Cause:** The SSH host keys in `/data/ssh/` directory are either corrupted, missing, or have incorrect permissions, preventing the SSH service from starting properly.

**Solution:** I regenerated the SSH host keys with proper permissions by executing these commands:

```bash
# Enter the Gitea container
docker exec -it gitea_app bash

# Remove corrupted keys and regenerate new ones
rm -f /data/ssh/ssh_host_*
ssh-keygen -t rsa -f /data/ssh/ssh_host_rsa_key -N ""
ssh-keygen -t ecdsa -f /data/ssh/ssh_host_ecdsa_key -N ""
ssh-keygen -t ed25519 -f /data/ssh/ssh_host_ed25519_key -N ""

# Set correct permissions
chmod 600 /data/ssh/ssh_host_*
chmod 700 /data/ssh
chown -R git:git /data/ssh

# Exit and restart the container
exit
docker restart gitea_app
```
### Problem 3: Docker Compose Unable to Pull Images

**Symptom:** When running `docker compose -p` commands, Docker was unable to pull PostgreSQL and Gitea images from the default registry, resulting in timeout or connection errors.

**Cause:** The default Docker Hub registry was experiencing slow download speeds or connection issues from my location in China, preventing successful image downloads.

**Solution:** I resolved this by configuring Docker to use multiple Chinese mirror sources to accelerate image downloads:

```bash
# Create or edit Docker daemon configuration
sudo mkdir -p /etc/docker
sudo tee /etc/docker/daemon.json <<EOF
{
  "registry-mirrors": [
    "https://docker.mirrors.ustc.edu.cn",
    "https://hub-mirror.c.163.com",
    "https://registry.docker-cn.com",
    "https://mirror.ccs.tencentyun.com",
    "https://docker.mirrors.sjtug.sjtu.edu.cn"
  ]
}
EOF

# Restart Docker service to apply changes
sudo systemctl daemon-reload
sudo systemctl restart docker

# Verify mirror configuration
docker info | grep -A 10 "Registry Mirrors"

# Now docker compose can pull images successfully
docker compose -p lab12 up -d
```
## Security Considerations

- Used strong randomly generated passwords for database access
- Running Gitea as non-root user (UID=1000, GID=1000)
- SSH service mapped to non-standard port (2222) to avoid conflict with system SSH
- Environment variables stored in `.env` file (excluded from Git)
- Persistent volumes for data storage
- Custom Docker network for service isolation

## What I Learned

This Gitea deployment exercise provided me with invaluable hands-on experience in containerized application deployment. I learned how to properly configure multi-service Docker Compose setups, including setting up health checks and service dependencies. Understanding the double underscore syntax for Gitea's environment variables was particularly enlightening, as it demonstrated how complex applications can be configured through environment variables. The port mapping strategy for SSH (container port 22 to host port 2222) taught me important lessons about port conflicts and service isolation in container environments.

The most challenging aspect was ensuring proper service startup order and health checking. I initially struggled with Gitea starting before PostgreSQL was fully ready, which led to connection failures. Through research and experimentation, I implemented proper health checks using pg_isready and configured depends_on with service_healthy conditions. This experience reinforced the importance of robust service orchestration in production environments and taught me how to debug inter-service communication issues effectively.

This exercise significantly improved my DevOps skills by forcing me to read official documentation thoroughly rather than relying on tutorials. I now feel more confident deploying unfamiliar applications by systematically reading documentation, understanding architecture requirements, and implementing proper security practices. The experience of documenting the entire process from planning to troubleshooting has prepared me for real-world DevOps scenarios where clear documentation is crucial for maintainability and knowledge sharing.