# Architecture Plan - Gitea Deployment

**Student:** divid  
**Student ID:** 2023901566

## 1. Services Needed

**PostgreSQL Database:**

- Docker image: postgres:15-alpine
- Service name: db
- Why this image? The official PostgreSQL 15 image provides robust database features with ACID compliance and JSON support; the Alpine variant is lightweight (~50MB), secure (minimal attack surface), and fast to start, making it ideal for containerized production environments.

**Gitea Application:**

- Docker image: gitea/gitea:latest
- Service name: gitea
- Why this image? The official Gitea image is pre-built with all dependencies (Go runtime, Git integration) and supports easy configuration via environment variables; using "latest" ensures access to the most recent stable release (e.g., 1.21+ as of late 2025), including bug fixes and security updates without manual rebuilding.

## 2. Environment Variables

**PostgreSQL requires:**

- POSTGRES_USER=gitea_user: Defines the superuser for the database, used by Gitea for authentication and schema creation.
- POSTGRES_PASSWORD=changeme_db_pass: Sets the password for the POSTGRES_USER, enabling secure connections; must be strong and matched in Gitea config.
- POSTGRES_DB=gitea_db: Creates an initial database named gitea_db on startup, where Gitea stores metadata like users, repos, and issues.

**Gitea requires:**

- GITEA__database__DB_TYPE=postgres: Specifies PostgreSQL as the backend database driver.
- GITEA__database__HOST=db:5432: The hostname (service name) and port for connecting to the DB container.
- GITEA__database__NAME=gitea_db: The target database name, matching PostgreSQL's initial DB.
- GITEA__database__USER=gitea_user: The DB username for Gitea to authenticate with.
- GITEA__database__PASSWD=changeme_db_pass: The DB password, ensuring secure access.
- GITEA__server__ROOT_URL=http://localhost:3000/: Configures the base URL for web links and redirects.
- GITEA__server__SSH_PORT=22: Sets the internal SSH server port for Git operations.
- USER_UID=1000: Runs Gitea as a non-root user to match host filesystem permissions and enhance security.
- USER_GID=1000: Corresponding group ID for the non-root user.
- How do you ensure passwords match? By referencing the same variable (e.g., ${POSTGRES_PASSWORD}) in both services' environment sections, loaded from a shared .env file, preventing mismatches during deployment.

**Critical question:** What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD? Gitea will fail to authenticate with the database during startup, resulting in repeated connection errors (e.g., "pq: password authentication failed"), service crashes, and automatic restarts until corrected, potentially leading to downtime.

## 3. Volumes

**PostgreSQL volume:**

- Volume name: postgres-data
- Container path: /var/lib/postgresql/data
- What is stored here? PostgreSQL's core data files, including WAL logs, table schemas, and query results; this persists user tables, indexes, and Gitea-specific metadata across container restarts.

**Gitea volume:**

- Volume name: gitea-data
- Container path: /data
- What is stored here? Gitea's application data, including Git repositories (.git folders), configuration files (app.ini), avatars, and attachments; this ensures repos and custom settings survive container lifecycle events.

**Question:** What happens to data if we don't use volumes? All data is ephemeral and stored in the container's writable layer; on `docker compose down` or restart, the container is removed, wiping repositories, user accounts, and DB contents—rendering the setup useless for any persistent use case like a real Git server.

## 4. Networking

**How Gitea reaches PostgreSQL:**

- Database hostname in Gitea config: db:5432
- Why not use "localhost"? "localhost" inside the Gitea container resolves to itself, not the separate db container; it would cause connection refusals since no DB server runs locally in Gitea.
- Why not use IP address? Container IPs are dynamically assigned by Docker and change on restarts or scaling; hardcoding IPs breaks portability and requires manual updates, while service names enable automatic DNS resolution via Compose's default network.
**Network name:** gitea-network

## 5. Startup Order

**Which service starts first?** The db service starts first because Gitea requires a fully initialized database to create tables, insert initial data, and perform migrations during its boot process.

**How to ensure database is ready before Gitea starts?**

- What mechanism will you use? Docker Compose's `depends_on` with `condition: service_healthy` to delay Gitea until the db healthcheck passes.
- What command checks if PostgreSQL is ready? `pg_isready -U ${POSTGRES_USER} -d ${POSTGRES_DB}`, which probes the DB for active connections and returns success only when it's accepting queries.

**What happens if Gitea starts before PostgreSQL is ready?** Gitea will attempt DB connections prematurely, encountering timeouts or "connection refused" errors, leading to initialization failures, log spam, and repeated restarts (due to `restart: unless-stopped`), which consumes resources and delays the entire stack from becoming operational.

## 6. Port Mappings

**Gitea Web UI:**

- Container port: 3000
- Host port: 3000

**Gitea SSH:**

- Container port: 22
- Host port: 2222
- Why can't we use port 22 on host? Port 22 on the host is typically reserved for the system's native SSH daemon (for remote VM access); mapping to it would cause a bind conflict, preventing either service from starting.

**PostgreSQL:**

- Container port: 1566
- Host port: Not exposed (no mapping defined)
- Should it be exposed? Why/why not? No, it should not be exposed to the host or external network; the DB is internal-only (accessed via service name in the custom network), reducing attack surface and adhering to least-privilege security—external exposure would invite unauthorized access attempts.

---

**This plan shows you understand the architecture before writing code!**