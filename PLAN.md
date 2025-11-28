# Architecture Plan - Gitea Deployment

**Student:** [John]  
**Student ID:** [2023902040]

## 1. Required Services

**PostgreSQL Database:**
- Docker image: `postgres:15-alpine`
- Service name: `db`
- Why choose this image? Alpine version is more lightweight, suitable for production environment

**Gitea Application:**
- Docker image: `gitea/gitea:latest`
- Service name: `gitea`
- Why choose this image? Official image, continuously updated, good community support

## 2. Environment Variables

**PostgreSQL requires:**
- `POSTGRES_USER` - Database username
- `POSTGRES_PASSWORD` - Database password  
- `POSTGRES_DB` - Database name

**Gitea requires:**
- `GITEA__database__DB_TYPE=postgres`
- `GITEA__database__HOST=db:5432`
- `GITEA__database__NAME` - Must match PostgreSQL
- `GITEA__database__USER` - Must match PostgreSQL
- `GITEA__database__PASSWD` - Must match PostgreSQL
- `GITEA__server__ROOT_URL=http://localhost:3000/`
- `GITEA__server__SSH_PORT=22`

**Critical question:** What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD?
Gitea will be unable to connect to the database, service startup will fail.

## 3. Volumes

**PostgreSQL volume:**
- Volume name: `gitea-postgres-data`
- Container path: `/var/lib/postgresql/data`
- What is stored here? Database files, table data, indexes, etc.

**Gitea volume:**
- Volume name: `gitea-data`
- Container path: `/data`
- What is stored here? Git repositories, attachments, avatars, etc.

**Question:** What happens to data if we don't use volumes?
Data will be lost after container restart.

## 4. Networking

**How Gitea reaches PostgreSQL:**
- Database hostname in Gitea config: `db` (service name)
- Why not use "localhost"? Because each container has its own network namespace
- Why not use IP address? Because IP may change, service name is stable

**Network name:** `gitea-network`

## 5. Startup Order

**Which service starts first?** PostgreSQL starts first
Because Gitea depends on the database to store data

**How to ensure database is ready before Gitea starts?**
Use health check mechanism: `depends_on` + `condition: service_healthy`

**What command checks if PostgreSQL is ready?**
`pg_isready -U $POSTGRES_USER -d $POSTGRES_DB`

**What happens if Gitea starts before PostgreSQL is ready?**
Gitea will fail to connect to the database, may retry indefinitely or crash

## 6. Port Mappings

**Gitea Web UI:**
- Container port: `3000`
- Host port: `3000`

**Gitea SSH:**
- Container port: `22`
- Host port: `2222`
- Why can't we use port 22 on host? Because host system SSH service is already using port 22

**PostgreSQL:**
- Container port: `5432`
- Host port: Not exposed, because only internal access is needed