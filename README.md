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
- Host machine accesses Gitea via `http://<VM_IP>:3000` (web) and `ssh://git@<VM_IP>:2222` (Git operations).
- VM network configured with **Bridged Adapter** to ensure host-VM connectivity (IP: 192.168.43.21).

## Deployment Instructions
### Prerequisites
- A Linux-based virtual machine (Ubuntu 20.04+/Debian) with Docker and Docker Compose installed:
  ```bash
  # Install Docker
  sudo apt update && sudo apt install -y docker.io docker-compose-plugin
  sudo usermod -aG docker $USER && newgrp docker  # Avoid sudo for Docker commands
  ```
- SSH access to the VM (or direct terminal access).
- A static/persistent VM IP (e.g., 192.168.43.21) with ports 3000 (HTTP) and 2222 (SSH) open in the firewall:
  ```bash
  sudo ufw allow 3000/tcp && sudo ufw allow 2222/tcp && sudo ufw reload
  ```

### Step 1: Clone and Setup
1. Create a project directory and initialize the deployment structure:
   ```bash
   mkdir -p ~/gitea-deployment && cd ~/gitea-deployment
   # Create docker-compose.yml (see Step 3 for content)
   touch docker-compose.yml .env
   ```

### Step 2: Configuration
Create a `.env` file to store sensitive database credentials (replace placeholders with secure values):
```env
# PostgreSQL Configuration
POSTGRES_USER=gitea
POSTGRES_PASSWORD=your_secure_postgres_password
POSTGRES_DB=gitea

# Gitea Configuration
GITEA__database__DB_TYPE=postgres
GITEA__database__HOST=db:5432
GITEA__database__NAME=gitea
GITEA__database__USER=gitea
GITEA__database__PASSWD=your_secure_postgres_password
```

### Step 3: Deploy
Create `docker-compose.yml` with the following content:
```yaml
version: '3.8'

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
      - db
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
# Verify containers are running
docker compose ps  # Should show "Up" for db and gitea
```

### Step 4: Initial Setup
Access the Gitea web UI via `http://192.168.43.21:3000` and complete the following:
1. **Database Settings**: Leave all fields as auto-populated (matches `.env`).
2. **General Settings**:
   - Site Title: Customize (e.g., "My Private Gitea Server")
   - Repository Root Path: `/data/git/repositories` (default)
   - Server Domain: `192.168.43.21`
   - SSH Port: 2222
   - Base URL: `http://192.168.43.21:3000/`
3. **Administrator Account**:
   - Username: [your admin username, e.g., zander]
   - Password: [secure password]
   - Email: [your email]
4. Click **Install Gitea** and wait for setup completion (auto-redirect to login).

### Step 5: SSH Configuration
1. **Generate SSH Key** (skip if existing):
   ```bash
   ssh-keygen -t ed25519 -C "your_email@example.com"
   # Accept default path (~/.ssh/id_ed25519) and optional passphrase
   ```
2. **Add Public Key to Gitea**:
   - Copy the public key: `cat ~/.ssh/id_ed25519.pub`
   - Log into Gitea → Avatar → Settings → SSH/GPG Keys → Add SSH Key → Paste key → Save.
3. **Test SSH Authentication**:
   ```bash
   ssh -T git@192.168.43.21 -p 2222
   # Expected: "Hi there, [username]! You've successfully authenticated..."
   ```

## Testing
### Test Web Access
```bash
# Command to verify HTTP response
curl -I http://192.168.43.21:3000

# Expected Output:
HTTP/1.1 302 Found
Location: /user/login
Content-Type: text/html; charset=utf-8
```

### Test SSH Access
```bash
# Command to check SSH port connectivity
nc -zv 192.168.43.21 2222

# Expected Output:
Connection to 192.168.43.21 2222 port [tcp/*] succeeded!
```

### Test Git Operations
1. **Create a Test Repository** (Web UI):
   - Log into Gitea → New Repository → Name: `test` → Create.
2. **Clone via SSH**:
   ```bash
   git clone ssh://git@192.168.43.21:2222/[username]/test.git
   cd test
   ```
3. **Commit and Push Changes**:
   ```bash
   echo "# Test Repository" >> README.md
   git add README.md
   git commit -m "Initial commit: Add README"
   git push origin main

   # Expected Output:
   Enumerating objects: 3, done.
   Counting objects: 100% (3/3), done.
   Writing objects: 100% (3/3), 226 bytes | 226.00 KiB/s, done.
   Total 3 (delta 0), reused 0 (delta 0), pack-reused 0
   To ssh://192.168.43.21:2222/[username]/test.git
    * [new branch]      main -> main
   ```
4. **Verify Data Persistence**:
   ```bash
   # Stop and restart containers
   docker compose down
   docker compose up -d
   # Re-clone or check Web UI: test repo and README.md remain intact
   ```

## Troubleshooting
### Problem 1: Connection Timed Out to Gitea Web UI
**Symptom**: `curl http://192.168.43.21:3000` returns `curl: (7) Failed to connect to 192.168.43.21 port 3000: Connection timed out`  
**Cause**: VM network was set to NAT mode (not Bridged Adapter), so the host could not reach the VM’s IP. Additionally, the VM’s firewall blocked port 3000.  
**Solution**: 
1. Shutdown the VM → VirtualBox Settings → Network → Set to "Bridged Adapter" (select host’s active network card).
2. Restart the VM and allow port 3000 in the firewall: `sudo ufw allow 3000/tcp && sudo ufw reload`.
3. Verify VM IP with `ip addr show` (updated to 192.168.43.21) and re-test.

### Problem 2: SSH Authentication Failed ("Permission denied")
**Symptom**: `ssh -T git@192.168.43.21 -p 2222` returns `Permission denied (publickey)`.  
**Cause**: The public key was not added to the correct Gitea user account, and the SSH agent was not running (so the private key was not loaded).  
**Solution**:
1. Re-copy the public key: `cat ~/.ssh/id_ed25519.pub` (ensure no extra whitespace).
2. Log into the correct Gitea admin account → Settings → SSH/GPG Keys → Delete invalid keys → Re-add the public key.
3. Start the SSH agent and load the private key:
   ```bash
   eval "$(ssh-agent -s)"
   ssh-add ~/.ssh/id_ed25519
   ```
4. Re-test SSH authentication (success message appears).

### Problem 3: CSRF Token Invalid During Gitea Setup
**Symptom**: Clicking "Install Gitea" returns "Invalid CSRF Token".  
**Cause**: The browser had stale cookies/cache, or the page was open for too long (CSRF token expired).  
**Solution**:
1. Refresh the Gitea setup page (F5) to generate a new CSRF token.
2. Clear browser cookies for `192.168.43.21` and restart the browser.
3. Complete the setup within 5 minutes (avoid leaving the page idle) → Installation succeeds.

### Problem 4: Git Clone Fails ("Repository Not Found")
**Symptom**: `git clone ssh://git@192.168.43.21:2222/zander/test.git` returns `fatal: repository 'ssh://git@192.168.43.21:2222/zander/test.git/' not found`.  
**Cause**: The VM IP changed (from 192.168.1.162 to 192.168.43.21), and the Gitea "Base URL" was not updated (still pointing to the old IP).  
**Solution**:
1. Log into Gitea → Settings → General Settings → Update:
   - Server Domain: `192.168.43.21`
   - Base URL: `http://192.168.43.21:3000/`
2. Restart Gitea: `docker compose restart gitea`
3. Re-run the clone command with the new IP (success).

## Security Considerations
1. **SSH Key Authentication**: Disabled password-based Git access (Gitea default) and enforced SSH key authentication to prevent brute-force attacks on Git operations.
2. **Strong Credentials**: Used complex passwords for PostgreSQL and Gitea admin accounts (avoided default/weak passwords like "password" or "123456").
3. **Firewall Restrictions**: Only opened ports 3000 (HTTP) and 2222 (SSH) on the VM—PostgreSQL (5432) is only accessible via Docker’s internal network (no external exposure).
4. **Data Persistence with Volumes**: Used Docker named volumes (not bind mounts) to isolate Gitea/PostgreSQL data, reducing the risk of accidental data deletion and ensuring permissions are managed by Docker.
5. **Regular Updates**: Planned to update Gitea/PostgreSQL images (`docker compose pull && docker compose up -d`) to patch security vulnerabilities.

## What I Learned
### 1. Docker Compose for Multi-Service Deployment
This project taught me how to orchestrate interdependent services (Gitea + PostgreSQL) with Docker Compose. I learned that defining networks and volumes explicitly is critical for service isolation and data persistence—without named volumes, all repository data would be lost when containers are recreated. I also understood the importance of `depends_on` to ensure PostgreSQL starts before Gitea, preventing database connection errors during initialization. Troubleshooting container startup issues (e.g., misconfigured `.env` variables) helped me master `docker compose logs` to debug service failures, a skill I now use to quickly identify misconfigurations like typos in database credentials.

### 2. Network Configuration for VM-Host Connectivity
A major challenge was resolving network connectivity issues between the host and VM. Initially, the VM used NAT mode (IP: 10.0.2.15), which blocked host access to Gitea’s ports. Switching to Bridged Adapter fixed this, but I then faced IP changes (from 192.168.1.162 to 192.168.43.21) that broke SSH/Git operations. This taught me to validate network modes early and update application configurations (e.g., Gitea’s Base URL) when IPs change. I also learned to use `ip addr show` and `nc` (netcat) to verify network connectivity, which is now my go-to method for debugging port and IP issues in Linux environments.

### 3. SSH Authentication and Git Workflow with Self-Hosted Services
Configuring SSH for Gitea deepened my understanding of public/private key cryptography. I learned that SSH keys are tied to the user/device (not IP), so IP changes only require updating access addresses—not regenerating keys. I also discovered common pitfalls like unloaded private keys (fixed with `ssh-add`) and incorrect public key formatting (extra spaces or newlines break authentication). Working with a self-hosted Git service also highlighted the differences between GitHub and Gitea: while the core Git workflow (clone/commit/push) is identical, self-hosted services require manual management of security, persistence, and network access—skills that make me more aware of how cloud Git platforms abstract complexity.

### 4. Security Best Practices for Self-Hosted Services
This project reinforced the importance of security in self-hosted deployments. I realized that default configurations (e.g., open PostgreSQL ports, weak passwords) pose significant risks, so I restricted network access to critical services and enforced strong authentication. I also learned to balance usability and security: for example, using SSH keys instead of passwords for Git access is more secure but requires clear documentation for end-users. Finally, I understood the value of data persistence—losing test repository data after a container restart taught me to verify volume mounts early and test persistence before deploying to production.

Overall, this project transformed my understanding of DevOps fundamentals: from container orchestration to network debugging, and from security hardening to user workflow optimization. It also gave me confidence in deploying and maintaining self-hosted infrastructure, a skill that is increasingly valuable in environments where third-party platforms are not feasible due to privacy or compliance requirements.