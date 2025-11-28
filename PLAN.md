# Architecture Plan - Gitea Deployment

**Student:** Wren  
**Student ID:** 2023905416

## 1. Services Needed

**PostgreSQL Database:**
- Docker image: postgres:15-alpine (Lightweight Alpine version, suitable for containerization)
- Service name: db (Concise and consistent with Docker Compose naming conventions)
- Why this image? Official PostgreSQL image, Alpine version is small in size and secure, version 15 is stable.

**Gitea Application:**
- Docker image: gitea/gitea:latest (Official latest stable version)
- Service name: gitea (Intuitive service identification)
- Why this image? Maintained by official team, includes full Gitea features, adapted for Docker deployment.

## 2. Environment Variables

**PostgreSQL requires:**
- POSTGRES_USER: Database username (e.g., gitea)
- POSTGRES_PASSWORD: Database password (must match Gitea configuration)
- POSTGRES_DB: Initial database name (e.g., gitea_db)
- POSTGRES_INITDB_ARGS: Optional, initialization parameters

**Gitea requires:**
- USER_UID/USER_GID: User ID for running Gitea (1000, run as non-root for security)
- GITEA__database__DB_TYPE: Database type (postgres)
- GITEA__database__HOST: Database address (db:5432, service name + port in Docker network)
- GITEA__database__NAME: Database name (consistent with POSTGRES_DB)
- GITEA__database__USER: Database username (consistent with POSTGRES_USER)
- GITEA__database__PASSWD: Database password (consistent with POSTGRES_PASSWORD)
- GITEA__server__ROOT_URL: Web access address (http://localhost:3000/)
- GITEA__server__SSH_PORT: External SSH port (2222, mapped host port)

**Critical question:** If passwords do not match, Gitea cannot connect to the database and will fail to start. Logs will show "password authentication failed for user".

## 3. Volumes

**PostgreSQL volume:**
- Volume name: postgres-data
- Container path: /var/lib/postgresql/data (Official default data directory for PostgreSQL)
- What is stored here? Database metadata (users, repository information, permissions, etc.). Data persists even if the container is deleted.

**Gitea volume:**
- Volume name: gitea-data
- Container path: /data (Official default data directory for Gitea)
- What is stored here? Core data such as Git repository files, SSH keys, and configuration files.

**Question:** Without volumes, all data (repositories, users, configurations) will be lost when the container is destroyed, and persistence cannot be achieved.

## 4. Networking

**How Gitea reaches PostgreSQL:**
- Database hostname in Gitea config: db (Docker Compose automatically resolves service names to container IPs)
- Why not use "localhost"? "localhost" inside the container refers to the container itself, not the host, so it cannot access other containers.
- Why not use IP address? Container IPs may change on each startup. Service names (db) are dynamically resolved and more stable.

**Network name:** gitea-network (Custom bridge network to isolate the experimental environment)

## 5. Startup Order

**Which service starts first?** PostgreSQL starts first (Gitea depends on the database).
**How to ensure database is ready before Gitea starts?**
- Use Docker Compose's `depends_on` + `service_healthy` condition, combined with PostgreSQL's `pg_isready` health check.
- Check command: `pg_isready -U gitea -d gitea_db`

**What happens if Gitea starts before PostgreSQL is ready?** Gitea will fail to connect to the database when starting and may restart repeatedly until the database is ready.

## 6. Port Mappings

**Gitea Web UI:**
- Container port: 3000
- Host port: 3000

**Gitea SSH:**
- Container port: 22
- Host port: 2222
- Why can't we use port 22 on host? Port 22 on the host is by default used by the system SSH (for remote login), and mapping will cause conflicts.

**PostgreSQL:**
- Container port: 5432
- Host port: None (Only accessible inside the container to avoid exposure to the public network and improve security)
