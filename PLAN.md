# Architecture Plan - Gitea Deployment

**Student:** Jacob
**Student ID:** 2023905317

## 1. Services Needed

**PostgreSQL Database:**
- Docker image: `postgres:15-alpine`
- Service name: `db`
- Why this image? Alpine version is lightweight, uses less resources, suitable for learning environment

**Gitea Application:**
- Docker image: `gitea/gitea:latest`
- Service name: `gitea`
- Why this image? Official image, regularly updated, good community support

## 2. Environment Variables

**PostgreSQL requires:**
- `POSTGRES_USER` - Database username
- `POSTGRES_PASSWORD` - Database password
- `POSTGRES_DB` - Database name

**Gitea requires:**
- `GITEA__database__DB_TYPE=postgres` - Database type
- `GITEA__database__HOST=db:5432` - Database host and port
- `GITEA__database__NAME` - Database name (must match PostgreSQL)
- `GITEA__database__USER` - Username (must match PostgreSQL)
- `GITEA__database__PASSWD` - Password (must match PostgreSQL)
- `GITEA__server__ROOT_URL=http://localhost:3000/` - Website root URL
- `GITEA__server__SSH_PORT=22` - SSH port

**Critical question:** If POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD, Gitea cannot connect to database, service fails to start

## 3. Volumes

**PostgreSQL volume:**
- Volume name: `gitea-postgres-data`
- Container path: `/var/lib/postgresql/data`
- What is stored here? All database data including user info, repository metadata

**Gitea volume:**
- Volume name: `gitea-data`
- Container path: `/data`
- What is stored here? Git repository files, user uploads, Gitea configuration

**Question:** Without volumes, all data is lost when containers restart!

## 4. Networking

**How Gitea reaches PostgreSQL:**
- Database hostname in Gitea config: `db`
- Why not use "localhost"? Each container has its own network namespace
- Why not use IP address? Docker-assigned IP may change, service name is stable

**Network name:** `gitea-network`

## 5. Startup Order

**Which service starts first?** PostgreSQL must start first because Gitea depends on database

**How to ensure database is ready before Gitea starts?**
- Use `depends_on` with health check
- PostgreSQL health check command: `pg_isready -U $POSTGRES_USER -d $POSTGRES_DB`

**What happens if Gitea starts before PostgreSQL is ready?** Gitea fails to start, cannot connect to database

## 6. Port Mappings

**Gitea Web UI:**
- Container port: `3000`
- Host port: `3000`

**Gitea SSH:**
- Container port: `22`
- Host port: `2222`
- Why can't we use port 22 on host? Host port 22 is already used by system SSH service

**PostgreSQL:**
- Container port: `5432`
- Host port: Should NOT be exposed, only internal access needed, exposing creates security risk