# Architecture Plan - Gitea Deployment

**Student:** alger  
**Student ID:** 2023903988

## 1. Services Needed

**PostgreSQL Database:**

- Docker image: `postgres:15-alpine`
- Service name: `db`
- Why this image? The Alpine variant is lightweight and secure for production environments; version 15 is stable and fully compatible with Gitea requirements.

**Gitea Application:**

- Docker image: `gitea/gitea:latest`
- Service name: `gitea`
- Why this image? This is the official image maintained by the Gitea team; using "latest" ensures access to the most recent features and security patches without risking compatibility issues from pinning an outdated version.

## 2. Environment Variables

**PostgreSQL requires:**

- `POSTGRES_USER` - Sets the superuser name for the database (e.g., `gitea`).
- `POSTGRES_PASSWORD` - Sets the superuser password; it must be secure and match the password used by Gitea for database connections.
- `POSTGRES_DB` - Creates the initial database name (e.g., `gitea`).

**Gitea requires:**

- `USER_UID=1000` - Runs Gitea as a non-root user (aligns with typical host UID to avoid permission issues on mounted volumes).
- `USER_GID=1000` - Matches the host GID for consistent volume permissions.
- `GITEA__database__DB_TYPE=postgres` - Specifies PostgreSQL as the backend database type.
- `GITEA__database__HOST=db:5432` - Points to the database service hostname and port.
- `GITEA__database__NAME=${POSTGRES_DB}` - References the database name from the environment.
- `GITEA__database__USER=${POSTGRES_USER}` - References the database username.
- `GITEA__database__PASSWD=${POSTGRES_PASSWORD}` - References the database password.
- `GITEA__server__ROOT_URL=http://localhost:3000/` - Defines the base URL for generating web links and redirects.
- `GITEA__server__SSH_PORT=22` - Sets the internal SSH port (which will be mapped to host port 2222).

**Critical question:** What happens if `POSTGRES_PASSWORD` does not match `GITEA__database__PASSWD`? Gitea will fail to authenticate with the database during startup, resulting in connection errors, failed initialization, and the container entering a crash-loop state.

## 3. Volumes

**PostgreSQL volume:**

- Volume name: `postgres_data`
- Container path: `/var/lib/postgresql/data`
- What is stored here? Persistent database files, including tables, indexes, and metadata for users, repositories, and issues; this ensures data survives container restarts or recreations.

**Gitea volume:**

- Volume name: `gitea_data`
- Container path: `/data`
- What is stored here? Git repositories, application configuration files (e.g., `app.ini`), user avatars, attachments, and session data; this persists repositories, user settings, and custom configurations across deployments.

**Question:** What happens to data if we don't use volumes? All data (including repositories, user accounts, and configurations) will be lost upon executing `docker compose down`, as Docker containers are ephemeral by default and discard their internal state.

## 4. Networking

**How Gitea reaches PostgreSQL:**

- Database hostname in Gitea config: `db:5432`
- Why not use "localhost"? In Docker Compose, "localhost" resolves to the current container, not other services in the network.
- Why not use IP address? Container IPs are dynamically assigned and can change; service names are reliably resolved via Docker's internal DNS.

**Network name:** `gitea_network`

## 5. Startup Order

**Which service starts first?** PostgreSQL (`db`), as Gitea requires a running and healthy database to complete its initialization and migration steps.

**How to ensure database is ready before Gitea starts?**

- Use `depends_on` with `condition: service_healthy`.
- Healthcheck command: `pg_isready -U ${POSTGRES_USER} -d ${POSTGRES_DB}`.

**What happens if Gitea starts before PostgreSQL is ready?** Gitea will repeatedly attempt to connect to the database, encounter failures (e.g., "dial tcp: connection refused" errors in logs), and enter a crash-loop restart cycle until the database becomes available.

## 6. Port Mappings

**Gitea Web UI:**

- Container port: `3000`
- Host port: `3000`

**Gitea SSH:**

- Container port: `22`
- Host port: `2222`
- Why can't we use port 22 on host? Port 22 is typically reserved for the host system's native SSH service (e.g., for VM access); mapping to 2222 prevents port conflicts.

**PostgreSQL:**

- Container port: `5432`
- Host port: None (internal only) - No external exposure is needed; Gitea connects via the internal network.