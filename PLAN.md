# Architecture Plan - Gitea Deployment

**Student:** Eloise  
**Student ID:** 2023900907

## 1. Services Needed

**PostgreSQL Database:**
- Docker image: `postgres:15-alpine`
- Service name: `db`
- Why this image? 
  - PostgreSQL 15 is the current stable version, providing reliable data storage
  - Alpine version is lightweight and secure, suitable for production environments
  - Officially maintained image with timely updates and comprehensive documentation

**Gitea Application:**
- Docker image: `gitea/gitea:latest`
- Service name: `gitea`
- Why this image?
  - Officially maintained Docker image by Gitea, ensuring stability and security
  - Using latest tag to get the newest features and fixes
  - Supports flexible configuration through environment variables without code modification

## 2. Environment Variables

**PostgreSQL requires:**
- `POSTGRES_USER`: Database username for creating the database administrator account
- `POSTGRES_PASSWORD`: Database password that must match the password in Gitea configuration
- `POSTGRES_DB`: Database name that Gitea will use to store metadata

**Gitea requires:**
- `USER_UID`: User ID to run Gitea (Mac system: 502)
- `USER_GID`: Group ID to run Gitea (Mac system: 20)
- `GITEA__database__DB_TYPE`: Database type, set to `postgres`
- `GITEA__database__HOST`: Database host address, using service name `db:5432`
- `GITEA__database__NAME`: Database name, must match `POSTGRES_DB`
- `GITEA__database__USER`: Database username, must match `POSTGRES_USER`
- `GITEA__database__PASSWD`: Database password, must exactly match `POSTGRES_PASSWORD`
- `GITEA__server__ROOT_URL`: Root URL for Gitea Web UI, set to `http://localhost:3000/`
- `GITEA__server__SSH_PORT`: SSH port, set to `2222` (container still uses port 22 internally)

**How do you ensure passwords match?**
- Define unified variables in `.env` file, such as `DB_PASSWORD`
- PostgreSQL uses `${DB_PASSWORD}`, Gitea uses the same `${DB_PASSWORD}`
- This ensures both services use exactly the same password

**Critical question:** What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD?
- Gitea will be unable to connect to the PostgreSQL database
- Container startup will fail with errors: `dial tcp: lookup db on 127.0.0.11:53: no such host` or authentication failure
- Services will not work properly, requiring environment variable configuration check

## 3. Volumes

**PostgreSQL volume:**
- Volume name: `postgres-data`
- Container path: `/var/lib/postgresql/data`
- What is stored here?
  - All database data files
  - Tables, indexes, transaction logs
  - User permissions and configuration information
  - If volumes are not used, all data will be lost when the container is deleted

**Gitea volume:**
- Volume name: `gitea-data`
- Container path: `/data`
- What is stored here?
  - Git repository files (all user code repositories)
  - Gitea configuration files
  - Attachments and uploaded files
  - Log files
  - If volumes are not used, all repositories and configurations will be lost after container restart

**Question:** What happens to data if we don't use volumes?
- Data is stored in the container's writable layer
- When the container is deleted, all data is lost
- Cannot maintain data persistence between container restarts
- Cannot backup and restore data
- This is unacceptable in production environments

## 4. Networking

**How Gitea reaches PostgreSQL:**
- Database hostname in Gitea config: `db` (Docker Compose service name)
- Why not use "localhost"?
  - Inside the container, `localhost` refers to the container itself, not other containers
  - PostgreSQL runs in a separate container, so the service name must be used for access
- Why not use IP address?
  - Docker Compose dynamically assigns IP addresses, which may change after restart
  - Using service names is more stable and reliable, Docker's DNS resolution handles this automatically
  - Configuration is clearer and easier to maintain

**Network name:** `gitea-network`
- Use custom bridge network
- Allows containers to communicate through service names
- Isolated from other Docker networks, improving security

## 5. Startup Order

**Which service starts first?** PostgreSQL database must start first
- Gitea application depends on the database to store and read data
- If Gitea starts first, it will attempt to connect to the database but fail
- Database needs time to initialize, especially on first startup

**How to ensure database is ready before Gitea starts?**
- Use `depends_on` to configure service dependencies
- Combine with `healthcheck` mechanism to wait for database health check to pass
- PostgreSQL health check uses `pg_isready -U ${POSTGRES_USER} -d ${POSTGRES_DB}` command
- Configure `condition: service_healthy` to ensure Gitea only starts after database is fully ready

**What happens if Gitea starts before PostgreSQL is ready?**
- Gitea will attempt to connect to the database but fail
- Container may enter a restart loop, continuously attempting to connect
- Logs will show connection errors: `dial tcp: lookup db` or `authentication failed`
- Poor user experience, requires manual service restart
- May lead to data inconsistency or configuration errors

## 6. Port Mappings

**Gitea Web UI:**
- Container port: `3000`
- Host port: `3000`
- Users access the Web interface through browser at `http://localhost:3000`

**Gitea SSH:**
- Container port: `22` (SSH port inside container)
- Host port: `2222` (port mapped to host)
- Why can't we use port 22 on host?
  - Port 22 is the standard port for system SSH service
  - Mac system already uses port 22 for remote login
  - If mapped to 22, it will conflict with system SSH, preventing system access
  - Using 2222 avoids conflicts while maintaining Git SSH operation functionality

**PostgreSQL:**
- Container port: `5432` (PostgreSQL default port)
- Host port: Not exposed to host
- Why not expose?
  - PostgreSQL only needs to be accessed by Gitea container, no external access needed
  - Not exposing the port improves security and reduces attack surface
  - Through Docker internal network, Gitea can securely access the database
  - If debugging is needed, can use `docker compose exec` to access the container

---

**This plan shows you understand the architecture before writing code!**
