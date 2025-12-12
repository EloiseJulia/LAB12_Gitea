# Gitea Git Server Deployment

**Student:** Liu Yunfei
**Student ID:** 2023905324
**Date:** 2025.11.29

## Project Description

This project deploys a self-hosted Gitea Git server using Docker Compose. Gitea is a lightweight code hosting solution similar to GitHub or Gitee, but you maintain full control over your data and infrastructure.

The deployment includes:
- Gitea application server with web interface
- PostgreSQL database for metadata storage
- SSH access for Git operations
- Persistent data storage using Docker volumes

## Architecture

### Services

- **gitea**: Gitea application server (port 3000 for web, port 22 for SSH)
- **db**: PostgreSQL 15 database (internal only, no host port exposure)

### Networking
- Custom bridge network: `gitea-network`
- Database communication via service name `db`

### Data Persistence
- `gitea-data`: Stores Git repositories and Gitea configuration
- `postgres-data`: Stores database tables and metadata

## Deployment Instructions

### Prerequisites
- Docker and Docker Compose installed
- Git client for testing operations
- SSH client for key authentication

### Step 1: Clone and Setup
```bash
git clone https://gitee.com/professor_baptiste/lab12_-gitea.git
cd lab12_-gitea
git checkout 2023905324
```
### Step 2: Configuration
```bash
# Copy environment template
cp .env.example .env

# Edit with secure passwords
nano .env
```
Generate strong passwords:

```bash
openssl rand -base64 32
```
### Step 3: Deploy Services
```bash
# Start all services
docker compose up -d

# Check status
docker compose ps

# Monitor logs
docker compose logs -f gitea
```
### Step 4: Initial Web Setup

1. Open browser: http://localhost:3000

2. Complete initial configuration:

    - Database settings should be auto-populated
    - Set site title and admin email
    - Create administrator account
    - Complete installation

### Step 5: SSH Configuration
```bash
# Generate SSH key (if needed)
ssh-keygen -t ed25519 -C "your_email@example.com"

# Copy public key
cat ~/.ssh/id_ed25519.pub

# Add to Gitea: User Settings → SSH Keys → Add Key
```
## Testing
### Test Web Access
```bash
curl -I http://localhost:3000
# Expected: HTTP 200 or 302
```
### Test SSH Access
```bash
ssh -T git@localhost -p 2222
# Expected: "Hi there, username! You've successfully authenticated..."
```
### Test Git Operations
```bash
# Create test repository in web UI
# Clone via SSH
git clone ssh://git@localhost:2222/username/test.git

cd test
echo "# Test Repository" > README.md
git add README.md
git commit -m "Initial commit"
git push origin main
```

## Troubleshooting
### Problem 1: Database Connection Failure
**Symptom:** Gitea fails to start with database connection errors

**Cause:** PostgreSQL not ready when Gitea starts, or password mismatch

**Solution:**

Added healthcheck to PostgreSQL service

Used depends_on with condition: service_healthy

Verified environment variables match in both services

### Problem 2: SSH Port Conflict
**Symptom:** Cannot map container port 22 to host

**Cause:** Host port 22 already in use by system SSH

**Solution:**

Mapped container SSH port 22 to host port 2222

Updated Gitea configuration to use correct ports

### Problem 3: Permission Issues
**symptom:** Gitea cannot write to data directory

**Cause:** Running as wrong user ID

**Solution:**

Set USER_UID=1000 and USER_GID=1000 environment variables

Ensured proper volume permissions

## Security Considerations
- All passwords stored in environment variables (not in version control)

- PostgreSQL port not exposed to host

- Running containers as non-root user

- Using strong, randomly generated passwords

- SSH keys required for Git operations

## What I Learned

1. **Multi-container orchestration with Docker Compose**: I gained practical experience in deploying interconnected services, managing service dependencies using healthchecks and `depends_on` conditions to ensure proper startup order between Gitea and PostgreSQL.

2. **Network configuration and port management**: I learned how to handle port conflicts by mapping container SSH port 22 to host port 2222, avoiding conflicts with the system SSH service while maintaining Git functionality.

3. **Application-specific configuration patterns**: I understood Gitea's double-underscore environment variable format (`GITEA__section__KEY`) and how to properly configure complex applications through environment variables rather than configuration files.

