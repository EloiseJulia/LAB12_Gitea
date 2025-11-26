# Gitea Deployment

**Student:** Jacob  
**Student ID:** 2023905317
**Date:** 2025-11-26

## Project Description

This project deploys a self-hosted Gitea Git server with PostgreSQL database using Docker Compose. Gitea is a lightweight code hosting solution similar to GitHub or Gitee that can be run on your own infrastructure.

## Architecture

- **Gitea**: Git server with web UI (port 3000)
- **PostgreSQL**: Database for metadata (internal only, port 5432)
- **SSH Access**: Git operations via port 2222 (container port 22 mapped to host port 2222)
- **Volumes**: 
  - `gitea-postgres-data`: PostgreSQL database files
  - `gitea-data`: Gitea repositories and configuration
- **Network**: `gitea-network` for internal service communication

## Deployment Instructions

### Prerequisites

- Docker and Docker Compose installed
- Git basics knowledge
- SSH key pair (for Git operations)

### Step 1: Project Setup

```bash
# Create working directory
mkdir lab12-work
cd lab12-work

# Create all required files
touch docker-compose.yml .env.example .gitignore README.md PLAN.md
```

### Step 2: Configuration

```bash
# Create environment file from template
cp .env.example .env

# Edit with secure passwords
nano .env
```

**Important:** Use the same password for both PostgreSQL and Gitea database configurations.

### Step 3: Deploy

```bash
# Start services in background
docker compose up -d

# Check service status
docker compose ps

# Monitor logs
docker compose logs -f
```

Wait for both containers to show as healthy/running.

### Step 4: Initial Gitea Setup

1. Open browser: http://localhost:3000
2. Database settings should be auto-populated from environment variables
3. Set site title (optional)
4. Create administrator account:
   - Username: admin
   - Email: your_email@example.com
   - Password: secure_password
5. Complete installation

### Step 5: SSH Configuration

```bash
# Generate SSH key pair (if not exists)
ssh-keygen -t ed25519 -C "1742989783@qq.com"
# Press Enter for default location and empty passphrase

# View public key
cat ~/.ssh/id_ed25519.pub

# Test SSH connection
ssh -T git@localhost -p 2222
```

**Add SSH key to Gitea:**
1. Login to Gitea web interface
2. Click user avatar → Settings → SSH/GPG Keys
3. Click "Add Key"
4. Key Name: `Lab12-Gitea` (or any descriptive name)
5. Paste public key content
6. Click "Add Key"

## Testing

### Test 1: Web UI Accessibility

```bash
curl -I http://localhost:3000
# Expected: HTTP 200 or 302
```

### Test 2: SSH Port Accessibility

```bash
nc -zv localhost 2222
# Expected: Connection succeeded
```

### Test 3: SSH Authentication

```bash
ssh -T git@localhost -p 2222
# Expected: "Hi there, username! You've successfully authenticated..."
```

### Test 4: Git Operations

```bash
# Create test repository in Gitea web UI first
git clone ssh://git@localhost:2222/username/test-repo.git
cd test-repo
echo "# Test Repository" > README.md
git add README.md
git config user.email "your_email@example.com"
git config user.name "Your Name"
git commit -m "Add README file"
git push origin main
```

### Test 5: Data Persistence

```bash
# Restart services
docker compose down
docker compose up -d

# Wait for services to start
sleep 20

# Verify data persists
git clone ssh://git@localhost:2222/username/test-repo.git test-repo-copy
cat test-repo-copy/README.md
# Expected: File content should be intact
```

## Troubleshooting

### Problem 1: Environment Variables Not Loading

**Symptom:** 
```
WARN[0000] The "POSTGRES_USER" variable is not set. Defaulting to a blank string.
Container gitea-postgres is unhealthy
```

**Cause:** Mixed environment variable syntax in docker-compose.yml. Used list format (`- VAR=value`) which doesn't support variable substitution.

**Solution:** Changed to mapping format:

```yaml
# Incorrect:
environment:
  - GITEA__database__DB_TYPE=${GITEA_DB_TYPE}

# Correct:
environment:
  GITEA__database__DB_TYPE: ${GITEA_DB_TYPE}
```

### Problem 2: Missing .env File

**Symptom:** All environment variables showing as blank, PostgreSQL failing to start with "superuser password not specified" error.

**Cause:** .env file was not created in the working directory.

**Solution:** 
```bash
cp .env.example .env
nano .env  # Add actual password values
```

### Problem 3: Health Check Failure

**Symptom:** PostgreSQL container continuously restarting, health check failing.

**Cause:** Complex health check command with variable substitution issues.

**Solution:** Simplified health check and added start period:

```yaml
healthcheck:
  test: ["CMD-SHELL", "pg_isready -U gitea"]
  interval: 10s
  timeout: 5s
  retries: 5
  start_period: 30s
```

### Problem 4: Wrong Clone Protocol

**Symptom:** Trying to use HTTP clone URL when SSH was configured.

**Cause:** Followed Gitea web interface suggestion without considering our SSH configuration.

**Solution:** Used correct SSH format:

```bash
# Correct:
git clone ssh://git@localhost:2222/username/repo.git

# Instead of HTTP:
git clone http://localhost:3000/username/repo.git
```

## Security Considerations

- **Non-root execution**: Gitea runs as UID 1000 instead of root
- **Internal database**: PostgreSQL port 5432 not exposed to host
- **SSH port mapping**: Container SSH on port 22 mapped to host port 2222 to avoid conflict with system SSH
- **Secure passwords**: Used strong passwords in .env file
- **Secret protection**: .env file excluded from version control via .gitignore
- **Read-only mounts**: Timezone files mounted as read-only

## What I Learned

This Gitea deployment exercise provided valuable hands-on experience with containerized application deployment. I learned how to coordinate multiple services (Gitea and PostgreSQL) using Docker Compose, including setting up proper service dependencies and health checks. The most challenging aspect was troubleshooting the environment variable loading issues, which taught me the importance of understanding the different syntax formats in YAML configuration files.

The exercise emphasized real-world DevOps skills like reading official documentation, debugging container networking, and managing persistent data. Working through the SSH configuration helped me understand how Git operations work under the hood and why port mapping is necessary when dealing with system services. The data persistence testing validated that our volume configuration was correct and that user data would survive container restarts.

Most importantly, this project demonstrated the iterative nature of infrastructure deployment. Each troubleshooting step - from environment variables to health checks to clone protocols - built upon the previous one, reinforcing the problem-solving mindset essential for DevOps work. The successful deployment of a fully functional Git server that I can use for my own projects is incredibly rewarding and proves these concepts in practice.
