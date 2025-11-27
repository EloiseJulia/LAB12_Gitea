# Gitea Deployment

**Student:** Bo Liu  
**Student ID:** 2023903115  
**Date:** 2025.11.27

## Project Description

This project deploys a self-hosted Gitea Git server using Docker Compose. Gitea provides GitHub-like functionality including repository management, user authentication, and Git operations via both HTTP and SSH protocols. The deployment includes PostgreSQL for data storage and is configured for production-like environments.

## Architecture

### Services Overview
- **Gitea Application**: Git server with web UI and SSH access
- **PostgreSQL Database**: Metadata storage for users, repositories, and settings

### Network Configuration
- **Web UI**: `http://localhost:3000`
- **SSH Access**: `ssh://git@localhost:2222`
- **Internal Network**: `gitea-network` for service communication

### Data Persistence
- **PostgreSQL Data**: `gitea-postgres-data` volume → `/var/lib/postgresql/data`
- **Gitea Data**: `gitea-data` volume → `/data` (repositories, attachments, etc.)

## Deployment Instructions

### Prerequisites
- Docker Engine 20.10+
- Docker Compose 2.0+
- Git client
- SSH client

### Step 1: Clone and Setup

```bash
git clone https://gitee.com/professor_baptiste/lab12_-gitea.git
cd lab12_-gitea
git checkout 2023903115
```
### Step 2: Configuration

```bash
# Create environment file from template
cp .env.example .env

# Edit environment variables
nano .env
```
**Required changes in .env:**
- Change all `changeme` passwords to secure values
- Verify database credentials match between PostgreSQL and Gitea sections


**Key environment variables to verify:**
- `POSTGRES_PASSWORD` and `GITEA__database__PASSWD` must match
- `POSTGRES_USER` and `GITEA__database__USER` must match  
- `POSTGRES_DB` and `GITEA__database__NAME` must match

### Step 3: Deploy

```bash
# Start services in detached mode
docker compose up -d

# Check service status
docker compose ps
```

### Step 4: Initial Setup
1. Open browser: `http://localhost:3000`
2. Complete the installation wizard:
   - Database settings should be auto-configured
   - Create administrator account
3. Finalize installation

### Step 5: SSH Configuration

```bash
# Generate SSH key (if not exists)
ssh-keygen -t ed25519 -C "username@example.com"

# Copy public key to clipboard
cat ~/.ssh/id_ed25519.pub

# Add SSH key to Gitea:
# 1. Login to Gitea web UI
# 2. Go to Settings → SSH/GPG Keys
# 3. Add your public key
```

## Testing

### Test Web Access

```bash
# Check HTTP response
curl -I http://localhost:3000
# Expected: HTTP 200 OK or 302 Found
```

### Test SSH Access

```bash
# Test SSH port accessible
nc -zv localhost 2222

# Test SSH authentication
ssh -T git@localhost -p 2222
# Expected: "Hi there, username! You've successfully authenticated..."
```

### Test Git Operations

```bash
# Create test repository via web UI, then:
git clone ssh://git@localhost:2222/username/test.git

# Test 5: Push changes
cd test
echo "test" > file.txt
git add file.txt
git commit -m "Test commit"
git push origin main
```

## Troubleshooting

### Problem 1: Can't curl -I http://localhost:3000

**Symptom:** 'HTTP/1.1 405 Method Not Allowed'  
**Cause:** Haven't finished Gitea installation before curl  
**Solution:** 
```bash
# Installing that firstly
# ctrl+click http://localhost:3000
```
### Problem 2: Can't install Gitea

**Symptom:** 'pq: password authentication failed for user "gitea" '  
**Cause:** Haven't changed the password correctly to match the needed one  
**Solution:** 
```bash
# Modify the password in .env firstly, ensure it is correct.
docker compose down -v
docker compose up -d
# Then retry the installing
```
### Problem 3: Permission Denied on Volumes

**Symptom:** Container fails to start with permission errors  
**Cause:** Volume ownership issues  
**Solution:** 
```bash
# Reset volume permissions
docker compose down -v
docker compose up -d
```

## Security Considerations

- **Non-root Execution**: Gitea runs as UID 1000/GID 1000
- **Database Isolation**: PostgreSQL not exposed to host network
- **SSH Security**: Custom port (2222) avoids conflict with system SSH
- **Environment Secrets**: Sensitive data stored in .env (excluded from Git)
- **Health Monitoring**: PostgreSQL healthcheck ensures service reliability

## What I Learned

### Infrastructure Design
This project taught me the importance of proper service architecture in containerized environments. Understanding how to design multi-container applications with correct service dependencies, network isolation, and data persistence strategies was crucial. The healthcheck and depends_on configuration ensured reliable service startup order, preventing race conditions.

### Production Considerations
Deploying Gitea revealed the practical aspects of production-ready deployments. Configuring proper port mappings, especially the SSH port strategy, demonstrated how to work within system constraints while maintaining functionality. The volume configuration for data persistence highlighted the difference between development and production deployments.

### DevOps Skills Development
This exercise strengthened my documentation and troubleshooting skills. Creating comprehensive deployment instructions and anticipating potential issues helped me think from an end-user perspective. The process of testing each component systematically improved my debugging methodology and reinforced the importance of validation in infrastructure deployment.

---