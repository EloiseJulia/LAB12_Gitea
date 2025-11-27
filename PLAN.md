# Architecture Plan - Gitea Deployment

**Student:** Michelle  
**Student ID:** 2023905942

## 1. Services Needed

**PostgreSQL Database:**
- Docker image: `postgres:15-alpine`
- Service name: `db`
- Why this image? Alpine version is lightweight (smaller image size) while PostgreSQL 15 is stable and well-supported. Alpine reduces attack surface and deployment time.

**Gitea Application:**
- Docker image: `gitea/gitea:latest`
- Service name: `gitea`
- Why this image? Official Gitea image from Docker Hub, maintained by Gitea team. Using `latest` ensures we get recent features and security patches.

## 2. Environment Variables

**PostgreSQL requires:**
- `POSTGRES_USER` - Database username that Gitea will use to connect
- `POSTGRES_PASSWORD` - Secure password for database authentication
- `POSTGRES_DB` - Database name where Gitea will store its metadata (users, repos info, etc.)

**Gitea requires:**
- `USER_UID=1000` - Run Gitea process as non-root user for security
- `USER_GID=1000` - Group ID for file permissions
- `GITEA__database__DB_TYPE=postgres` - Tell Gitea to use PostgreSQL (not SQLite/MySQL)
- `GITEA__database__HOST=db:5432` - Database hostname (service name) and port
- `GITEA__database__NAME` - Must match `POSTGRES_DB` exactly
- `GITEA__database__USER` - Must match `POSTGRES_USER` exactly
- `GITEA__database__PASSWD` - Must match `POSTGRES_PASSWORD` exactly
- `GITEA__server__ROOT_URL=http://localhost:3000/` - Base URL for web interface
- `GITEA__server__SSH_PORT=2222` - SSH port users will use for git operations

**Critical question:** What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD?
- Gitea will fail to authenticate with PostgreSQL
- Container will start but Gitea won't initialize properly
- Web UI will show database connection errors
- No repositories can be created/accessed

## 3. Volumes

**PostgreSQL volume:**
- Volume name: `postgres-data`
- Container path: `/var/lib/postgresql/data`
- What is stored here? All database files including user accounts, repository metadata, issues, pull requests, settings. This is where PostgreSQL persists all Gitea's structured data.

**Gitea volume:**
- Volume name: `gitea-data`
- Container path: `/data`
- What is stored here? Git repositories (actual code), configuration files, avatars, attachments, SSH keys, logs. This is the actual Git storage and application data.

**Question:** What happens to data if we don't use volumes?
- All data is stored in container's writable layer
- When container is removed (`docker compose down`), ALL data is lost
- Cannot upgrade Gitea without losing all repositories
- No backup/restore capability
- Every restart means fresh installation

## 4. Networking

**How Gitea reaches PostgreSQL:**
- Database hostname in Gitea config: `db` (the service name)
- Why not use "localhost"? In Docker, "localhost" refers to the container itself, not other containers. Each container has its own network namespace.
- Why not use IP address? Container IPs are dynamic and change on restart. Docker's DNS resolves service names automatically within the same network.

**Network name:** `gitea-network`

**How it works:**
- Docker creates an internal DNS server for each custom network
- Service name `db` automatically resolves to the PostgreSQL container's IP
- Only containers on the same network can communicate
- Host machine cannot directly access `db` service (security benefit)

## 5. Startup Order

**Which service starts first?** PostgreSQL (`db`) must start first.

**Why?**
- Gitea needs to connect to the database during initialization
- If database isn't ready, Gitea startup fails
- Database must be accepting connections before Gitea tries to connect

**How to ensure database is ready before Gitea starts?**
- Use PostgreSQL healthcheck with `pg_isready` command
- Configure Gitea to depend on `db` service with `condition: service_healthy`
- Docker Compose will wait until healthcheck passes before starting Gitea

**Healthcheck command:**
```bash
pg_isready -U $POSTGRES_USER -d $POSTGRES_DB
```
This command returns exit code 0 when PostgreSQL is ready to accept connections.

**What happens if Gitea starts before PostgreSQL is ready?**
- Gitea fails to connect to database
- Container enters crash-restart loop
- Error logs show "connection refused" or "database unavailable"
- Gitea web UI shows 500 error or initialization failure
- Must manually restart Gitea after database is ready (without proper depends_on)

## 6. Port Mappings

**Gitea Web UI:**
- Container port: 3000
- Host port: 3000
- Purpose: Access web interface from browser at `http://localhost:3000`

**Gitea SSH:**
- Container port: 22
- Host port: 2222
- Why can't we use port 22 on host? Port 22 is reserved for system SSH (accessing the VM/server itself). If we bind Gitea to host port 22, we can't SSH into our server anymore! Port conflict would prevent container from starting.

**PostgreSQL:**
- Container port: 5432
- Host port: NOT EXPOSED (no port mapping)
- Should it be exposed? NO - Security best practice
- Why not? Database should only be accessible from within Docker network. Exposing it creates unnecessary attack surface. Gitea can reach it via internal network, that's all we need.

---

**This plan shows you understand the architecture before writing code!**

## 7. Additional Security Considerations

**User permissions:**
- Running as UID/GID 1000 prevents privilege escalation
- Gitea process doesn't have root access inside container
- Volume files owned by non-root user

**Network isolation:**
- Custom network prevents accidental exposure
- Only explicitly mapped ports accessible from host
- Database hidden from external access

**Secret management:**
- Passwords in `.env` file (not committed to Git)
- `.env` in `.gitignore` prevents accidental exposure
- Use strong passwords (32+ characters, random)