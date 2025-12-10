```markdown
# Gitea Deployment
**Student:** Zander
**Student ID:** 2023905320
**Date:** 2025/11/28

## Project Description
This project deploys a self-hosted Gitea instance using Docker Compose, paired with a PostgreSQL database for data persistence. Gitea is a lightweight, open-source Git service that enables private repository management, SSH/Git integration, and full control over code hosting—eliminating reliance on third-party platforms like GitHub. The deployment uses Docker to ensure isolation, portability, and easy scaling, with persistent volumes to safeguard repository data, user configurations, and database records even when containers are restarted or recreated.


## Architecture
### Core Services
| Service       | Purpose                                  | Port Mapping | Volume Mapping                          |
|---------------|------------------------------------------|--------------|-----------------------------------------|
| Gitea         | Git repository management & web UI       | 3000:3000 (HTTP), 2222:22 (SSH) | `gitea_gitea_data`: Stores Gitea config, logs, and repositories<br>`gitea_postgres_data`: Stores PostgreSQL database |
| PostgreSQL    | Relational database for Gitea metadata   | 5432:5432 (internal only) | `gitea_postgres_data`: Persists database tables (users, repos, permissions) |

### Network
- Gitea and PostgreSQL communicate via Docker's internal bridge network (no external exposure for PostgreSQL).
- Host machine accesses Gitea via `http://192.168.43.21:3000` (web) and `ssh://git@192.168.43.21:2222` (Git operations).
- VM network configured with **Bridged Adapter** to ensure host-VM connectivity (fixed IP: 192.168.43.21).


## Deployment Instructions
### Prerequisites
- A Linux-based virtual machine (Ubuntu 20.04+/Debian) with Docker and Docker Compose installed:
  ```bash
  # Install Docker
  sudo apt update && sudo apt install -y docker.io docker-compose-plugin
  sudo usermod -aG docker $USER && newgrp docker  # Avoid sudo for Docker commands
  ```
- SSH access to the VM (or direct terminal access).
- Firewall ports 3000 (HTTP) and 2222 (SSH) open:
  ```bash
  sudo ufw allow 3000/tcp && sudo ufw allow 2222/tcp && sudo ufw reload
  ```


### Step 1: Clone and Setup
1. Create a project directory and initialize files:
   ```bash
   mkdir -p ~/gitea-deployment && cd ~/gitea-deployment
   # Create required files
   touch docker-compose.yml .env .env.example
   ```


### Step 2: Configuration
#### Create `.env` (local, secure credentials)
```env
# PostgreSQL Configuration
POSTGRES_USER=gitea
POSTGRES_PASSWORD=SecurePostgresPass123! # Replace with your strong password
POSTGRES_DB=gitea

# Gitea Configuration
GITEA__database__DB_TYPE=postgres
GITEA__database__HOST=db:5432
GITEA__database__NAME=gitea
GITEA__database__USER=gitea
GITEA__database__PASSWD=SecurePostgresPass123! # Match PostgreSQL password
```

#### Create `.env.example` (public template, no real secrets)
```env
# PostgreSQL Configuration
POSTGRES_USER=gitea
POSTGRES_PASSWORD=changeme # Replace with secure password in .env
POSTGRES_DB=gitea

# Gitea Configuration
GITEA__database__DB_TYPE=postgres
GITEA__database__HOST=db:5432
GITEA__database__NAME=gitea
GITEA__database__USER=gitea
GITEA__database__PASSWD=changeme # Match PostgreSQL password in .env
```


### Step 3: Deploy
Create `docker-compose.yml`:
```yaml
services:
  db:
    image: postgres:15-alpine
    environment:
      - POSTGRES_USER=${POSTGRES_USER}
      - POSTGRES_PASSWORD=${POSTGRES_PASSWORD}
      - POSTGRES_DB=${POSTGRES_DB}
    volumes:
      - postgres_data:/var/lib/postgresql/data
    restart: always
    networks:
      - gitea_network
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U gitea -d gitea"]
      interval: 5s
      timeout: 5s
      retries: 5

  gitea:
    image: gitea/gitea:latest
    environment:
      - USER_UID=1000
      - USER_GID=1000
      - GITEA__database__DB_TYPE=${GITEA__database__DB_TYPE}
      - GITEA__database__HOST=${GITEA__database__HOST}
      - GITEA__database__NAME=${GITEA__database__NAME}
      - GITEA__database__USER=${GITEA__database__USER}
      - GITEA__database__PASSWD=${GITEA__database__PASSWD}
    volumes:
      - gitea_data:/data
    ports:
      - "3000:3000"
      - "2222:22"
    depends_on:
      db:
        condition: service_healthy
    restart: always
    networks:
      - gitea_network

networks:
  gitea_network:

volumes:
  postgres_data:
  gitea_data:
```

Start the services:
```bash
docker compose up -d
# Verify containers are running (both "Up" with db marked "healthy")
docker compose ps
```


### Step 4: Initial Setup
Access the Gitea web UI via `http://192.168.43.21:3000` and complete:
1. **Database Settings**: Leave fields auto-populated (matches `.env`).
2. **General Settings**:
   - Site Title: `My Private Gitea Server`
   - Repository Root Path: `/data/git/repositories` (default)
   - Server Domain: `192.168.43.21`
   - SSH Port: `2222`
   - Base URL: `http://192.168.43.21:3000/`
3. **Administrator Account**:
   - Username: `zander`
   - Password: `SecureAdminPass456!` (replace with your strong password)
   - Email: `3105181549@qq.com`
4. Click **Install Gitea** (auto-redirect to login after setup).


### Step 5: SSH Configuration
1. **Generate SSH Key** (skip if existing):
   ```bash
   ssh-keygen -t ed25519 -C "3105191549@qq.com"
   # Accept default path (~/.ssh/id_ed25519) and optional passphrase
   ```
2. **Add Public Key to Gitea**:
   - Copy the key: `cat ~/.ssh/id_ed25519.pub`
   - Log into Gitea → Avatar → Settings → SSH/GPG Keys → Paste key → Save.
3. **Test SSH Authentication**:
   ```bash
   ssh -T git@192.168.43.21 -p 2222
   # Expected: "Hi there, zander! You've successfully authenticated..."
   ```


## Testing
### Test 1: Web Access
```bash
# Verify HTTP response
curl -I http://192.168.43.21:3000

# Expected Output:
HTTP/1.1 302 Found
Location: /user/login
Content-Type: text/html; charset=utf-8
```

### Test 2: SSH Port Access
```bash
# Check port connectivity
nc -zv 192.168.43.21 2222

# Expected Output:
Connection to 192.168.43.21 2222 port [tcp/*] succeeded!
```

### Test 3: Git Operations
1. **Create Test Repository** (Web UI):
   - Log into Gitea → New Repository → Name: `test` → Create.
2. **Clone & Push**:
   ```bash
   git clone ssh://git@192.168.43.21:2222/zander/test.git
   cd test
   echo "# Test Repository" >> README.md
   git add README.md
   git commit -m "Initial commit: Add README"
   git push origin main

   # Expected Output:
   Enumerating objects: 3, done.
   Counting objects: 100% (3/3), done.
   Writing objects: 100% (3/3), 226 bytes | 226.00 KiB/s, done.
   Total 3 (delta 0), reused 0 (delta 0), pack-reused 0
   To ssh://192.168.43.21:2222/zander/test.git
    * [new branch]      main -> main
   ```

### Test 4: Data Persistence
```bash
# Stop and restart containers
docker compose down
docker compose up -d
# Verify: Web UI still shows "test" repo and README.md (no data loss)
```

### Test 5: Volume Validation
```bash
# Check Gitea volumes exist
docker volume ls | grep gitea

# Expected Output:
local     gitea_postgres_data
local     gitea_gitea_data
```


## Troubleshooting
### Problem 1: Connection Timed Out to Web UI
**Symptom**: `curl http://192.168.43.21:3000` returns `curl: (7) Failed to connect...`  
**Cause**: VM network in NAT mode (blocked host access) + firewall port closed.  
**Solution**:
1. Shutdown VM → VirtualBox Settings → Network → Set to "Bridged Adapter" (select host’s active network card).
2. Restart VM → Open port: `sudo ufw allow 3000/tcp && sudo ufw reload`.
3. Verify IP: `ip addr show` (confirm 192.168.43.21).


### Problem 2: SSH Permission Denied
**Symptom**: `ssh -T git@192.168.43.21 -p 2222` returns `Permission denied (publickey)`.  
**Cause**: Public key not added to correct user + SSH agent not running.  
**Solution**:
1. Re-copy key: `cat ~/.ssh/id_ed25519.pub` (ensure no extra whitespace).
2. Log into Gitea → Settings → SSH/GPG Keys → Re-add key.
3. Start SSH agent: `eval "$(ssh-agent -s)" && ssh-add ~/.ssh/id_ed25519`.


### Problem 3: Invalid CSRF Token
**Symptom**: "Invalid CSRF Token" when clicking "Install Gitea".  
**Cause**: Stale browser cache/cookies or idle setup page.  
**Solution**:
1. Refresh setup page (F5) to generate new token.
2. Clear cookies for `192.168.43.21` → Restart browser.
3. Complete setup within 5 minutes (no idle time).


### Problem 4: Repository Not Found (Git Clone)
**Symptom**: `git clone ssh://git@192.168.43.21:2222/zander/test.git` returns "not found".  
**Cause**: VM IP changed (from 192.168.1.162) → Gitea Base URL not updated.  
**Solution**:
1. Log into Gitea → Settings → General Settings → Update:
   - Server Domain: `192.168.43.21`
   - Base URL: `http://192.168.43.21:3000/`
2. Restart Gitea: `docker compose restart gitea`.


## Security Considerations
1. **SSH Key Authentication**: Disabled password-based Git access (Gitea default) to prevent brute-force attacks.
2. **Strong Credentials**: Used complex passwords for PostgreSQL/Gitea (avoided weak defaults like "123456").
3. **Firewall Restrictions**: Only exposed ports 3000/2222 (PostgreSQL 5432 is internal-only).
4. **Docker Volumes**: Used named volumes (not bind mounts) to isolate data and manage permissions.
5. **Regular Updates**: Planned to update images: `docker compose pull && docker compose up -d`.


## What I Learned
### 1. Docker Compose for Multi-Service Orchestration
This project taught me to coordinate interdependent services (Gitea + PostgreSQL) with Docker Compose. I learned that **named volumes** are critical for data persistence (without them, repo data is lost on container restart) and that `depends_on: service_healthy` ensures PostgreSQL is ready before Gitea starts (preventing connection errors). Debugging container issues with `docker compose logs` is now my go-to skill for identifying misconfigurations (e.g., typos in `.env`).


### 2. VM-Host Network Connectivity
A key challenge was fixing network access: initial NAT mode blocked host-VM communication, so I switched to **Bridged Adapter** (assigning a LAN IP). Later, an IP change (192.168.1.162 → 192.168.43.21) broke Git operations—this taught me to validate network modes early and update Gitea’s Base URL when IPs change. Tools like `ip addr show` (verify IP) and `nc` (test ports) are now essential for debugging Linux network issues.


### 3. SSH & Self-Hosted Git Workflows
Configuring SSH deepened my understanding of public/private key cryptography: keys are tied to **devices/users (not IPs)**, so IP changes only require updating access addresses (no re-keying). I also fixed common pitfalls: unloaded private keys (via `ssh-add`) and malformed public keys (extra spaces break authentication). Working with Gitea showed me how cloud platforms (like GitHub) abstract complexity—self-hosted services require manual security/persistence management, making me more aware of underlying Git infrastructure.


### 4. Self-Hosted Service Security
This project reinforced that default configurations (e.g., open PostgreSQL ports) are risky. I balanced security and usability: using SSH keys (more secure) required clear documentation, while internal-only PostgreSQL access reduced attack surface. Losing test data after a container restart taught me to **verify volume mounts first**—persistence is non-negotiable for production self-hosted services.


Overall, this project transformed my DevOps skills: from container orchestration to network debugging, and from security hardening to user workflow optimization. It gave me confidence to deploy self-hosted infrastructure—a critical skill for environments where third-party platforms are restricted (e.g., privacy/compliance requirements).
```