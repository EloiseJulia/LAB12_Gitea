# Architecture Plan - Gitea Deployment

**Student:** [Your Name]  
**Student ID:** [Your ID]

## 1. Services Needed

**PostgreSQL Database:**

- Docker image: `postgres:15-alpine`
- Service name: `db`
- Why this image? Alpine version is lightweight, PostgreSQL 15 is stable and well-supported. Alpine reduces image size significantly compared to standard PostgreSQL images.

**Gitea Application:**

- Docker image: `gitea/gitea:latest`
- Service name: `gitea`
- Why this image? Official Gitea image maintained by the Gitea project, includes all necessary components and follows best practices for containerization.

## 2. Environment Variables

**PostgreSQL requires:**

- `POSTGRES_USER` - Database username (e.g., `gitea`)
- `POSTGRES_PASSWORD` - Database password (must be strong and secure)
- `POSTGRES_DB` - Database name (e.g., `gitea`)
- These variables are used by the PostgreSQL container to initialize the database on first run.

**Gitea requires:**

- `USER_UID=1000` - User ID to run Gitea as (non-root for security)
- `USER_GID=1000` - Group ID to run Gitea as
- `GITEA__database__DB_TYPE=postgres` - Database type
- `GITEA__database__HOST=db:5432` - Database hostname and port (uses service name `db`)
- `GITEA__database__NAME` - Database name (must match `POSTGRES_DB`)
- `GITEA__database__USER` - Database user (must match `POSTGRES_USER`)
- `GITEA__database__PASSWD` - Database password (must match `POSTGRES_PASSWORD`)
- `GITEA__server__ROOT_URL=http://localhost:3000/` - Root URL for web access
- `GITEA__server__SSH_PORT=22` - SSH port inside container (mapped to 2222 on host)

**Critical question:** What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD?

If the passwords don't match, Gitea will fail to connect to PostgreSQL. The database container will start successfully, but Gitea will be unable to authenticate and will show connection errors in logs. The application will not function until the passwords are synchronized.

## 3. Volumes

**PostgreSQL volume:**

- Volume name: `postgres-data`
- Container path: `/var/lib/postgresql/data`
- What is stored here? All PostgreSQL database files, including metadata, user accounts, repository information, and all database tables. This is critical data that must persist across container restarts.

**Gitea volume:**

- Volume name: `gitea-data`
- Container path: `/data`
- What is stored here? All Git repositories, configuration files, uploaded files, and Gitea application data. This includes the actual Git repository files that users push/pull.

**Question:** What happens to data if we don't use volumes?

Without volumes, all data is stored in the container's writable layer. When the container is removed, all data is lost permanently. This means:
- All repositories would be deleted
- All user accounts and settings would be lost
- Database would be empty on restart
- No persistence across container lifecycle

## 4. Networking

**How Gitea reaches PostgreSQL:**

- Database hostname in Gitea config: `db` (the service name)
- Why not use "localhost"? In Docker Compose, each service runs in its own container. "localhost" refers to the container itself, not other containers. Services communicate using service names as hostnames.
- Why not use IP address? IP addresses are dynamically assigned and can change when containers restart. Service names are stable and managed by Docker's DNS resolver.

**Network name:** `gitea-network` (custom network for isolation)

## 5. Startup Order

**Which service starts first?** PostgreSQL must start first because Gitea depends on it for database connectivity.

**How to ensure database is ready before Gitea starts?**

- Use `depends_on` with `condition: service_healthy`
- PostgreSQL service must have a `healthcheck` configured using `pg_isready`
- The healthcheck verifies PostgreSQL is accepting connections before marking it healthy
- Gitea will wait until PostgreSQL is healthy before starting

**What happens if Gitea starts before PostgreSQL is ready?** Gitea will attempt to connect to the database and fail. This can cause:
- Connection errors in logs
- Gitea may crash or enter an error state
- Application will not function properly
- May require manual intervention to recover

## 6. Port Mappings

**Gitea Web UI:**

- Container port: `3000`
- Host port: `3000`
- Mapping: `3000:3000` - Direct mapping for web browser access

**Gitea SSH:**

- Container port: `22`
- Host port: `2222`
- Mapping: `2222:22` - Container's SSH port mapped to host port 2222
- Why can't we use port 22 on host? Port 22 on the host is typically used by the system's SSH daemon for remote access to the machine. If we tried to map container port 22 to host port 22, it would conflict with the system SSH service, causing a port binding error.

**PostgreSQL:**

- Container port: `5432`
- Host port: `(none - not exposed)`
- Why not expose? PostgreSQL should only be accessible from within the Docker network (by Gitea). Exposing it to the host is a security risk and unnecessary since we access the database through Gitea, not directly.

---

**This plan shows you understand the architecture before writing code!**




