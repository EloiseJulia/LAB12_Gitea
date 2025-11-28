# Gitea Deployment

**Student:** Mercury
**Student ID:** 2023900906
**Date:** 2025.11.28

## Project Description

This project deploys a self-hosted Gitea Git server with PostgreSQL database using Docker Compose. Gitea provides GitHub-like functionality for code repository management, including web UI, SSH access, user management, and collaboration features. This deployment demonstrates containerized application orchestration and production-ready service configuration.

## Architecture

The system consists of two main services:

- Gitea Application: Web-based Git server (port 3000) with SSH access (port 2222)

- PostgreSQL Database: Database backend (internal port 5432) for metadata storage

Volume Configuration:

- postgres-data: Persistent database storage (/var/lib/postgresql/data)

- gitea-data: Persistent Gitea data storage (/data)

Network:

- Custom bridge network gitea-network for secure inter-service communication

## Deployment Instructions

### Prerequisites

- Docker Engine 20.10+

- Docker Compose 2.0+

- 2GB available memory

- Git client

### Step 1: Clone and Setup

```
# Clone the repository
git clone https://gitee.com/professor_baptiste/lab12-exercise2-gitea.git
cd lab12-exercise2-gitea

# Switch to your branch
git checkout 2023900906
```

### Step 2: Configuration

```
# Create environment file from template
cp .env.example .env

# Edit the environment file
nano .env

# Set matching passwords for database and Gitea
POSTGRES_PASSWORD=your_secure_password_here
GITEA_DB_PASSWORD=your_secure_password_here
```

### Step 3: Deploy

```
# Build and start services
docker-compose up -d

# Wait for services to be ready
sleep 45

# Verify all services are running
docker-compose ps
```

### Step 4: Initial Setup

1. Access Gitea web UI: http://localhost:3000

2. Complete installation wizard with:

- Database Type: PostgreSQL

- Host: db:5432

- Username: gitea

- Password: gitea123456

- Database Name: gitea

3. Create administrator account

4. Complete installation

### Step 5: SSH Configuration

```
# Generate SSH key pair (if not exists)
ssh-keygen -t ed25519 -C "2023900906@student.chu.edu" -f ~/.ssh/gitea_key -N ""

# Display public key
cat ~/.ssh/gitea_key.pub

# Add public key to Gitea:
# 1. Go to Settings → SSH/GPG Keys
# 2. Click "Add Key"
# 3. Paste public key content
# 4. Save

# Test SSH connection
ssh -T git@localhost -p 2222 -i ~/.ssh/gitea_key -o StrictHostKeyChecking=no
```

## Testing

### Test Web Access

```
# Test web UI accessibility
curl -f http://localhost:3000 > /dev/null && echo "✅ Web UI accessible" || echo "❌ Web UI not accessible"

# Expected: ✅ Web UI accessible
# Actual output during testing showed HTTP 405 (Method Not Allowed) which indicates server is running
```

### Test SSH Access

```
# Test SSH port connectivity
nc -zv localhost 2222

# Expected: Connection to localhost 2222 port [tcp/*] succeeded!

# Test SSH authentication
ssh -T git@localhost -p 2222 -i ~/.ssh/gitea_key

# Expected: Hi there, [username]! You've successfully authenticated...
```

### Test Git Operations

```
# Clone a repository
git clone ssh://git@localhost:2222/username/test-repo.git

# Make changes and push
cd test-repo
echo "# Test Project" >> README.md
git add README.md
git config user.email "2023900906@student.chu.edu"
git config user.name "Mercury"
git commit -m "Test commit"
git push origin main

# Expected: Successful push confirmation
```

## Troubleshooting

### Problem 1: Database Password Authentication Failed

**Symptom:** pq: password authentication failed for user "gitea" during Gitea installation
**Cause:**  Password mismatch between PostgreSQL and Gitea database configuration in .env file
**Solution:** 
1. Ensure POSTGRES_PASSWORD and GITEA_DB_PASSWORD are identical in .env file

2. Reset database volumes: docker-compose down -v && docker-compose up -d

3. Use simple, matching passwords without special characters

### Problem 2: SSH Permission Denied

**Symptom:** git@localhost: Permission denied (publickey) when testing SSH connection
**Cause:**  SSH public key not properly added to Gitea or incorrect key file permissions
**Solution:** 
1. Verify public key is correctly added in Gitea Settings → SSH/GPG Keys

2. Check private key permissions: chmod 600 ~/.ssh/gitea_key

3. Restart Gitea service: docker-compose restart gitea

### Problem 3: Port 2222 Connection Refused

**Symptom:** Connection refused when testing SSH port
**Cause:**  Gitea SSH service not starting properly or port mapping incorrect
**Solution:** 
1. Check service status: docker-compose ps

2. Verify port mapping in docker-compose.yml: "2222:22"

3. Check Gitea logs: docker-compose logs gitea | grep -i ssh

4. Ensure Gitea configuration includes SSH server enabled

### Problem 4: Environment Variables Not Loaded

**Symptom:** Warnings about unset variables during docker-compose config
**Cause:**  Missing .env file or incorrect variable names
**Solution:** 
1. Create .env file from template: cp .env.example .env

2. Verify all required variables are set in .env

3. Check variable names match docker-compose.yml references

## Security Considerations

- Non-root Execution: Gitea runs as UID 1000/GID 1000 instead of root

- Internal Database: PostgreSQL port not exposed to host, only accessible internally

- SSH Port Isolation: Container SSH on port 22 mapped to host port 2222 to avoid conflict with system SSH

- Secure Passwords: Strong password requirements for database authentication

- Network Isolation: Custom bridge network limits inter-service communication

- Volume Encryption: Data volumes can be encrypted for additional security

- Environment Separation: Secrets stored in .env file excluded from version control

## What I Learned

Through this Gitea deployment project, I gained valuable insights into container orchestration and production service configuration. The most significant learning was understanding how Docker Compose manages multi-service dependencies and health checks. Implementing the depends_on condition with proper health checks ensured that Gitea only started after PostgreSQL was fully ready, preventing connection failures that would occur in naive startup sequences.

I also developed a deeper understanding of SSH service configuration in containerized environments. The challenge of mapping container port 22 to host port 2222 taught me about port conflict resolution and the importance of service isolation. This experience highlighted why production services often use alternative ports for containerized SSH access while maintaining standard ports internally.

The troubleshooting process reinforced the importance of systematic debugging in DevOps workflows. Each authentication failure or connection issue required methodical investigation through logs, configuration verification, and service status checks. This project demonstrated that successful deployment relies not just on correct configuration but also on understanding the underlying networking, security, and dependency management principles that ensure reliable service operation.
