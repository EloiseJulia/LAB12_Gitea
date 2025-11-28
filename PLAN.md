# Architecture Plan - Gitea Deployment

**Student:** [Neil]
**Student ID:** [2023905316]

## 1. Services Needed

**PostgreSQL Database:**

- Docker image: postgres:15-alpine
- Service name: db
- Why this image? Lightweight alpine-based official image with PostgreSQL 15, meets exercise requirement and is well-supported.

**Gitea Application:**

- Docker image: gitea/gitea:latest
- Service name: gitea
- Why this image? Official Gitea container providing web UI + SSH server for Git operations.

## 2. Environment Variables

**PostgreSQL requires (examples):**

- POSTGRES_USER - DB username
- POSTGRES_PASSWORD - DB password
- POSTGRES_DB - Database name

**Gitea requires (examples):**

- GITEA_DB_NAME - matches POSTGRES_DB
- GITEA_DB_USER - matches POSTGRES_USER
- GITEA_DB_PASSWORD - matches POSTGRES_PASSWORD
- GITEA__database__HOST - the service hostname and port (db:5432)
- GITEA__server__ROOT_URL - e.g. http://localhost:3000/
- GITEA__server__SSH_PORT - 22 (container SSH port)

Critical: POSTGRES_PASSWORD must equal GITEA_DB_PASSWORD (or Gitea cannot connect). We'll source these values from `.env`.

## 3. Volumes

**PostgreSQL volume:**

- Volume name: postgres-data
- Container path: /var/lib/postgresql/data
- Stores: database files (metadata)

**Gitea volume:**

- Volume name: gitea-data
- Container path: /data
- Stores: repositories, configs, attachments, avatars

Without volumes data will be lost when containers are removed.

## 4. Networking

**How Gitea reaches PostgreSQL:**

- Database hostname in Gitea config: `db:5432` (service name in compose)
- Do not use localhost - inside container localhost refers to container itself. Using service name relies on Docker DNS.
- Avoid hard-coded IPs because container IPs change.

Network name: gitea-net (custom bridge network created by compose)

## 5. Startup Order

**Which starts first:** PostgreSQL (`db`) starts first. Gitea depends on `db` with `condition: service_healthy` so it waits until the DB healthcheck passes.

**How to ensure readiness:** Use a healthcheck in `db` using `pg_isready -U ${POSTGRES_USER} -d ${POSTGRES_DB}`. `gitea` uses `depends_on: db: condition: service_healthy`.

If Gitea starts before DB ready, it may fail to initialize; depends_on with healthcheck avoids that.

## 6. Port Mappings

**Gitea Web UI:**

- Container port: 3000
- Host port: 3000

**Gitea SSH:**

- Container port: 22
- Host port: 2222 (do NOT use 22 because host system SSH uses 22)

**PostgreSQL:**

- Container port: 5432
- Host port: not exposed (no mapping) — DB is internal only

---

This plan will be implemented in `docker-compose.yml` and `.env.example`.
