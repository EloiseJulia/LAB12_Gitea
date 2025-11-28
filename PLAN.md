# Architecture Plan - Gitea Deployment
**Student:** alex  
**Student ID:** 2023903990  

## 1. Services Needed  
**PostgreSQL Database:**  
- Docker image: postgres:15-alpine  
- Service name: db  
- Why this image? Alpine version is lightweight and secure, 15 is the stable version, supports health checks.  

**Gitea Application:**  
- Docker image: gitea/gitea:latest  
- Service name: gitea  
- Why this image? Official image, includes all functions (Web+SSH), latest ensures updates.  

## 2. Environment Variables  
**PostgreSQL requires:**  
- POSTGRES_USER=gitea_user - Set database username.  
- POSTGRES_PASSWORD=${POSTGRES_PASSWORD} - Database password (loaded from .env).  
- POSTGRES_DB=gitea_db - Create default database.  

**Gitea requires:**  
- GITEA__database__DB_TYPE=postgres - Specify database type.  
- GITEA__database__HOST=db:5432 - Hostname is service name.  
- GITEA__database__NAME=${GITEA_DB_NAME} - Database name, must match PostgreSQL.  
- GITEA__database__USER=${GITEA_DB_USER} - Username matches.  
- GITEA__database__PASSWD=${GITEA_DB_PASSWORD} - Password matches.  
- GITEA__server__ROOT_URL=http://localhost:3000 - Web root URL.  
- GITEA__server__SSH_PORT=22 - SSH port inside container.  
- USER_UID=1000 - Running user ID (matches host).  
- USER_GID=1000 - Running group ID.  

**Critical question:** What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD? Gitea fails to connect to database, logs report authentication error, leading to startup crash.  

## 3. Volumes  
**PostgreSQL volume:**  
- Volume name: gitea_postgres_data  
- Container path: /var/lib/postgresql/data  
- What is stored here? Database files, tables (repository metadata such as users, commit history).  

**Gitea volume:**  
- Volume name: gitea_data  
- Container path: /data  
- What is stored here? Git repositories, configuration, attachments.  

**Question:** What happens to data if we don't use volumes? Data lost with container destruction, after restart repositories/database cleared.  

## 4. Networking  
**How Gitea reaches PostgreSQL:**  
- Database hostname in Gitea config: db:5432  
- Why not use "localhost"? Inside container, localhost refers to itself, not db service.  
- Why not use IP address? IP changes dynamically, service name more reliable.  

**Network name:** gitea_network  

## 5. Startup Order  
**Which service starts first?** db (PostgreSQL), because Gitea needs database initialization.  

**How to ensure database is ready before Gitea starts?**  
- Use healthcheck: `pg_isready` command check.  
- depends_on: db condition: service_healthy.  

**What happens if Gitea starts before PostgreSQL is ready?** Gitea repeatedly retries connection, logs "database not ready", may timeout and fail.  

## 6. Port Mappings  
**Gitea Web UI:**  
- Container port: 3000  
- Host port: 3000  

**Gitea SSH:**  
- Container port: 22  
- Host port: 2222  
- Why can't we use port 22 on host? Host 22 port used for system SSH login to VM, conflict leads to inability to access.  

**PostgreSQL:**  
- Container port: 5432  
- Host port: Not exposed (no mapping), only internal network access, secure.