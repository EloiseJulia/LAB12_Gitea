# Architecture Plan - Gitea Deployment

**Student:** Ben 
**Student ID:** 2023901701

## 1. Services Needed

**PostgreSQL Database:**

- Docker image: postgres:15-alpine
- Service name: db
- Why this image? Alpine is lightweight and secure. Version 15 is stable.

**Gitea Application:**

- Docker image: gitea/gitea:latest
- Service name: gitea
- Why this image? Official image, easy to configure via environment variables.

## 2. Environment Variables

**PostgreSQL requires:**

- POSTGRES_USER: The database username
- POSTGRES_PASSWORD: The database password
- POSTGRES_DB: The database name

**Gitea requires:**

- GITEA__database__DB_TYPE: postgres
- GITEA__database__HOST: db:5432
- GITEA__database__NAME: (Must match POSTGRES_DB)
- GITEA__database__USER: (Must match POSTGRES_USER)
- GITEA__database__PASSWD: (Must match POSTGRES_PASSWORD)
- USER_UID: 1000 (Run as non-root)
- USER_GID: 1000

**Critical question:** What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD?
Gitea will fail to connect to the database and the application will not start or will show a database connection error.

## 3. Volumes

**PostgreSQL volume:**

- Volume name: postgres-data
- Container path: /var/lib/postgresql/data
- What is stored here? PostgreSQL的所有持久化数据

**Gitea volume:**

- Volume name: gitea-data
- Container path: /data
- What is stored here? gitea持久化的数据以及配置

**Question:** What happens to data if we don't use volumes?

## 4. Networking

**How Gitea reaches PostgreSQL:**

- Database hostname in Gitea config: db
- Why not use "localhost"? Localhost refers to the container itself. Gitea and Postgres are in different containers.
- Why not use IP address? Container IPs can change on restart. Docker's internal DNS resolves service names to the correct IP automatically.

**Network name:** gitea-net

## 5. Startup Order

**Which service starts first?** PostgreSQL (db) must be ready before Gitea starts.

**How to ensure database is ready before Gitea starts?**

- Use `depends_on` with `condition: service_healthy` in docker-compose.yml.
- Configure a `healthcheck` for the postgres service using `pg_isready`.

**What happens if Gitea starts before PostgreSQL is ready?** 
Gitea will crash or loop restarting because it cannot establish a database connection.

## 6. Port Mappings

**Gitea Web UI:**

- Container port: 3000
- Host port: 3000

**Gitea SSH:**

- Container port: 22
- Host port: 2222
- Why can't we use port 22 on host? Port 22 is already used by the host system's SSH daemon for remote access.

**PostgreSQL:**

- Container port: 5432
- Host port: Not exposed (Internal only for security)

---

**This plan shows you understand the architecture before writing code!**
