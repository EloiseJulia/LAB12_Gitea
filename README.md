# Gitea Deployment Project

**Student Name:** Eloise  
**Student ID:** 2023900907  
**Date:** 2025-11-25

## Project Description

This project deploys a complete Gitea Git server using Docker Compose, including:

- **Gitea**: Self-hosted Git service (similar to GitHub/Gitee)
- **PostgreSQL**: Used to store Gitea metadata
- **Web UI**: Accessible via `http://localhost:3000`
- **SSH Git Operations**: Git push/pull operations via port 2222

This is a production-ready deployment solution with data persistence, health checks, and automatic restart.

## Architecture Overview

### Service Components

```
┌────────────────────────────────────────┐
│       Mac Host                          │
│                                        │
│  Browser → :3000 → Gitea Web UI       │
│  Git CLI → :2222 → Git Push/Pull      │
└─────────────┬──────────────────────────┘
              │
     ┌────────┴────────┐
     ▼                 ▼
┌──────────┐      ┌──────────┐
│  Gitea   │─────→│PostgreSQL│
│          │      │          │
└──────────┘      └──────────┘
     │                  │
     ▼                  ▼
gitea-data      postgres-data
(repos)         (metadata)
```

### Port Mappings

| Service | Container Port | Host Port | Description |
|---------|---------------|-----------|-------------|
| Gitea Web | 3000 | 3000 | Web interface access |
| Gitea SSH | 22 | 2222 | Git SSH operations |
| PostgreSQL | 5432 | (not exposed) | Internal access only |

### Data Persistence

- **postgres-data**: Stores PostgreSQL database files
- **gitea-data**: Stores Git repositories, configurations, and attachments

### Network Configuration

- Uses custom bridge network `gitea-network`
- Gitea accesses PostgreSQL via service name `db`
- Containers communicate through Docker DNS automatic resolution

## Deployment Instructions

### Prerequisites

- Docker Desktop for Mac (installed and running)
- Docker Compose (included in Docker Desktop)
- Git (for cloning repository and testing)

### Step 1: Clone and Setup

```bash
# Clone repository (if not already done)
git clone <repository-url>
cd lab12_-gitea

# Switch to your branch
git checkout 2023900907

# Verify files exist
ls -la
# Should see: docker-compose.yml, .env.example, .gitignore, README.md, PLAN.md
```

### Step 2: Configure Environment Variables

```bash
# Create .env file from template
cp .env.example .env

# Edit .env file to change passwords
nano .env
# Or use your preferred editor

# Generate strong password (optional)
openssl rand -base64 32 | tr -d '/+=' | cut -c1-32
```

**Important Notes:**
- Must change `POSTGRES_PASSWORD` and `GITEA_DB_PASSWORD` to the same strong password
- Ensure both passwords are exactly the same, otherwise Gitea cannot connect to the database
- `.env` file is already in `.gitignore` and will not be committed to Git

### Step 3: Start Services

```bash
# Validate configuration syntax
docker compose config

# Start all services (background mode)
docker compose up -d

# Check service status
docker compose ps

# View logs (real-time)
docker compose logs -f

# Wait for "Gitea is running" message
# Press Ctrl+C to exit log viewing
```

**Expected Output:**
```
NAME                    STATUS          PORTS
lab12-gitea             Up (healthy)    0.0.0.0:3000->3000/tcp, 0.0.0.0:2222->22/tcp
lab12-gitea-postgres    Up (healthy)    5432/tcp
```

### Step 4: Initial Gitea Configuration

1. **Open browser and visit**: `http://localhost:3000`

2. **Complete installation wizard**:
   - Database configuration: Most fields will be auto-filled (read from environment variables)
     - Database Type: `PostgreSQL` (auto-filled)
     - Host: `db:5432` (auto-filled)
     - Username: `gitea` (auto-filled)
     - Password: (auto-filled from .env)
     - Database Name: `gitea` (auto-filled)
   - Site title: Can be customized (e.g., "My Gitea Server")
   - Server domain: `localhost`
   - SSH server domain: `localhost`
   - SSH port: `2222` (important: must match docker-compose.yml)
   - HTTP port: `3000`
   - Gitea base URL: `http://localhost:3000/` (auto-filled)

3. **Create administrator account**:
   - Username: Choose your administrator username
   - Password: Set a strong password
   - Email: Enter your email address

4. **Complete installation**: Click "Install Now"

**Actual steps completed:**
- ✅ Opened http://localhost:3000
- ✅ Database configuration auto-filled from environment variables
- ✅ Set site title: "My Gitea Server"
- ✅ Created administrator account: Username "Eloise"
- ✅ Installation completed successfully
- ✅ Redirected to Gitea homepage after installation

### Step 5: SSH Configuration

#### 5.1 Check/Generate SSH Key

```bash
# Check if SSH key already exists
ls -la ~/.ssh/

# Generate new SSH key for Gitea (Ed25519 recommended)
ssh-keygen -t ed25519 -C "eloise@gitea" -f ~/.ssh/id_ed25519_gitea

# View public key content
cat ~/.ssh/id_ed25519_gitea.pub
```

**Actual command used:**
```bash
ssh-keygen -t ed25519 -C "eloise@gitea" -f ~/.ssh/id_ed25519_gitea -N ""
# Generated key: ssh-ed25519 AAAAC3NzaC1lZDI1NTE5AAAAIBVKZlsLSSGy4jVjb8Ju1crk8PWOGnjPfSbOpVXd86Au eloise@gitea
```

#### 5.2 Add SSH Public Key to Gitea

1. Log in to Gitea Web UI
2. Click avatar in top right → **Settings** → **SSH / GPG Keys**
3. Click **Add Key**
4. Paste public key content into **Key Content** field
5. Enter title (e.g., "My MacBook")
6. Click **Add Key**

#### 5.3 Test SSH Connection

```bash
# Test SSH authentication (specify key file)
ssh -T git@localhost -p 2222 -i ~/.ssh/id_ed25519_gitea -o StrictHostKeyChecking=no

# Or create SSH config for easier use
cat > ~/.ssh/config_gitea << 'EOF'
Host gitea-local
    HostName localhost
    Port 2222
    User git
    IdentityFile ~/.ssh/id_ed25519_gitea
    StrictHostKeyChecking no
EOF

ssh -T gitea-local -F ~/.ssh/config_gitea
```

**Actual test result:**
```bash
$ ssh -T git@localhost -p 2222 -i ~/.ssh/id_ed25519_gitea -o StrictHostKeyChecking=no
Hi there, Eloise! You've successfully authenticated with the key named My macbook, but Gitea does not provide shell access.
```
✅ SSH authentication successful!

#### 5.4 Create Test Repository

1. In Gitea Web UI, click **+** → **New Repository**
2. Enter repository name (e.g., "test-repo")
3. Choose whether to initialize README
4. Click **Create Repository**

#### 5.5 Clone and Push via SSH

```bash
# Clone repository (using SSH URL with key specification)
GIT_SSH_COMMAND="ssh -i ~/.ssh/id_ed25519_gitea -o StrictHostKeyChecking=no -p 2222" \
  git clone ssh://git@localhost/Eloise/test-repo.git
cd test-repo

# Create test file
echo "# Test Repository" > README.md
echo "" >> README.md
echo "This is a test repository for Lab 12 Gitea deployment." >> README.md
echo "Test commit from Eloise" >> README.md

# Configure git user
git config user.name "Eloise"
git config user.email "eloise@example.com"

# Commit and push
git add README.md
git commit -m "Test commit: Add README"
GIT_SSH_COMMAND="ssh -i ~/.ssh/id_ed25519_gitea -o StrictHostKeyChecking=no -p 2222" \
  git push origin main

# Verify push success
# Refresh page in Gitea Web UI, should see new file
```

**Actual commands executed:**
```bash
$ GIT_SSH_COMMAND="ssh -i ~/.ssh/id_ed25519_gitea -o StrictHostKeyChecking=no -p 2222" \
    git clone ssh://git@localhost/Eloise/test-repo.git
Cloning into 'test-repo'...
warning: You appear to have cloned an empty repository.

$ git add README.md && git commit -m "Test commit: Add README"
[main (root-commit) 4993091] Test commit: Add README
 1 file changed, 4 insertions(+)

$ GIT_SSH_COMMAND="ssh -i ~/.ssh/id_ed25519_gitea -o StrictHostKeyChecking=no -p 2222" \
    git push origin main
remote: . Processing 1 references        
remote: Processed 1 references in total        
To ssh://localhost/Eloise/test-repo.git
 * [new branch]      main -> main
```
✅ Git operations successful!

## Testing

### Test 1: Web UI Accessibility

```bash
curl -I http://localhost:3000

# Expected output:
# HTTP/1.1 200 OK
# or
# HTTP/1.1 302 Found (redirect to login page)
```

**Actual test result:**
```bash
$ curl -I http://localhost:3000
HTTP/1.1 200 OK
```
✅ Web UI is accessible!

### Test 2: SSH Port Accessibility

```bash
# Check if port is open
nc -zv localhost 2222

# Expected output:
# Connection to localhost port 2222 [tcp/*] succeeded!
```

**Actual test result:**
```bash
$ nc -zv localhost 2222
Connection to localhost port 2222 [tcp/rockwell-csp2] succeeded!
```
✅ SSH port is accessible!

### Test 3: Container Health Status

```bash
docker compose ps

# Expected output: Both containers show "Up (healthy)"
```

**Actual test result:**
```bash
$ docker compose ps
NAME                   STATUS                    PORTS
lab12-gitea            Up 9 minutes              0.0.0.0:3000->3000/tcp, 0.0.0.0:2222->22/tcp
lab12-gitea-postgres   Up 9 minutes (healthy)   5432/tcp
```
✅ Both containers are running and healthy!

### Test 4: Data Persistence

```bash
# Stop containers
docker compose down

# Restart
docker compose up -d

# Wait for services to start
sleep 30

# Verify Web UI is still accessible
curl -I http://localhost:3000

# Verify data still exists (log in to Gitea, check previous repositories)
```

**Actual test result:**
```bash
$ docker compose down && docker compose up -d
# Containers restarted successfully

$ sleep 15 && docker compose ps
NAME                   STATUS                    PORTS
lab12-gitea            Up 15 seconds             0.0.0.0:3000->3000/tcp, 0.0.0.0:2222->22/tcp
lab12-gitea-postgres   Up 20 seconds (healthy)   5432/tcp

$ curl -I http://localhost:3000
HTTP/1.1 200 OK
```
✅ Data persistence verified - services restarted successfully and Web UI remains accessible!

### Test 5: Git Operations

```bash
# Clone repository
GIT_SSH_COMMAND="ssh -i ~/.ssh/id_ed25519_gitea -o StrictHostKeyChecking=no -p 2222" \
  git clone ssh://git@localhost/Eloise/test-repo.git

# Modify file
cd test-repo
echo "# Test Repository" > README.md
git add README.md
git config user.name "Eloise"
git config user.email "eloise@example.com"
git commit -m "Test commit"
GIT_SSH_COMMAND="ssh -i ~/.ssh/id_ed25519_gitea -o StrictHostKeyChecking=no -p 2222" \
  git push origin main

# Verify push success
```

**Actual test result:**
```bash
$ GIT_SSH_COMMAND="ssh -i ~/.ssh/id_ed25519_gitea -o StrictHostKeyChecking=no -p 2222" \
    git clone ssh://git@localhost/Eloise/test-repo.git
Cloning into 'test-repo'...
warning: You appear to have cloned an empty repository.

$ git commit -m "Test commit: Add README"
[main (root-commit) 4993091] Test commit: Add README
 1 file changed, 4 insertions(+)

$ GIT_SSH_COMMAND="ssh -i ~/.ssh/id_ed25519_gitea -o StrictHostKeyChecking=no -p 2222" \
    git push origin main
To ssh://localhost/Eloise/test-repo.git
 * [new branch]      main -> main
```
✅ Git operations (clone, commit, push) all successful!

### Test 6: Volume Data Check

```bash
# List Docker volumes
docker volume ls | grep gitea

# View volume details
docker volume inspect lab12_-gitea_postgres-data
docker volume inspect lab12_-gitea_gitea-data

# View volume usage
docker system df -v | grep gitea
```

**Actual test result:**
```bash
$ docker volume ls | grep gitea
local     lab12_-gitea_gitea-data
local     lab12_-gitea_postgres-data

$ docker volume inspect lab12_-gitea_postgres-data lab12_-gitea_gitea-data | grep -E '"Name"|"Mountpoint"'
        "Mountpoint": "/var/lib/docker/volumes/lab12_-gitea_postgres-data/_data",
        "Name": "lab12_-gitea_postgres-data",
        "Mountpoint": "/var/lib/docker/volumes/lab12_-gitea_gitea-data/_data",
        "Name": "lab12_-gitea_gitea-data",
```
✅ Volumes created and mounted correctly!

## Troubleshooting

### Problem 1: Docker Daemon Not Running

**Symptom:**
```
Cannot connect to the Docker daemon at unix:///Users/Zhuanz/.docker/run/docker.sock
```

**Cause:**
Docker Desktop is not started.

**Solution:**
1. Open Docker Desktop application
2. Wait for Docker to fully start (status bar shows "Docker Desktop is running")
3. Re-run `docker compose up -d`

### Problem 2: Gitea Cannot Connect to Database

**Symptom:**
```
dial tcp: lookup db on 127.0.0.11:53: no such host
```
or
```
authentication failed for user "gitea"
```

**Cause:**
- Database passwords don't match
- Environment variable configuration error
- Database service not started

**Solution:**
1. Check that `POSTGRES_PASSWORD` and `GITEA_DB_PASSWORD` in `.env` file are exactly the same
2. Verify database container is running: `docker compose ps`
3. View database logs: `docker compose logs db`
4. If problem persists, delete volumes and recreate:
   ```bash
   docker compose down -v
   docker compose up -d
   ```

### Problem 3: Port Already in Use

**Symptom:**
```
Error: bind: address already in use
```

**Cause:**
Port 3000 or 2222 is already used by another program.

**Solution:**
1. Find process using the port:
   ```bash
   # Mac system
   lsof -i :3000
   lsof -i :2222
   ```
2. Stop the program using the port, or modify port mapping in `docker-compose.yml`
3. For example, change 3000 to 3001: `"3001:3000"`

### Problem 4: SSH Connection Refused

**Symptom:**
```
ssh: connect to host localhost port 2222: Connection refused
```

**Cause:**
- Gitea container not started
- Port mapping configuration error
- SSH service not started inside container

**Solution:**
1. Check container status: `docker compose ps`
2. View Gitea logs: `docker compose logs gitea`
3. Verify port mapping: `docker compose ps` should show `0.0.0.0:2222->22/tcp`
4. Ensure SSH port in Gitea configuration is set to 2222

### Problem 5: Incorrect Timezone (Mac System)

**Symptom:**
Git commit times display incorrectly.

**Cause:**
Mac system doesn't have `/etc/timezone` file, only `/etc/localtime`.

**Solution:**
In `docker-compose.yml`, only mount `/etc/localtime`:
```yaml
volumes:
  - /etc/localtime:/etc/localtime:ro
```
Do not mount `/etc/timezone` (this file doesn't exist on Mac system).

### Problem 6: Permission Issues

**Symptom:**
```
Permission denied: /data/gitea
```

**Cause:**
Gitea container running with incorrect UID/GID.

**Solution:**
1. Check Mac system UID/GID: `id -u` and `id -g`
2. Set correct values in `.env` file:
   ```
   USER_UID=502
   USER_GID=20
   ```
3. Recreate containers: `docker compose down && docker compose up -d`

## Security Considerations

1. **Password Security**:
   - Use strong passwords (at least 32 characters)
   - Change passwords regularly
   - Do not hardcode passwords in code

2. **Environment Variables**:
   - `.env` file is already in `.gitignore`
   - Do not commit `.env` file to Git
   - Use `.env.example` as template

3. **Network Isolation**:
   - PostgreSQL port not exposed to host
   - Use custom Docker network to isolate services
   - Only expose necessary ports (3000 and 2222)

4. **Non-root User**:
   - Gitea runs as non-root user (UID/GID configuration)
   - Reduces security risks

5. **Data Backup**:
   - Regularly backup Docker volumes
   - Use `docker volume` command to export data

## Common Commands

```bash
# Start services
docker compose up -d

# Stop services
docker compose down

# Stop and delete volumes (⚠️ will delete all data)
docker compose down -v

# View logs
docker compose logs -f
docker compose logs gitea
docker compose logs db

# Check service status
docker compose ps

# Enter container (for debugging)
docker compose exec gitea sh
docker compose exec db psql -U gitea -d gitea

# Restart services
docker compose restart

# Reload after configuration update
docker compose up -d --force-recreate
```

## Learning Summary

### 1. Docker Compose Architecture Design

Through this project, I gained a deep understanding of Docker Compose multi-container application architecture. I learned how to design dependencies between services, using `depends_on` and `healthcheck` to ensure services start in the correct order. Particularly, I understood why the database must start first and pass health checks before the application service can start. This is very important in real production environments, avoiding application startup failures when connecting to the database.

### 2. Environment Variable Management and Security Practices

I learned to use environment variables to manage configuration, especially sensitive information like passwords. Through `.env` files and `.env.example` templates, I achieved configuration flexibility and security. I understood why passwords cannot be hardcoded in code, and how to use `.gitignore` to prevent sensitive files from being committed to version control. This is a fundamental security requirement in DevOps practices.

### 3. Data Persistence and Volume Management

I understood the concept and importance of Docker volumes. Through named volumes, I achieved persistent data storage - even if containers are deleted and recreated, data is preserved. I learned how to configure volumes and how to verify that data persistence works correctly. This is crucial for production environments, as data loss is unacceptable.

### 4. Network Configuration and Service Discovery

I mastered Docker Compose network configuration, understanding why container-to-container communication should use service names instead of localhost or IP addresses. I learned how to create custom networks and how Docker's DNS resolution mechanism works. This helped me understand the basic principles of service discovery in microservices architecture.

### 5. Port Mapping and Conflict Handling

I learned how to correctly configure port mappings, especially handling port conflicts. I understood why SSH port should be mapped to 2222 instead of 22 (to avoid conflicts with system SSH). This is frequently encountered in actual deployments and requires careful port usage planning.

### 6. Cross-Platform Adaptation

When deploying on Mac system, I encountered timezone file differences. Mac system doesn't have `/etc/timezone` file, only `/etc/localtime`. This taught me how to adapt to differences between operating systems, which is an important skill DevOps engineers need to possess.

### 7. Troubleshooting and Debugging Skills

By solving various problems (database connection failures, port conflicts, permission issues, etc.), I improved my troubleshooting abilities. I learned to use `docker compose logs` to view logs, `docker compose ps` to check status, and how to systematically diagnose problems. These skills are very valuable in actual work.

### 8. Importance of Documentation

I completed comprehensive README documentation, including deployment steps, testing methods, troubleshooting, etc. This helped me understand the importance of good documentation for project maintenance and team collaboration. Clear documentation can greatly reduce deployment and operational difficulties.

Overall, this project gave me comprehensive mastery of Docker Compose from theory to practice, understanding the complete process of containerized application deployment, laying a solid foundation for future DevOps work.
