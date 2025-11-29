# Architecture Plan - Gitea Deployment

**Student:** cadian
**Student ID:** 2023902792

## 1. Services Needed

**PostgreSQL Database:**
- Docker image: `postgres:15-alpine`
- Service name: `db`
- Why this image? Official image, lightweight and stable

**Gitea Application:**
- Docker image: `gitea/gitea:latest`
- Service name: `gitea`
- Why this image? Official Gitea Docker image

## 2. Environment Variables

**PostgreSQL requires:**
- `POSTGRES_USER`: Database username
- `POSTGRES_PASSWORD`: 123456  
- `POSTGRES_DB`: Database name

**Gitea requires:**
- `GITEA__database__DB_TYPE`: postgres
- `GITEA__database__HOST`: db:5432
- `GITEA__database__NAME`: gitea
- `GITEA__database__USER`: gitea
- `GITEA__database__PASSWD`: 123456
- `GITEA__server__ROOT_URL`: http://localhost:3000/
- `GITEA__server__SSH_PORT`: 22

**Critical question:** If passwords don't match, Gitea cannot connect to database, startup fails

## 3. Volumes

**PostgreSQL volume:**
- Volume name: `postgres-data`
- Container path: `/var/lib/postgresql/data`
- Stores database data files

**Gitea volume:**
- Volume name: `gitea-data` 
- Container path: `/data`
- Stores code repositories and Gitea data

**Question:** Without volumes, all data is lost when containers are deleted

## 4. Networking

**How Gitea reaches PostgreSQL:**
- Database hostname: `db` (using Docker service name)
- Cannot use localhost because each container has independent network namespace
- Using service name allows Docker DNS auto-resolution

**Network name:** `gitea-network`

## 5. Startup Order

**Which service starts first?** PostgreSQL starts first

**How to ensure database is ready before Gitea starts?**
- Use healthcheck to verify PostgreSQL status
- Gitea configures depends_on to wait for healthy database

**What happens if Gitea starts before PostgreSQL?** Gitea fails to connect to database, startup fails

## 6. Port Mappings

**Gitea Web UI:**
- Container port: `3000`
- Host port: `3000`

**Gitea SSH:**
- Container port: `22` 
- Host port: `2222`
- Why can't use port 22 on host? Host port 22 is already used by system SSH service

**PostgreSQL:**
- Container port: `5432`
- Host port: Not exposed, only accessible within Docker internal network
