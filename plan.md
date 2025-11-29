# Architecture Plan - Gitea Deployment

**Student:** Cao Zikang  
**Student ID:** 2023905938

## 1. Services Needed

**PostgreSQL Database:**

- Docker image: `postgres:15-alpine`
- Service name: `db`
- Why this image? Lightweight, official, supports healthcheck with `pg_isready`, and matches requirement for PostgreSQL 15.

**Gitea Application:**

- Docker image: `gitea/gitea:latest`
- Service name: `gitea`
- Why this image? Official Gitea image, pre-built, includes SSH server, and supports environment-based configuration.

## 2. Environment Variables

**PostgreSQL requires:**

- `POSTGRES_USER`: Database username (e.g., `gitea`)
- `POSTGRES_PASSWORD`: Strong password for the user
- `POSTGRES_DB`: Database name (e.g., `gitea`)

**Gitea requires:**

- `USER_UID=1000`, `USER_GID=1000`: Run as non-root user for security
- `GITEA__database__DB_TYPE=postgres`: Use PostgreSQL
- `GITEA__database__HOST=db:5432`: Connect to `db` service on port 5432
- `GITEA__database__NAME`, `USER`, `PASSWD`: Must match PostgreSQL settings
- `GITEA__server__ROOT_URL=http://localhost:3000/`: Public URL for web UI
- `GITEA__server__SSH_PORT=2222`: Advertised SSH port for Git clients

**Critical question:** What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD?  
→ Gitea fails to connect to the database during startup, causing the application to crash or show "Database connection failed".

## 3. Volumes

**PostgreSQL volume:**

- Volume name: `postgres-data`
- Container path: `/var/lib/postgresql/data`
- What is stored here? All database files (users, repos metadata, issues, etc.)

**Gitea volume:**

- Volume name: `gitea-data`
- Container path: `/data`
- What is stored here? Git repositories, avatars, logs, SSH keys, and configuration

**Question:** What happens to data if we don't use volumes?  
→ All data is lost when containers are removed (`docker compose down -v`), making the service stateless and unusable for persistent Git hosting.

## 4. Networking

**How Gitea reaches PostgreSQL:**

- Database hostname in Gitea config: `db`
- Why not use "localhost"? Because `localhost` inside Gitea container refers to itself, not the PostgreSQL container.
- Why not use IP address? IPs are dynamic in Docker; service names resolve via internal DNS.

**Network name:** `gitea-net` (custom bridge network for isolation)

## 5. Startup Order

**Which service starts first?** PostgreSQL must start first because Gitea depends on it.

**How to ensure database is ready before Gitea starts?**

- Use `healthcheck` in PostgreSQL service (`pg_isready`)
- Set `depends_on` condition in Gitea: `condition: service_healthy`

**What happens if Gitea starts before PostgreSQL is ready?**  
→ Gitea tries to connect to a non-ready DB, fails initialization, and may exit or retry indefinitely, delaying service availability.

## 6. Port Mappings

**Gitea Web UI:**

- Container port: `3000`
- Host port: `3000`

**Gitea SSH:**

- Container port: `22`
- Host port: `2222`
- Why can't we use port 22 on host? Because port 22 is already used by the host's system SSH daemon (for VM access). Using `2222` avoids conflict.

**PostgreSQL:**

- Container port: `5432`
- Host port: **Not exposed** — only accessible internally via Docker network for security.