# Architecture Plan - Gitea Deployment

**Student:** [Rock]
**Student ID:** [2023905330]

## 1. Services Needed

**PostgreSQL Database:**

- Docker image: `postgres:15-alpine`
- Service name: `db`
- Why this image?
  - Explicitly required by the assignment instructions.
  - Alpine version is lightweight and efficient for containers.

**Gitea Application:**

- Docker image: `gitea/gitea:latest`
- Service name: `gitea`
- Why this image?
  - Official image provided by the Gitea community.
  - Contains all necessary components (Git, Web server) pre-configured.

## 2. Environment Variables

**PostgreSQL requires:**

- `POSTGRES_USER`: The username for the database admin.
- `POSTGRES_PASSWORD`: The password for the database user.
- `POSTGRES_DB`: The name of the database to create (e.g., gitea).

**Gitea requires:**

- `GITEA__database__DB_TYPE`: Must be set to `postgres`.
- `GITEA__database__HOST`: The hostname and port of the database (`db:5432`).
- `GITEA__database__NAME`: Must match `POSTGRES_DB`.
- `GITEA__database__USER`: Must match `POSTGRES_USER`.
- `GITEA__database__PASSWD`: Must match `POSTGRES_PASSWORD`.

**Critical question:** What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD?
- Gitea will fail to connect to the database on startup, and the service will crash or show a connection error log.

## 3. Volumes

**PostgreSQL volume:**

- Volume name: `postgres_data`
- Container path: `/var/lib/postgresql/data`
- What is stored here?
  - Actual database files and tables. This ensures data persists even if the container is deleted.

**Gitea volume:**

- Volume name: `gitea_data`
- Container path: `/data`
- What is stored here?
  - Git repositories, SSH keys, configuration files (`app.ini`), and user uploaded data (avatars, attachments).

**Question:** What happens to data if we don't use volumes?
- All data (repos, user accounts, database records) will be lost instantly when the containers are stopped or removed.

## 4. Networking

**How Gitea reaches PostgreSQL:**

- Database hostname in Gitea config: `db`
- Why not use "localhost"?
  - "localhost" inside the Gitea container refers to the Gitea container itself, not the database container.
- Why not use IP address?
  - Container IP addresses are dynamic and can change on restart. Docker's internal DNS allows us to simply use the service name (`db`).

**Network name:** `gitea-net`

## 5. Startup Order

**Which service starts first?**
- `db` (PostgreSQL) must start first.
- **Reason:** Gitea needs to connect to the database immediately upon initialization.

**How to ensure database is ready before Gitea starts?**

- Mechanism: Docker Compose `depends_on` with `condition: service_healthy`.
- Command to check: `pg_isready -U ${POSTGRES_USER} -d ${POSTGRES_DB}` inside the database container healthcheck.

**What happens if Gitea starts before PostgreSQL is ready?**
- Gitea will attempt to connect, fail, and potentially crash or enter a restart loop until the database is available.

## 6. Port Mappings

**Gitea Web UI:**

- Container port: `3000`
- Host port: `3000`

**Gitea SSH:**

- Container port: `22`
- Host port: `2222`
- Why can't we use port 22 on host?
  - Port 22 on the host (Ubuntu VM) is already occupied by the system's SSH service (used for me to connect to the VM).

**PostgreSQL:**

- Container port: `5432`
- Host port: Not exposed (Internal only).
- **Reason:** For security, the database should only be accessible by Gitea within the internal Docker network, not from the outside world.