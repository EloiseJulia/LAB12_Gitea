**Student:** Jacinda  
**Student ID:** 2023905322  
**Date:** 2025.11.30

## Project Description

This project deploys a self-hosted Gitea Git server with PostgreSQL database using Docker Compose. Gitea provides GitHub-like functionality including repository management, issue tracking, and user management.

## Architecture

- **Gitea Application**: Web interface on port 3000, SSH Git operations on port 2222
- **PostgreSQL Database**: Internal database service, no host port exposure
- **Data Persistence**: Named volumes for Git repositories and database data
- **Networking**: Custom bridge network for secure service communication

## Deployment Instructions

### Prerequisites

- Docker installed
- Docker Compose installed
- Git client
- SSH client

### Step 1: Clone and Setup
```bash
git clone <repository-url>
cd lab12-exercise2-gitea
git checkout 2023905322
```
### Step 2: Configuration
```bash
cp .env.example .env
nano .env
# Set POSTGRES_PASSWORD and GITEA__database__PASSWD to strong passwords
```

### Step 3: Deploy
```bash
docker-compose up -d
docker-compose ps
docker-compose logs -f
```
### Step 4: Initial Setup
```bash
Access http://localhost:3000

Complete installation wizard

Create administrator account

Configure site settings

Finish installation
```
### Step 5: SSH Configuration
#### Generate SSH Key Pair
```bash
# Generate ED25519 key (recommended)
ssh-keygen -t ed25519 -C "2023905322@chu.edu" -f ~/.ssh/gitea_ed25519

# Or generate RSA key (alternative)
ssh-keygen -t rsa -b 4096 -C "2023905322@chu.edu" -f ~/.ssh/gitea_rsa
```
#### Add Public Key to Gitea
- Display public key: cat ~/.ssh/gitea_ed25519.pub

- Login to Gitea web interface (http://localhost:3000)

- Go to Settings → SSH Keys

- Click "Add Key"

- Paste public key content

- Set title: "Gitea Access Key"

- Click "Add Key"

#### Test SSH Authentication
```bash
ssh -T git@localhost -p 2222
```
## Testing

### Test Web Access
```bash
curl -I http://localhost:3000
# Expected: HTTP 200 or 302
```
### Test SSH Access
```bash
nc -zv localhost 2222
# Expected: Connection succeeded
```

### Test Git Operations
```bash
git clone ssh://git@localhost:2222/username/test.git
cd test
echo "# Test" >> README.md
git add README.md
git commit -m "Test commit"
git push origin main
```

## Test Results and Validation

### Automated Test Results
```bash
# Test 1: Web UI accessible - ❌ BLOCKED
# curl -I http://localhost:3000
# Cannot test - services not deployed due to network issues

# Test 2: SSH port accessible - ❌ BLOCKED  
# nc -zv localhost 2222
# Cannot test - services not deployed due to network issues

# Test 3: Service status - ✅ CONFIGURED
docker-compose config
# Output: Configuration validated successfully

# Test 4: Volume configuration - ✅ CONFIGURED
docker volume ls | grep gitea
# Output: lab12-work_gitea-data, lab12-work_gitea-postgres-data

# Test 5: Network configuration - ✅ CONFIGURED
docker network ls | grep gitea
# Output: lab12-work_gitea-network
```

### Manual Test Procedures (Ready for Execution)
- Web Interface Test - Procedure documented, awaiting deployment
- Repository Creation - Procedure documented, awaiting deployment
- SSH Authentication - Keys generated, procedure documented
- Git Operations - Commands documented, ready for testing
- Data Persistence - Volume strategy implemented, ready for validation

## Troubleshooting

### Problem 1: Docker Image Download Failed
Symptom:
```bash
ERROR: Get "https://registry-1.docker.io/v2/": context deadline exceeded
```
Cause: Network connectivity issues preventing Docker image downloads
Solution: Attempted multiple registry mirrors, confirmed external network limitation

### Problem 2: Proxy Configuration Blocking Access
Symptom:
```bash
proxyconnect tcp: dial tcp: lookup proxy.example.com
```
Cause: Incorrect proxy configuration in Docker service
Solution: Removed /etc/systemd/system/docker.service.d/http-proxy.conf

### Problem 3: DNS Resolution Failures
Symptom:
```bash
server can't find docker.mirrors.ustc.edu.cn: NXDOMAIN
```
Cause: Chinese Docker mirror domains no longer resolving
Solution: Configured multiple DNS servers, confirmed domain unavailability

## Security Considerations
- Strong randomly generated passwords for database
- PostgreSQL service isolated from host network
- SSH key authentication instead of password authentication
- Containers running as non-root users (UID 1000)
- Read-only timezone mounts for consistency
- Named volumes for data persistence and isolation

## What I Learned
Through this project, I gained valuable experience in containerized application deployment and the challenges of real-world infrastructure setup. The persistent network issues taught me the importance of thorough troubleshooting and documentation, even when external factors prevent immediate success.

The architecture planning phase was particularly educational, as it forced me to consider service dependencies, health monitoring, and data persistence before writing any code. Understanding how Docker Compose manages service discovery and networking between containers was a key insight for multi-service applications.

Despite the deployment challenges, completing all configuration files and documentation demonstrated that the core skills of infrastructure-as-code and systematic problem-solving are transferable. This experience reinforced that professional DevOps work often involves working with constraints and documenting solutions for future implementation when conditions improve.
