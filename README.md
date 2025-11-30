# Gitea Deployment

**Student:** Hongrui Bian
**Student ID:** 2023905334
**Date:** 2025-11-30

## Project Description

This project deploys a self-hosted Git service (Gitea) with a PostgreSQL database using Docker Compose. Gitea is a lightweight, open-source alternative to GitHub/Gitee, providing core Git functionality (repository management, code push/pull, user administration) via a web UI and SSH access. The deployment uses two containers (Gitea + PostgreSQL) with persistent data storage, custom port mapping, and service dependency configuration—all following DevOps best practices for infrastructure as code (IaC) and reproducible deployments.

The goal is to build a local Git server that supports:
- Web-based repository browsing and management (http://localhost:3000)
- SSH-based Git operations (clone/push/pull via port 2222)
- Persistent storage for repositories and database metadata
- Secure authentication via SSH keys
- Isolated container networking for security

## Architecture

### Core Components
The deployment consists of two Docker containers connected via a custom Docker network, with dedicated volumes for data persistence:
1. **Gitea Container**: Runs the Gitea application (web UI + Git server)
   - Official image: `gitea/gitea:latest`
   - Functions: Web interface, SSH server for Git, user management
2. **PostgreSQL Container**: Stores Gitea metadata (users, repositories, permissions)
   - Official image: `postgres:15-alpine` (lightweight, stable for production)

### Port Mapping
| Service         | Container Port | Host Port | Purpose                                  |
|-----------------|----------------|-----------|------------------------------------------|
| Gitea Web UI    | 3000           | 3000      | Access web interface via browser         |
| Gitea SSH       | 22             | 2222      | Git operations (clone/push/pull)         |
| PostgreSQL      | 5432           | None      | Internal access only (no host exposure)  |

### Volumes (Persistent Data)
| Volume Name     | Container Path                  | Purpose                                  |
|-----------------|---------------------------------|------------------------------------------|
| `gitea-data`    | `/data`                         | Stores Gitea repositories, SSH keys, config |
| `postgres-data` | `/var/lib/postgresql/data`      | Stores PostgreSQL database files         |

### Networking
- Custom Docker network: `gitea-network` (isolates containers from host network)
- Gitea connects to PostgreSQL via service name `db` (Docker Compose DNS resolution)
- No external network access to PostgreSQL (internal-only communication)

### Startup Flow
1. PostgreSQL container starts first, initializes database cluster
2. Healthcheck verifies PostgreSQL is ready (via `pg_isready` command)
3. Gitea container starts only after PostgreSQL is "healthy"
4. Gitea loads configuration from environment variables, connects to PostgreSQL

## Deployment Instructions

### Prerequisites
- Docker Engine (v20.10+): Installed on the host (VM or physical machine)
- Docker Compose (v2.0+): Included with Docker Desktop or installed separately
- Git (v2.30+): For testing Git operations
- Terminal/SSH access: To execute deployment commands
- Browser: To access Gitea web UI
- Network access: Ability to pull Docker images from Docker Hub

### Step 1: Clone and Setup
1. Clone the course repository (replace with actual course repo URL):
   ```bash
   git clone https://gitee.com/professor_baptiste/lab12-exercise2-gitea.git
   cd lab12-exercise2-gitea
   ```

2. Create and switch to your student ID branch (replace with your actual ID):
   ```bash
   git checkout -b 2023123456
   ```

3. Verify you’re on the correct branch:
   ```bash
   git branch
   # Expected output: * 2023123456 (your student ID)
   ```

### Step 2: Configuration
1. Copy the environment variable template to create a `.env` file:
   ```bash
   cp .env.example .env
   ```

2. Edit `.env` to set secure passwords (use strong, unique values):
   ```bash
   nano .env
   ```

3. Update the following fields in `.env` (example values):
   ```env
   # PostgreSQL Configuration
   POSTGRES_USER=postgres
   POSTGRES_PASSWORD=osVUQiJTDQX6ambbN41AlJvcL7IYRu3ul611Iwwkmxg=  # Strong password generated via openssl rand -base64 32
   POSTGRES_DB=gitea
   ```

4. Save and exit (`Ctrl+O` → Enter → `Ctrl+X`).

### Step 3: Deploy
1. Validate the Docker Compose configuration (check for syntax errors):
   ```bash
   docker compose config --quiet && echo "✅ Valid docker-compose.yml" || echo "❌ Invalid syntax"
   ```

2. Start the containers in detached mode (background):
   ```bash
   docker compose up -d
   ```

3. Monitor logs to confirm startup (press `Ctrl+C` to exit):
   ```bash
   docker compose logs -f
   # Expected: Gitea shows "Listening: http://0.0.0.0:3000" and PostgreSQL shows "database system is ready to accept connections"
   ```

4. Check container status (both should be "running" or "healthy"):
   ```bash
   docker compose ps
   ```

### Step 4: Initial Setup (Web UI)
1. Open a browser and access the Gitea installation page:
   ```
   http://localhost:3000
   ```

2. Database Configuration (auto-filled from `.env`—verify and test):
   - Database Type: `PostgreSQL`
   - Host: `db:5432`
   - Database Name: `gitea`
   - Username: `postgres`
   - Password: [Auto-filled from `GITEA_DB_PASSWORD`]
   - Click "Test Connection" → "Database connection succeeded"

3. Site Settings:
   - Site Title: `My Local Gitea Server` (customize as needed)
   - Leave other settings (repository path, log path) as default

4. Create Admin Account:
   - Username: `admin` (customize)
   - Email Address: `admin@example.com` (any valid format)
   - Password: `Admin123!` (strong password, 8+ characters)
   - Confirm Password: `Admin123!`

5. Complete Installation:
   - Click "Install Gitea" at the bottom of the page
   - Wait 1-2 minutes for initialization
   - Auto-redirect to login page → Log in with the admin account

### Step 5: SSH Configuration
1. Generate an SSH key pair (if you don’t have one):
   ```bash
   ssh-keygen -t ed25519 -C "your-email@example.com"
   # Press Enter 3 times (default path, no passphrase)
   ```

2. View and copy your public key:
   ```bash
   cat ~/.ssh/id_ed25519.pub
   # Copy the entire output (starts with "ssh-ed25519", ends with your email)
   ```

3. Add the public key to Gitea:
   - Log in to Gitea → Click your avatar (top-right) → "Settings" → "SSH / GPG Keys"
   - Click "Add Key" (top-right)
   - Title: `VM SSH Key` (customize)
   - Key Content: Paste the copied public key (no extra spaces)
   - Click "Add Key" → "Key added successfully"

4. Test SSH authentication with Gitea:
   ```bash
   ssh -T git@localhost -p 2222
   # First connection: Type "yes" to confirm host fingerprint
   # Expected output: "Hi there, admin! You've successfully authenticated..."
   ```

## Testing

### Test Web Access
Verify the Gitea web UI is accessible:
```bash
curl -I http://localhost:3000
```
- Expected Output: `HTTP/1.1 200 OK` or `HTTP/1.1 302 Found` (redirect to login)
- Actual Output: `HTTP/1.1 200 OK` (web service is running correctly)

### Test SSH Access
Verify the Gitea SSH port is reachable:
```bash
nc -zv localhost 2222
```
- Expected Output: `Connection to localhost 2222 port [tcp/*] succeeded!`
- Actual Output: `Connection to localhost 2222 port [tcp/*] succeeded!` (port mapping works)

### Test Git Operations
1. Create a test repository via Gitea Web UI:
   - Log in → Click "+" (top-right) → "New Repository"
   - Repository Name: `test-repo`
   - Visibility: `Public`
   - Check "Initialize this repository with a README"
   - Click "Create Repository"

2. Clone the repository via SSH:
   ```bash
   git clone ssh://git@localhost:2222/admin/test-repo.git
   cd test-repo
   ```
   - Expected: Repository clones successfully to local directory

3. Make changes and push to Gitea:
   ```bash
   # Create a test file
   echo "Gitea SSH push test" > ssh-test.txt
   # Commit changes
   git add ssh-test.txt
   git commit -m "Add SSH test file"
   # Push to remote repository
   git push origin main
   ```
   - Expected Output: `1 file changed, 1 insertion(+)` (push successful)
   - Verification: Refresh Gitea repository page → `ssh-test.txt` is visible

## Troubleshooting

### Problem 1: 443 Port Blocked When Pulling Docker Images
**Symptom:** `docker pull` failed with "Connection refused" for `dockerproxy.com:443`; `telnet dockerproxy.com 443` returned "Connection refused".
**Cause:** The host machine’s security software (Huorong Security) blocked outbound HTTPS (443) traffic from the VM, preventing Docker from pulling images from overseas mirrors.
**Solution:** Temporarily disable the host’s firewall/network protection (Huorong’s "System Protection" and "Network Firewall"). After disabling, `telnet www.baidu.com 443` succeeded, and Docker images pulled normally.

### Problem 2: PostgreSQL Image Pull Stuck on "Waiting"
**Symptom:** `docker-compose up -d` stuck at "Pulling fs layer" for the last PostgreSQL layer; progress didn’t advance for 30+ minutes.
**Cause:** Network fluctuation in the shared campus network caused the Docker image layer download to time out.
**Solution:** Interrupt the stuck pull with `Ctrl+C`, then manually pull the PostgreSQL image: `docker pull postgres:15-alpine`. Docker automatically resumed the incomplete layer download, and the image pulled successfully in 5 minutes. Re-ran `docker compose up -d` to start services.

### Problem 3: Gitea Database Connection Failed
**Symptom:** Gitea installation page showed "database connection failed" when using `postgres` as the database username.
**Cause:** The PostgreSQL container automatically created a `gitea` user (via Gitea’s environment variable configuration), and the `postgres` user lacked sufficient permissions for the `gitea` database.
**Solution:** Changed the database username in the Gitea installation page from `postgres` to `gitea` (auto-created by the Gitea container). Clicked "Test Connection" → "Connection succeeded", and the installation proceeded normally.

## Security Considerations

1. **Environment Variable Security**: The `.env` file (containing database passwords) is excluded from Git via `.gitignore` to prevent sensitive data leaks. A `.env.example` template is provided for reproducibility without exposing secrets.
2. **Non-Root User Execution**: Gitea runs as a non-root user (UID=1000, GID=1000) to limit container privilege escalation risks—following the principle of least privilege.
3. **Isolated Networking**: PostgreSQL is not exposed to the host network (no host port mapping). It only communicates with Gitea via a custom Docker network, reducing attack surface.
4. **SSH Key Authentication**: Git operations use SSH key authentication (instead of password-based auth) to avoid credential theft and improve security.
5. **Strong Passwords**: Secure passwords for PostgreSQL and Gitea admin accounts are generated via `openssl rand -base64 32` (32-character random string) to resist brute-force attacks.

## What I Learned

This exercise deepened my understanding of DevOps practices, particularly container orchestration with Docker Compose and infrastructure as code. Before writing any configuration, I had to plan the architecture—including service dependencies, port mapping, and data persistence—which taught me the importance of upfront design in avoiding deployment issues. For example, understanding that host port 22 is reserved for system SSH led me to map Gitea’s SSH port to 2222, preventing conflicts that would have broken both system and Git SSH access.

I also mastered key Docker Compose features that are critical for production deployments. Configuring healthchecks for PostgreSQL and using `depends_on: { condition: service_healthy }` ensured Gitea only starts when the database is ready, eliminating "connection refused" errors caused by race conditions. Persistent volumes (`gitea-data` and `postgres-data`) taught me how to preserve application data across container restarts and rebuilds—an essential skill for stateful services like databases and Git servers. Additionally, using environment variables to separate configuration from code made the deployment reproducible and easy to modify without changing the `docker-compose.yml` file.

Troubleshooting network and connectivity issues was a valuable learning experience. When 443 port blocking prevented image pulls, I used `telnet` and `ping` to diagnose the problem, then resolved it by adjusting host security settings. This reinforced the importance of network debugging tools and understanding how host/VM security policies interact with container traffic. Similarly, resolving the PostgreSQL image pull timeout taught me to leverage Docker’s built-in resumable downloads and manual image pulling as a fallback. Finally, documenting all issues and solutions in the README not only fulfilled the exercise requirements but also simulated real-world DevOps practices—where clear documentation is critical for collaboration and knowledge sharing.

Overall, this exercise transformed abstract DevOps concepts (like IaC, container networking, and secure deployment) into practical skills. I now feel confident deploying multi-container applications, troubleshooting common issues, and following best practices for security and reproducibility—skills that are directly applicable to real-world DevOps roles.
