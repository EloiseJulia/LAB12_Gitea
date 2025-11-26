# Architecture Plan - Gitea Deployment

**Student:** Eve
**Student ID:** 2023902043

## 1. Services Needed

**PostgreSQL Database:**

- Docker image: `postgres:15-alpine`
- Service name: `db`
- Why this image? Alpine version is lightweight and secure, PostgreSQL 15 is stable version

**Gitea Application:**

- Docker image: `gitea/gitea:latest`
- Service name: `gitea`
- Why this image? Official Gitea image, well-maintained and production-ready

## 2. Environment Variables

**PostgreSQL requires:**

- `POSTGRES_USER` - database username for Gitea
- `POSTGRES_PASSWORD` - database password for Gitea  
- `POSTGRES_DB` - database name for Gitea

**Gitea requires:**

- `GITEA__database__DB_TYPE=postgres`
- `GITEA__database__HOST=db:5432`
- `GITEA__database__NAME` - must match POSTGRES_DB
- `GITEA__database__USER` - must match POSTGRES_USER
- `GITEA__database__PASSWD` - must match POSTGRES_PASSWORD
- `GITEA__server__ROOT_URL=http://localhost:3000/`
- `GITEA__server__SSH_PORT=22`
- `USER_UID=1000`
- `USER_GID=1000`

**Critical question:** If POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD, Gitea cannot connect to database and will fail to start.

## 3. Volumes

**PostgreSQL volume:**

- Volume name: `gitea-postgres-data`
- Container path: `/var/lib/postgresql/data`
- What is stored here? Database files, tables, indexes, and metadata

**Gitea volume:**

- Volume name: `gitea-data` 
- Container path: `/data`
- What is stored here? Git repositories, user avatars, attachments, and Gitea configuration

**Question:** Without volumes, all data would be lost when containers are removed. Volumes provide persistent storage.

## 4. Networking

**How Gitea reaches PostgreSQL:**

- Database hostname in Gitea config: `db` (Docker service name)
- Why not use "localhost"? Because each container has its own localhost, not shared
- Why not use IP address? IP addresses can change when containers restart, but service names are stable

**Network name:** `gitea-network`

## 5. Startup Order

**Which service starts first?** PostgreSQL should start first because Gitea depends on it

**How to ensure database is ready before Gitea starts?**
- Use healthcheck with `pg_isready` command
- Use `depends_on` with `condition: service_healthy`

**What happens if Gitea starts before PostgreSQL is ready?** Gitea will fail to connect to database and may crash or enter error state

## 6. Port Mappings

**Gitea Web UI:**
- Container port: `3000`
- Host port: `3000`

**Gitea SSH:**
- Container port: `22` 
- Host port: `2222`
- Why can't we use port 22 on host? Because port 22 is already used by system SSH daemon

**PostgreSQL:**
- Container port: `5432`
- Host port: Should NOT be exposed for security reasons, only Gitea needs access

---

**This plan shows you understand the architecture before writing code!**