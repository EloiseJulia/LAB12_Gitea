# Architecture Plan - Gitea Deployment

**Student:** Zora  
**Student ID:** 2023901703

## 1. Services Needed

**PostgreSQL Database:**
- Docker image: `postgres:15-alpine`
- Service name: `db`
- Why: Alpine version is lightweight and PostgreSQL 15 is a stable version

**Gitea Application:**
- Docker image: `gitea/gitea:latest`
- Service name: `gitea`
- Why: Official image with latest features

## 2. Environment Variables

**PostgreSQL requires:**
- `POSTGRES_USER`: Database username
- `POSTGRES_PASSWORD`: Database password  
- `POSTGRES_DB`: Database name

**Gitea requires:**
- `GITEA__database__DB_TYPE`: Database type (postgres)
- `GITEA__database__HOST`: Database host (db:5432)
- `GITEA__database__NAME`: Database name (same as POSTGRES_DB)
- `GITEA__database__USER`: Database user (same as POSTGRES_USER)
- `GITEA__database__PASSWD`: Database password (same as POSTGRES_PASSWORD)

**Critical:** If passwords don't match, Gitea cannot connect to database

## 3. Volumes

**PostgreSQL volume:**
- Volume name: `postgres-data`
- Container path: `/var/lib/postgresql/data`
- What is stored: Database tables and data

**Gitea volume:**
- Volume name: `gitea-data`
- Container path: `/data`
- What is stored: Git repositories, user data, configuration files

**Without volumes:** All data lost when container restarts

## 4. Networking

**How Gitea reaches PostgreSQL:**
- Database hostname: `db` (Docker Compose service name)
- Why not localhost: Each container has separate network namespace
- Why not IP: Using service name is more stable, IP may change

**Network name:** `gitea-network`

## 5. Startup Order

**PostgreSQL starts first:** Gitea depends on database

**Health check mechanism:**
- Configure health check for PostgreSQL (pg_isready)
- Gitea uses `depends_on` to wait for database ready

**If Gitea starts first:** Will fail to connect to database, may need restart

## 6. Port Mappings

**Gitea Web UI:**
- Container port: `3000`
- Host port: `3000`

**Gitea SSH:**
- Container port: `22`
- Host port: `2222`
- Why not port 22: Host port 22 already used by system SSH

**PostgreSQL:**
- Container port: `5432`
- Host port: `none` (Internal service, not exposed to host)