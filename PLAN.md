# Architecture Plan - Gitea Deployment

**Student:** Apryl
**Student ID:** 2023902788

## 1. Services Needed

**PostgreSQL Database:**

- Docker image: postgres:15-alpine
- Service name: db
- Why this image? Official PostgreSQL image, lightweight Alpine version, production-ready and well-documented.

**Gitea Application:**

- Docker image: gitea/gitea:latest  
- Service name: gitea
- Why this image? Official Gitea image, optimized for Docker, regularly updated with latest features.

## 2. Environment Variables

**PostgreSQL requires:**

- POSTGRES_USER: Database username for authentication
- POSTGRES_PASSWORD: Database password for secure access
- POSTGRES_DB: Database name to store Gitea metadata

**Gitea requires:**

- GITEA__database__DB_TYPE: Database type (postgres for PostgreSQL)
- GITEA__database__HOST: Database connection host and port
- GITEA__database__NAME: Database name (must match POSTGRES_DB)
- GITEA__database__USER: Database user (must match POSTGRES_USER) 
- GITEA__database__PASSWD: Database password (must match POSTGRES_PASSWORD)
- GITEA__server__ROOT_URL: Web interface URL
- GITEA__server__SSH_PORT: SSH port for Git operations

**Critical question:** What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD?
Answer: Gitea cannot connect to PostgreSQL database, causing application startup failure and connection errors.

## 3. Volumes

**PostgreSQL volume:**

- Volume name: postgres-data
- Container path: /var/lib/postgresql/data
- What is stored here? Database files, tables, user data, and all PostgreSQL metadata.

**Gitea volume:**

- Volume name: gitea-data  
- Container path: /data
- What is stored here? Git repositories, user uploads, configuration files, and application data.

**Question:** What happens to data if we don't use volumes?
Answer: All data is lost when containers are stopped or recreated. Repositories, user data, and database information become ephemeral.

## 4. Networking

**How Gitea reaches PostgreSQL:**

- Database hostname in Gitea config: db (Docker service name)
- Why not use "localhost"? Each container has isolated network namespace, localhost refers to container itself not other services.
- Why not use IP address? IP addresses are dynamic and can change between container restarts.

**Network name:** gitea-network

## 5. Startup Order

**Which service starts first?** PostgreSQL database starts first because Gitea depends on database connectivity to function properly.

**How to ensure database is ready before Gitea starts?**
- Use Docker Compose healthcheck mechanism
- Healthcheck command: pg_isready -U $POSTGRES_USER -d $POSTGRES_DB
- Gitea service depends_on db with condition: service_healthy

**What happens if Gitea starts before PostgreSQL is ready?** Gitea fails to connect to database, shows connection errors, and may enter crash loop until database becomes available.

## 6. Port Mappings

**Gitea Web UI:**
- Container port: 3000
- Host port: 3000

**Gitea SSH:**
- Container port: 22
- Host port: 2222
- Why can't we use port 22 on host? Port 22 is already used by system SSH daemon for server access. Using 2222 avoids conflict.

**PostgreSQL:**
- Container port: 5432
- Host port: Not exposed (internal service only)
- Why not expose? Database should only be accessible internally by Gitea, not from host machine for security.
