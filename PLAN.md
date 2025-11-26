# Architecture Plan - Gitea Deployment

**Student:** Wade

**Student ID:** 2023903989

## 1. Services Needed

**PostgreSQL Database:**

- Docker image: `postgres:15-alpine`
- Service name: `db`
- Why this image?
  - Using the `15-alpine` version ensures a lightweight container footprint (based on Alpine Linux) while providing a stable and modern version of PostgreSQL required by Gitea.

**Gitea Application:**

- Docker image: `gitea/gitea:latest`
- Service name: `gitea`
- Why this image?
  - This is the official image maintained by the Gitea community, ensuring we have the latest security patches and features. It is pre-configured to run the Gitea binary efficiently.

## 2. Environment Variables

**PostgreSQL requires:**

- `POSTGRES_USER`: Sets the superuser name.
- `POSTGRES_PASSWORD`: Sets the superuser password.
- `POSTGRES_DB`: Creates a default database for Gitea upon startup.

**Gitea requires:**

- `USER_UID` / `USER_GID`: Ensures the container process runs with the correct user permissions (1000:1000).
- `GITEA__database__DB_TYPE`: Specifies we are using Postgres.
- `GITEA__database__HOST`: The internal DNS name of the database service (`db:5432`).
- `GITEA__database__USER`: Must match `POSTGRES_USER`.
- `GITEA__database__PASSWD`: Must match `POSTGRES_PASSWORD`.
- `GITEA__database__NAME`: Must match `POSTGRES_DB`.
- `GITEA__server__SSH_PORT`: Tells Gitea to advertise port 2222 in clone URLs.

Critical question: What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD?

Answer: Gitea will fail to authenticate with the database. The application will crash or enter a boot loop, logging "Access denied" or authentication errors, and the web UI will not be accessible.

## 3. Volumes

**PostgreSQL volume:**

- Volume name: `postgres-data`
- Container path: `/var/lib/postgresql/data`
- What is stored here? Persistent storage for the raw database files (tables, indexes, user data).

**Gitea volume:**

- Volume name: `gitea-data`
- Container path: `/data`
- What is stored here? Git repositories (`.git` objects), Gitea configuration (`app.ini`), avatars, attachments, and SQLite DB (if we were using it).

Question: What happens to data if we don't use volumes?

Answer: All data (user accounts, created repositories, database records) would be stored inside the container's writable layer. If the container is stopped and removed (e.g., during an update or restart), all data would be permanently lost.

## 4. Networking

**How Gitea reaches PostgreSQL:**

- Database hostname in Gitea config: `db`
- **Why not use "localhost"?** - Because "localhost" inside the Gitea container refers to the Gitea container itself, not the Database container. They are separate environments.
- **Why not use IP address?** - Docker assigns IP addresses dynamically. If the containers restart, the IP might change, breaking the configuration. The service name `db` is resolved by Docker's internal DNS and is stable.

**Network name:** `gitea-net`

## 5. Startup Order

**Which service starts first?** The Database (`db`) must start first because Gitea needs to connect to it immediately upon initialization to check for tables and configuration.

**How to ensure database is ready before Gitea starts?**

- **Mechanism:** We use Docker Compose's `healthcheck` on the database and `depends_on` condition in the Gitea service.
- **Command:** `pg_isready -U ${POSTGRES_USER} -d ${POSTGRES_DB}`.

What happens if Gitea starts before PostgreSQL is ready?

Answer: Gitea tries to open a connection. If the DB port isn't open or the DB process isn't ready to accept connections, Gitea will panic/error out. Without a healthcheck, it might crash once; with restart: always, it will keep restarting until the DB is finally ready.

## 6. Port Mappings

**Gitea Web UI:**

- Container port: `3000`
- Host port: `3000`

**Gitea SSH:**

- Container port: `22`
- Host port: `2222`
- **Why can't we use port 22 on host?** - Port 22 on the host machine is already occupied by the system's SSH daemon (used for us to connect to the VM/Server). Docker cannot bind to a port that is already in use.

**PostgreSQL:**

- Container port: `5432`
- Host port: Not exposed.
- **Reason:** For security, the database should only be accessible by the Gitea application within the internal Docker network. It does not need to be exposed to the outside world.