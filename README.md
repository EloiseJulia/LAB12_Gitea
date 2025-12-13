# Gitea Deployment

**Student:** Alex  
**Student ID:** 2023903990  
**Date:** 2025-11-27

## Project Description

This project deploys a production-ready, self-hosted Gitea Git server using Docker Compose, backed by a PostgreSQL database for storing metadata such as user accounts, repository details, and commit histories. Gitea serves as a lightweight alternative to GitHub or Gitee, offering a clean web UI for browsing and managing repositories, integrated SSH for secure Git push/pull operations, and built-in user management with permissions. Unlike cloud-hosted services, this setup gives full control over data and infrastructure, ideal for private teams or learning environments.

The core purpose is to hone pure DevOps skills in a realistic scenario: orchestrating multi-container applications, handling persistent data across restarts, configuring secure networking (including SSH passthrough), and systematically debugging issues like port conflicts or initialization delays. Building directly on Exercise 1's Flask + PostgreSQL foundation, it introduces advanced elements like health checks, custom networks, and non-root execution, simulating production deployments where uptime, security, and scalability matter. No backend coding is involved—focus is on infrastructure as code, emphasizing documentation-driven configuration and iterative testing.

## Architecture

The architecture follows a microservices-like pattern with two tightly coupled services communicating over a dedicated Docker network. Below is a high-level diagram (text-based for clarity):

```
┌─────────────────────────────┐
│         Host Machine        │
│  (VirtualBox VM)            │
│                             │
│  Browser ──3000──► Gitea UI │
│  Git CLI ──2222──► SSH/Git  │
└─────────────┬───────────────┘
              │
              ▼
    ┌─────────────────┐
    │ Docker Network  │ (gitea_network, bridge)
    │ "gitea_network" │
    └─────────┬───────┘
              │
    ┌─────────▼────────┐    ┌──────────────┐
    │   Gitea Service  │───▶│ PostgreSQL   │
    │   (gitea-app)    │    │   (db)       │
    │   - Web: 3000    │    │   - Port:5432│
    │   - SSH: 22       │    │   (internal) │
    │   - /data (vol)  │    │   - /var/lib/ │
    └──────────────────┘    │     postgres │
                            │     (vol)    │
                            └──────────────┘
```

- **Services**:
  - **db** (PostgreSQL): Uses `postgres:15-alpine` image for lightweight, secure DB (Alpine reduces attack surface). Container name: `gitea-postgres`. Stores structured data like users, repos, and hooks in `/var/lib/postgresql/data`. Restart policy: `unless-stopped` for resilience.
  - **gitea** (Gitea Application): Uses `gitea/gitea:latest` for the official, up-to-date build. Container name: `gitea-app`. Handles web serving, SSH daemon, and Git ops, storing repos/configs in `/data`. Runs as non-root (USER_UID=1000, USER_GID=1000) to match host permissions.

- **Ports** (Exposed for Host Access):
  | Service | Container Port | Host Port | Protocol | Purpose |
  |---------|----------------|-----------|----------|---------|
  | Gitea Web | 3000 | 3000 | TCP | Browser access to UI (e.g., repo browsing). |
  | Gitea SSH | 22 | 2222 | TCP | Git clone/push/pull via SSH (avoids host SSH on 22). |
  | PostgreSQL | 5432 | None | TCP | Internal only (Gitea connects via network). |

- **Volumes** (For Persistence):
  - **postgres_data** (named volume): Mounted at `/var/lib/postgresql/data`. Stores DB files, ensuring metadata survives restarts (e.g., user accounts persist).
  - **gitea_data** (named volume): Mounted at `/data`. Stores Git repos (.git dirs), app.ini config, avatars, and attachments.
  - **Timezone Mounts**: `/etc/timezone:/etc/timezone:ro` and `/etc/localtime:/etc/localtime:ro` ensure Git commit timestamps match host timezone (critical for collab).

- **Networking**:
  - Custom network: `gitea_network` (bridge driver) for isolated, service-discovery communication.
  - Gitea reaches DB via DNS-resolved hostname `db:5432` (no hardcoded IPs, handles restarts dynamically).

- **Dependencies & Startup**:
  - Gitea `depends_on` DB with `condition: service_healthy`.
  - DB healthcheck: `pg_isready -U gitea -d gitea` (interval 10s, retries 5) verifies readiness.

- **Security & Best Practices**:
  - Environment vars from `.env` (secrets not hardcoded).
  - No root in containers; internal DB port minimizes exposure.

## Deployment Instructions

### Prerequisites

- Docker Engine v20+ and Docker Compose v2+ installed (`docker --version` and `docker compose version`).
- Git v2.30+ for cloning/pushing (`git --version`).
- SSH client (`ssh -V`); OpenSSH keys for auth.
- Basic Linux CLI (nano/vim for editing).
- VirtualBox VM: Ubuntu/Debian host with 2GB+ RAM, 10GB+ free disk (`free -h`; `df -h`).
- Exercise 1 knowledge: Familiarity with Compose services, env vars, volumes.
- Network: Stable internet for initial pulls; firewall allows 3000/2222 (e.g., `sudo ufw allow 3000`).

### Step 1: Clone and Setup

```bash
# Clone the exercise repo (use actual invitation URL when available)
git clone https://gitee.com/professor_baptiste/lab12-exercise2-gitea.git ~/lab12-exercise2-gitea
cd ~/lab12-exercise2-gitea

# Switch to personal branch (replace 2023903990 with your ID)
git checkout -b 2023903990

# Verify (should show * 2023903990)
git branch

# Create isolated work dir for testing (keeps repo clean)
mkdir -p ~/lab12-work && cd ~/lab12-work
```

**Tip**: All testing in `~/lab12-work`; copy final files to repo root only after validation.

### Step 2: Configuration

Prepare `.env.example` as a shareable template (no secrets). For local runs, copy and customize:

```bash
# Create .env.example (paste template content via nano)
touch .env.example
nano .env.example  # Add vars as shown below

# Production .env setup
cp .env.example .env
nano .env  # Replace changeme_pg with strong pass: POSTGRES_PASSWORD=$(openssl rand -base64 48 | tr -d '/+=' | cut -c1-32)
# Verify: cat .env | grep PASSWORD (ensure no extra spaces/${})
```

**.env.example** full content (based on Gitea/PostgreSQL docs):
```
# PostgreSQL (from hub.docker.com/_/postgres)
POSTGRES_USER=gitea
POSTGRES_PASSWORD=changeme_pg
POSTGRES_DB=gitea

# Gitea (GITEA__section__KEY format from docs.gitea.io/en-us/config-cheat-sheet)
GITEA__database__DB_TYPE=postgres
GITEA__database__HOST=db:5432
GITEA__database__NAME=${POSTGRES_DB}
GITEA__database__USER=${POSTGRES_USER}
GITEA__database__PASSWD=${POSTGRES_PASSWORD}
GITEA__server__ROOT_URL=http://localhost:3000/
GITEA__server__SSH_PORT=2222

# Security (non-root; match host id -u/id -g)
USER_UID=1000
USER_GID=1000
```

**Critical**: Passwords must match (Gitea refs POSTGRES_PASSWORD). Validate: `docker compose config` (expands vars).

**.gitignore** content (prevents secrets/ temps):
```
# Secrets
.env
*.pem *.key *.crt

# Volumes/Data
postgres_data/ gitea_data/

# Logs/Temps
*.log .DS_Store Thumbs.db

# IDE
.vscode/ .idea/
```

### Step 3: Deploy

```bash
# Syntax check
docker compose config --quiet && echo "✅ Valid" || echo "❌ Fix YAML/env"

# Clean start (optional: docker compose down -v for reset)
docker compose up -d

# Tail logs for progress (db ready ~10s, Gitea ~60s)
docker compose logs -f db gitea | grep -E "(ready|Listen|AppURL)"
# Look for: "database system is ready"; "Listen: http://0.0.0.0:3000"; Ctrl+C

# Status check
docker compose ps  # Expect: Up (healthy) for both; ports 3000/2222 mapped

# Connectivity test
docker compose exec gitea ping -c 1 db  # Network OK
```

**Common Pitfall**: If "unhealthy", check logs for DB conn fails (password mismatch).

### Step 4: Initial Setup

1. **Access UI**: Browser to http://localhost:3000. In VM: VirtualBox Settings > Network > Adapter 1 > Advanced > Port Forwarding > Add TCP rule (Host 3000 → Guest 3000). Wait 90s if blank (init delay).
2. **Installation Page**: "Welcome to Gitea!" form appears (if skipped, edit /data/gitea/conf/app.ini in container).
3. **Database Config**: Auto-populated (Type: PostgreSQL, Host: db:5432, User/DB: gitea, Pass: from .env). Click "Test" → Green "Connection successful!" (else: logs for "pq: ..." errors).
4. **General Settings**: Site Title: "My Gitea Lab" (customize); Repository Root: /data/git/repositories (auto).
5. **Admin Account**: Username: `admin`, Password: `AdminPass2025!` (strong, 12+ chars), Email: `admin@example.com`, Confirm Password.
6. **Complete**: "Install Gitea" → Redirects to dashboard (~10s). Login immediately; create first repo to verify.

**Post-Install**: If UI shows "Database not initialized", `docker compose exec gitea ./gitea admin user create ...` (rare).

### Step 5: SSH Configuration

1. **Generate Keypair** (if none: `ls ~/.ssh/id_rsa.pub`):
   ```bash
   ssh-keygen -t rsa -b 4096 -C "alex@example.com" -f ~/.ssh/id_rsa -N ""  # No passphrase for lab
   chmod 600 ~/.ssh/id_rsa  # Secure private key
   ```
2. **Add to Gitea**: UI > Avatar > Settings > SSH / GPG Keys > "Add Key" > Title: "VM Key" > Paste full pubkey (`cat ~/.ssh/id_rsa.pub`) > Add Key → "Added successfully".
3. **Test Auth**:
   ```bash
   ssh -T git@localhost -p 2222  # Yes to "authenticity..."; expect "Hi there, admin! You've successfully authenticated..."
   ```
4. **Create Repo**: Dashboard > "+" New Repository > Name: "test", Visibility: Public, Initialize README: unchecked > Create.
5. **Clone via SSH**: Copy URL from repo page (ssh://git@localhost:2222/admin/test.git).
   ```bash
   git clone ssh://git@localhost:2222/admin/test.git
   cd test
   ```
6. **Push Test**:
   ```bash
   echo "Hello Gitea!" > README.md
   git add README.md && git commit -m "Initial commit" && git push origin main
   # Verify: UI shows README; no passphrase prompt
   ```

**Tip**: If "Permission denied", re-add key (no trailing spaces); logs: `docker compose logs gitea | grep ssh`.

## Testing

### Test Web Access

```bash
curl -I http://localhost:3000
```
**Expected Output:** 
```
HTTP/1.1 405 Method Not Allowed
Allow: GET, POST
Set-Cookie: i_like_gitea=...; Path=/; HttpOnly
Date: Wed, 27 Nov 2025 ...
```
**Result:** 405 (Gitea ignores HEAD; normal). Full GET: `curl -s http://localhost:3000 | grep title` → "<title>Installation - Gitea...". Post-install: 200 Dashboard.

### Test SSH Access

```bash
nc -zv localhost 2222
```
**Expected Output:** `localhost [127.0.0.1] 2222 (?) open`  
**Result:** Succeeded; confirms SSH daemon active (via port map 2222:22). Follow-up: `telnet localhost 2222` → "SSH-2.0-OpenSSH..." banner.

11
11
### Test Git Operations

```bash
# Assume "test" repo exists
git clone ssh://git@localhost:2222/admin/test.git clone-test
cd clone-test
echo "# Persistence Test" >> README.md
git add README.md && git commit -m "Test push" && git push origin main
```
**Result:** Clone: "Cloning into 'clone-test'..."; Push: "Writing objects: 100% (2/2), 150 bytes | ... To ssh://...". UI updates README instantly; no errors/auth prompts.

## Troubleshooting

### Problem 1: .env Invalid Template Error

**Symptom:** `docker compose up` fails: "failed to read /home/alex/lab12-work/.env: Invalid template: "${511329Abc}"`.  
**Cause:** Base64 password (`openssl rand -base64 32`) included chars like $ or {} , parsed as Compose var refs during expansion.  
**Solution:** Clean gen: `openssl rand -base64 48 | tr -d '/+=' | cut -c1-32` (removes specials). Edit .env: Ensure `POSTGRES_PASSWORD=CleanPass123!` (no ${} wrappers). Validate: `docker compose config` (no errors). Restart: `docker compose down && up -d`.

### Problem 2: Mirror Pull Failure (500 Internal Server Error)

**Symptom:** `docker pull gitea/gitea:latest` errors: "httpReadSeeker: failed open: unexpected status ... docker.m.daocloud.io ... 500 Internal Server Error" (partial layers download).  
**Cause:** DaoCloud mirror (in /etc/docker/daemon.json) had server-side overload; common in VM/china-region setups, sync lag from Docker Hub.  
**Solution:** `sudo nano /etc/docker/daemon.json` → Set `"registry-mirrors": []` (use official). `sudo systemctl restart docker`. Retry pull (~500MB, 2-5min). Alternative: Specify tag `gitea/gitea:1.22.2` for stability. Confirmed: Digest sha256:534428e... matched.

### Problem 3: curl (52) Empty Reply from Server

**Symptom:** Post-`up -d`, `curl -I http://localhost:3000` → "curl: (52) Empty reply from server" (connection opens, no headers).  
**Cause:** Gitea/DB init lag (migrations, table creation ~60-90s); sleep 30 insufficient, especially first run.  
**Solution:** Extend wait: `sleep 90` after up. Logs: `docker compose logs gitea | grep Listen` (wait for "http://0.0.0.0:3000"). If stuck, `docker compose restart gitea && sleep 30`. VM resources: `free -h` (ensure >512MB free). Post-fix: 405/200 response.

## Security Considerations

- **Secrets Management**: All creds (passwords, keys) in `.env` (gitignored); no hardcoding in YAML. Use random gen (`openssl`) for entropy >128 bits.
- **Container Hardening**: Non-root (USER_UID/GID=1000 aligns host, prevents escalation); Alpine base for postgres (minimal CVEs).
- **Access Controls**: SSH pubkey-only (disables password auth implicitly); keys secured (`chmod 600 id_rsa`). Web UI: Admin-only initial, add RBAC later.
- **Network Isolation**: Custom bridge network; DB port unexposed (no `- "5432:5432"`). No external binds except necessary 3000/2222.
- **Data Protection**: Named volumes for persistence (encrypted host disk if prod); timezone ro-mounts prevent time-based attacks.
- **Monitoring**: Logs via Compose (`logs -f`); add tools like Prometheus for prod alerts on healthcheck fails.
- **Best Practice**: Scan images (`docker scout`) pre-deploy; rotate passwords quarterly.

## What I Learned

This lab transformed abstract DevOps concepts into tangible skills—Docker Compose's `depends_on` with `service_healthy` was a revelation, automating what I'd bash-script in simpler setups, saving hours on race conditions. Diving into Gitea docs (config-cheat-sheet) clarified the double-underscore env format, a quirk I'd overlook without reading; it underscored why official sources trump forums for precision, especially with evolving tools like Compose v2 dropping `version`.

Debugging shone through: The DaoCloud 500 taught proactive config hunts (daemon.json mirrors), while curl's empty reply highlighted init latencies—now I always tail logs first and pad sleeps. VirtualBox forwarding mimicked cloud networking pains (e.g., AWS security groups), pushing me to document VM-specific steps, a habit for reproducible infra.

Beyond tech, it emphasized planning's ROI: PLAN.md upfront caught port pitfalls early. Reflections on persistence (volumes > binds) prep me for stateful apps like databases in K8s. DevOps feels less "magic," more methodical—80% docs/debug, 20% commands. Eager for next: Scale with Traefik ingress or CI/CD hooks, armed with this foundation.