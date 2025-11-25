# Architecture Plan - Gitea Deployment

**Student:** Landy (赵书炜)  
**Student ID:** 2023902038

## 1. Services Needed

**PostgreSQL Database:**

- Docker image: `postgres:15-alpine`
- Service name: `db`
- Why this image? PostgreSQL 15 is a stable version, and Alpine variant is lightweight with smaller image size, better for production deployments.

**Gitea Application:**

- Docker image: `gitea/gitea:latest`
- Service name: `gitea`
- Why this image? Official Gitea image maintained by the project team, ensures compatibility and receives regular updates with security patches.

## 2. Environment Variables

**PostgreSQL requires:**

- `POSTGRES_USER`: Database username for authentication
- `POSTGRES_PASSWORD`: Database password for secure access
- `POSTGRES_DB`: Database name that will be created automatically
- These variables are required by PostgreSQL Docker image to initialize the database instance.

**Gitea requires:**

- `GITEA__database__DB_TYPE=postgres`: Specifies database type as PostgreSQL
- `GITEA__database__HOST=db:5432`: Database connection host and port
- `GITEA__database__NAME`: Database name (must match PostgreSQL)
- `GITEA__database__USER`: Database username (must match PostgreSQL)
- `GITEA__database__PASSWD`: Database password (must match PostgreSQL)
- `GITEA__server__ROOT_URL=http://localhost:3000/`: Application base URL
- `GITEA__server__SSH_PORT=22`: SSH port inside container

**How to ensure passwords match:** Use a single `.env` file that both services reference, ensuring consistent credentials.

**Critical question:** What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD?
Gitea will fail to connect to the database during startup, resulting in application failure. The Gitea container logs will show authentication errors, and the web interface will be inaccessible.

## 3. Volumes

**PostgreSQL volume:**

- Volume name: `postgres-data`
- Container path: `/var/lib/postgresql/data`
- What is stored here? All database files including tables, indexes, user data, and transaction logs. This is critical for data persistence.

**Gitea volume:**

- Volume name: `gitea-data`
- Container path: `/data`
- What is stored here? Git repositories, user avatars, attachments, configuration files, and session data.

**Question:** What happens to data if we don't use volumes?
Without volumes, all data would be stored in the container's writable layer. When the container is removed or recreated, all database records, user repositories, and configuration would be permanently lost. This is unacceptable for production use.

## 4. Networking

**How Gitea reaches PostgreSQL:**

- Database hostname in Gitea config: `db` (Docker Compose service name)
- Why not use "localhost"? Each Docker container has its own network namespace, so "localhost" inside Gitea container refers to itself, not the database container.
- Why not use IP address? Container IP addresses are dynamically assigned and can change when containers are recreated. Using service names with Docker's internal DNS provides reliable service discovery.

**Network name:** `gitea-network`

## 5. Startup Order

**Which service starts first?** PostgreSQL database should start first because Gitea depends on it for data storage and retrieval. Without the database, Gitea cannot function properly.

**How to ensure database is ready before Gitea starts?**
- Use Docker Compose `depends_on` with healthcheck condition
- Configure PostgreSQL healthcheck using `pg_isready` command
- Set dependency condition: `condition: service_healthy`

**What command checks if PostgreSQL is ready?**
```yaml
healthcheck:
  test: ["CMD-SHELL", "pg_isready -U $POSTGRES_USER -d $POSTGRES_DB"]
  interval: 10s
  timeout: 5s
  retries: 5
```

**What happens if Gitea starts before PostgreSQL is ready?**
Gitea will fail to initialize its database connection, resulting in startup failure. It may enter a crash loop, continuously restarting until the database becomes available. Users would see connection errors in logs and the application would be unavailable.

## 6. Port Mappings

**Gitea Web UI:**
- Container port: `3000`
- Host port: `3000`
- This allows web browsers to access the Gitea interface.

**Gitea SSH:**
- Container port: `22`
- Host port: `2222`
- Why can't we use port 22 on host? Port 22 on the host is typically used by the system's SSH daemon for server administration. Mapping container port 22 to host port 2222 avoids conflict while allowing Git SSH operations.

**PostgreSQL:**
- Container port: `5432`
- Host port: Should NOT be exposed
- Why not expose? Security best practice - the database should only be accessible to the Gitea application within the Docker network, not from the host or external network.

---

**This plan shows you understand the architecture before writing code!**