# Architecture Plan - Gitea Deployment

**Student:** Luke  
**Student ID:** 2023905941

## 1. Services Needed

**PostgreSQL Database:**
- Docker image: postgres:15-alpine
- Service name: db
- Why this image? Official PostgreSQL image, Alpine version is lightweight and secure

**Gitea Application:**
- Docker image: gitea/gitea:latest
- Service name: gitea
- Why this image? Official Gitea image, well-maintained and documented

## 2. Environment Variables

**PostgreSQL requires:**
- POSTGRES_USER - Database username
- POSTGRES_PASSWORD - Database password  
- POSTGRES_DB - Database name

**Gitea requires:**
- GITEA__database__DB_TYPE=postgres
- GITEA__database__HOST=db:5432
- GITEA__database__NAME - Must match POSTGRES_DB
- GITEA__database__USER - Must match POSTGRES_USER
- GITEA__database__PASSWD - Must match POSTGRES_PASSWORD

**Critical question:** If POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD, Gitea cannot connect to database and will fail to start.

## 3. Volumes

**PostgreSQL volume:**
- Volume name: postgres-data
- Container path: /var/lib/postgresql/data
- What is stored here? Database files, user accounts, repository metadata

**Gitea volume:**
- Volume name: gitea-data
- Container path: /data
- What is stored here? Git repositories, attachments, avatars, configuration

**Question:** Without volumes, all data would be lost when containers are stopped or recreated.

## 4. Networking

**How Gitea reaches PostgreSQL:**
- Database hostname in Gitea config: db (service name in docker-compose)
- Why not use "localhost"? Because each container has its own localhost
- Why not use IP address? IP addresses can change when containers restart

**Network name:** gitea-network

## 5. Startup Order

**Which service starts first?** PostgreSQL should start first because Gitea depends on it.

**How to ensure database is ready before Gitea starts?**
- Use healthcheck with pg_isready command
- Use depends_on with service_healthy condition

**What happens if Gitea starts before PostgreSQL is ready?** Gitea will fail to connect to database and may crash or enter error state.

## 6. Port Mappings

**Gitea Web UI:**
- Container port: 3000
- Host port: 3000

**Gitea SSH:**
- Container port: 22
- Host port: 2222
- Why can't we use port 22 on host? Because port 22 is already used by system SSH service

**PostgreSQL:**
- Container port: 5432
- Host port: Not exposed (internal only for security)