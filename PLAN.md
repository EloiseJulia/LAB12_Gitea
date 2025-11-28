# Architecture Plan - Gitea Deployment

**Student:** Xianqing Lin 
**Student ID:** 2023905315

## 1. Services Needed

**PostgreSQL Database:**

- Docker image: postgres:15-alpine
- Service name: flask-postgres
- Why this image? : stable and fast

**Gitea Application:**

- Docker image: gitea/gitea:latest
- Service name: gitea-app
- Why this image? : good

## 2. Environment Variables

**PostgreSQL requires:**

- POSTGRES_USER=gitea_user
- POSTGRES_PASSWORD=changeme_gitea_password
- POSTGRES_DB=gitea_db

**Gitea requires:**

- GITEA_DB_TYPE=postgres
- GITEA_DB_HOST=db:5432
- GITEA_DB_NAME=${POSTGRES_DB}
- GITEA_DB_USER=${POSTGRES_USER}
- GITEA_DB_PASSWORD=${POSTGRES_PASSWORD}
- GITEA_ROOT_URL=http://localhost:3000/
- GITEA_SSH_PORT=2222
- USER_UID=1000
- USER_GID=1000

**Critical question:** What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD?

## 3. Volumes

**PostgreSQL volume:**

- Volume name: postgres-data
- Container path: postgres-data:/var/lib/postgresql/data
- What is stored here? data

**Gitea volume:**

- Volume name: gitea-data
- Container path: gitea-data:/data
- What is stored here? data

**Question:** What happens to data if we don't use volumes?
- data will be stored in current work directory

## 4. Networking

**How Gitea reaches PostgreSQL:**

- Database hostname in Gitea config: db
- Why not use "localhost"? : “localhost” (or 127.0.0.1) means “this same container”.
Gitea runs in the gitea-app container; Postgres runs in a different container.
Therefore localhost from Gitea’s point of view points to the Gitea container itself, where nothing is listening on 5432.
- Why not use IP address? : Docker allocates IPs dynamically each time the network is created; they are not stable.

**Network name:** gitea-network

## 5. Startup Order

**Which service starts first?** database

**How to ensure database is ready before Gitea starts?**

- depends_on
- healthcheck

**What happens if Gitea starts before PostgreSQL is ready?** 
- Gitea’s first boot executes CREATE TABLE IF NOT EXISTS … and other migrations.
- If the database is not yet accepting connections Gitea receives
dial tcp <db-ip>:5432: connect: connection refused
or
pq: the database system is starting up.
- With the official image this causes the entrypoint to exit with status 1; the container stops and Compose restarts it (you’d see many RESTARTING lines in docker compose ps).
- Eventually, after enough restarts, Postgres becomes ready and Gitea succeeds, but:
Startup time is longer and logs are noisy.If you have restart-policy limits the container could end up permanently exited.

## 6. Port Mappings

**Gitea Web UI:**

- Container port: 3000
- Host port: 3000

**Gitea SSH:**

- Container port: 22
- Host port: 2222
- Why can't we use port 22 on host? because host-port 22 is already taken by the real host-SSH daemon.

**PostgreSQL:**

- Container port: 5432
- Host port: Compose network is enough. Exposing 5432 to the host would let anyone (or the Internet) reach your DB; keep it internal unless you have a very specific reason and add firewall/auth.

---

**This plan shows you understand the architecture before writing code!**
