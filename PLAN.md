# Architecture Plan - Gitea Deployment

**Student:** Summer  
**Student ID:** 2023903692

---

## 1. Services Needed

### PostgreSQL Database

- **Docker image:** `postgres:15-alpine`
- **Service name:** `db`
- **Why this image?** Alpine version is lightweight, PostgreSQL 15 is stable and widely used. Alpine images are smaller and faster to pull.

### Gitea Application

- **Docker image:** `gitea/gitea:latest`
- **Service name:** `gitea`
- **Why this image?** Official Gitea image, maintained by Gitea team, includes all necessary components.

---

## 2. Environment Variables

### PostgreSQL Requirements

| Variable | Description | Example |
|----------|-------------|---------|
| `POSTGRES_USER` | Database username | `gitea` |
| `POSTGRES_PASSWORD` | Database password (must match Gitea config) | `your_strong_password` |
| `POSTGRES_DB` | Database name | `gitea` |

> **Note:** These are used to initialize the PostgreSQL database.

### Gitea Requirements

| Variable | Description |
|----------|-------------|
| `USER_UID=1000` | User ID to run Gitea (non-root for security) |
| `USER_GID=1000` | Group ID to run Gitea |
| `GITEA__database__DB_TYPE=postgres` | Database type |
| `GITEA__database__HOST=db:5432` | Database hostname (service name) and port |
| `GITEA__database__NAME=${POSTGRES_DB}` | Database name (must match PostgreSQL) |
| `GITEA__database__USER=${POSTGRES_USER}` | Database user (must match PostgreSQL) |
| `GITEA__database__PASSWD=${POSTGRES_PASSWORD}` | Database password (must match PostgreSQL) |
| `GITEA__server__ROOT_URL=http://localhost:3000/` | Web UI URL |
| `GITEA__server__SSH_PORT=22` | SSH port inside container |
| `GITEA__server__SSH_LISTEN_PORT=22` | SSH listen port |

### Critical Question

**What happens if `POSTGRES_PASSWORD ≠ GITEA__database__PASSWD`?**

If passwords don't match, Gitea cannot connect to PostgreSQL. The connection will fail with authentication errors. Gitea will not start properly, and you'll see errors in the logs about database connection failures.

---

## 3. Volumes

### PostgreSQL Volume

- **Volume name:** `postgres-data`
- **Container path:** `/var/lib/postgresql/data`
- **What is stored here?** All PostgreSQL database files, including metadata, user data, repository information, and all Gitea database records. This is critical for data persistence.

### Gitea Volume

- **Volume name:** `gitea-data`
- **Container path:** `/data`
- **What is stored here?** All Gitea data including Git repositories, configuration files, attachments, avatars, and other user-generated content. This is where all your Git repositories are stored.

### Important Question

**What happens to data if we don't use volumes?**

Without volumes, all data is stored inside the container's filesystem. When the container is deleted or recreated, all data is lost. Repositories, user accounts, and database records would be permanently deleted. Volumes ensure data persists even when containers are removed.

---

## 4. Networking

### How Gitea Reaches PostgreSQL

- **Database hostname in Gitea config:** `db` (the service name)
- **Why not use "localhost"?** In Docker, each container has its own network namespace. "localhost" in the Gitea container refers to the Gitea container itself, not the host or other containers. PostgreSQL is in a different container, so "localhost" won't work.
- **Why not use IP address?** IP addresses are dynamic and can change when containers restart. Service names are stable and resolved by Docker's internal DNS. Using service names is the recommended Docker Compose practice.

**Network name:** `gitea-network`

---

## 5. Startup Order

### Which Service Starts First?

PostgreSQL must start first because Gitea depends on it. Gitea needs the database to be ready before it can initialize.

### How to Ensure Database is Ready Before Gitea Starts?

- Use `depends_on` with `condition: service_healthy`
- PostgreSQL healthcheck uses: `pg_isready -U ${POSTGRES_USER} -d ${POSTGRES_DB}`
- This command checks if PostgreSQL is actually ready to accept connections, not just started
- Docker Compose waits for the healthcheck to pass before starting Gitea

### What Happens if Gitea Starts Before PostgreSQL is Ready?

Gitea will fail to connect to the database. You'll see connection errors in Gitea logs, and Gitea will not initialize properly. The application may crash or be stuck in a retry loop.

---

## 6. Port Mappings

### Gitea Web UI

- **Container port:** `3000`
- **Host port:** `3000`
- **Access via:** `http://localhost:3000`

### Gitea SSH

- **Container port:** `22`
- **Host port:** `2222`
- **Why can't we use port 22 on host?** Port 22 on the host is typically used by the system's SSH daemon for remote access to the machine. If we map container port 22 to host port 22, it would conflict with the system SSH service. Using port 2222 avoids this conflict.
- **Access via:** `ssh://git@localhost:2222/username/repo.git`

### PostgreSQL

- **Container port:** `5432`
- **Host port:** `(none)` - Not exposed
- **Should it be exposed?** No, PostgreSQL should only be accessible from within the Docker network. Exposing it to the host is a security risk. Only Gitea needs to access it, and they're on the same network.

---

> **This plan shows you understand the architecture before writing code!**
