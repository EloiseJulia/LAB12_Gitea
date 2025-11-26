# Gitea Deployment

**Student:** [Your Name]  
**Student ID:** [Your Student ID]  
**Date:** [Completion Date]

## Project Description

This project deploys a self-hosted Gitea Git server with PostgreSQL database and full SSH support. Gitea is a lightweight code hosting solution similar to GitHub and Gitee, but can be fully controlled on your own server.

## Architecture

### Service Components
- **Gitea**: Git server and web interface
- **PostgreSQL**: Database service

### Port Configuration
- Web UI: localhost:3000
- SSH Git operations: localhost:2222
- PostgreSQL: Not exposed to host (internal network only)

### Data Persistence
- `gitea-data`: Stores Git repositories and Gitea data
- `postgres-data`: Stores database data

## Deployment Instructions

### Prerequisites
- Docker and Docker Compose installed
- At least 2GB available memory
- Ports 3000 and 2222 available

### Step 1: Clone and Setup
```bash
git clone [repository URL]
cd lab12-work
```

### Step 2: Configuration
```bash
cp .env.example .env
# Edit .env file with strong passwords
nano .env
```

### Step 3: Deploy
```bash
docker compose up -d
```

### Step 4: Initial Setup
1. Access http://localhost:3000
2. Complete the installation wizard
3. Create administrator account

### Step 5: SSH Configuration
```bash
# Generate SSH key
ssh-keygen -t ed25519 -C "your_email@example.com"

# Add public key to Gitea
cat ~/.ssh/id_ed25519.pub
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
# Expected: Successful authentication message
```

### Test Git Operations
```bash
git clone ssh://git@localhost:2222/username/test-repo.git
cd test-repo
echo "test" > file.txt
git add file.txt
git commit -m "Test commit"
git push origin main
```

## Troubleshooting

### Problem 1: Database Connection Failed
**Symptom:** Gitea startup fails, logs show database connection errors  
**Cause:** PostgreSQL password mismatch or database service not ready  
**Solution:** Ensure consistent passwords in .env file, add healthcheck to ensure startup order

### Problem 2: SSH Connection Refused
**Symptom:** Git clone via SSH fails  
**Cause:** Port mapping error or SSH key not properly added  
**Solution:** Check port 2222 mapping, verify SSH public key added to Gitea

### Problem 3: Web Interface Inaccessible
**Symptom:** Browser cannot connect to localhost:3000  
**Cause:** Containers not running or port occupied  
**Solution:** Check container status, confirm port 3000 available

## Security Considerations

- Use strong passwords and keys
- Do not expose database ports to external networks
- Regularly backup volume data
- Run containers as non-root users

## What I Learned

Through this exercise, I gained a deep understanding of deploying and managing multi-container applications. I learned how to configure complex port mappings, especially SSH port redirection, which is crucial for Git operations.

I mastered configuring service dependencies and health checks in Docker Compose, ensuring the database is ready before the application starts. Implementing data persistence through volumes helped me understand the importance of data management in production environments.

Most importantly, I developed the ability to read official documentation and solve problems independently. When encountering issues, by checking logs, validating configurations, and systematic debugging, I was able to identify and resolve various deployment problems. These skills are essential for DevOps work.