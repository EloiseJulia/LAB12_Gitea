# Architecture Plan - Gitea Deployment

**Student:** Michael Yu  
**Student ID:** 2023902046

## 1. Services Needed

**PostgreSQL Database:**

- Docker image: `postgres:15-alpine`
- Service name: `db`
- Why this image? Lightweight official build with long-term support, includes `pg_isready` for better healthchecks.

**Gitea Application:**

- Docker image: `gitea/gitea:1.22-rootless`
- Service name: `gitea`
- Why this image? Official upstream image with both HTTP and SSH enabled; rootless variant reduces privileges for better security.

## 2. Environment Variables

**PostgreSQL requires:**

- `POSTGRES_USER` – admin username automatically created on first boot.
- `POSTGRES_PASSWORD` – password for that user (must stay secret).
- `POSTGRES_DB` – default database name where Gitea will store metadata.

**Gitea requires:**

- `GITEA_DB_TYPE` – set to `postgres` so Gitea loads the right driver.
- `GITEA_DB_HOST` – hostname:port of the database service (`db:5432`).
- `GITEA_DB_NAME` – database name, must match `POSTGRES_DB`.
- `GITEA_DB_USER` – database username, must match `POSTGRES_USER`.
- `GITEA_DB_PASSWORD` – database password, must match `POSTGRES_PASSWORD`.
- `GITEA_ROOT_URL` – external URL used in emails/clones (`http://localhost:3000/`).
- `GITEA_SSH_PORT` – exposed port (2222) so clone URLs are correct.

**Critical question:** If `POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD`, Gitea cannot authenticate to PostgreSQL, so migrations fail and the app loops on startup.

## 3. Volumes

**PostgreSQL volume:**

- Volume name: `postgres-data`
- Container path: `/var/lib/postgresql/data`
- What is stored here? Actual database files (tables, WAL, metadata) for persistence.

**Gitea volume:**

- Volume name: `gitea-data`
- Container path: `/var/lib/gitea`
- What is stored here? Git repositories, uploaded assets, app configs, SSH keys.

**Question:** Without volumes every bit of data stays inside the container layer; removing or recreating the containers deletes all repos and metadata.

## 4. Networking

**How Gitea reaches PostgreSQL:**

- Database hostname in Gitea config: `db` (the Compose service name) on port `5432`.
- Why not use "localhost"? Inside the Gitea container `localhost` points back to the container itself, not the database container.
- Why not use IP address? Container IPs are dynamic; service discovery via name works across restarts and other hosts.

**Network name:** `gitea-net` (custom bridge network for isolation).

## 5. Startup Order

**Which service starts first?** PostgreSQL must be healthy before Gitea runs migrations.

**How to ensure database is ready before Gitea starts?**

- Use `depends_on` with `condition: service_healthy`.
- Health command: `pg_isready -U ${POSTGRES_USER} -d ${POSTGRES_DB}`.

**What happens if Gitea starts before PostgreSQL is ready?** The application fails to connect, retries repeatedly, and may crash-loop until the database eventually comes up.

## 6. Port Mappings

**Gitea Web UI:**

- Container port: 3000
- Host port: 3000

**Gitea SSH:**

- Container port: 22
- Host port: 2222
- Why can't we use port 22 on host? macOS SSH daemon already binds 22 for OS logins, so binding it would break remote access.

**PostgreSQL:**

- Container port: 5432
- Host port: none (kept internal since only Gitea needs it).

---

This plan demonstrates the architecture before writing the Compose file.

