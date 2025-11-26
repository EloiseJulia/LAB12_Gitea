# Architecture Plan - Gitea Deployment

**Student:** [Your Name]  
**Student ID:** [Your ID]


## 1. Services Needed
This deployment relies on two core services, both using official Docker images for reliability and compatibility.

### PostgreSQL Database
- **Docker image**: `postgres:15-alpine`
- **Service name**: `db`
- **Why this image**: 
  1. It is the official PostgreSQL image, ensuring security and regular updates.
  2. Alpine-based images are lightweight, reducing resource usage.
  3. It strictly matches the requirement for PostgreSQL 15.

### Gitea Application
- **Docker image**: `gitea/gitea:latest`
- **Service name**: `gitea`
- **Why this image**:
  1. Maintained directly by the Gitea team, guaranteeing alignment with the latest Gitea features.
  2. Supports environment variable-based configuration, simplifying setup.
  3. Fully compatible with Docker Compose, enabling seamless orchestration with PostgreSQL.


---


## 2. Environment Variables
All required environment variables are listed below, with critical dependencies highlighted.

### PostgreSQL Requirements
| Variable          | Description                  | Example Value |
|-------------------|------------------------------|---------------|
| `POSTGRES_USER`   | Database username for Gitea  | `gitea`       |
| `POSTGRES_PASSWORD` | Password for the database user | [Secure Password] |
| `POSTGRES_DB`     | Database name for Gitea      | `giteadb`     |

### Gitea Requirements
| Variable                          | Description                                                                 | Value                                  |
|-----------------------------------|-----------------------------------------------------------------------------|----------------------------------------|
| `GITEA__database__TYPE`           | Type of database used by Gitea                                              | `postgres`                             |
| `GITEA__database__HOST`           | Database connection address (service name + port)                           | `db:5432`                              |
| `GITEA__database__NAME`           | Database name (must match `POSTGRES_DB`)                                    | `giteadb`                              |
| `GITEA__database__USER`           | Database username (must match `POSTGRES_USER`)                              | `gitea`                                |
| `GITEA__database__PASSWD`         | Database password (must match `POSTGRES_PASSWORD`)                          | [Same as `POSTGRES_PASSWORD`]          |
| `GITEA__server__ROOT_URL`         | Root URL for accessing Gitea Web UI                                         | `http://localhost:3000/`               |
| `GITEA__server__SSH_PORT`         | Port for Gitea SSH connections                                              | `2222`                                 |
| `USER_UID` / `USER_GID`           | User ID and Group ID for non-root execution (avoids permission issues)      | `1000` / `1000`                        |

### Critical Note
- **What if `POSTGRES_PASSWORD` ≠ `GITEA__database__PASSWD`?**  
  Gitea will fail to authenticate with the PostgreSQL database. This results in Gitea either failing to start or throwing persistent database connection errors.


---


## 3. Volumes
Volumes are mandatory to persist data across container restarts or removals.

### PostgreSQL Volume
- **Volume name**: `postgres-data`
- **Container path**: `/var/lib/postgresql/data`
- **Stored content**: All PostgreSQL database data, including metadata, user accounts, and Gitea repository information.

### Gitea Volume
- **Volume name**: `gitea-data`
- **Container path**: `/data`
- **Stored content**: Git repositories, user SSH keys, avatars, application logs, and Gitea configuration files.

### Critical Note
- **What if volumes are not used?**  
  Data will be stored in the container’s ephemeral filesystem. This means all data (databases, repos, keys) will be lost when the container stops or is removed.


---


## 4. Networking
Internal Docker networking enables secure communication between Gitea and PostgreSQL.

### Communication Between Services
- **Gitea to PostgreSQL hostname**: Use `db` (the PostgreSQL service name).
- **Why not "localhost"?**  
  Inside the Gitea container, `localhost` refers to the Gitea container itself, not the PostgreSQL container.
- **Why not IP addresses?**  
  Docker assigns dynamic IPs to containers. Using service names leverages Docker’s internal DNS for reliable, static resolution.

### Network Configuration
- **Network name**: `gitea-net`  
  This custom network isolates the Gitea and PostgreSQL services from other Docker containers on the host.


---


## 5. Startup Order
PostgreSQL must be fully ready before Gitea starts to avoid connection failures.

### Key Requirement
- **First service**: PostgreSQL (`db`).  
  Gitea depends on a running, healthy database to initialize and operate.

### Ensuring Proper Startup
1. Add a `healthcheck` to the PostgreSQL service using `pg_isready` (a tool to verify PostgreSQL readiness).
2. Configure Gitea’s `depends_on` directive to wait for the `db` service to reach the `service_healthy` state.

### Critical Note
- **What if Gitea starts first?**  
  Gitea will fail to connect to the unready database. It may either crash immediately or retry indefinitely, leading to extended startup delays.


---


## 6. Port Mappings
Ports are mapped to enable external access to Gitea while securing PostgreSQL.

| Service       | Container Port | Host Port | Description                                                                 |
|---------------|----------------|-----------|-----------------------------------------------------------------------------|
| Gitea Web UI  | `3000`         | `3000`    | Enables access to Gitea’s web interface via `http://localhost:3000`.        |
| Gitea SSH     | `22`           | `2222`    | Enables SSH access to Gitea repos (avoids conflict with host SSH on port 22).|
| PostgreSQL    | `5432`         | *Not exposed* | PostgreSQL only needs internal communication with Gitea. Exposing it would increase the attack surface. |
