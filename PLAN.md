# Architecture Plan - Gitea Deployment

**Student:** Bo Liu
**Student ID:** 2023903115

## 1. Services Needed

**PostgreSQL Database:** 
- Docker image: `postgres:15-alpine`
- Service name: `db`
- Why this image? Alpine version is lightweight, secure, and PostgreSQL 15 is stable with good performance.

**Gitea Application:**
- Docker image: `gitea/gitea:latest`
- Service name: `gitea`
- Why this image? Official Gitea image, well-maintained, supports all required features including SSH.

## 2. Environment Variables

**PostgreSQL requires:**
- `POSTGRES_USER` - database username for administrative access
- `POSTGRES_PASSWORD` - database password for security
- `POSTGRES_DB` - default database name for Gitea

**Gitea requires:**
- `GITEA__database__DB_TYPE` - database type (postgres)
- `GITEA__database__HOST` - database hostname and port
- `GITEA__database__NAME` - database name (must match POSTGRES_DB)
- `GITEA__database__USER` - database user (must match POSTGRES_USER)
- `GITEA__database__PASSWD` - database password (must match POSTGRES_PASSWORD)
- `GITEA__server__ROOT_URL` - public URL for web access
- `GITEA__server__SSH_PORT` - SSH port inside container

**Critical question:** What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD?
- Gitea will fail to connect to the database, causing startup errors and service unavailability.

## 3. Volumes

**PostgreSQL volume:**
- Volume name: `gitea-postgres-data`
- Container path: `/var/lib/postgresql/data`
- What is stored here? Database files, user accounts, repository metadata

**Gitea volume:**
- Volume name: `gitea-data`
- Container path: `/data`
- What is stored here? Git repositories, configuration files, user uploads

**Question:** What happens to data if we don't use volumes?
- Data would be stored in container's writable layer and lost when container is removed.

## 4. Networking

**How Gitea reaches PostgreSQL:**
- Database hostname in Gitea config: `db:5432`
- Why not use "localhost"? Because each container has its own localhost
- Why not use IP address? IP addresses are dynamic and change when containers restart

**Network name:** `gitea-network`

## 5. Startup Order

**Which service starts first?** PostgreSQL should start first because Gitea depends on it.

**How to ensure database is ready before Gitea starts?**
- Use healthcheck with `pg_isready` command
- Use `depends_on` with `condition: service_healthy`

**What happens if Gitea starts before PostgreSQL is ready?**
- Gitea will fail to connect to database and may crash or enter error state.

## 6. Port Mappings

**Gitea Web UI:**
- Container port: `3000`
- Host port: `3000`

**Gitea SSH:**
- Container port: `22`
- Host port: `2222`
- Why can't we use port 22 on host? Because port 22 is already used by system SSH daemon.

**PostgreSQL:**
- Container port: `5432`
- Host port: Should NOT be exposed for security reasons - only internal communication.

---

**This plan shows you understand the architecture before writing code!**