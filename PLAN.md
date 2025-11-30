# Architecture Plan - Gitea Deployment

**Student:** daniel
**Student ID:** 2023902045

## 1. Services Needed

**PostgreSQL Database:**
- Docker image: postgres:15-alpine
- Service name: db
- Why this image? Official PostgreSQL image, alpine version for smaller size

**Gitea Application:**
- Docker image: gitea/gitea:latest  
- Service name: gitea
- Why this image? Official Gitea image, production ready

## 2. Environment Variables

**PostgreSQL requires:**
- POSTGRES_USER - Database username
- POSTGRES_PASSWORD - Database password
- POSTGRES_DB - Database name

**Gitea requires:**
- GITEA__database__DB_TYPE=postgres
- GITEA__database__HOST=db:5432
- GITEA__database__NAME=gitea (must match POSTGRES_DB)
- GITEA__database__USER=gitea (must match POSTGRES_USER) 
- GITEA__database__PASSWD=password (must match POSTGRES_PASSWORD)
- GITEA__server__ROOT_URL=http://localhost:3000/
- GITEA__server__SSH_PORT=22

**Critical question:** If passwords don't match, Gitea cannot connect to database and will fail to start.

## 3. Volumes

**PostgreSQL volume:**
- Volume name: gitea-postgres-data
- Container path: /var/lib/postgresql/data
- What is stored here? All database files and metadata

**Gitea volume:**
- Volume name: gitea-data  
- Container path: /data
- What is stored here? Git repositories, user data, configurations

**Question:** Without volumes, all data is lost when containers are removed.

## 4. Networking

**How Gitea reaches PostgreSQL:**
- Database hostname: db (Docker service name)
- Why not "localhost"? Each container has its own network namespace
- Why not IP address? IP may change, service name is stable

**Network name:** gitea-network

## 5. Startup Order

**Which service starts first?** PostgreSQL must start first because Gitea depends on it.

**How to ensure database is ready before Gitea starts?**
- Use healthcheck with pg_isready command
- Use depends_on with service_healthy condition

**What happens if Gitea starts before PostgreSQL?** Gitea fails to connect to database and may crash.

## 6. Port Mappings

**Gitea Web UI:**
- Container port: 3000
- Host port: 3000

**Gitea SSH:**
- Container port: 22  
- Host port: 2222
- Why can't we use port 22 on host? Host system SSH already uses port 22

**PostgreSQL:**
- Container port: 5432
- Host port: Not exposed (internal only for security)
