# Architecture Plan - Gitea Deployment

**Student:** 张沐阳  
**Student ID:** 2023903693

## 1. Services Needed

**PostgreSQL Database:**
- Docker image: `postgres:15-alpine`
- Service name: `db`
- Why this image? Official PostgreSQL image, Alpine version is lightweight and secure

**Gitea Application:**
- Docker image: `gitea/gitea:latest`
- Service name: `gitea`
- Why this image? Official Gitea image, maintained by Gitea team

## 2. Environment Variables

**PostgreSQL requires:**
- `POSTGRES_USER` - Database username
- `POSTGRES_PASSWORD` - Database password  
- `POSTGRES_DB` - Database name

**Gitea requires:**
- `GITEA__database__DB_TYPE=postgres` - Database type
- `GITEA__database__HOST=db:5432` - Database host and port
- `GITEA__database__NAME=gitea` - Database name (must match PostgreSQL)
- `GITEA__database__USER=gitea` - Database user (must match PostgreSQL)
- `GITEA__database__PASSWD` - Database password (must match PostgreSQL)
- `GITEA__server__ROOT_URL=http://localhost:3000/` - Web UI URL
- `GITEA__server__SSH_PORT=22` - SSH port inside container

**Critical:** If passwords don't match, Gitea cannot connect to database!

## 3. Volumes

**PostgreSQL volume:**
- Volume name: `gitea-postgres-data`
- Container path: `/var/lib/postgresql/data`
- What is stored here? Database files, user data, repository metadata

**Gitea volume:**
- Volume name: `gitea-data`
- Container path: `/data`
- What is stored here? Git repositories, avatars, attachments, configuration

**Without volumes:** All data would be lost when containers restart!

## 4. Networking

**How Gitea reaches PostgreSQL:**
- Database hostname: `db` (the service name in docker-compose.yml)
- Why not "localhost"? Because each container has its own localhost
- Why not IP? IP addresses change when containers restart

**Network name:** `gitea-network`

## 5. Startup Order

**Database starts first** because Gitea depends on it

**Healthcheck ensures database is ready:**
- PostgreSQL healthcheck uses `pg_isready` command
- Gitea waits for `condition: service_healthy`

**If Gitea starts first:** Connection errors, Gitea fails to initialize

## 6. Port Mappings

**Gitea Web UI:**
- Container port: `3000`
- Host port: `3000`

**Gitea SSH:**
- Container port: `22`
- Host port: `2222`
- Why not port 22 on host? Host port 22 is used by system SSH

**PostgreSQL:**
- Container port: `5432`
- Host port: Not exposed (internal only for security)
