# Architecture Plan - Gitea Deployment

**Student:** [Kale]  
**Student ID:** [2023905335]

---

## 1. Services Needed

### **PostgreSQL Database**  
- **Docker image**: `postgres:14-alpine`  
- **Service name**: `db`  
- **Why this image?**  
  - `14` is a stable, widely used PostgreSQL version with long-term support.  
  - `alpine` variant reduces image size (critical for faster deployment and lower resource usage).  
  - Official PostgreSQL image ensures reliability, security updates, and compatibility with Gitea.  


### **Gitea Application**  
- **Docker image**: `gitea/gitea:1.21.0`  
- **Service name**: `gitea`  
- **Why this image?**  
  - `1.21.0` is a recent stable release with bug fixes and feature improvements (e.g., enhanced SSH support).  
  - Official Gitea image is maintained by the Gitea team, ensuring compatibility with upstream updates.  
  - Includes all dependencies (Git, SSH server) preconfigured for seamless integration with PostgreSQL.  


---

## 2. Environment Variables

### **PostgreSQL requires**  
| Variable               | Purpose                                                                 |
|------------------------|-------------------------------------------------------------------------|
| `POSTGRES_USER`        | Username for Gitea to authenticate to PostgreSQL (e.g., `gitea`).       |
| `POSTGRES_PASSWORD`    | Password for `POSTGRES_USER` (must match `GITEA_DB_PASSWORD`).          |
| `POSTGRES_DB`          | Name of the database Gitea will use (e.g., `gitea_db`).                 |
| `POSTGRES_INITDB_ARGS` | Optional: Extra arguments for database initialization (e.g., `--encoding=UTF8`). |


### **Gitea requires**  
| Variable               | Purpose                                                                 |
|------------------------|-------------------------------------------------------------------------|
| `GITEA_DB_TYPE`        | Type of database (`postgres`).                                          |
| `GITEA_DB_HOST`        | Hostname of the PostgreSQL service (`db:5432`; `db` = service name).    |
| `GITEA_DB_USER`        | PostgreSQL username (matches `POSTGRES_USER`).                          |
| `GITEA_DB_PASSWORD`    | PostgreSQL password (**must match `POSTGRES_PASSWORD`**).               |
| `GITEA_DB_NAME`        | PostgreSQL database name (matches `POSTGRES_DB`).                       |
| `GITEA_APP_NAME`       | Custom name for the Gitea instance (e.g., "My Lab Gitea").              |
| `GITEA_RUN_MODE`       | Environment mode (`prod` for production, `dev` for development).        |


### **Critical question**: What happens if `POSTGRES_PASSWORD` ≠ `GITEA_DB_PASSWORD`?  
Gitea will fail to authenticate to PostgreSQL during startup. The Gitea container will log authentication errors (e.g., "password authentication failed for user `gitea`") and exit or remain in a restart loop. The application will be unavailable until passwords are synchronized.


---

## 3. Volumes

### **PostgreSQL volume**  
- **Volume name**: `postgres-data`  
- **Container path**: `/var/lib/postgresql/data`  
- **What is stored here?**  
  All PostgreSQL data: databases, tables, user credentials, and configuration files. This ensures data persists across container restarts/deletions.  


### **Gitea volume**  
- **Volume name**: `gitea-data`  
- **Container path**: `/data`  
- **What is stored here?**  
  - Gitea configuration files (`app.ini`).  
  - User repositories (Git data).  
  - SSH keys for user authentication.  
  - Logs and temporary files.  


### **Question**: What happens to data if we don't use volumes?  
Data will be stored **inside the container's filesystem**, which is ephemeral. If the container is deleted (e.g., `docker-compose down -v` or accidental removal), all data (databases, repositories, SSH keys) will be permanently lost. Volumes are critical for stateful services like databases and Gitea.


---

## 4. Networking

### **How Gitea reaches PostgreSQL**  
- **Database hostname in Gitea config**: `db:5432` (service name `db` + PostgreSQL default port `5432`).  
- **Why not use "localhost"?**  
  "localhost" refers to the **Gitea container itself**, not the PostgreSQL container. Gitea would attempt to connect to a PostgreSQL instance running *inside its own container* (which doesn’t exist).  
- **Why not use IP address?**  
  Docker Compose assigns dynamic IP addresses to containers on restart. Using a static IP would break connectivity if the PostgreSQL container’s IP changes. Service names (e.g., `db`) are resolved via Docker’s internal DNS, ensuring reliable connectivity.  


### **Network name**: `gitea-network`  
A custom bridge network created by Docker Compose to isolate the Gitea and PostgreSQL services from other containers on the host.


---

## 5. Startup Order

### **Which service starts first?**  
**PostgreSQL (`db`)** must start first. Gitea depends on PostgreSQL for data storage and cannot initialize until the database is ready to accept connections.  


### **How to ensure database is ready before Gitea starts?**  
Use Docker Compose’s `depends_on` with a **healthcheck** for PostgreSQL:  
```yaml
services:
  db:
    image: postgres:14-alpine
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U gitea -d gitea_db"]
      interval: 5s
      timeout: 5s
      retries: 5
  gitea:
    image: gitea/gitea:1.21.0
    depends_on:
      db:
        condition: service_healthy
```  
- **Healthcheck command**: `pg_isready -U gitea -d gitea_db` verifies PostgreSQL is running and the `gitea` user can access the `gitea_db` database.  
- **`depends_on` condition**: Gitea starts only after PostgreSQL passes 5 consecutive health checks (every 5 seconds).  


### **What happens if Gitea starts before PostgreSQL is ready?**  
Gitea will attempt to connect to PostgreSQL and fail. It may log errors like "connection refused" or "database not found" and either exit or retry indefinitely. The application will not be usable until PostgreSQL is fully ready.


---

## 6. Port Mappings

### **Gitea Web UI**  
- **Container port**: `3000` (default port for Gitea’s HTTP service).  
- **Host port**: `3000` (maps to port `3000` on the host for easy access via `http://localhost:3000`).  


### **Gitea SSH**  
- **Container port**: `22` (default SSH port inside the Gitea container).  
- **Host port**: `2222` (avoids conflict with the host’s SSH service, which uses port `22`).  
- **Why can't we use port 22 on host?**  
  Most hosts run their own SSH service on port `22` (for remote access). Mapping Gitea’s SSH to port `22` would conflict, causing one of the services to fail. Using `2222` is a common alternative for containerized SSH services.  


### **PostgreSQL**  
- **Container port**: `5432` (default PostgreSQL port).  
- **Host port**: **Not exposed** (no `ports` mapping in Docker Compose).  
  - **Why?** PostgreSQL only needs to be accessible to the Gitea container (via the internal `gitea-network`). Exposing port `5432` to the host would create an unnecessary security risk (unauthorized external access to the database).  


---

**This plan shows you understand the architecture before writing code!**