# Architecture Plan - Gitea Deployment

**Student:** tom 
**Student ID:** 2023901699

## 1. Services Needed

**PostgreSQL Database:**

- Docker image: postgres:15-alpine
- Service name: db
- Why this image? Lightweight, secure, and optimized for production use.

**Gitea Application:**

- Docker image: gitea/gitea:latest
- Service name: gitea
- Why this image? Official image with the latest features and security updates.

## 2. Environment Variables

**PostgreSQL requires:**

- POSTGRES_USER: Database username
- POSTGRES_PASSWORD: Database password
- POSTGRES_DB: Database name

**Gitea requires:**

- GITEA__database__DB_TYPE: Database type (postgres)
- GITEA__database__HOST: Database hostname (db)
- GITEA__database__NAME: Database name (must match POSTGRES_DB)
- GITEA__database__USER: Database user (must match POSTGRES_USER)
- GITEA__database__PASSWD: Database password (must match POSTGRES_PASSWORD)
- GITEA__server__ROOT_URL: Root URL (http://localhost:3000/)
- GITEA__server__SSH_DOMAIN: SSH domain (localhost)
- GITEA__server__SSH_PORT: SSH port (2222)

**Critical question:** What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD?  
Gitea will fail to connect to the database, causing the application to break.

## 3. Volumes

**PostgreSQL volume:**

- Volume name: postgres-data
- Container path: /var/lib/postgresql/data
- What is stored here? Database metadata and persistent data.

**Gitea volume:**

- Volume name: gitea-data
- Container path: /data
- What is stored here? Repositories, user data, and configuration files.

**Question:** What happens to data if we don't use volumes?  
Data will be lost when the container is removed or restarted.

## 4. Networking

**How Gitea reaches PostgreSQL:**

- Database hostname in Gitea config: db
- Why not use "localhost"? Containers run in isolated environments; "localhost" refers to the container itself.
- Why not use IP address? IPs can change; service names are stable within Docker networks.

**Network name:** gitea-network

## 5. Startup Order

**Which service starts first?** PostgreSQL starts first to ensure the database is ready for Gitea.

**How to ensure database is ready before Gitea starts?**

- Use Docker healthcheck for PostgreSQL (pg_isready command).
- Configure Gitea to depend on the healthy state of the database.

**What happens if Gitea starts before PostgreSQL is ready?**  
Gitea will fail to connect to the database, leading to errors or crashes.

## 6. Port Mappings

**Gitea Web UI:**

- Container port: 3000
- Host port: 3000

**Gitea SSH:**

- Container port: 22
- Host port: 2222
- Why can't we use port 22 on host? Port 22 is reserved for the system SSH service.

**PostgreSQL:**

- Container port: 5432
- Host port: None (internal only)  
- Should it be exposed? No, for security reasons, it should only be accessible within the Docker network.