# Architecture Plan - Gitea Deployment

**Student:** John Doe  
**Student ID:** 2023123456

## 1. Services Needed

**PostgreSQL Database:**

- Docker image: `postgres:15-alpine`
- Service name: `db`
- Why this image? Official PostgreSQL image with Alpine variant (smaller size, suitable for containers) and version 15 (stable, recommended for Gitea).

**Gitea Application:**

- Docker image: `gitea/gitea:latest`
- Service name: `gitea`
- Why this image? Official Gitea image maintained by the Gitea team, includes all necessary components for the Git server.

## 2. Environment Variables

**PostgreSQL requires:**

- `POSTGRES_USER`: Database username (e.g., `gitea_user`)
- `POSTGRES_PASSWORD`: Password for the database user
- `POSTGRES_DB`: Name of the database (e.g., `gitea_db`)

**Gitea requires:**

- `GITEA__database__DB_TYPE`: Database type (`postgres`)
- `GITEA__database__HOST`: Database hostname (`db:5432`, where `db` is the PostgreSQL service name)
- `GITEA__database__NAME`: Database name (must match `POSTGRES_DB`)
- `GITEA__database__USER`: Database user (must match `POSTGRES_USER`)
- `GITEA__database__PASSWD`: Database password (must match `POSTGRES_PASSWORD`)
- `GITEA__server__ROOT_URL`: Base URL for Gitea (`http://localhost:3000/`)
- `GITEA__server__SSH_PORT`: Host port for SSH (`2222`)
- `USER_UID`: UID for Gitea user (`1000`)
- `USER_GID`: GID for Gitea user (`1000`)

**Critical question:** If `POSTGRES_PASSWORD` ≠ `GITEA_DB_PASSWORD`, Gitea will fail to authenticate with PostgreSQL, resulting in database connection errors during startup.

## 3. Volumes

**PostgreSQL volume:**

- Volume name: `postgres-data`
- Container path: `/var/lib/postgresql/data`
- What is stored here? PostgreSQL database files (metadata, user data, repository information).

**Gitea volume:**

- Volume name: `gitea-data`
- Container path: `/data/gitea`
- What is stored here? Git repositories, user uploads, configuration files, and logs.

**Question:** Without volumes, all data (repositories, database records) will be lost when containers are stopped or removed, as container storage is ephemeral.

## 4. Networking

**How Gitea reaches PostgreSQL:**

- Database hostname in Gitea config: `db` (the PostgreSQL service name)
- Why not use "localhost"? "localhost" inside the Gitea container refers to the container itself, not the PostgreSQL container.
- Why not use IP address? IP addresses of containers are dynamic (change on restart), but service names are static in Docker networks.

**Network name:** `gitea-network`

## 5. Startup Order

**Which service starts first?** PostgreSQL. Gitea depends on a running database to initialize and operate.

**How to ensure database is ready before Gitea starts?**

- Use Docker Compose `healthcheck` on PostgreSQL to verify it’s accepting connections.
- Gitea uses `depends_on` with `condition: service_healthy` to wait for PostgreSQL.
- Command to check PostgreSQL: `pg_isready -U $POSTGRES_USER -d $POSTGRES_DB`

**What happens if Gitea starts before PostgreSQL is ready?** Gitea will fail to connect to the database, log errors, and may crash or enter a restart loop.

## 6. Port Mappings

**Gitea Web UI:**

- Container port: `3000`
- Host port: `3000`

**Gitea SSH:**

- Container port: `22`
- Host port: `2222`
- Why can't we use port 22 on host? Port 22 is typically reserved for the system’s SSH service (used to access the host machine), so we avoid conflict by using 2222.

**PostgreSQL:**

- Container port: `5432`
- Host port: Not exposed. Exposing it would create a security risk (direct database access from the host). Gitea accesses it via the internal network.
