# Architecture Plan - Gitea Deployment

**Student:** Joseph Wuyang
**Student ID:** 2023905935

## 1. Services Needed

**PostgreSQL Database:**

- Docker image: `postgres:15-alpine`
- Service name: `db`
- Why this image? It is a lightweight and stable version of PostgreSQL, suitable for production-level database service while minimizing image size.

**Gitea Application:**

- Docker image: `gitea/gitea:latest`
- Service name: `gitea`
- Why this image? The official Gitea image provides all necessary runtime components, ensures easy maintenance, and is the recommended deployment method.

## 2. Environment Variables

**PostgreSQL requires:**

- `POSTGRES_USER`: Username for the Gitea database.
- `POSTGRES_PASSWORD`: Password for the Gitea database user.
- `POSTGRES_DB`: The name of the database instance Gitea will connect to.

**Gitea requires:**

- `GITEA__database__DB_TYPE`: Specifies the database type as `postgres`.
- `GITEA__database__HOST`: The database service address (`db:5432`).
- `GITEA__database__USER`: Must match the `POSTGRES_USER`.
- `GITEA__database__PASSWD`: Must match the `POSTGRES_PASSWORD`.
- `GITEA__server__ROOT_URL`: The public access URL (`http://localhost:3000/`).
- `GITEA__server__SSH_PORT`: The public SSH port (`2222`).

**Critical question:** What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD?

Gitea will fail to connect to PostgreSQL due to an authentication failure, leading to the Gitea container repeatedly restarting (a CrashLoopBackOff scenario) because it cannot complete its required initialization.

## 3. Volumes

**PostgreSQL volume:**

- Volume name: `postgres_data`
- Container path: `/var/lib/postgresql/data`
- What is stored here? All database files, transaction logs, and metadata for the PostgreSQL instance.

**Gitea volume:**

- Volume name: `gitea_data`
- Container path: `/var/lib/gitea`
- What is stored here? Gitea's configuration files (`app.ini`), application logs, internal SSH host keys, and all Git repository data.

**Question:** What happens to data if we don't use volumes?

All data, including all Git repositories, user accounts, configuration, and database files, will be permanently lost when the containers are stopped or removed (`docker compose down` or `docker rm`).

## 4. Networking

**How Gitea reaches PostgreSQL:**

- Database hostname in Gitea config: `db`
- Why not use "localhost"? In a Docker Compose network, `localhost` refers to the Gitea container itself. The `db` service name is used for internal Docker DNS resolution to locate the PostgreSQL container.
- Why not use IP address? Docker dynamically assigns IP addresses. Using the service name (`db`) is a more robust, self-discovering, and environment-agnostic method.


**Network name:** `gitea_net`

## 5. Startup Order

**Which service starts first?** `db` (PostgreSQL)

**Explain why:** The database must be fully started, initialized, and ready to accept connections before the Gitea application can start its process of initializing the required database schema and reading configuration.

**How to ensure database is ready before Gitea starts?**

1.  Define a `healthcheck` in the `db` service (using the `pg_isready` command).
2.  Use the `depends_on` condition `service_healthy` on the `gitea` service to instruct Docker Compose to wait for the database health check to pass before attempting to start Gitea.

**What happens if Gitea starts before PostgreSQL is ready?**

Gitea will attempt to connect immediately, fail the connection, and then exit or crash. This will cause Docker to restart the Gitea container, leading to a visible restart loop until the database eventually becomes available and the connection succeeds.

## 6. Port Mappings

**Gitea Web UI:**

- Container port: `3000`
- Host port: `3000`

**Gitea SSH:**

- Container port: `22`
- Host port: `2222`
- Why can't we use port 22 on host? Host port 22 is typically reserved for the host system's SSH access (e.g., to access the VM itself), which would cause a port conflict with Gitea's SSH service.


**PostgreSQL:**

- Container port: `5432`
- Host port: (none)
- Should it be exposed? Why/why not? It should **NOT** be exposed. PostgreSQL is only accessed internally by the Gitea container; not exposing it to the host network reduces the external attack surface and adheres to security best practices.