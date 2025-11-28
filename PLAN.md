# Architecture Plan - Gitea Deployment

**Student:** edison
**Student ID:** 2023902047

## 1. Services Needed

**PostgreSQL Database:**

- Docker image: postgres:15-alpine
- Service name: db
- Why this image? Alpine variant is lightweight and secure for production; version 15 is stable and matches Gitea requirements.

**Gitea Application:**

- Docker image: gitea/gitea:latest
- Service name: gitea
- Why this image? Official image from Gitea maintainers; "latest" ensures up-to-date features without specifying a version that might break.

## 2. Environment Variables

**PostgreSQL requires:**

- POSTGRES_USER - Sets the superuser name for the database (e.g., gitea).
- POSTGRES_PASSWORD - Sets the superuser password; must be secure and match Gitea's DB password.
- POSTGRES_DB - Creates the initial database name (e.g., gitea).

**Gitea requires:**

- USER_UID=1000 - Runs Gitea as non-root user (matches host UID for volume permissions).
- USER_GID=1000 - Matches host GID for volume permissions.
- GITEA__database__DB_TYPE=postgres - Specifies PostgreSQL as the database type.
- GITEA__database__HOST=db:5432 - Hostname and port of the DB service.
- GITEA__database__NAME=${POSTGRES_DB} - Database name (references .env).
- GITEA__database__USER=${POSTGRES_USER} - Database username.
- GITEA__database__PASSWD=${POSTGRES_PASSWORD} - Database password.
- GITEA__server__ROOT_URL=http://localhost:3000/ - Base URL for web links.
- GITEA__server__SSH_PORT=22 - Internal SSH port (mapped to host 2222).

**Critical question:** What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD? Gitea will fail to connect to the database during startup, causing initialization errors and the container to crash-loop.

## 3. Volumes

**PostgreSQL volume:**

- Volume name: postgres_data
- Container path: /var/lib/postgresql/data
- What is stored here? Database files (tables, metadata for users/repos); persists across restarts.

**Gitea volume:**

- Volume name: gitea_data
- Container path: /data
- What is stored here? Git repositories, configuration files, avatars, and attachments; persists repos and settings.

**Question:** What happens to data if we don't use volumes? All data (repos, users) is lost on `docker compose down`, as containers are ephemeral.

## 4. Networking

**How Gitea reaches PostgreSQL:**

- Database hostname in Gitea config: db:5432
- Why not use "localhost"? In Docker Compose, "localhost" refers to the container itself, not other services.
- Why not use IP address? IPs are dynamic; service names are resolved via the internal DNS.

**Network name:** gitea_network

## 5. Startup Order

**Which service starts first?** PostgreSQL (db), because Gitea needs a running database to initialize.

**How to ensure database is ready before Gitea starts?**

- Use `depends_on` with `condition: service_healthy`.
- Healthcheck command: pg_isready -U ${POSTGRES_USER} -d ${POSTGRES_DB}.

**What happens if Gitea starts before PostgreSQL is ready?** Gitea will attempt DB connection, fail repeatedly, log errors like "dial tcp: connection refused," and enter a crash loop until DB is up.

## 6. Port Mappings

**Gitea Web UI:**

- Container port: 3000
- Host port: 3000

**Gitea SSH:**

- Container port: 22
- Host port: 2222
- Why can't we use port 22 on host? Port 22 is reserved for host system SSH (e.g., accessing your VM); mapping to 2222 avoids conflicts.

**PostgreSQL:**

- Container port: 5432
- Host port: None (internal only) - No need to expose; Gitea connects internally via network.