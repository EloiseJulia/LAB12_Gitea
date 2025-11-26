# Architecture Plan - Gitea Deployment

**Student:** [Your Name]
**Student ID:** [Your ID]

## 1. Services Needed

**PostgreSQL Database:**

- Docker image: `postgres:15-alpine`
- Service name: `db`
- Why: Lightweight official Postgres image with `pg_isready` available.

**Gitea Application:**

- Docker image: `gitea/gitea:latest`
- Service name: `gitea`
- Why: Official Gitea image, maintained and recommended for Docker deployments.

## 2. Environment Variables

**PostgreSQL requires:**

- `POSTGRES_USER` - database username for Gitea
- `POSTGRES_PASSWORD` - database password
- `POSTGRES_DB` - database name

**Gitea requires:**

- `GITEA__database__DB_TYPE` - `postgres`
- `GITEA__database__HOST` - `db:5432`
- `GITEA__database__NAME` - matches `POSTGRES_DB`
- `GITEA__database__USER` - matches `POSTGRES_USER`
- `GITEA__database__PASSWD` - matches `POSTGRES_PASSWORD`
- `GITEA__server__ROOT_URL` - site URL
- `GITEA__server__SSH_PORT` - `2222`

Passwords must match between Postgres and Gitea (set via `.env`). If they differ, Gitea cannot connect to the DB and will fail to start.

## 3. Volumes

**PostgreSQL volume:**

- Volume name: `postgres-data`
- Container path: `/var/lib/postgresql/data`
- Stores database files and metadata.

**Gitea volume:**

- Volume name: `gitea-data`
- Container path: `/data`
- Stores repositories, attachments, config and other Gitea data.

Without volumes, container destruction removes repositories and DB data (no persistence).

## 4. Networking

Gitea reaches PostgreSQL using the Compose network and service name `db`. Database hostname in Gitea config: `db:5432`. Do not use `localhost` (it would refer to the container itself) or fixed IPs (containers get dynamic IPs).

Network name: `gitea-net` (custom bridge network created by Compose).

## 5. Startup Order

PostgreSQL (`db`) starts first. Gitea depends on `db` being `service_healthy` (using `pg_isready`). If Gitea starts before DB is ready, it will fail to connect and may retry; using `depends_on` with health condition avoids that race.

## 6. Port Mappings

- Gitea Web UI: container `3000` → host `3000`
- Gitea SSH: container `22` → host `2222` (cannot use host `22` because system SSH listens there)
- PostgreSQL: container `5432` → host (not exposed)
