# Architecture Plan - Gitea Deployment

**Student:** Horace  
**Student ID:** 2023903991

## 1. Services Needed

**PostgreSQL Database:**

- Docker image: postgres:15-alpine
- Service name: db
- Why this image? Alpine version is lightweight and PostgreSQL 15 is stable and well-supported.

**Gitea Application:**

- Docker image: gitea/gitea:latest
- Service name: gitea
- Why this image? Official Gitea image, latest version includes all features and security updates.

## 2. Environment Variables

**PostgreSQL requires:**

- POSTGRES_USER - database username for PostgreSQL
- POSTGRES_PASSWORD - database password for PostgreSQL
- POSTGRES_DB - database name that PostgreSQL will create

**Gitea requires:**

- GITEA__database__DB_TYPE=postgres - tells Gitea to use PostgreSQL
- GITEA__database__HOST=db:5432 - database hostname (service name) and port
- GITEA__database__NAME - database name (must match POSTGRES_DB)
- GITEA__database__USER - database user (must match POSTGRES_USER)
- GITEA__database__PASSWD - database password (must match POSTGRES_PASSWORD)
- GITEA__server__ROOT_URL=http://localhost:3000/ - web UI URL
- GITEA__server__SSH_PORT=2222 - SSH port for Git operations
- USER_UID=1000 - run Gitea as non-root user
- USER_GID=1000 - run Gitea as non-root group

**How to ensure passwords match:** Use the same password value in both POSTGRES_PASSWORD and GITEA__database__PASSWD environment variables.

**Critical question:** What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD?
Answer: Gitea will fail to connect to the database, causing startup errors and the service will not function properly.

## 3. Volumes

**PostgreSQL volume:**

- Volume name: postgres-data
- Container path: /var/lib/postgresql/data
- What is stored here? All PostgreSQL database files, including tables, indexes, and metadata. This persists database content across container restarts.

**Gitea volume:**

- Volume name: gitea-data
- Container path: /data
- What is stored here? Gitea repositories, configuration files, uploaded files, and all user data. This persists all Git repositories and Gitea settings.

**Question:** What happens to data if we don't use volumes?
Answer: All data will be lost when containers are stopped or removed. Volumes are essential for data persistence in containerized applications.

## 4. Networking

**How Gitea reaches PostgreSQL:**

- Database hostname in Gitea config: db (the service name in docker-compose.yml)
- Why not use "localhost"? Because each container has its own network namespace. "localhost" in the Gitea container refers to itself, not the PostgreSQL container.
- Why not use IP address? IP addresses can change when containers restart. Service names are stable and Docker Compose automatically resolves them to the correct IP.

**Network name:** gitea-network

## 5. Startup Order

**Which service starts first?** PostgreSQL (db) must start first because Gitea depends on it for database connectivity.

**How to ensure database is ready before Gitea starts?**

- Use `depends_on` with `condition: service_healthy` in Gitea service
- PostgreSQL service must have a `healthcheck` configured using `pg_isready` command
- Docker Compose will wait until PostgreSQL healthcheck passes before starting Gitea

**What command checks if PostgreSQL is ready?**
`pg_isready -U ${POSTGRES_USER} -d ${POSTGRES_DB}` - this command checks if PostgreSQL is accepting connections.

**What happens if Gitea starts before PostgreSQL is ready?** Gitea will fail to connect to the database, causing connection errors and preventing proper initialization. The service may crash or hang waiting for database connection.

## 6. Port Mappings

**Gitea Web UI:**

- Container port: 3000
- Host port: 3000

**Gitea SSH:**

- Container port: 22
- Host port: 2222
- Why can't we use port 22 on host? Port 22 on the host is typically used by the system SSH daemon for remote access to the machine. Mapping Gitea's SSH to port 2222 avoids conflicts and allows both system SSH and Gitea SSH to coexist.

**PostgreSQL:**

- Container port: 5432
- Host port: (none - not exposed)
- Should it be exposed? No, PostgreSQL should only be accessible from within the Docker network for security. Only Gitea needs to access it, not external applications.

---

**This plan shows you understand the architecture before writing code!**

