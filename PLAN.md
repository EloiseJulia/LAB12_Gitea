# Architecture Plan - Gitea Deployment
**Student:** Zander
**Student ID:** 2023905320

## 1. Services Needed

### PostgreSQL Database:
- Docker image: `postgres:15-alpine`
- Service name: `db`
- Why this image?  
  - `postgres:15` is a stable, widely-used LTS version of PostgreSQL with full compatibility with Gitea’s database requirements.  
  - The `alpine` variant is lightweight (reduces image size from ~300MB to ~80MB) and minimizes attack surface, making it ideal for containerized deployments.  
  - Alpine-based images are optimized for Docker, with minimal unnecessary dependencies, ensuring faster startup and lower resource usage.

### Gitea Application:
- Docker image: `gitea/gitea:latest` (or `gitea/gitea:1.22.0` for version stability)
- Service name: `gitea`
- Why this image?  
  - Official Gitea image maintained by the Gitea team, ensuring compatibility and timely security updates.  
  - The `latest` tag tracks stable releases (or pinning to `1.22.0` avoids unexpected breaking changes from major updates).  
  - Pre-configured with `git` user and correct file permissions for repository storage, eliminating manual setup of runtime environments.

## 2. Environment Variables

### PostgreSQL requires:
| Variable          | Purpose                                                                 |
|-------------------|-------------------------------------------------------------------------|
| `POSTGRES_USER`   | Defines the default database user (e.g., `gitea`) for Gitea to connect. |
| `POSTGRES_PASSWORD` | Secure password for the `POSTGRES_USER` (prevents unauthorized database access). |
| `POSTGRES_DB`     | Creates a default database (e.g., `gitea`) for Gitea’s metadata storage. |

### Gitea requires:
| Variable                          | Purpose                                                                 |
|-----------------------------------|-------------------------------------------------------------------------|
| `GITEA__database__DB_TYPE`        | Specifies the database type (set to `postgres` to use PostgreSQL instead of default SQLite). |
| `GITEA__database__HOST`           | Database connection address (e.g., `db:5432` – service name + PostgreSQL port). |
| `GITEA__database__NAME`           | Name of the PostgreSQL database (must match `POSTGRES_DB`).             |
| `GITEA__database__USER`           | PostgreSQL username (must match `POSTGRES_USER`).                       |
| `GITEA__database__PASSWD`         | PostgreSQL password (must match `POSTGRES_PASSWORD`).                   |
| `USER_UID`/`USER_GID`             | Sets the UID/GID of the `git` user in the container (matches host permissions for volume access). |

### How to ensure passwords match?
- Define the same password value in both `.env` (e.g., `DB_PASSWORD=SecurePass123!`) and reference it in both PostgreSQL and Gitea environment variables (avoids manual duplication).  
- Use Docker Compose’s `env_file` directive to load variables from a single `.env` file, ensuring consistency across services.

### Critical question: What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD?
Gitea will fail to authenticate with PostgreSQL, resulting in:  
1. Gitea container startup errors (logs show "password authentication failed for user gitea").  
2. Gitea falling back to SQLite (if configured) or failing to start entirely.  
3. Loss of database connectivity, meaning no user/repository data is persisted to PostgreSQL (all data is either lost or stored in temporary SQLite files).

## 3. Volumes

### PostgreSQL volume:
- Volume name: `gitea_postgres_data`
- Container path: `/var/lib/postgresql/data`
- What is stored here?  
  All PostgreSQL database files (tables, indexes, user data, and Gitea metadata like user accounts, repository settings, and permissions). This is the default data directory for PostgreSQL, and persisting it ensures database state survives container restarts/deletions.

### Gitea volume:
- Volume name: `gitea_gitea_data`
- Container path: `/data`
- What is stored here?  
  - Git repository files (in `/data/git/repositories`).  
  - Gitea configuration files (in `/data/gitea/conf`).  
  - Logs (in `/data/gitea/log`).  
  - Git LFS files (in `/data/git/lfs`).  
  This path is the official default for Gitea’s Docker image, encompassing all persistent data needed for Gitea to function.

### Question: What happens to data if we don't use volumes?
- All data (PostgreSQL tables, Gitea repositories, configuration) is stored in the container’s writable layer, which is ephemeral.  
- Stopping/deleting the container (e.g., `docker compose down`) will permanently erase all data (repositories, users, settings).  
- Restarting the container will reset Gitea/PostgreSQL to their initial state (no data persistence), making the deployment useless for production use.

## 4. Networking

### How Gitea reaches PostgreSQL:
- Database hostname in Gitea config: `db` (matches the PostgreSQL service name in Docker Compose).  
- Why not use "localhost"?  
  `localhost` inside the Gitea container refers to the Gitea container itself, not the PostgreSQL container. Using `localhost` would cause Gitea to attempt connecting to a PostgreSQL instance running *inside* the Gitea container (which does not exist), resulting in connection failures.  
- Why not use IP address?  
  Docker assigns dynamic IP addresses to containers on restart (even within the same network). Using a static IP would break connectivity if the PostgreSQL container’s IP changes (e.g., after `docker compose down/up`). Service names (e.g., `db`) are resolved via Docker’s internal DNS, ensuring stable connectivity regardless of IP changes.

### Network name: `gitea_network` (custom bridge network for Gitea/PostgreSQL communication)

## 5. Startup Order

### Which service starts first?  
PostgreSQL (`db`) must start first.  
**Why**: Gitea depends on PostgreSQL to initialize its database schema and load metadata. If PostgreSQL is not running, Gitea cannot complete its startup process and will throw connection errors.

### How to ensure database is ready before Gitea starts?
1. **Docker Compose `depends_on` directive**: Add `depends_on: [db]` to the Gitea service to ensure Docker starts PostgreSQL first (note: this only ensures startup order, not readiness).  
2. **PostgreSQL readiness check**: Use a `healthcheck` in the PostgreSQL service to verify it accepts connections:  
   ```yaml
   healthcheck:
     test: ["CMD-SHELL", "pg_isready -U gitea -d gitea"]
     interval: 5s
     timeout: 5s
     retries: 5
   ```
3. **Gitea depends_on healthcheck**: Update Gitea’s `depends_on` to wait for PostgreSQL’s healthcheck to pass:  
   ```yaml
   depends_on:
     db:
       condition: service_healthy
   ```

### What command checks if PostgreSQL is ready?  
`pg_isready -U <username> -d <database>` (built into PostgreSQL images) – returns 0 (success) if the database accepts connections, 1 (failure) otherwise.

### What happens if Gitea starts before PostgreSQL is ready?
- Gitea will repeatedly attempt to connect to PostgreSQL and fail (logs show "connection refused" or "timeout").  
- If retries are not configured, Gitea may exit with a fatal error.  
- Even if Gitea stays running, it will not initialize its database schema, leading to missing tables/metadata – this causes Gitea to behave unpredictably (e.g., unable to create users/repositories).  
- In worst cases, Gitea may fall back to SQLite (if unconfigured), leading to split data storage (some data in SQLite, none in PostgreSQL).

## 6. Port Mappings

### Gitea Web UI:
- Container port: `3000` (default Gitea HTTP port)
- Host port: `3000` (direct mapping for simplicity; can be changed to 80/443 for production with reverse proxy)

### Gitea SSH:
- Container port: `22` (default SSH port inside the Gitea container)
- Host port: `2222` (non-default host port)
- Why can't we use port 22 on host?  
  Port 22 is typically reserved for the host’s native SSH server (for remote login to the VM/host machine). Using port 22 for Gitea would conflict with the host’s SSH service, causing:  
  1. Host SSH access to fail (users cannot log into the VM/host).  
  2. Gitea SSH service to fail to bind (port already in use).  
  Using `2222` avoids this conflict while maintaining SSH functionality for Gitea.

### PostgreSQL:
- Container port: `5432` (default PostgreSQL port)
- Host port: **Not exposed** (no host port mapping)
- Why/why not?  
  Exposing PostgreSQL to the host is unnecessary and insecure:  
  - Gitea only needs to access PostgreSQL via Docker’s internal network (service name `db`), so no external access is required.  
  - Exposing port 5432 to the host increases attack surface (unauthorized users could attempt to brute-force PostgreSQL credentials).  
  - If external access is needed (e.g., for database backups), use a reverse proxy or VPN instead of direct port exposure.