# Architecture Plan - Gitea Deployment

**Student:** Rick  
**Student ID:** 2023901697

## 1. Services Needed

**PostgreSQL Database:**
- Docker image: postgres:15-alpine
- Service name: db
- Why this image? 
  - Alpine-based image is smaller and more secure
  - PostgreSQL 15 is a stable version, compatible with Gitea's official recommendations
  - Lightweight image suitable for development/testing environments

**Gitea Application:**
- Docker image: gitea/gitea:latest
- Service name: gitea
- Why this image?
  - Officially maintained by Gitea team, ensuring timely updates and compatibility
  - Includes full Gitea features (Web UI + SSH service)
  - Supports flexible configuration via environment variables

## 2. Environment Variables

**PostgreSQL requires:**
- POSTGRES_USER: Database username (e.g., gitea)
- POSTGRES_PASSWORD: Database password (must match Gitea configuration)
- POSTGRES_DB: Initial database name (e.g., gitea)
- POSTGRES_INITDB_ARGS: Optional, initialization parameters

**Gitea requires:**
- GITEA__database__TYPE: Database type (postgres)
- GITEA__database__HOST: Database address (db:5432, where "db" is the PostgreSQL service name)
- GITEA__database__NAME: Database name (must match POSTGRES_DB)
- GITEA__database__USER: Database username (must match POSTGRES_USER)
- GITEA__database__PASSWD: Database password (must match POSTGRES_PASSWORD)
- GITEA__server__ROOT_URL: Web access root URL (http://localhost:3000/)
- GITEA__server__SSH_PORT: External SSH port (2222)
- USER_UID: UID of the user running Gitea (1000)
- USER_GID: GID of the user running Gitea (1000)

**How to ensure password matching?**
- Manage password variables uniformly via the .env file; both PostgreSQL and Gitea reference the same variable
- Verify password consistency in the .env file before deployment

**Critical question: What if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD?**
- Gitea cannot connect to the PostgreSQL database
- The Gitea container will report an error and exit after startup
- The Web UI will be inaccessible, and database authentication failure messages will appear in the logs

## 3. Volumes

**PostgreSQL volume:**
- Volume name: postgres-data
- Container path: /var/lib/postgresql/data
- Stored content: All PostgreSQL data (users, repository metadata, configurations, etc.)

**Gitea volume:**
- Volume name: gitea-data
- Container path: /data
- Stored content: Git repository files, Gitea configurations, SSH keys, attachments, etc.

**What happens if volumes are not used?**
- All data will be lost when the container is destroyed (repositories, users, configurations, etc.)
- Data persistence cannot be achieved, and the container will return to its initial state after restart

## 4. Networking

**How Gitea reaches PostgreSQL:**
- Database hostname in Gitea config: db (Docker Compose service name)
- Why not use "localhost"?
  - "localhost" refers to the Gitea container itself, not the host/PostgreSQL container
- Why not use an IP address?
  - IP addresses may change after container restarts
  - Docker Compose automatically configures DNS resolution for service names, which is more stable

**Network name:** gitea-network

## 5. Startup Order

**Which service starts first?**
- PostgreSQL (db) starts first
- Reason: Gitea depends on the database and cannot start normally if the database is not ready

**How to ensure Gitea starts after the database is ready?**
- Use Docker Compose's `depends_on` + `healthcheck`
- PostgreSQL health check command: `pg_isready -U $POSTGRES_USER -d $POSTGRES_DB`
- Gitea configuration: `depends_on: db: { condition: service_healthy }`

**What happens if Gitea starts first?**
- Gitea will attempt to connect to the database when starting, but the database is not ready
- Gitea will retry the connection continuously until it times out and exits
- Even if the database starts later, Gitea needs to be restarted manually

## 6. Port Mappings

**Gitea Web UI:**
- Container port: 3000
- Host port: 3000

**Gitea SSH:**
- Container port: 22
- Host port: 2222
- Why can't we use host port 22?
  - Host port 22 is usually occupied by the system SSH service
  - Avoid port conflicts and distinguish between system SSH and Gitea SSH

**PostgreSQL:**
- Container port: 5432
- Host port: None (not exposed)
- Reason: Only internal container access is required; exposing to the host poses security risks