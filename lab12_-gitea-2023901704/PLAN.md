# Architecture Plan - Gitea Deployment
**Student:** Jim
**Student ID:** 2023901704

## 1. Services Needed

**PostgreSQL Database:**
- Docker image: postgres:15-alpine
- Service name: db
- Why this image?
  The Alpine version is lightweight and secure, ideal for production-like environments. Version 15 is stable and compatible with Gitea.

**Gitea Application:**
- Docker image: gitea/gitea:latest
- Service name: gitea
- Why this image?
  This is the official image maintained by the Gitea community, ensuring we have the latest security patches and features.

## 2. Environment Variables

**PostgreSQL requires:**
- POSTGRES_USER: Sets the superuser name for the database.
- POSTGRES_PASSWORD: Sets the superuser password.
- POSTGRES_DB: Creates a specific database for Gitea upon initialization.

**Gitea requires:**
- GITEA__database__DB_TYPE: Specifies we are using postgres.
- GITEA__database__HOST: The hostname of the database service (db:5432).
- GITEA__database__NAME: Must match POSTGRES_DB.
- GITEA__database__USER: Must match POSTGRES_USER.
- GITEA__database__PASSWD: Must match POSTGRES_PASSWORD.

**Critical question:** What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD?
Gitea will fail to authenticate with the database during startup. The container may start, but the application logs will show connection errors (FATAL: password authentication failed), and the web UI setup wizard will report a database connection error.

## 3. Volumes

**PostgreSQL volume:**
- Volume name: postgres_data
- Container path: /var/lib/postgresql/data
- What is stored here?
  The actual database files, tables, and schemas. This ensures user data survives container restarts or deletions.

**Gitea volume:**
- Volume name: gitea_data
- Container path: /data
- What is stored here?
  Git repositories, SSH keys, configuration files (app.ini), and uploaded attachments.

**Question:** What happens to data if we don't use volumes?
All data (users, repos, configurations) would be lost effectively immediately when the container is stopped or removed. The system would reset to a fresh install state on every restart.

## 4. Networking

**How Gitea reaches PostgreSQL:**
- Database hostname in Gitea config: db
- Why not use "localhost"?
  "Localhost" inside the Gitea container refers to the Gitea container itself, not the PostgreSQL container or the host machine.
- Why not use IP address?
  Docker IP addresses are dynamic and can change on restart. Docker Compose provides internal DNS resolution using service names (like 'db').

**Network name:** gitea-network

## 5. Startup Order

**Which service starts first?**
The Database (PostgreSQL) must start first.

**How to ensure database is ready before Gitea starts?**
- Mechanism: We will use Docker Compose `healthcheck` on the database service and `depends_on` with `condition: service_healthy` on the Gitea service.
- Command: `pg_isready -U ${POSTGRES_USER} -d ${POSTGRES_DB}`

**What happens if Gitea starts before PostgreSQL is ready?**
Gitea tries to connect to the database immediately. If the DB isn't ready, Gitea will crash or enter a restart loop until the connection succeeds.

## 6. Port Mappings

**Gitea Web UI:**
- Container port: 3000
- Host port: 3000

**Gitea SSH:**
- Container port: 22
- Host port: 2222
- Why can't we use port 22 on host?
  Port 22 is reserved for the host system's SSH daemon (sshd), which allows us to connect to the VM/Server. Two services cannot bind to the same TCP port on the same interface.

**PostgreSQL:**
- Container port: 5432
- Host port: Not exposed (Internal only)
- Why/why not?
  It should not be exposed to the host for security reasons. Only the Gitea container needs to access the database, and it does so via the internal Docker network.
