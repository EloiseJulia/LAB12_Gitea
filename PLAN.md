# Architecture Plan - Gitea Deployment

**Student:** ChenZihan
**Student ID:** 2023900905
**Date:** 2025-11-26

Note: Do NOT include real passwords in this file. Replace placeholders with real values only in `.env` (which must not be committed).

## 1. Services

### PostgreSQL (database)
- Image: `postgres:15-alpine`
- Service name: `db`
- Rationale: Official, lightweight Alpine image; Postgres 15 is a supported stable version and is compatible with Gitea examples.

### Gitea (application)
- Image: `gitea/gitea:latest`
- Service name: `gitea`
- Rationale: Official Gitea image with built-in SSH support. Using `latest` simplifies getting security fixes during the exercise (pin a tag for production).

## 2. Environment variables

### PostgreSQL required variables
- `POSTGRES_USER` — database username
- `POSTGRES_PASSWORD` — database password (use a strong random value)
- `POSTGRES_DB` — initial database name

### Gitea variables (passed as sectioned variables)
- `GITEA_DB_USER`, `GITEA_DB_PASSWORD`, `GITEA_DB_NAME` — must match Postgres values
- `GITEA_DB_HOST` — `db:5432` (service name + port)
- `GITEA_ROOT_URL` — e.g. `http://localhost:3000/`
- `GITEA_SSH_PORT` — host SSH port (2222)
- `TZ` — timezone for correct timestamps

Mapping into Gitea's config uses sectioned names, for example:
- `GITEA__database__HOST = db:5432`
- `GITEA__database__USER = ${GITEA_DB_USER}`
- `GITEA__database__PASSWD = ${GITEA_DB_PASSWORD}`
- `GITEA__server__ROOT_URL = ${GITEA_ROOT_URL}`
- `GITEA__server__SSH_PORT = ${GITEA_SSH_PORT}`

If passwords do not match, Gitea will fail to connect at install time and the web installer will show DB errors; ensure `.env` keeps these values consistent.

## 3. Volumes

### PostgreSQL volume
- Name: `postgres-data`
- Container path: `/var/lib/postgresql/data`
- Purpose: persist database files (users, repos metadata, issues, etc.)

### Gitea volume
- Name: `gitea-data`
- Container path: `/data` (Gitea default storage for repositories, attachments, config)
- Purpose: preserve repositories, configuration, and uploads across container restarts

Without volumes, all repositories and configuration are lost when containers are removed or recreated.

## 4. Networking

- Gitea connects to PostgreSQL using the service name `db` on a user-defined network (do not use `localhost`, which refers to the container itself).
- Avoid hard-coded IPs; Docker's internal DNS and service names are reliable.
- Network name: `gitea-net` (custom bridge network to avoid conflicts).

## 5. Startup order and readiness

- The `db` service must be healthy before Gitea attempts to connect during installation.
- Use a healthcheck on the `db` service, for example:

```yaml
healthcheck:
  test: ["CMD-SHELL", "pg_isready -U ${POSTGRES_USER} -d ${POSTGRES_DB}"]
  interval: 10s
  timeout: 5s
  retries: 5
```

- Configure Gitea to wait using `depends_on` with `condition: service_healthy` so Compose waits for DB readiness before starting Gitea.

If the startup order is incorrect, Gitea will show DB connection errors and may require manual retry during installation.

## 6. Port mappings

- Gitea web UI: host `3000` → container `3000` (HTTP)
- Gitea SSH: host `2222` → container `22` (Git over SSH)
- PostgreSQL: container `5432`, do NOT expose to host (internal only)

Rationale: Host port 22 is typically used by the host SSH daemon; mapping container 22 to 2222 prevents collisions.

---

This plan documents the architectural decisions used when writing the Compose file and preparing the deployment. Ensure your `.env` values match this plan and do not commit secrets.