# Gitea Deployment

**Student:** Benyuan Dai 
**Student ID:** 2023902791
**Date:** 2025-11-25

## Project Description

This project deploys a self-hosted Gitea Git server with a PostgreSQL database using Docker Compose. Gitea is a lightweight alternative to GitHub/Gitee, allowing users to host Git repositories, manage users, and perform Git operations via a web UI or SSH.

## Architecture

- **Services:**
  - `db`: PostgreSQL 15 (database for Gitea metadata)
  - `gitea`: Gitea (Git server with web UI and SSH support)
- **Ports:**
  - Web UI: `3000` (host) → `3000` (container)
  - SSH: `2222` (host) → `22` (container)
- **Volumes:**
  - `postgres-data`: Persists PostgreSQL database files
  - `gitea-data`: Persists Git repositories and Gitea config
- **Network:** `gitea-network` (isolated network for service communication)

## Deployment Instructions

### Prerequisites

- Docker and Docker Compose installed
- Git (for cloning and testing)
- SSH client (for SSH key generation)

### Step 1: Clone and Setup

```bash
# Clone the repository
git clone https://gitee.com/professor_baptiste/lab12_-gitea.git
cd lab12_-gitea

# Checkout your branch (replace with your student ID)
git checkout 2023902791
```

### Step 2: Configuration

```bash
# Create .env file from template
cp .env.example .env

# Edit .env to set secure passwords
nano .env
# Replace "changeme_gitea_password" with a secure password
```

### Step 3: Deploy

```bash
# Start services in detached mode
docker compose up -d

# Monitor logs until Gitea is ready
docker compose logs -f
# Look for: "Gitea is running" (press Ctrl+C to exit)
```

### Step 4: Initial Setup

1. Open http://localhost:3000 in a browser
2. Verify database settings (auto-populated from .env):
    - Database Type: PostgreSQL
    - Host: db:5432
    - Database Name: gitea_db
    - Username: gitea_user
3. Set "Site Title" (e.g., "My Gitea Server")
4. Create an admin account (username: admin, password: secure password)
5. Click "Install Gitea"

### Step 5: SSH Configuration

```bash
# Generate SSH key (if none exists)
ssh-keygen -t ed25519 -C "your_email@example.com"
# Press Enter to accept defaults

# Start SSH agent and add key
eval "$(ssh-agent -s)"
ssh-add ~/.ssh/id_ed25519

# Copy public key
cat ~/.ssh/id_ed25519.pub
# Copy the output

# Add key to Gitea:
# 1. Log in to Gitea web UI
# 2. Click your profile → "Settings" → "SSH / GPG Keys"
# 3. Click "Add Key", paste the public key, and save

# Test SSH authentication:
ssh -T git@localhost -p 2222
# Expected: "Hi there, admin! You've successfully authenticated..."
```

### Testing

#### Test Web Access

```bash
curl -I http://localhost:3000
# Expected: HTTP/1.1 200 OK or 302 Found
```

#### Test SSH Access

```bash
nc -zv localhost 2222
# Expected: "Connection to localhost 2222 port [tcp/*] succeeded!"
```

#### Test Git Operations

```bash
# Create a test repo via Gitea web UI (name: "test-repo")

# Clone via SSH
git clone ssh://git@localhost:2222/admin/test-repo.git
cd test-repo

# Make changes
echo "Hello Gitea" > README.md
git add README.md
git commit -m "Initial commit"
git push origin main
```

#### Test Data Persistence

```bash
# Stop services
docker compose down

# Restart services
docker compose up -d

# Verify repo still exists
# Check web UI: http://localhost:3000/admin/test-repo
```

### Troubleshooting

#### Problem 1: Gitea fails to connect to PostgreSQL

**Symptom**: Logs show "failed to connect to database: dial tcp db:5432: connect: connection refused"

**Cause**: PostgreSQL wasn’t ready when Gitea started (missing healthcheck/depends_on)

**Solution**: Added `healthcheck` to PostgreSQL and `depends_on: db: {condition: service_healthy}` to Gitea in `docker-compose.yml`.

#### Problem 2: SSH clone fails with "Connection refused"

**Symptom**: `git clone` returns "ssh: connect to host localhost port 2222: Connection refused"

**Cause**: Incorrect port mapping in `docker-compose.yml` (forgot to map 2222:22)

**Solution**: Added `ports: ["2222:22"]` to the Gitea service.

#### Problem 3: Data lost after restart

**Symptom**: Repositories disappeared after `docker compose down`

**Cause**: Volumes not configured for Gitea/PostgreSQL

**Solution**: Added `postgres-data` and `gitea-data` volumes in `docker-compose.yml`.

### Security Considerations

- **Secrets management**: `.env` is excluded from Git via `.gitignore` to prevent credential leaks.

- **Non-root user**: Gitea runs as UID/GID 1000 (non-root) to minimize container privileges.

- **Database isolation**: PostgreSQL port is not exposed to the host, limiting direct access.

- **Secure passwords**: Strong, unique passwords are enforced in `.env`.

### What I Learned

This exercise deepened my understanding of multi-container deployments with Docker Compose. I learned how to configure service dependencies using healthchecks, ensuring critical services (like databases) are ready before dependent apps start.

I also grasped the importance of persistent volumes—without them, all data would be lost on container restart, which is unacceptable for a Git server. Configuring port mappings taught me to avoid conflicts (using 2222 instead of 22 for Gitea SSH) and secure internal services by not exposing unnecessary ports.

Finally, I practiced reading official documentation (Gitea, PostgreSQL, Docker) to solve issues like database connection errors and SSH configuration. This reinforced that documentation is a critical skill in DevOps, as real-world tools often require referencing official guides to implement correctly.
