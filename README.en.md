# Gitea Deployment

| 项目信息       | 详情                          |
|----------------|-------------------------------|
| Student        | Beluga                        |
| Student ID     | 2023905419                    |
| Date           | 2025-11-26                    |
| Project Type   | Self-hosted Git Service Deployment |

## Project Description

This project deploys a self-hosted Git service using **Gitea** with **PostgreSQL** as the backend database, configured via Docker Compose. Key features:
- Web-based repository management (UI on port 3000)
- Secure Git operations over SSH (port 2222)
- Persistent data storage for repositories and database
- Production-aligned security practices (secret management, non-root execution)

## Architecture Overview

| Component    | Configuration Details                                                                 |
|--------------|---------------------------------------------------------------------------------------|
| Gitea        | - Web UI: Exposed on `:3000` (host port)<br>- SSH Git: Exposed on `:2222` (host port)<br>- Runs as non-root user (UID=1000) |
| PostgreSQL   | - Internal database (not exposed to host)<br>- Credentials managed via `.env` file     |
| Volumes      | - `gitea-data`: Persists repositories, user data, and Gitea config<br>- `postgres-data`: Persists PostgreSQL database |
| Network      | Custom bridge network `gitea-net` for isolated inter-service communication            |
| Security     | - Secrets stored in `.env` (excluded from Git)<br>- Non-root container execution      |

## Deployment Instructions

### Prerequisites
- Docker Engine ≥ 20.10
- Docker Compose ≥ v2.0
- Operating System: Linux/macOS (Windows users: WSL2 recommended)

💡 **Important**: Ensure ports `3000` and `2222` are free on your host (no other services using them).

---

### Step 1: Clone and Setup Repository
```bash
# Clone the project repository
git clone https://gitee.com/professor_baptiste/lab12-exercise2-gitea.git

# Navigate to the project directory
cd lab12-exercise2-gitea

# Checkout to your dedicated branch
git checkout 2023905419
```

---

### Step 2: Configure Environment Variables
1. Copy the example `.env` file to create your own (contains database credentials):
   ```bash
   cp .env.example .env
   ```
2. Edit `.env` to set a strong PostgreSQL password (replace `changeme_postgres_password`):
   ```bash
   nano .env  # Use vim, code, or any text editor
   ```

🔒 **Security Note**: Never commit `.env` to Git — it is already excluded by `.gitignore` to protect secrets.

---

### Step 3: Start Services with Docker Compose
```bash
# Start Gitea and PostgreSQL in detached mode (background)
docker compose up -d
```

⌛ **Wait**: Allow 10–20 seconds for PostgreSQL to initialize and Gitea to start (first run may take longer).

---

### Step 4: Complete Gitea Initial Setup (Web UI)
1. Open your browser and navigate to:  
   [http://localhost:3000](http://localhost:3000)
2. **Database Configuration**: Pre-filled from `.env` (no changes needed).
3. **Required Settings**:
   - Repository Root Path: `/_data/git/repositories` (default, leave as-is)
   - Application URL: `http://localhost:3000/` (ensure this matches your host)
   - Create an admin account (e.g., username: `beluga`, password: strong password)
4. Click **Install Gitea** to finish setup.

✅ You will be redirected to the login page — log in with your new admin account.

---

### Step 5: Add SSH Key for Git Authentication
To use Git over SSH (secure and password-less), add your SSH key to Gitea:

1. **Generate an SSH key** (if you don’t have one):
   ```bash
   ssh-keygen -t ed25519 -C "beluga@lab12"  # Ed25519 is more secure than RSA
   ```
   - Press Enter to accept the default save path (`~/.ssh/id_ed25519`)
   - Optional: Set a passphrase for extra security.

2. **Copy your public key**:
   ```bash
   cat ~/.ssh/id_ed25519.pub
   ```
   - Copy the entire output (starts with `ssh-ed25519`).

3. **Add to Gitea**:
   - Log in to Gitea → Click your avatar → **Settings** → **SSH / GPG Keys** → **Add Key**
   - Paste the public key → Click **Add Key** (no need to change the title).

---

### Step 6: Test Functionality
Verify that Gitea, SSH authentication, and Git operations work correctly:

#### 1. Web Access Test
```bash
# Check if Gitea web UI is accessible (returns 200 = success)
curl -s -o /dev/null -w "%{http_code}" http://localhost:3000
```
⚠️ **Note**: `curl -I http://localhost:3000` returns `405 Method Not Allowed` — this is normal (Gitea does not support `HEAD` requests on the root path).

#### 2. SSH Authentication Test
```bash
# Test SSH connection to Gitea (port 2222)
ssh -T -p 2222 git@localhost
```
**Expected Output**:
```
Hi there, beluga! You've successfully authenticated, but Gitea does not provide shell access.
```

#### 3. Git Operations Test
1. **Create a test repository**:
   - In Gitea web UI → **+** (top-right) → **New Repository** → Name: `test` → Click **Create Repository**.

2. **Clone, commit, and push via SSH**:
   ```bash
   # Clone the test repository
   git clone ssh://git@localhost:2222/beluga/test.git

   # Navigate to the repository directory
   cd test

   # Create a README file and commit
   echo "# My Test Repo" > README.md
   git add README.md
   git commit -m "Initial commit"

   # Push to Gitea
   git push origin main
   ```

✅ **Success**: Refresh the Gitea web UI for the `test` repository — your `README.md` should appear.

---

### Step 7: Verify Data Persistence
Docker volumes ensure data survives container restarts. Test this:
```bash
# Stop all services
docker compose down

# Start services again
docker compose up -d
```

After restarting:
- Your admin account still exists (log in successfully)
- The `test` repository and `README.md` are intact
- Your SSH key is still valid (no re-authentication needed)

This confirms data persistence works as expected.

## Common Issues & Fixes

| Issue                                  | Cause                                  | Solution                                                                 |
|----------------------------------------|----------------------------------------|--------------------------------------------------------------------------|
| `Permission denied (publickey)`        | SSH key not added to Gitea or wrong key used | 1. Recheck SSH key in Gitea (Settings → SSH/GPG Keys)<br>2. Use `ssh -i ~/.ssh/id_ed25519 -T -p 2222 git@localhost` to specify the key path |
| `Cannot find repository: Beluga/test`  | Username case mismatch (Gitea is case-sensitive) | Use lowercase username (e.g., `beluga/test` instead of `Beluga/test`)    |
| Gitea fails to start (logs show DB error) | Mismatched passwords in `.env`        | Ensure `POSTGRES_PASSWORD` and `GITEA__database__PASSWD` are identical in `.env` |
| `Port is already allocated`            | Another service uses port 3000/2222    | 1. Stop the conflicting service (e.g., `sudo lsof -i :3000` to find it)<br>2. Or change ports in `docker-compose.yml` (e.g., `3001:3000` for web) |
| Gitea web UI not loading               | PostgreSQL not initialized yet         | Wait 10–20 seconds and refresh; check logs with `docker compose logs gitea` |

## Conclusion

This deployment follows production best practices for a self-hosted Git service:
- **Secure Secret Management**: Credentials stored in `.env` (not hardcoded)
- **Data Persistence**: Volumes for repositories and database
- **Network Isolation**: Custom bridge network to limit inter-service exposure
- **Non-root Execution**: Gitea runs as a non-privileged user (reduces attack surface)

The result is a fully functional, private Git platform suitable for personal development, team collaboration, or educational use.

---

## Cleanup (Optional)
To stop and remove all services, volumes, and networks (irreversibly deletes data):
```bash
docker compose down -v --remove-orphans
```