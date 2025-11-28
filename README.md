# Test Repository
Gitea Self-Hosted Git Server Deployment
Student: [John]
Student ID: [2023902040]
Date: 2025.11.28

Project Description
This project uses Docker Compose to deploy a complete Gitea Git server, including:

Gitea latest version

PostgreSQL 15 database

SSH access support

Data persistence storage

Gitea is a lightweight self-hosted Git service, similar to GitHub and Gitee, but completely under your control.

Architecture
Service Components
gitea: Gitea application server (port 3000)

db: PostgreSQL database (internal port 5432)

Network Architecture
text
Browser → :3000 → Gitea Web UI
Git CLI → :2222 → Gitea SSH
    ↓
Gitea Container ↔ PostgreSQL Container
    ↓            ↓
 gitea-data   postgres-data
Port Mappings
3000:3000 - Gitea Web interface

2222:22 - Gitea SSH service (Git operations)

Deployment Instructions
Prerequisites
Docker 20.10+

Docker Compose 2.0+

At least 2GB available memory

At least 5GB available disk space

Step 1: Clone and Setup
bash
# Clone the project (adjust according to actual repository)
git clone <repository-url>
cd lab12-exercise2-gitea
Step 2: Environment Configuration
bash
# Copy environment template
cp .env.example .env

# Edit environment variables
nano .env
Set strong passwords in the .env file:

POSTGRES_PASSWORD

GITEA_DB_PASSWORD

GITEA_SECRET_KEY

Command to generate strong passwords:

bash
openssl rand -base64 32
Step 3: Deploy Services
bash
# Quick deployment
chmod +x deploy.sh
./deploy.sh

# Or manual deployment
docker compose up -d
Step 4: Initial Setup
Visit http://localhost:3000

Complete initial configuration:

Database settings: Automatically configured

Site title: Set your site name

Server domain: localhost

Gitea base URL: http://localhost:3000/

Create administrator account

Complete installation

Step 5: SSH Configuration
Refer to SSH_SETUP.md for detailed steps.

Testing
Test Web Access
bash
curl -I http://localhost:3000
# Expected: HTTP 200 or 302
Test SSH Access
bash
nc -zv localhost 2222
# Expected: Connection succeeded
Test Git Operations
bash
# Clone repository
git clone ssh://git@localhost:2222/username/test-repo.git

# Push changes
cd test-repo
echo "test" > file.txt
git add file.txt
git commit -m "Test commit"
git push origin main
Run Complete Test Suite
bash
chmod +x test.sh
./test.sh
Management Commands
Common Docker Compose Commands
bash
# Start services
docker compose up -d

# Stop services
docker compose down

# View logs
docker compose logs -f gitea
docker compose logs -f db

# Restart services
docker compose restart

# Check status
docker compose ps

# Enter containers
docker compose exec gitea bash
docker compose exec db psql -U gitea -d gitea
Backup and Recovery
bash
# Backup database
docker compose exec db pg_dump -U gitea gitea > backup.sql

# Backup Gitea data
sudo tar -czf gitea-backup.tar.gz $(docker volume inspect lab12-exercise2-gitea_gitea-data | jq -r '.[0].Mountpoint')