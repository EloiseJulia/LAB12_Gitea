# Architecture Plan - Gitea Deployment

**Student:** Joker  
**Student ID:** 2023905496

## 1. Services Needed

**PostgreSQL Database:**

- Docker image: `postgres:15-alpine`
- Service name: `db`
- Why this image? Lightweight Alpine variant of the official PostgreSQL 15 release; stable, secure, and matches lab requirement.

**Gitea Application:**

- Docker image: `gitea/gitea:latest`
- Service name: `gitea`
- Why this image? Officially maintained Gitea image with built-in SSH server and support for the `GITEA__section__KEY` env format, ensuring compatibility with documentation.

## 2. Environment Variables

**PostgreSQL requires:**

- `POSTGRES_USER` – database superuser used by Gitea.
- `POSTGRES_PASSWORD` – password for `POSTGRES_USER`.
- `POSTGRES_DB` – database name pre-created for Gitea.
- Optional but useful: `POSTGRES_INITDB_ARGS` (not needed here).

**Gitea requires:**

- `GITEA_DB_TYPE` – should be `postgres` to match the DB engine.
- `GITEA_DB_HOST` – hostname/port combo, e.g., `db:5432`.
- `GITEA_DB_NAME`, `GITEA_DB_USER`, `GITEA_DB_PASSWORD` – must match the PostgreSQL variables to ensure authentication succeeds.
- `GITEA__server__ROOT_URL` – `http://localhost:3000/` so generated clone URLs are correct.
- `GITEA__server__SSH_PORT` – `2222` to advertise the remapped host port.
- `USER_UID` / `USER_GID` – run container as UID/GID `1000`.

**How do you ensure passwords match?**  
Use a single source of truth in `.env` so `POSTGRES_PASSWORD` and `GITEA_DB_PASSWORD` share the same placeholder; any update happens once.

**Critical question:** What happens if `POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD`?  
Gitea fails to connect to PostgreSQL, causing initialization errors and the web UI would show database connection failures until credentials align.

## 3. Volumes

**PostgreSQL volume:**

- Volume name: `postgres_data`
- Container path: `/var/lib/postgresql/data`
- What is stored here? Database files, WAL segments, system catalogs—everything required for persistent metadata.

**Gitea volume:**

- Volume name: `gitea_data`
- Container path: `/data`
- What is stored here? Git repositories, avatars, attachments, and Gitea app configuration.

**Question:** What happens to data if we don't use volumes?  
All repositories and database records disappear whenever containers are removed, breaking persistence and forcing reinstallation.

## 4. Networking

**How Gitea reaches PostgreSQL:**

- Database hostname in Gitea config: `db` (service name) on custom network, optionally with port `db:5432`.
- Why not use "localhost"? Inside the Gitea container, `localhost` refers to Gitea itself, not PostgreSQL.
- Why not use IP address? Container IPs are ephemeral; service discovery via Docker DNS is reliable and portable.

**Network name:** `gitea_net`

## 5. Startup Order

**Which service starts first?** PostgreSQL must start before Gitea so the DB accepts connections when Gitea initializes.

**How to ensure database is ready before Gitea starts?**

- Add a healthcheck to `db` using `pg_isready`.
- Configure `gitea` `depends_on` with `condition: service_healthy`.

**What happens if Gitea starts before PostgreSQL is ready?**  
Gitea setup fails to migrate the schema, resulting in connection retries, possible crash loops, and manual restarts once DB is ready.

## 6. Port Mappings

**Gitea Web UI:**

- Container port: `3000`
- Host port: `3000`

**Gitea SSH:**

- Container port: `22`
- Host port: `2222`
- Why can't we use port 22 on host? Port 22 is already used by host SSH daemon; remapping avoids conflicts and accidental takeover of system SSH.

**PostgreSQL:**

- Container port: `5432`
- Host port: none (internal only) to keep the database isolated from the host network and reduce attack surface.

---

This plan confirms the architecture before implementing `docker-compose.yml`.

