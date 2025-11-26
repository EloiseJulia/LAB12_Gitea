# Architecture Plan - Gitea Deployment

**Student:** katie
**Student ID:** 2023905318

## 1. Services Needed
We need two main services operating together:
- **Gitea Service**: The application server providing the Web UI and Git SSH access. Using the official `gitea/gitea:latest` image.
- **Database Service**: PostgreSQL database to store Gitea's metadata, users, and configurations. Using the lightweight `postgres:15-alpine` image.

## 2. Networking & Port Strategy
A custom bridge network (`gitea-net`) will be created to allow internal communication between Gitea and PostgreSQL.

**Port Mappings (Critical Part):**
- **Web UI**: Map host port `3000` to container port `3000`. Access via `http://localhost:3000`.
- **SSH Access**: Map host port `2222` to container port `22`. This avoids conflict with the host system's SSH daemon. Git clone URL will look like: `ssh://git@localhost:2222/user/repo.git`.
- **Database**: Port `5432` remains internal to the Docker network and is NOT exposed to the host, enhancing security. Gitea connects via the service hostname `db`.

## 3. Data Persistence (Volumes)
Two named volumes are required to ensure data survives container restarts:
- **`gitea-data`**: Mounted to `/data` inside the Gitea container. Stores Git repositories, LFS objects, and custom configurations.
- **`postgres-data`**: Mounted to `/var/lib/postgresql/data` inside the DB container. Stores the actual database files.

## 4. Startup Order & Dependencies
Gitea cannot function without the database.
- We will configure a `healthcheck` on the PostgreSQL service using `pg_isready`.
- The Gitea service will use `depends_on` with `condition: service_healthy` to ensure it waits until Postgres is fully operational before starting.
