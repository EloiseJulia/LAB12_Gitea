# Gitea Deployment

**Student:** [Verena]
**Student ID:** [2023905495]
**Date:** [2025.11.28]

## Project Description

This project deploys the self-hosted Git service Gitea using Docker Compose, integrates PostgreSQL for metadata persistence, and configures port mappings for web access (3000) and SSH connections (2222). It enables end-to-end validation of local Git workflows—including repository creation, cloning, committing, and pushing—while helping master core DevOps skills such as multi-container application deployment, network configuration, data persistence, and troubleshooting.

## Architecture
### Core Components
- **Gitea Application Container**: Provides a web management interface and Git services (supporting SSH/HTTP protocols), built on the official `gitea/gitea:latest` image.
- **PostgreSQL Database Container**: Stores Gitea metadata (users, repositories, permissions, etc.), built on the lightweight `postgres:15-alpine` image.
- **Volumes**: `gitea-data` stores Gitea's code repositories and configuration files; `postgres-data` stores PostgreSQL database files, ensuring data persistence across container restarts.
- **Custom Network**: `gitea-network` enables internal communication between the Gitea and PostgreSQL containers. The PostgreSQL port is only exposed internally to enhance security.

### Port Mapping
| Service       | Container Port | Host Port | Description                          |
|---------------|----------------|-----------|--------------------------------------|
| Gitea Web     | 3000           | 3000      | Access to Gitea's web management interface |
| Gitea SSH     | 22             | 2222      | SSH channel for Git clone/push operations |
| PostgreSQL    | 5432           | None      | Only accessible internally by containers, not exposed externally |


## Deployment Instructions

### Prerequisites

- Operating System: Linux (Ubuntu/Debian recommended) with Docker 20.10+ and Docker Compose 2.0+ installed.
- Port Requirements: Host ports 3000 and 2222 are not occupied by other services.
- Basic Skills: Proficiency in basic Git commands (clone, commit, push) and SSH key generation/configuration.


### Step 1: Clone and Setup

```bash
# Create working directory
mkdir -p ~/lab12-work
cd ~/lab12-work

# Initialize required files
touch docker-compose.yml .env.example .gitignore README.md PLAN.md

### Step 2: Configuration

[How to create .env]
# Copy environment variable template
cp .env.example .env

# Edit .env file (recommended configuration below)
cat << EOF > .env
# PostgreSQL Configuration
POSTGRES_USER=gitea
POSTGRES_PASSWORD=Verena@123456!  # Replace with custom strong password
POSTGRES_DB=gitea
TZ=Asia/Shanghai

# Gitea Configuration
GITEA_DB_TYPE=postgres
GITEA_DB_HOST=db:5432
GITEA_DB_NAME=${POSTGRES_DB}
GITEA_DB_USER=${POSTGRES_USER}
GITEA_DB_PASSWORD=${POSTGRES_PASSWORD}
GITEA__server__ROOT_URL=http://localhost:3000/
GITEA__server__SSH_PORT=2222
GITEA__server__SSH_LISTEN_PORT=22
USER_UID=1000
USER_GID=1000
EOF

[How to create docker-compose.xml]

version: "3.8"

services:
  # PostgreSQL Database Service
  db:
    image: postgres:15-alpine
    container_name: gitea-db
    restart: always
    environment:
      - POSTGRES_USER=${POSTGRES_USER}
      - POSTGRES_PASSWORD=${POSTGRES_PASSWORD}
      - POSTGRES_DB=${POSTGRES_DB}
      - TZ=${TZ}
    volumes:
      - postgres-data:/var/lib/postgresql/data
    networks:
      - gitea-network
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U ${POSTGRES_USER} -d ${POSTGRES_DB}"]
      interval: 10s
      timeout: 5s
      retries: 5
```markdown
# Gitea Deployment Documentation

**Student:** Verena
**Student ID:** 2023905495
**Date:** 2025.11.28

## Project Description
This project deploys the self-hosted Git service Gitea using Docker Compose, integrates PostgreSQL for persistent metadata storage, configures port mappings for Web (3000) and SSH (2222) services, and validates the full workflow of Git operations and data persistence.

## Architecture
### Core Components
- **Gitea Application Container**: Provides a web management interface and Git services (supporting SSH/HTTP protocols), built on the official `gitea/gitea:latest` image.
- **PostgreSQL Database Container**: Stores Gitea metadata (users, repositories, permissions, etc.), built on the lightweight `postgres:15-alpine` image.
- **Volumes**: `gitea-data` stores Gitea's code repositories and configuration files; `postgres-data` stores PostgreSQL database files to ensure data persistence across container restarts.
- **Custom Network**: `gitea-network` enables internal communication between the Gitea and PostgreSQL containers, with PostgreSQL port only exposed internally to enhance security.

### Port Mapping
| Service       | Container Port | Host Port | Description                          |
|---------------|----------------|-----------|--------------------------------------|
| Gitea Web     | 3000           | 3000      | Access to Gitea's web management interface |
| Gitea SSH     | 22             | 2222      | SSH channel for Git clone/push operations |
| PostgreSQL    | 5432           | None      | Only accessible internally by containers |

## Deployment Instructions

### Prerequisites
- Operating System: Linux (Ubuntu/Debian recommended) with Docker 20.10+ and Docker Compose 2.0+ installed.
- Port Requirements: Host ports 3000 and 2222 are not occupied by other services.
- Basic Skills: Proficiency in basic Git commands (clone, commit, push) and SSH key generation/configuration.

### Step 1: Clone and Setup
```bash
# Create working directory
mkdir -p ~/lab12-work
cd ~/lab12-work

# Initialize required files
touch docker-compose.yml .env.example .gitignore README.md PLAN.md
```

### Step 2: Configuration
#### 2.1 Create .env File
```bash
# Copy environment variable template
cp .env.example .env

# Edit .env file (replace with your custom strong password)
cat << EOF > .env
# PostgreSQL Configuration
POSTGRES_USER=gitea
POSTGRES_PASSWORD=Verena@123456!  # Custom strong password
POSTGRES_DB=gitea
TZ=Asia/Shanghai

# Gitea Configuration
GITEA_DB_TYPE=postgres
GITEA_DB_HOST=db:5432
GITEA_DB_NAME=${POSTGRES_DB}
GITEA_DB_USER=${POSTGRES_USER}
GITEA_DB_PASSWORD=${POSTGRES_PASSWORD}
GITEA__server__ROOT_URL=http://localhost:3000/
GITEA__server__SSH_PORT=2222
GITEA__server__SSH_LISTEN_PORT=22
USER_UID=1000
USER_GID=1000
EOF
```

#### 2.2 Create docker-compose.yml File
```yaml
version: "3.8"
services:
  # PostgreSQL Database Service
  db:
    image: postgres:15-alpine
    container_name: gitea-db
    restart: always
    environment:
      - POSTGRES_USER=${POSTGRES_USER}
      - POSTGRES_PASSWORD=${POSTGRES_PASSWORD}
      - POSTGRES_DB=${POSTGRES_DB}
      - TZ=${TZ}
    volumes:
      - postgres-data:/var/lib/postgresql/data
    networks:
      - gitea-network
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U ${POSTGRES_USER} -d ${POSTGRES_DB}"]
      interval: 10s
      timeout: 5s
      retries: 5

  # Gitea Application Service
  gitea:
    image: gitea/gitea:latest
    container_name: gitea-app
    restart: always
    environment:
      - USER_UID=${USER_UID}
      - USER_GID=${USER_GID}
      - TZ=${TZ}
      # Database connection configuration
      - GITEA__database__DB_TYPE=${GITEA_DB_TYPE}
      - GITEA__database__HOST=${GITEA_DB_HOST}
      - GITEA__database__NAME=${GITEA_DB_NAME}
      - GITEA__database__USER=${GITEA_DB_USER}
      - GITEA__database__PASSWD=${GITEA_DB_PASSWORD}
      # Server configuration
      - GITEA__server__ROOT_URL=${GITEA__server__ROOT_URL}
      - GITEA__server__SSH_PORT=${GITEA__server__SSH_PORT}
      - GITEA__server__SSH_LISTEN_PORT=${GITEA__server__SSH_LISTEN_PORT}
    volumes:
      - gitea-data:/data
      - /etc/timezone:/etc/timezone:ro
      - /etc/localtime:/etc/localtime:ro
    ports:
      - "3000:3000"
      - "2222:22"
    depends_on:
      db:
        condition: service_healthy
    networks:
      - gitea-network

# Volume definition
volumes:
  postgres-data:
  gitea-data:

# Custom network
networks:
  gitea-network:
    driver: bridge
```

### Step 3: Deploy Services
```bash
# Validate configuration file syntax (no errors mean valid configuration)
docker compose config --quiet && echo "✅ Docker Compose configuration is valid" || echo "❌ Configuration file syntax error"

# Start services (run in background)
docker compose up -d

# Check container status (ensure db and gitea are running/healthy)
docker compose ps

# View Gitea startup logs (confirm service is running normally)
docker compose logs -f gitea
# Press Ctrl+C to exit after "Gitea is running" appears in logs
```

### Step 4: Initial Setup (Web UI)
1. Open a browser and access `http://localhost:3000` to enter the Gitea initialization page.
2. Database configuration items are automatically populated (no modification needed), scroll down to "Server Settings".
3. Set site title (e.g., "Verena's Gitea Server") and fill in administrator account:
   - Username: verena
   - Password: 12345678 (custom strong password)
   - Email: 1352474910@qq.com
4. Click "Install Gitea" to complete initialization, which will automatically redirect to the login page.
5. Log in with the administrator account to enter the Gitea main interface.

### Step 5: SSH Configuration
```bash
# Generate ED25519 SSH key (press Enter all the way to use default path)
ssh-keygen -t ed25519 -C "1352474910@qq.com"

# Start SSH agent and add key
eval "$(ssh-agent -s)"
ssh-add ~/.ssh/id_ed25519
```

#### Add Public Key to Gitea
1. Copy local SSH public key content:
   ```bash
   cat ~/.ssh/id_ed25519.pub
   ```
2. Log in to Gitea web interface → Click avatar in upper right corner → "Settings" → "SSH/GPG Keys".
3. Click "Add Key", paste public key content, customize name (e.g., "Local VM SSH Key"), and click "Add Key" to save.
4. Verify SSH authentication:
   ```bash
   ssh -T git@localhost -p 2222
   # Expected output: Hi there, verena! You've successfully authenticated...
   ```

## Testing
### Test Web Access
```bash
# Verify Gitea web interface accessibility
curl -I http://localhost:3000

# Expected output (HTTP 302 indicates redirection to login page, normal):
# HTTP/1.1 302 Found
# Location: /user/login
# Content-Type: text/html; charset=utf-8
# Date: Fri, 28 Nov 2025 10:00:00 GMT
```

### Test SSH Access
```bash
# Verify SSH port connectivity
nc -zv localhost 2222

# Expected output:
# Connection to localhost (127.0.0.1) 2222 port [tcp/*] succeeded!
```

### Test Git Operations
```bash
# Clone repository (empty repository prompt is normal)
git clone ssh://git@localhost:2222/verena/test.git
cd test

# Create test file and commit
echo "test" > file.txt
git add file.txt
git commit -m "Test commit: add file.txt"

# Push to Gitea server
git push origin main

# Expected output:
# Enumerating objects: 3, done.
# Counting objects: 100% (3/3), done.
# Writing objects: 100% (3/3), 210 bytes | 210.00 KiB/s, done.
# Total 3 (delta 0), reused 0 (delta 0), pack-reused 0 (from 0)
# remote: . Processing 1 references
# remote: Processed 1 references in total
# To ssh://localhost:2222/verena/test.git
#  * [new branch]      main -> main
```

### Data Persistence Validation
```bash
# Stop and restart services
docker compose down
docker compose up -d

# Re-clone repository to verify data
cd ~/lab12-work
rm -rf test
git clone ssh://git@localhost:2222/verena/test.git
cat test/file.txt

# Expected output: test (proves data is not lost)
```

## Troubleshooting
### Problem 1: SSH Connection Prompts "Permission denied (publickey)"
**Symptom:** Executing `ssh -T git@localhost -p 2222` prompts public key authentication failure and fails to connect.  
**Cause:** Local SSH public key is not correctly added to Gitea, or SSH agent is not started/key is not loaded.  
**Solution:**
1. Verify the public key added in Gitea is exactly the same as the content of local `~/.ssh/id_ed25519.pub`.
2. Restart SSH agent and reload key:
   ```bash
   eval "$(ssh-agent -s)"
   ssh-add ~/.ssh/id_ed25519
   ```
3. Test SSH connection again to confirm successful authentication.

### Problem 2: Gitea Web Interface Unreachable (Prompts "Connection refused")
**Symptom:** Accessing `http://localhost:3000` prompts "Connection refused" in browser, and `curl` test returns "Connection refused".  
**Cause:** Gitea container fails to start normally, or port 3000 is occupied by other services on the host.  
**Solution:**
1. Check container status: `docker compose ps`. If gitea container status is `exited`, view logs to locate the issue:
   ```bash
   docker compose logs gitea
   ```
2. Check port occupancy: `netstat -tulpn | grep 3000`, stop the service occupying port 3000.
3. Restart Gitea service: `docker compose restart gitea`, and verify access again.

### Problem 3: Git Push Prompts "Could not read from remote repository"
**Symptom:** Pushing code prompts the repository does not exist and fails to read the remote repository.  
**Cause:** Incorrect username/repository name in clone address, or the corresponding repository is not created in Gitea.  
**Solution:**
1. Confirm the `test` repository is created in Gitea and owned by user `verena`.
2. Copy the correct SSH clone address from Gitea web interface (`ssh://git@localhost:2222/verena/test.git`).
3. Re-clone the repository and push, ensuring no spelling errors in the address.

## Security Considerations
1. **Password Security**: Database passwords and administrator passwords in `.env` file use strong passwords (letters + numbers + special characters), and `.env` is added to `.gitignore` to avoid leaking sensitive information in code repositories.
2. **Non-root Execution**: Gitea container runs as a regular user with UID/GID=1000, reducing the risk of container escape and complying with the principle of least privilege.
3. **Port Isolation**: PostgreSQL port is only exposed internally and not mapped to the host, communicating with Gitea only through a custom network to reduce external attack surfaces.
4. **SSH Authentication**: Only SSH public key authentication is enabled, and password login is disabled to avoid brute-force cracking risks.
5. **Data Backup**: Regularly back up `gitea-data` and `postgres-data` volumes to prevent data loss:
   ```bash
   # Backup Gitea data volume
   docker run --rm -v lab12-work_gitea-data:/source -v ~/backup:/dest alpine cp -r /source /dest/gitea-backup
   # Backup PostgreSQL data volume
   docker run --rm -v lab12-work_postgres-data:/source -v ~/backup:/dest alpine cp -r /source /dest/postgres-backup
   ```
6. **Image Security**: Use official lightweight images (Alpine version) to reduce image size and potential vulnerabilities.

## What I Learned
### 1. Core Logic of Containerized Deployment
This experiment gave me a deep understanding of the deployment architecture of multi-container applications: decoupling applications and databases into independent containers, enabling communication through custom networks, and ensuring data persistence using volumes. In particular, the port mapping design (mapping Gitea's SSH port 22 to host port 2222) avoids conflicts with the system's SSH port while enabling normal Git operations, allowing me to master the core idea of decoupling container ports from host ports.

### 2. Importance of Documentation and Planning
The architectural planning in `PLAN.md` before the experiment allowed me to sort out core elements such as service dependencies, environment variables, and volumes in advance, avoiding chaos caused by constant revisions during development. The process of writing the README document is not only a review of operations but also a reflection on "reusable operation and maintenance processes" — a clear document enables other operation and maintenance personnel to quickly reproduce the deployment process, which is a core requirement for enterprise-level operation and maintenance.

### 3. Practical Troubleshooting Capabilities
When debugging SSH connection and Git push issues, I learned to locate problems from dimensions such as logs (`docker compose logs`), container status (`docker compose ps`), and network connectivity (`nc`/`ping`), rather than retrying blindly. For example, when SSH public key authentication failed, I gradually narrowed down the problem scope by comparing the local public key with Gitea configuration and restarting the SSH agent, ultimately resolving the issue. This made me realize that the core of operation and maintenance work is not "remembering commands" but "understanding principles + precise troubleshooting".

### 4. Security Awareness for Production-Grade Deployment
Configurations such as non-root execution, non-exposure of database ports, and strong password policies in this experiment made me realize that containerized deployment is not just "start and use", but needs to balance security and maintainability. For example, adding the `.env` file to `.gitignore` to avoid key leakage; using health checks to ensure the database is ready before starting Gitea to prevent application startup failures. These details are the key to transitioning from a "test environment" to a "production environment", and also helped me establish an operation and maintenance mindset of "shifting security left".

In summary, this Gitea deployment experiment allowed me to fully practice the entire process from architectural planning, configuration writing, service deployment to testing and validation. I not only mastered the core usage of Docker Compose but also developed a DevOps mindset — treating application deployment as an "configurable, reproducible, and maintainable" project rather than simple command execution. In the future, I will focus on improving my documentation and troubleshooting skills to lay a foundation for operation and maintenance work in complex production environments.
```
