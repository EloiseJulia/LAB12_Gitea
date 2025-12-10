# Architecture Plan - Gitea Deployment

**Student:** Marco  
**Student ID:** 2023903114

## 1. Services Needed

**PostgreSQL Database:**
- Docker image: postgres:15-alpine
- Service name: db
- Reason: Lightweight, stable version

**Gitea Application:**
- Docker image: gitea/gitea:latest
- Service name: gitea
- Reason: Official image

## 2. Environment Variables

**PostgreSQL requires:**
- POSTGRES_USER: Database username
- POSTGRES_PASSWORD: Database password
- POSTGRES_DB: Database name

**Gitea requires:**
- GITEA__database__DB_TYPE: postgres
- GITEA__database__HOST: db:5432
- GITEA__database__NAME: ${POSTGRES_DB}
- GITEA__database__USER: ${POSTGRES_USER}
- GITEA__database__PASSWD: ${POSTGRES_PASSWORD}
- GITEA__server__ROOT_URL: http://localhost:3000/
- USER_UID=1000
- USER_GID=1000

## 3. Volumes

**PostgreSQL volume:**
- Volume name: postgres-data
- Container path: /var/lib/postgresql/data
- Stores: Database files

**Gitea volume:**
- Volume name: gitea-data
- Container path: /data
- Stores: Git repositories

## 4. Networking

**How Gitea reaches PostgreSQL:**
- Database hostname: db
- Network name: gitea-network-2023903114

## 5. Startup Order

**Which service starts first:** PostgreSQL
**Reason:** Gitea needs database to start

**How to ensure database is ready:**
- Healthcheck with pg_isready
- depends_on: condition: service_healthy

## 6. Port Mappings

**Gitea Web UI:**
- Container port: 3000
- Host port: 3000

**Gitea SSH:**
- Container port: 22
- Host port: 2222
- Why not port 22: Host SSH uses port 22

**PostgreSQL:**
- Container port: 5432
- Host port: Not exposed (security)
