# Gitea Git Server Deployment

**Student:** Landy (赵书炜)  
**Student ID:** 2023902038  
**Date:** 2025.11.24

## Project Description

This project uses Docker Compose to deploy a complete Gitea Git server, including:
- Gitea Web interface (port 3000)
- PostgreSQL database (internal network)
- SSH Git access (port 2222)
- Persistent data storage

## Architecture Design

### Service Components
- **Gitea Server**: Provides Git repository management and web interface
- **PostgreSQL Database**: Stores user and repository metadata
- **Data Volumes**: Ensures data persistence
- **Custom Network**: Container communication

### Port Mapping
- Web interface: 3000:3000
- SSH access: 2222:22 (container port 22 mapped to host port 2222)

## Deployment Instructions

### Prerequisites
- Docker Engine 20.10+
- Docker Compose 2.0+
- At least 2GB available memory
- Open ports 3000 and 2222

### Step 1: Clone and Setup
```bash
git clone https://gitee.com/professor_baptiste/lab12_-gitea
cd lab12-work
```

### Step 2: Environment Configuration
```bash
# Copy environment template
cp .env.example .env

# Edit environment variables
nano .env
# Change all passwords to strong passwords
```

### Step 3: Deploy Services
```bash
# Start services
docker compose up -d

# Check status
docker compose ps

# View logs
docker compose logs -f gitea
```

### Step 4: Initial Setup
1. Access http://localhost:3000
2. Complete the first-time installation wizard
3. Create administrator account
4. Verify database connection

### Step 5: SSH Configuration
```bash
# Generate SSH key (if needed)
ssh-keygen -t rsa -b 4096

# Add public key to Gitea
cat ~/.ssh/id_rsa.pub
# Add this public key in Gitea web interface

# Test connection
ssh -T git@localhost -p 2222
```

## Testing

### Web Access Test
```bash
curl -L http://localhost:3000
# Expected: Returns Gitea login page HTML
```

### SSH Access Test
```bash
nc -zv localhost 2222
# Expected: Connection succeeded

ssh -T git@localhost -p 2222
# Expected: Successful authentication message
```

### Git Operations Test
```bash
git clone ssh://git@localhost:2222/username/repo.git
cd repo
echo "test" > file.txt
git add file.txt
git commit -m "Test commit"
git push origin main
```

## Troubleshooting

### Problem 1: Container Startup Failure
**Symptom:** `docker compose ps` shows abnormal container status
**Cause:** Environment variable configuration error or port conflict
**Solution:** Check .env file, ensure ports 3000 and 2222 are not occupied

### Problem 2: Database Connection Failure
**Symptom:** Gitea cannot connect to PostgreSQL
**Cause:** Database service not ready or password mismatch
**Solution:** Use `docker compose logs db` to check database logs, verify password matching

### Problem 3: SSH Connection Refused
**Symptom:** `ssh -T` connection fails
**Cause:** SSH key not configured correctly or wrong port
**Solution:** Verify public key added to Gitea, use port 2222 instead of 22

### Problem 4: Web Interface Inaccessible
**Symptom:** Browser cannot open localhost:3000
**Cause:** Firewall blocking or service not running properly
**Solution:** Check firewall settings, use `docker compose logs gitea` to view logs

### Problem 5: curl -I Returns 405 Method Not Allowed
**Symptom:** Using `curl -I http://localhost:3000` returns HTTP 405 error
**Cause:** Gitea's web server doesn't fully support HEAD method
**Solution:** Use GET request: `curl -L http://localhost:3000`

## Security Considerations

1. **Strong Password Policy**: All passwords use randomly generated high-strength passwords
2. **Principle of Least Privilege**: Database not exposed to external ports
3. **Non-root Operation**: Gitea runs with UID 1000, reducing privileges
4. **Network Isolation**: Uses custom Docker network
5. **Sensitive Information Protection**: .env file added to .gitignore

## What I Learned

Through this experiment, I gained a deep understanding of multi-container application deployment and management. Gitea, as a real Git server application, involves multiple aspects including web services, databases, network configuration, and persistent storage.

The biggest challenge during deployment was understanding network communication and dependency relationships between containers. By configuring health checks and dependency conditions, I ensured the correct startup sequence of services. The SSH port mapping design also helped me understand the difference between host ports and container ports.

Data persistence was another important takeaway. By configuring named volumes, user data and Git repositories are preserved even when containers are restarted or redeployed. This is crucial in real production environments.

This experiment also enhanced my troubleshooting skills. When encountering connection issues, I systematically located and resolved problems by checking container logs, verifying network connectivity, and examining configuration parameters. This debugging approach will be very helpful for future operations work.

Overall, this experiment applied Docker Compose theoretical knowledge to practical scenarios, enhancing my hands-on operational capabilities and problem-solving skills.