Here's a comprehensive English README.md for your Gitea deployment project:

```markdown
# Gitea Self-Hosted Git Server Deployment

**Student:** Noah
**Student ID:** 2023901706  


## Project Overview

This project demonstrates the deployment of a self-hosted Git server using Gitea with PostgreSQL database. Gitea is a lightweight, open-source Git service that provides similar functionality to GitHub or GitLab but can be hosted on your own infrastructure.

## Architecture

```
┌────────────────────────────────────────┐
│           Host Machine                 │
│                                        │
│  Browser → :3000 → Gitea Web UI       │
│  Git CLI → :2222 → Git Push/Pull      │
└─────────────┬──────────────────────────┘
              │
     ┌────────┴────────┐
     ▼                 ▼
┌──────────┐      ┌──────────┐
│  Gitea   │─────→│PostgreSQL│
│ Container│      │ Container│
└──────────┘      └──────────┘
     │                  │
     ▼                  ▼
gitea-data      postgres-data
(repositories)  (metadata)
```

### Services Deployed
- **Gitea Application**: Web-based Git repository manager
- **PostgreSQL Database**: Persistent data storage for Gitea metadata
- **SSH Server**: Git operations over SSH protocol

### Port Mapping
| Service | Container Port | Host Port | Purpose |
|---------|---------------|-----------|---------|
| Gitea Web | 3000 | 3000 | Web interface |
| Gitea SSH | 22 | 2222 | Git operations |
| PostgreSQL | 5432 | (not exposed) | Internal database |

## Prerequisites

- Docker Engine (version 20.10.0 or higher)
- Docker Compose (version 2.0.0 or higher)
- Git client
- SSH client
- Web browser

## Quick Start

### 1. Clone and Setup
```bash
# Clone the repository (if applicable)
git clone [repository-url]
cd lab12-gitea

# Switch to your branch
git checkout 2023901706
```

### 2. Environment Configuration
```bash
# Copy environment template
cp .env.example .env

# Edit with secure passwords
nano .env
```

**Important**: Generate strong passwords for database credentials:
```bash
openssl rand -base64 32
```

### 3. Deployment
```bash
# Start services in detached mode
docker compose up -d

# Check service status
docker compose ps

# Monitor logs
docker compose logs -f
```

### 4. Initial Setup
1. Open web browser: http://localhost:3000
2. Complete the installation wizard:
   - Database settings should be pre-configured
   - Set site title and administrator account
   - Configure server settings as needed

### 5. SSH Configuration
```bash
# Generate SSH key (if you don't have one)
ssh-keygen -t ed25519 -C "your_email@example.com"

# Display public key
cat ~/.ssh/id_ed25519.pub

# Add public key to Gitea:
# 1. Login to Gitea web interface
# 2. Go to Settings → SSH/GPG Keys
# 3. Add new key with your public key
```

### 6. Test SSH Connection
```bash
# Test authentication
ssh -T git@localhost -p 2222
# Expected: "Hi there, username! You've successfully authenticated..."
```

## Usage Examples

### Create and Clone Repository
```bash
# Create repository via web UI, then clone:
git clone ssh://git@localhost:2222/username/test-repo.git
cd test-repo

# Or clone via HTTP:
git clone http://localhost:3000/username/test-repo.git
```

### Standard Git Workflow
```bash
# Make changes and commit
echo "# My Project" > README.md
git add README.md
git config user.email "you@example.com"
git config user.name "Your Name"
git commit -m "Initial commit"

# Push to remote
git push origin main
```

## Testing and Validation

### Basic Health Checks
```bash
# Test web interface
curl -I http://localhost:3000
# Expected: HTTP 200 or 302

# Test SSH port
nc -zv localhost 2222
# Expected: Connection succeeded

# Test container health
docker compose ps
# Both services should show "healthy" or "running"
```

### Data Persistence Test
```bash
# Stop services
docker compose down

# Restart services
docker compose up -d

# Verify data persists
curl http://localhost:3000
# Your repositories and data should still be accessible
```

## Configuration Details

### Environment Variables
Key environment variables used in deployment:

**PostgreSQL:**
- `POSTGRES_USER`: Database username
- `POSTGRES_PASSWORD`: Database password
- `POSTGRES_DB`: Database name

**Gitea:**
- `GITEA__database__DB_TYPE`: Database type (postgres)
- `GITEA__database__HOST`: Database connection string
- `GITEA__database__NAME`: Database name
- `GITEA__database__USER`: Database username
- `GITEA__database__PASSWD`: Database password
- `GITEA__server__ROOT_URL`: Application root URL
- `GITEA__server__SSH_PORT`: SSH port inside container

### Volume Configuration
- `postgres-data`: PostgreSQL database files
- `gitea-data`: Gitea configuration and Git repositories

## Troubleshooting

### Common Issues and Solutions

**Issue 1: Database Connection Failed**
```
Error: database connection failed
```
**Solution:**
- Verify PostgreSQL container is healthy: `docker compose ps`
- Check database logs: `docker compose logs db`
- Ensure passwords match in .env file

**Issue 2: Port Already in Use**
```
Error: port 3000 already allocated
```
**Solution:**
- Stop conflicting service or change port mapping in docker-compose.yml
- Check port usage: `netstat -tulpn | grep :3000`

**Issue 3: SSH Connection Refused**
```
ssh: connect to host localhost port 2222: Connection refused
```
**Solution:**
- Verify Gitea container is running: `docker compose ps`
- Check SSH port mapping: `docker compose port gitea 22`

**Issue 4: Permission Denied**
```
Permission denied (publickey)
```
**Solution:**
- Verify SSH key is added to Gitea
- Test SSH key: `ssh-add -l`
- Check SSH agent: `eval "$(ssh-agent -s)"`

### Debugging Commands
```bash
# Check container status
docker compose ps

# View service logs
docker compose logs [service-name]

# Inspect container
docker compose exec gitea bash

# Check network connectivity
docker compose exec gitea ping db

# Verify environment variables
docker compose exec gitea env
```

## Security Considerations

- ✅ Use strong, unique passwords for database
- ✅ Run containers as non-root user (UID 1000)
- ✅ Expose only necessary ports to host
- ✅ Use custom Docker network for service isolation
- ✅ Store sensitive data in .env file (excluded from Git)
- ✅ Regular updates of Docker images

## Maintenance

### Backup and Restore
```bash
# Backup PostgreSQL data
docker compose exec db pg_dump -U gitea gitea > backup.sql

# Backup Gitea data
tar -czf gitea-backup.tar.gz /var/lib/docker/volumes/gitea-data
```

### Updates
```bash
# Pull latest images
docker compose pull

# Restart services with new images
docker compose up -d
```

### Cleanup
```bash
# Stop and remove containers, networks
docker compose down

# Remove volumes (WARNING: deletes all data)
docker compose down -v
```

## What I Learned

### Technical Skills
1. **Docker Compose Multi-Service Deployment**: Learned to orchestrate multiple containers with dependencies and health checks
2. **Service Networking**: Understood how containers communicate via custom Docker networks
3. **Data Persistence**: Implemented volume mounting for persistent data storage
4. **Port Management**: Configured complex port mappings for web and SSH services
5. **Health Monitoring**: Set up health checks to ensure service availability

### DevOps Practices
1. **Infrastructure as Code**: Defined entire deployment in docker-compose.yml
2. **Environment Configuration**: Managed sensitive data through environment variables
3. **Documentation**: Created comprehensive deployment and troubleshooting guides
4. **Security**: Implemented security best practices for container deployment

### Problem Solving
Through this project, I developed debugging skills for container networking, service dependencies, and configuration issues. The experience reinforced the importance of reading official documentation and systematic troubleshooting.

## References

- [Gitea Official Documentation](https://docs.gitea.io/)
- [Docker Compose Reference](https://docs.docker.com/compose/)
- [PostgreSQL Docker Image](https://hub.docker.com/_/postgres)
- [SSH Key Generation Guide](https://docs.github.com/en/authentication/connecting-to-github-with-ssh/generating-a-new-ssh-key)

## License

This project is for educational purposes as part of DevOps coursework.
```

This README provides:
- Complete deployment instructions in English
- Clear architecture overview
- Step-by-step setup guide
- Comprehensive troubleshooting section
- Security considerations
- Learning outcomes

You can copy this directly to your `README.md` file. Just remember to:
1. Replace `[Your Name]` with your actual name
2. Update the date if needed
3. Add any specific issues you encountered during deployment in the troubleshooting section
4. Personalize the "What I Learned" section based on your actual experience