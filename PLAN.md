# Architecture Plan - Gitea Deployment

**Student:** Jacinda  
**Student ID:** 2023905322

## 1. Services Needed

**PostgreSQL Database:**
- Docker image: postgres:15-alpine
- Service name: db
- Why this image? Official PostgreSQL image, lightweight Alpine version

**Gitea Application:**
- Docker image: gitea/gitea:latest
- Service name: gitea
- Why this image? Official Gitea image optimized for Docker

## 2. Environment Variables

**PostgreSQL requires:**
- POSTGRES_USER - Database username
- POSTGRES_PASSWORD - Database password  
- POSTGRES_DB - Database name

**Gitea requires:**
- GITEA__database__DB_TYPE - Database type (postgres)
- GITEA__database__HOST - Database host (db:5432)
- GITEA__database__NAME - Database name (must match PostgreSQL)
- GITEA__database__USER - Database user (must match PostgreSQL) 
- GITEA__database__PASSWD - Database password (must match PostgreSQL)
- GITEA__server__ROOT_URL - Root URL (http://localhost:3000/)
- GITEA__server__SSH_PORT - SSH port (22)

**Critical question:** What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD?
Gitea will fail to connect to database and service won't start.

## 3. Volumes

**PostgreSQL volume:**
- Volume name: gitea-postgres-data
- Container path: /var/lib/postgresql/data
- What is stored here? Database files, tables, indexes

**Gitea volume:**
- Volume name: gitea-data
- Container path: /data
- What is stored here? Git repositories, user data, configuration files

**Question:** What happens to data if we don't use volumes?
All data will be lost when containers are restarted.

## 4. Networking

**How Gitea reaches PostgreSQL:**
- Database hostname in Gitea config: db
- Why not use "localhost"? Containers have separate network namespaces
- Why not use IP address? IP addresses can change, service names are stable

**Network name:** gitea-network

## 5. Startup Order

**Which service starts first?** PostgreSQL starts first

**How to ensure database is ready before Gitea starts?**
- Use depends_on with healthcheck condition
- pg_isready command checks if PostgreSQL is ready

**What happens if Gitea starts before PostgreSQL is ready?** 
Gitea will fail to connect to database and exit.

## 6. Port Mappings

**Gitea Web UI:**
- Container port: 3000
- Host port: 3000

**Gitea SSH:**
- Container port: 22
- Host port: 2222
- Why can't we use port 22 on host? Host SSH service already uses port 22

**PostgreSQL:**
- Container port: 5432
- Host port: Not exposed (internal only)

---

**This plan shows you understand the architecture before writing code!**
