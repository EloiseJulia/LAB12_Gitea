# Architecture Plan - Gitea Deployment

**Student:** Yogafire 
**Student ID:** 2023901565

## 1. Services Needed

**PostgreSQL Database:**
- Docker image: postgres:15-alpine
- Service name: db
- Reason: Lightweight, official image with healthcheck support

**Gitea Application:**
- Docker image: gitea/gitea:latest
- Service name: gitea
- Reason: Official Gitea image, actively maintained, supports SSH and web

## 2. Environment Variables

**PostgreSQL requires:**
- POSTGRES_USER: database username
- POSTGRES_PASSWORD: database password
- POSTGRES_DB: database name

**Gitea requires:**
- GITEA_DB_TYPE: postgres
- GITEA_DB_HOST: db:5432
- GITEA_DB_NAME: matches PostgreSQL
- GITEA_DB_USER: matches PostgreSQL
- GITEA_DB_PASSWORD: matches PostgreSQL
- GITEA_ROOT_URL: http://localhost:3000/
- GITEA_SSH_PORT: 2222

**Critical:** If passwords do not match, Gitea cannot connect to database.

## 3. Volumes

**PostgreSQL volume:**
- postgres-data:/var/lib/postgresql/data
- Stores database metadata, persists across container restarts

**Gitea volume:**
- gitea-data:/data
- Stores repositories, config, logs, avatars

## 4. Networking

- Custom network: gitea-net
- Gitea accesses PostgreSQL via hostname `db`
- Do not use localhost or IP (containers communicate via Docker network)

## 5. Startup Order

- Start PostgreSQL first
- Gitea waits for healthy database (depends_on with condition: service_healthy)
- If Gitea starts before DB ready, it fails to connect

## 6. Port Mappings

| Service | Container Port | Host Port | Purpose |
|---------|----------------|-----------|---------|
| Gitea Web | 3000 | 3000 | Web UI |
| Gitea SSH | 22 | 2222 | Git operations |
| PostgreSQL | 5432 | - | Internal only |
