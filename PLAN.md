# Architecture Plan - Gitea Deployment

**Student:** Baron  
**Student ID:** 2023905332 

## 1. Services Needed

**PostgreSQL Database:**
- Docker image: `postgres:15-alpine`
- Service name: `db`
- Why this image?  
  - Small (Alpine), officially maintained, and matches the requirement “PostgreSQL 15 Alpine.”

**Gitea Application:**
- Docker image: `gitea/gitea:latest`
- Service name: `gitea`
- Why this image?  
  - Official Gitea image with built-in SSH and Web UI, well-documented, easy to configure via environment variables.

## 2. Environment Variables

**PostgreSQL requires:**
- `POSTGRES_USER` – database username
- `POSTGRES_PASSWORD` – database user password
- `POSTGRES_DB` – database name to create
- These variables let the official `postgres` image create the user and database at startup.

**Gitea requires:**
- `GITEA__database__DB_TYPE` – database type (`postgres`)
- `GITEA__database__HOST` – database host and port, e.g., `db:5432`
- `GITEA__database__NAME` – database name (must match `POSTGRES_DB`)
- `GITEA__database__USER` – database username (must match `POSTGRES_USER`)
- `GITEA__database__PASSWD` – database password (must match `POSTGRES_PASSWORD`)
- `GITEA__server__ROOT_URL` – site root URL, e.g., `http://localhost:3000/`
- `GITEA__server__SSH_PORT` – SSH mapped port; using `2222`
- `USER_UID` / `USER_GID` – run Gitea as a non-root user

**How do you ensure passwords match?**  
- Define the password once in `.env.example` (`POSTGRES_PASSWORD` / `GITEA_DB_PASSWORD`),  
  then reference the same variable in `docker-compose.yml` so PostgreSQL and Gitea share the same credentials.

**Critical question: What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD?**  
- PostgreSQL creates the database user with `POSTGRES_PASSWORD`.
- Gitea tries to connect with `GITEA_DB_PASSWORD` at startup.
- If they differ, Gitea cannot connect to PostgreSQL, will fail or retry repeatedly, and the Web UI will be unusable.

## 3. Volumes

**PostgreSQL volume:**
- Volume name: `postgres_data`
- Container path: `/var/lib/postgresql/data`
- What is stored here?  
  - All PostgreSQL database files, metadata, transaction logs, etc.

**Gitea volume:**
- Volume name: `gitea_data`
- Container path: `/data`
- What is stored here?  
  - Gitea repository data, user info, configuration, issues, and other persistent data.

**Question: What happens to data if we don't use volumes?**  
- Data is stored in the container’s writable layer.
- When we run `docker compose down -v` or delete the container, the data is deleted too,  
  so repositories and user info are lost, failing the persistence requirement.

## 4. Networking

**How Gitea reaches PostgreSQL:**
- Database hostname in Gitea config: `db:5432`
- Why not use "localhost"?  
  - Inside the Gitea container, `localhost` refers to itself, not the database container.
- Why not use IP address?  
  - Container IPs can change; hard-coding an IP is unreliable. Using the service name `db` lets Docker DNS resolve it automatically.

**Network name:** `gitea-net`

## 5. Startup Order

**Which service starts first?**  
- Start PostgreSQL (`db`) first, then Gitea (`gitea`),  
  because Gitea depends on the database connection to initialize and run.

**How to ensure database is ready before Gitea starts?**
- Add a `healthcheck` to `db` (using `pg_isready`).
- Use `depends_on` in `gitea` with `condition: service_healthy`.

**What happens if Gitea starts before PostgreSQL is ready?**  
- Gitea will retry database connections multiple times.
- If it keeps failing, Gitea will crash or log errors and the Web UI will be unreachable.
- Even if PostgreSQL later becomes ready, Gitea may need to be restarted.

## 6. Port Mappings

**Gitea Web UI:**
- Container port: `3000`
- Host port: `3000`

**Gitea SSH:**
- Container port: `22`
- Host port: `2222`
- Why can't we use port 22 on host?  
  - Host port 22 is usually used by the system SSH service for remote login.  
    Mapping the container to 22 would conflict, so we use `2222`.

**PostgreSQL:**
- Container port: `5432`
- Host port: not exposed  
- Should it be exposed? Why/why not?  
  - No need to expose it to the host; only the Gitea container needs it over the Docker network.  
    Not exposing reduces the attack surface and improves security.
