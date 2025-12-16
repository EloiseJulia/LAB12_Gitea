# Architecture Plan - Gitea Deployment

**Student:** zima 
**Student ID:** 2023902042

## 1. Services Needed

**PostgreSQL Database:**

- Docker image: `postgres:15-alpine`
- Service name: `db`
- Why this image? Alpine version is lightweight, uses fewer resources, suitable for development environment

**Gitea Application:**

- Docker image: `gitea/gitea:latest`
- Service name: `gitea`
- Why this image? Official image, well-maintained, comprehensive documentation

## 2. Environment Variables

**PostgreSQL requires:**

- `POSTGRES_USER`: Database username
- `POSTGRES_PASSWORD`: Database password  
- `POSTGRES_DB`: Database name
- Purpose: Creates user and database during initialization

**Gitea requires:**

- `USER_UID`: User ID for running Gitea
- `USER_GID`: Group ID for running Gitea
- `GITEA__database__DB_TYPE`: Database type (postgres)
- `GITEA__database__HOST`: Database host (db:5432)
- `GITEA__database__NAME`: Database name (must match PostgreSQL)
- `GITEA__database__USER`: Database user (must match PostgreSQL)
- `GITEA__database__PASSWD`: Database password (must match PostgreSQL)
- `GITEA__server__ROOT_URL`: Root URL (http://localhost:3000/)
- `GITEA__server__SSH_PORT`: SSH port (22)

**Critical question:** What if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD?
Gitea cannot connect to the database, service startup fails. Must ensure both passwords are identical.

## 3. Volumes

**PostgreSQL volume:**

- Volume name: `gitea-postgres-data`
- Container path: `/var/lib/postgresql/data`
- What is stored here? All database data files, including tables, indexes, etc.

**Gitea volume:**

- Volume name: `gitea-data`
- Container path: `/data`
- What is stored here? Gitea configuration files, repository data, user data, etc.

**Question:** What happens without volumes?
Data is stored inside containers, when containers are deleted, all data is lost. Volumes ensure data persistence.

## 4. Networking

**How Gitea reaches PostgreSQL:**

- Database hostname in Gitea config: `db:5432`
- Why not use "localhost"? Because Gitea and PostgreSQL are in different containers, "localhost" inside container points to itself
- Why not use IP address? Using service names is more stable, Docker resolves service names to correct container IPs

**Network name:** `gitea-network`

## 5. Startup Order

**Which service starts first?** PostgreSQL should start first because Gitea depends on the database

**How to ensure database is ready before Gitea starts?**

- Use `depends_on` with `condition: service_healthy`
- PostgreSQL healthcheck: `pg_isready -U $POSTGRES_USER -d $POSTGRES_DB`

**What happens if Gitea starts before PostgreSQL is ready?**
Gitea fails to start because it cannot connect to the database, may show "connection refused" errors.

## 6. Port Mappings

**Gitea Web UI:**

- Container port: `3000`
- Host port: `3000`

**Gitea SSH:**

- Container port: `22`
- Host port: `2222`
- Why can't we use port 22 on host? Because host port 22 is already used by system SSH service

**PostgreSQL:**

- Container port: `5432`
- Host port: Should NOT be exposed to host, database only needs internal Docker network access

---

**This plan shows you understand the architecture before writing code!**