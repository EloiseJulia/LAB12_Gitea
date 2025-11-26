# Architecture Plan - Gitea Deployment# Architecture Plan - Gitea Deployment

**Student:** Danny  
**Student ID:** 2023905333

## 1. Services Needed

**PostgreSQL Database:**

- Docker image: `postgres:15-alpine`
- Service name: `db`
- Why this image? Lightweight (Alpine), secure, and PostgreSQL 15 is current stable version.

**Gitea Application:**

- Docker image: `gitea/gitea:1`
- Service name: `gitea`
- Why this image? Official, well-maintained, and stable.

## 2. Environment Variables

**PostgreSQL requires:**

- `POSTGRES_USER`: database username (e.g., `gitea`)
- `POSTGRES_PASSWORD`: database password (must match Gitea config)
- `POSTGRES_DB`: database name (e.g., `gitea`)

**Gitea requires:**

- `USER_UID=1000`, `USER_GID=1000`: run as non-root user
- `GITEA__database__DB_TYPE=postgres`
- `GITEA__database__HOST=db:5432`
- `GITEA__database__NAME=gitea`
- `GITEA__database__USER=gitea`
- `GITEA__database__PASSWD=<same as POSTGRES_PASSWORD>`
- `GITEA__server__ROOT_URL=http://localhost:3000/`
- `GITEA__server__SSH_PORT=2222`

**Critical question:** What happens if `POSTGRES_PASSWORD` ≠ `GITEA_DB_PASSWORD`?  
→ Gitea fails to connect to DB at startup; logs show `password authentication failed`.

## 3. Volumes

**PostgreSQL volume:**

- Volume name: `gitea_postgres_data`
- Container path: `/var/lib/postgresql/data`
- Stores all database files (users, repos metadata, etc.)

**Gitea volume:**

- Volume name: `gitea_data`
- Container path: `/data`
- Stores repositories, configs (`app.ini`), SSH keys, uploads.

**Question:** What happens if we don't use volumes?  
→ All data lost on container restart; Gitea reinitializes on first launch.

## 4. Networking

**How Gitea reaches PostgreSQL:**

- DB hostname: `db` (Docker service name, resolved via internal DNS)
- Why not `localhost`? `localhost` inside `gitea` container refers to itself, not `db`.
- Why not IP? Container IPs are dynamic; DNS is stable.

**Network name:** `gitea_net`

## 5. Startup Order

**Which service starts first?** `db`  
**How to ensure ready?** Use `healthcheck` on `db`, and `depends_on: db: service_healthy` for `gitea`.  
**What if Gitea starts too early?** Gitea exits or enters crash loop.

## 6. Port Mappings

| Service | Container Port | Host Port | Reason |
|--------|----------------|-----------|--------|
| Gitea Web | 3000 | 3000 | Web UI access |
| Gitea SSH | 22 | 2222 | Avoid conflict with host SSH (port 22) |
| PostgreSQL | 5432 | — | Internal only; no external exposure |

**Student:** Chen Ziming  
**Student ID:** 2023905333

## 1. Services Needed

**PostgreSQL Database:**

- Docker image: `postgres:15-alpine`
- Service name: `db`
- Why this image? Lightweight (Alpine), secure, and PostgreSQL 15 is current stable version.

**Gitea Application:**

- Docker image: `gitea/gitea:1`
- Service name: `gitea`
- Why this image? Official, well-maintained, and stable.

## 2. Environment Variables

**PostgreSQL requires:**

- `POSTGRES_USER`: database username (e.g., `gitea`)
- `POSTGRES_PASSWORD`: database password (must match Gitea config)
- `POSTGRES_DB`: database name (e.g., `gitea`)

**Gitea requires:**

- `USER_UID=1000`, `USER_GID=1000`: run as non-root user
- `GITEA__database__DB_TYPE=postgres`
- `GITEA__database__HOST=db:5432`
- `GITEA__database__NAME=gitea`
- `GITEA__database__USER=gitea`
- `GITEA__database__PASSWD=<same as POSTGRES_PASSWORD>`
- `GITEA__server__ROOT_URL=http://localhost:3000/`
- `GITEA__server__SSH_PORT=2222`

**Critical question:** What happens if `POSTGRES_PASSWORD` ≠ `GITEA_DB_PASSWORD`?  
→ Gitea fails to connect to DB at startup; logs show `password authentication failed`.

## 3. Volumes

**PostgreSQL volume:**

- Volume name: `gitea_postgres_data`
- Container path: `/var/lib/postgresql/data`
- Stores all database files (users, repos metadata, etc.)

**Gitea volume:**

- Volume name: `gitea_data`
- Container path: `/data`
- Stores repositories, configs (`app.ini`), SSH keys, uploads.

**Question:** What happens if we don't use volumes?  
→ All data lost on container restart; Gitea reinitializes on first launch.

## 4. Networking

**How Gitea reaches PostgreSQL:**

- DB hostname: `db` (Docker service name, resolved via internal DNS)
- Why not `localhost`? `localhost` inside `gitea` container refers to itself, not `db`.
- Why not IP? Container IPs are dynamic; DNS is stable.

**Network name:** `gitea_net`

## 5. Startup Order

**Which service starts first?** `db`  
**How to ensure ready?** Use `healthcheck` on `db`, and `depends_on: db: service_healthy` for `gitea`.  
**What if Gitea starts too early?** Gitea exits or enters crash loop.

## 6. Port Mappings

| Service | Container Port | Host Port | Reason |
|--------|----------------|-----------|--------|
| Gitea Web | 3000 | 3000 | Web UI access |
| Gitea SSH | 22 | 2222 | Avoid conflict with host SSH (port 22) |
| PostgreSQL | 5432 | — | Internal only; no external exposure |
