# Gitea Deployment

**Student:** Victor  
**Student ID:** 2023905933  
**Date:** 2025-11-26  

## Project Description
This project focuses on deploying a fully self-hosted Git service using Gitea with Docker Compose.  
As part of Lab 12, the objective is to set up the Gitea service, configure SSH-based authentication, test repository operations such as   cloning and pushing, and ensure that all data remains persistent across container restarts.  
Through this deployment, a functional and stable version-control platform is created for personal or small-team development use.  

## Architecture
The deployment follows a two-container architecture managed by Docker Compose.  
Each service runs independently but is connected through an internal Docker network to enable reliable communication。  

## Services
The deployment consists of two core services managed through Docker Compose:

1. PostgreSQL (db)
Acts as the backend database storing all Gitea metadata, including users, repositories, issues, and configuration.
Runs using the image postgres:15-alpine.
Exposes its service only internally within the Docker network.
Initialized before Gitea to avoid connection errors.

2. Gitea (gitea)
The main Git hosting service providing the web UI, SSH Git operations, and repository management.
Runs using gitea/gitea:latest.
Communicates with PostgreSQL via the internal service name db.
Stores repositories, SSH keys, logs, and configuration files inside the container’s /data directory.

## Ports
To ensure proper access to different functions of the application, the following ports are mapped:

3000 → Web UI
3000:3000
Used to access the Gitea web interface from a browser.

2222 → SSH for Git
2222:22
Allows cloning and pushing repositories using SSH.
Port 2222 is used instead of 22 to prevent conflicts with the host machine’s own SSH daemon.

5432 → PostgreSQL (internal only)
Not exposed to the host for security.
Only accessible inside the Docker network.

## Volumes
Two Docker named volumes are used to ensure data is preserved across container restarts or re-deployments:

1. postgres_data
Mounted at: /var/lib/postgresql/data
Stores all database-related records.
Ensures users, repositories, and issue metadata persist even if the container is recreated.

2. gitea_data
Mounted at: /data
Stores:
Git repositories
SSH keys
Application logs
App configuration (app.ini)
Guarantees repository data and server settings remain intact between deployments.

## Deployment Instructions

### Prerequisites
- Docker & Docker Compose installed
- Internet connectivity
- Unix‑based OS (recommended)

### Step 1: Clone and Setup
```bash
git clone https://gitee.com/professor_baptiste/lab12_-gitea
cd lab12_-gitea
git chekout -b 2023905933
```

### Step 2: Configuration
```bash
cp .env.example .env
nano .env
```

### Step 3: Deploy
```bash
docker compose up -d
docker compose logs -f
```
Wait for the message: **“Gitea is running”**  
Then check status:
```bash
docker compose ps
```

### Step 4: Initial Setup
Open browser and complete installation:  
🔗 `http://localhost:3000`
- Configure database (auto‑filled from .env)
- Set site title
- Create admin user
- Finish installation

### Step 5: SSH Configuration
Generate an SSH key pair on the client machine:
```bash
ssh-keygen -t ed25519 -C "your_email@example.com"
```

Copy the public key content (this is the part you need to paste into Gitea):
```bash
cat ~/.ssh/id_ed25519.pub
```

Add the **public key** to Gitea Web UI → *User Settings → SSH Keys*

Test SSH authentication:
```bash
ssh -T git@localhost -p 2222
```
Expected message:  
**“Hi there, <username>! You've successfully authenticated…”**

Test repository operations:
```bash
git clone ssh://git@localhost:2222/username/test.git
cd test
echo "test" > file.txt
git add file.txt
git commit -m "Test commit"
git push origin main
```

## Testing

### Test Web Access
```bash
curl -I http://localhost:3000
```

### Test SSH Access
```bash
nc -zv localhost 2222
ssh -T git@localhost -p 2222
```

### Test Git Operation
```bash
git clone ssh://git@localhost:2222/username/test.git
cd test
echo "# Test" >> README.md
git add README.md
git commit -m "Test push"
git push
```

## Troubleshooting

1. SSH Authentication Fails (permission denied (publickey))  
Symptom:
Running ssh -T git@localhost -p 2222 or git clone results in:
```bash
Permission denied (publickey).
```
Cause:  
The public key was not uploaded to the Gitea account, or the wrong SSH key file was used.  
In some cases, the clone URL incorrectly uses port 22 instead of 2222.

Solution:

Verify you copied the correct public key:
```bash
cat ~/.ssh/id_ed25519.pub
```
Add it in Gitea → User Settings → SSH Keys

Ensure your Git remote uses the correct port:
```bash
ssh://git@localhost:2222/username/repo.git
```

2. Database Connection Failure During Startup
Symptom:  
The Gitea container repeatedly restarts, or you see errors in logs like:  
```bash
Failed to connect to database
dial tcp: connect: connection refused
```

Cause:  
Database credentials in .env do not match the environment variables inside the database container,   
or MariaDB has not fully initialized when Gitea starts.  

Solution:  
Inspect DB logs: 
```bash
docker compose logs mariadb
```

Regenerate credentials if needed and update .env
Restart Gitea after DB is ready:
```bash
docker compose restart gitea
```

3. Missing Repositories After Restart
Symptom:  
After running docker compose down and up -d, repositories or settings appear missing.  

Cause:  
The Docker volumes were misconfigured or overwritten, causing Gitea to start with empty storage.  

Solution:  
Confirm the correct volume names exist:  
```bash
docker volume ls
```
Ensure gitea_data and gitea_db are mapped properly in docker-compose.yml  
Recreate the containers without deleting volumes:  
```bash
docker compose up -d
```

## Security Considerations
- Strong passwords generated for all secrets  
- SSH authentication enabled, no password‑based Git access  
- Private keys stored only on local machine  
- Gitea container not run as root  

## What I Learned
During this lab, I gained practical experience in deploying self‑hosted development services using Docker Compose, learning how containers  interact and communicate via service names in a multi-container setup. I also practiced configuring dependencies between services, ensuring  Gitea starts only after the database is ready.

I developed skills in SSH key management and authentication, understanding how public-key cryptography secures Git operations without  relying on passwords. Testing and troubleshooting SSH connections helped me see the importance of correct port mapping and key configuration.

This lab highlighted the value of persistent storage, as Docker volumes ensured repositories and configuration data survived container  restarts. I also strengthened my troubleshooting abilities, learning to read container logs, check service statuses, and systematically  diagnose issues such as database failures or permission errors.

Finally, this experience gave me a deeper appreciation for self-hosted development infrastructure and end-to-end system management,  reinforcing my confidence in deploying, operating, and securing containerized applications.  
