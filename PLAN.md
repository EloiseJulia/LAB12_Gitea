# Architecture Plan - Gitea Deployment

**Student:** Hongrui Bian  
**Student ID:** 2023905334

## 1. Services Needed

**PostgreSQL Database:**

- Docker image: postgres:15-alpine
- Service name: db
- Why this image? Official PostgreSQL image, Alpine version is lightweight and secure

**Gitea Application:**

- Docker image: gitea/gitea:latest
- Service name: gitea
- Why this image? Official Gitea image, maintained by the Gitea team

## 2. Environment Variables

**PostgreSQL requires:**

- POSTGRES_USER - database username (gitea)
- POSTGRES_PASSWORD - database password (must be secure)
- POSTGRES_DB - database name (gitea)

**Gitea requires:**

- GITEA__database__DB_TYPE - database type (postgres)
- GITEA__database__HOST - database host and port (db:5432)
- GITEA__database__NAME - database name (must match POSTGRES_DB)
- GITEA__database__USER - database user (must match POSTGRES_USER)
- GITEA__database__PASSWD - database password (must match POSTGRES_PASSWORD)
- GITEA__server__ROOT_URL - application root URL (http://localhost:3000/)
- GITEA__server__SSH_PORT - SSH port in container (22)
- GITEA__server__SSH_LISTEN_PORT - SSH listen port (22)

**Critical question:** What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD?
- Gitea will fail to connect to the database and the application won't start properly.

## 3. Volumes

**PostgreSQL volume:**

- Volume name: postgres-data
- Container path: /var/lib/postgresql/data
- What is stored here? Database files, tables, indexes, and metadata

**Gitea volume:**

- Volume name: gitea-data
- Container path: /data
- What is stored here? Git repositories, configuration, avatars, and attachments

**Question:** What happens to data if we don't use volumes?
- Data would be stored in the container's writable layer and would be lost when the container is removed.

## 4. Networking

**How Gitea reaches PostgreSQL:**

- Database hostname in Gitea config: db (service name)
- Why not use "localhost"? Because each container has its own localhost
- Why not use IP address? Because Docker assigns dynamic IPs, but service names are stable

**Network name:** gitea-network

## 5. Startup Order

**Which service starts first?** PostgreSQL should start first because Gitea depends on it.

**How to ensure database is ready before Gitea starts?**
- Use healthcheck with pg_isready command
- Use depends_on with condition: service_healthy

**What happens if Gitea starts before PostgreSQL is ready?**
- Gitea will fail to connect to database and may crash or enter a restart loop.

## 6. Port Mappings

**Gitea Web UI:**

- Container port: 3000
- Host port: 3000

**Gitea SSH:**

- Container port: 22
- Host port: 2222
- Why can't we use port 22 on host? Because port 22 is already used by the system SSH daemon.

**PostgreSQL:**

- Container port: 5432
- Host port: Should NOT be exposed for security reasons (internal only)

---

**This plan shows you understand the architecture before writing code!**