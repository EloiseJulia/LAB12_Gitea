# Architecture Plan - Gitea Deployment

**Student:** Adam
**Student ID:** 2023903992

## 1. Services Needed

**PostgreSQL Database:**
- Docker image: `postgres:15-alpine`
- Service name: `db`
- Why this image? Official PostgreSQL image, Alpine version is lightweight and secure, version 15 is stable and reliable for production use

**Gitea Application:**
- Docker image: `gitea/gitea:latest`
- Service name: `gitea`
- Why this image? Official Gitea Docker image, optimized for container environments, includes all necessary components to run Gitea

## 2. Environment Variables

**PostgreSQL requires:**
- `POSTGRES_USER` - Database username (e.g., gitea)
- `POSTGRES_PASSWORD` - Database password (must be strong)
- `POSTGRES_DB` - Database name (e.g., gitea)

**Gitea requires:**
- `GITEA__database__DB_TYPE=postgres` - Specify database type as PostgreSQL
- `GITEA__database__HOST=db:5432` - Database connection address and port
- `GITEA__database__NAME=gitea` - Database name (must match PostgreSQL's POSTGRES_DB)
- `GITEA__database__USER=gitea` - Database username (must match PostgreSQL's POSTGRES_USER)
- `GITEA__database__PASSWD=[password]` - Database password (must match PostgreSQL's POSTGRES_PASSWORD)
- `GITEA__server__ROOT_URL=http://localhost:3000/` - Gitea access URL
- `GITEA__server__SSH_PORT=22` - SSH service port inside container

**How do you ensure passwords match?**
By using the same environment variable values or referencing the same variables from .env file, ensuring PostgreSQL and Gitea use the same authentication credentials

**Critical question:** What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD?
If passwords don't match, Gitea cannot connect to PostgreSQL database, startup will fail with authentication error, and service cannot run properly

## 3. Volumes

**PostgreSQL volume:**
- Volume name: `postgres-data`
- Container path: `/var/lib/postgresql/data`
- What is stored here? All PostgreSQL database files including table data, indexes, transaction logs, and other metadata

**Gitea volume:**
- Volume name: `gitea-data`
- Container path: `/data`
- What is stored here? Git repositories, user uploaded attachments, configuration files, log files, LFS objects, etc.

**Question:** What happens to data if we don't use volumes?
Without volumes, all data is stored in the container's writable layer. When the container is deleted, all data (including Git repositories, user data, database records) is permanently lost

## 4. Networking

**How Gitea reaches PostgreSQL:**
- Database hostname in Gitea config: `db`
- Why not use "localhost"? Because each Docker container has its own network namespace, localhost inside container points to the container itself, not other service containers
- Why not use IP address? Because Docker container IP addresses may change on each startup, using service name allows Docker's built-in DNS to resolve to the correct container IP

**Network name:** `gitea-network`

## 5. Startup Order

**Which service starts first?** PostgreSQL database service must start first because Gitea application depends on the database to store and read data

**How to ensure database is ready before Gitea starts?**
- Use Docker Compose `depends_on` combined with `healthcheck` mechanism
- PostgreSQL health check command: `pg_isready -U $POSTGRES_USER -d $POSTGRES_DB`

**What happens if Gitea starts before PostgreSQL is ready?**
Gitea will try to connect to database but fail, which may cause:
1. Startup failure and exit
2. Entering reconnect loop state
3. Partial functionality unavailable
Requires manual intervention or restart policy

## 6. Port Mappings

**Gitea Web UI:**
- Container port: `3000`
- Host port: `3000`

**Gitea SSH:**
- Container port: `22`
- Host port: `2222`
- Why can't we use port 22 on host? Because port 22 on host is typically occupied by system SSH service for remote server management. Using it would cause conflict

**PostgreSQL:**
- Container port: `5432`
- Host port: Not exposed to host
- Why not expose? PostgreSQL only needs to be accessed internally by Gitea service, no external direct connection needed. Not exposing ports improves security and prevents external attacks

---

**This plan shows you understand the architecture before writing code!**
