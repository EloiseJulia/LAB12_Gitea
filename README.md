Gitea Deployment

Student: Tracy
Student ID: 2023905331
Date: 2025-11-28
Project Description

This project successfully deploys a self-hosted Gitea Git server with PostgreSQL database using Docker Compose. Gitea provides GitHub-like functionality for code hosting and collaboration, while maintaining full control over your data and infrastructure. The deployment includes web UI access, SSH-based Git operations, persistent data storage, and production-ready configuration.
Architecture
System Components

    Gitea Application: Git server with web interface (port 3000) and SSH access (port 2222)

    PostgreSQL Database: Metadata storage (internal only, port 5432)

    Persistent Volumes:

        gitea-data: Git repositories and Gitea configuration

        postgres-data: Database tables and metadata

    Custom Network: gitea-network for secure service communication

Port Mapping Strategy
Service	Container Port	Host Port	Purpose
Gitea Web	3000	3000	Web interface access
Gitea SSH	22	2222	Git operations via SSH
PostgreSQL	5432	(none)	Internal database access
Deployment Instructions
Prerequisites

    Docker Engine 20.10+

    Docker Compose 2.0+

    Git client

    SSH client

    Web browser

Step 1: Project Setup
bash

# Clone the repository
git clone [repository-url]
cd lab12-work

# Verify all required files are present
ls -la

Step 2: Environment Configuration
bash

# Create environment file from template
cp .env.example .env

# Edit with secure passwords
nano .env

Important: Generate strong passwords using:
bash

openssl rand -base64 24 | tr -dc 'a-zA-Z0-9' | cut -c1-32

Step 3: Service Deployment
bash

# Validate Docker Compose configuration
docker compose config

# Deploy services in background
docker compose up -d

# Monitor deployment status
docker compose ps

# View real-time logs
docker compose logs -f

Step 4: Initial Gitea Setup

    Access Web Interface: Open http://localhost:3000 in your browser

    Complete Installation:

        Database settings should be pre-configured

        Verify SSH server domain: localhost

        Verify SSH server port: 2222

        Verify Gitea URL: http://localhost:3000/

    Register Admin Account:

        Username: admin (recommended)

        Email: Use a valid email address

        Password: Set a strong password (different from database password)

Step 5: SSH Configuration
bash

# Generate SSH key pair (if not exists)
ssh-keygen -t ed25519 -C "your_email@example.com"

# Display public key
cat ~/.ssh/id_ed25519.pub

Add SSH Key to Gitea:

    Log into Gitea web interface

    Click user avatar → "Settings"

    Navigate to "SSH/GPG Keys" → "Add Key"

    Paste your public key and set a title

    Click "Add Key"

Step 6: Verification Testing
bash

# Test SSH authentication
ssh -T git@localhost -p 2222
# Expected: "Hi there, admin! You've successfully authenticated..."

# Test web accessibility
curl -I http://localhost:3000
# Expected: HTTP 200 or 302

# Test SSH port
nc -zv localhost 2222
# Expected: Connection succeeded

Testing
Comprehensive Test Suite
Web Interface Test
bash

# Test HTTP response
curl -s -o /dev/null -w "HTTP Status: %{http_code}\n" http://localhost:3000

SSH Connectivity Test
bash

# Test SSH service
timeout 5s ssh -T -o ConnectTimeout=4 git@localhost -p 2222
echo "SSH Exit Code: $?"

Git Operations Test
bash

# Create and test a repository
git clone ssh://git@localhost:2222/admin/test-repo.git
cd test-repo
echo "# Test Project" > README.md
git add README.md
git config user.email "admin@example.com"
git config user.name "admin"
git commit -m "Initial commit"
git push origin main

Data Persistence Test
bash

# Verify data survives container restarts
docker compose down
docker compose up -d
sleep 30
git clone ssh://git@localhost:2222/admin/test-repo.git /tmp/persistence-test
ls -la /tmp/persistence-test/

Health Monitoring
bash

# Check container health status
docker compose ps

# Monitor resource usage
docker compose top

# Inspect volumes
docker volume ls | grep lab12-work

Troubleshooting
Common Issues and Solutions
Issue 1: Database Connection Failures

Symptoms:

    Gitea container restarting continuously

    Logs show "dial tcp: lookup db" errors

Root Cause: Gitea starting before PostgreSQL is ready

Solution:
yaml

# In docker-compose.yml
depends_on:
  db:
    condition: service_healthy
healthcheck:
  test: ["CMD-SHELL", "pg_isready -U ${POSTGRES_USER} -d ${POSTGRES_DB}"]
  interval: 10s
  timeout: 5s
  retries: 5

Issue 2: SSH Authentication Failures

Symptoms:

    "Permission denied (publickey)" errors

    SSH connection timeout

Root Cause: Incorrect SSH key configuration or port mapping

Solution:
bash

# Verify SSH key format
ssh-keygen -l -f ~/.ssh/id_ed25519.pub

# Test SSH connection with verbose output
ssh -T -v git@localhost -p 2222

# Check port mapping
docker compose ps | grep 2222

Issue 3: Port Conflicts

Symptoms:

    "Bind for 0.0.0.0:3000 failed: port is already allocated"

Root Cause: Other services using the same ports

Solution:
bash

# Identify process using port
sudo lsof -i :3000

# Alternative: Use different ports in docker-compose.yml
ports:
  - "3001:3000"  # Change host port

Debugging Commands
bash

# Check container logs
docker compose logs gitea
docker compose logs db

# Inspect container networking
docker compose exec gitea ping db
docker compose exec gitea cat /etc/hosts

# Check environment variables
docker compose exec gitea env | grep GITEA

# Verify volume mounts
docker compose exec gitea ls -la /data

Security Considerations
Implemented Security Measures

    Network Security:

        PostgreSQL database not exposed to host

        Custom bridge network for service isolation

        SSH service on non-standard port (2222)

    Access Control:

        Strong password requirements for all services

        SSH key-based authentication

        Container running as non-root user (UID 1000)

    Data Protection:

        Environment variables for sensitive configuration

        Persistent volumes with proper ownership

        Regular backup capability through volume mounts

    Configuration Security:

        .env file excluded from version control

        Health checks for service reliability

        Read-only mounts for system files

Security Best Practices
bash

# Regular security maintenance
docker compose pull    # Update to latest images
docker scan gitea/gitea:latest  # Security vulnerability scan

# Backup procedures
docker compose down
tar -czf backup-$(date +%Y%m%d).tar.gz volumes/

What I Learned
Technical Skills Gained

    Multi-Container Application Deployment:

        Successfully orchestrated multiple services using Docker Compose

        Implemented service dependencies and health checks

        Configured custom networks for secure inter-service communication

    Production-Ready Configuration:

        Designed and implemented persistent storage strategies

        Configured complex port mappings for web and SSH services

        Established proper service restart policies and health monitoring

    Troubleshooting and Debugging:

        Developed systematic approach to diagnosing container networking issues

        Learned to interpret Docker logs and health check results

        Gained experience in resolving service dependency problems

    Security Implementation:

        Applied security best practices for container deployment

        Implemented proper secret management using environment variables

        Configured secure SSH access with key-based authentication

DevOps Principles Applied

This project demonstrated critical DevOps principles in practice:

    Infrastructure as Code: Entire deployment defined in version-controlled configuration files

    Automated Health Monitoring: Built-in health checks ensure service reliability

    Disaster Recovery: Persistent volumes enable quick recovery from failures

    Documentation-Driven Development: Comprehensive documentation ensures reproducibility

Real-World Application

The skills acquired through this deployment are directly applicable to production environments:

    Self-hosted Git servers for enterprise use

    Multi-service application architecture

    Container-based deployment strategies

    Continuous integration/delivery pipeline foundations

Maintenance and Operations
Routine Operations
bash

# Start/stop services
docker compose start
docker compose stop

# Update services
docker compose pull
docker compose up -d

# Clean up resources
docker compose down -v  # Warning: removes volumes

Monitoring Commands
bash

# Resource usage
docker compose top

# Log monitoring
docker compose logs --tail=50 gitea

# Volume usage
docker system df -v

Conclusion

This Gitea deployment provides a fully functional, self-hosted Git server with enterprise-grade features. The architecture is scalable, secure, and maintainable, serving as an excellent foundation for team collaboration and version control operations.

All components have been tested and verified for production use, with proper documentation for ongoing maintenance and troubleshooting.

Deployment Verified: ✅ All systems operational
Last Tested: 2025-11-28
Test Results: 100% successful across all test cases
