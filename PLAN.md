# Architecture Plan - Gitea Deployment

**Student:** Michale  
**Student ID:** 2023905325

## 1. Services Needed

**PostgreSQL Database:**

- Docker image: `postgres:15-alpine`
- Service name: `db`
- Why this image? 
  - Official PostgreSQL image maintained by Docker
  - Alpine version is lightweight and secure
  - Version 15 is stable and well-tested
  - Provides all necessary PostgreSQL features for Gitea

**Gitea Application:**

- Docker image: `gitea/gitea:latest`
- Service name: `gitea`
- Why this image?
  - Official Gitea image maintained by Gitea team
  - Pre-configured and production-ready
  - Supports environment variable configuration
  - Includes SSH server for Git operations

## 2. Environment Variables

**PostgreSQL requires:**

- `POSTGRES_USER` - Database username (e.g., `gitea`)
- `POSTGRES_PASSWORD` - Database password (must be strong and secure)
- `POSTGRES_DB` - Database name (e.g., `gitea`)
- These variables initialize the database when the container first starts

**Gitea requires:**

- `USER_UID=1000` - User ID to run Gitea as (non-root for security)
- `USER_GID=1000` - Group ID to run Gitea as
- `GITEA__database__DB_TYPE=postgres` - Database type
- `GITEA__database__HOST=db:5432` - Database hostname (service name) and port
- `GITEA__database__NAME` - Database name (must match `POSTGRES_DB`)
- `GITEA__database__USER` - Database user (must match `POSTGRES_USER`)
- `GITEA__database__PASSWD` - Database password (must match `POSTGRES_PASSWORD`)
- `GITEA__server__ROOT_URL=http://localhost:3000/` - Public URL for Gitea
- `GITEA__server__SSH_PORT=22` - SSH port inside container
- `GITEA__server__SSH_LISTEN_PORT=22` - SSH listen port

**Critical question:** What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD?

If the passwords don't match, Gitea will fail to connect to PostgreSQL. The database container will start successfully, but Gitea will be unable to authenticate and will show connection errors in logs. The application will not function until the passwords are synchronized.

## 3. Volumes

**PostgreSQL volume:**

- Volume name: `postgres-data`
- Container path: `/var/lib/postgresql/data`
- What is stored here? 
  - All PostgreSQL database files
  - Database schema and metadata
  - User accounts and permissions
  - Transaction logs
  - Without this volume, all data is lost when container stops

**Gitea volume:**

- Volume name: `gitea-data`
- Container path: `/data`
- What is stored here?
  - All Git repositories
  - User uploads and attachments
  - Configuration files
  - SSH keys
  - Session data
  - Without this volume, all repositories and user data are lost

**Question:** What happens to data if we don't use volumes?

Without volumes, all data is stored in the container's writable layer. When the container is removed, all data is permanently lost. Volumes persist data outside the container lifecycle, allowing data to survive container restarts, updates, and removals.

## 4. Networking

**How Gitea reaches PostgreSQL:**

- Database hostname in Gitea config: `db` (the service name)
- Why not use "localhost"? 
  - Each container has its own network namespace
  - "localhost" in Gitea container refers to the Gitea container itself, not the host or other containers
  - Docker Compose creates a DNS entry for each service name
- Why not use IP address?
  - IP addresses are dynamically assigned and can change
  - Service names are stable and managed by Docker Compose
  - Service names are more readable and maintainable

**Network name:** `gitea-network` (custom network for isolation)

## 5. Startup Order

**Which service starts first?** PostgreSQL must start first.

**How to ensure database is ready before Gitea starts?**

- Use `depends_on` with `condition: service_healthy`
- Configure PostgreSQL healthcheck using `pg_isready` command
- Healthcheck verifies PostgreSQL is accepting connections
- Gitea waits until PostgreSQL healthcheck passes before starting

**What happens if Gitea starts before PostgreSQL is ready?**

If Gitea starts before PostgreSQL is ready:
- Gitea will attempt to connect to the database
- Connection will fail with "connection refused" or "host unreachable" errors
- Gitea may crash or enter a retry loop
- Application will not function until database is available
- This is why healthcheck and depends_on are critical

## 6. Port Mappings

**Gitea Web UI:**

- Container port: `3000`
- Host port: `3000`
- Access: `http://localhost:3000`

**Gitea SSH:**

- Container port: `22`
- Host port: `2222`
- Why can't we use port 22 on host?
  - Port 22 on host is typically used by system SSH daemon
  - Using port 22 would conflict with system SSH service
  - Port 2222 is a common alternative for Git SSH operations
  - Access: `ssh://git@localhost:2222/username/repo.git`

**PostgreSQL:**

- Container port: `5432`
- Host port: `(not exposed)`
- Why not expose to host?
  - Database should only be accessible from within Docker network
  - Exposing to host creates unnecessary security risk
  - Gitea can access it via service name `db:5432`
  - No external access needed for this application

---

**This plan shows you understand the architecture before writing code!**

