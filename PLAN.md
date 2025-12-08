# Architecture Plan - Gitea Deployment

**Student:** Leo
**Student ID:** 2023905932

## 1. Services Needed

**PostgreSQL Database:**
- Docker image: `postgres:15-alpine`
- Service name: `db`
- Why this image? It is lightweight (Alpine) and meets the version requirement (15).

**Gitea Application:**
- Docker image: `gitea/gitea:latest`
- Service name: `gitea`
- Why this image? Official image for the Gitea application.

## 2. Environment Variables

**PostgreSQL requires:**
- `POSTGRES_USER`: Sets the superuser name.
- `POSTGRES_PASSWORD`: Sets the superuser password.
- `POSTGRES_DB`: Creates a default database for Gitea.

**Gitea requires:**
- `GITEA__database__DB_TYPE`: postgres
- `GITEA__database__HOST`: db:5432 (Service name `db`)
- `GITEA__database__PASSWD`: Must match `POSTGRES_PASSWORD` to allow connection.

**Critical question:** If passwords don't match, Gitea cannot authenticate with the database, and the application will fail to start or install.

## 3. Volumes

**PostgreSQL volume:**
- Volume name: `postgres_data`
- Container path: `/var/lib/postgresql/data`
- What is stored here? The actual database files. This ensures data survives container restarts.

**Gitea volume:**
- Volume name: `gitea_data`
- Container path: `/data`
- What is stored here? Git repositories, configuration files (app.ini), and log files.

**Question:** If we don't use volumes, all data (repos, users, DB records) will be lost when the containers are removed (`docker compose down`).

## 4. Networking

**How Gitea reaches PostgreSQL:**
- Database hostname: `db`
- Why not "localhost"? Localhost inside the Gitea container refers to the Gitea container itself, not the database container.
- Why not IP? Docker IPs can change; service names (DNS) are stable.

**Network name:** `gitea-network`

## 5. Startup Order

**Which service starts first?** The Database (`db`) must be ready before Gitea starts.

**How to ensure database is ready?**
- Mechanism: Docker Compose `healthcheck` and `depends_on`.
- Command: `pg_isready -U ${POSTGRES_USER} -d ${POSTGRES_DB}`

**What happens if Gitea starts too early?** Gitea will crash or throw connection errors because the database port isn't accepting connections yet.

## 6. Port Mappings

**Gitea Web UI:**
- Container port: 3000
- Host port: 3000

**Gitea SSH:**
- Container port: 22
- Host port: 2222
- Why? Port 22 on the host is already used by the system's SSH server (for us to login to the VM). We must map a different host port (2222) to the container's SSH port.

**PostgreSQL:**
- Container port: 5432
- Host port: Not exposed (Internal only for security).
