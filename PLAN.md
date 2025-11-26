# Architecture Plan - Gitea Deployment

**Student:** Victor 
**Student ID:** 2023905933

## 1. Services Needed

**PostgreSQL Database:**

- Docker image: postgres:15-alpine
- Service name: db
- Why this image?  It provides a stable version 15 of PostgreSQL while using a minimal Alpine Linux base, resulting in a smaller image size and faster downloads.

**Gitea Application:**

- Docker image: gitea/gitea:latest
- Service name: gitea
- Why this image? It is the official Gitea Docker image, optimized for containerization and provides necessary configurations (like environment variable integration).

## 2. Environment Variables

**PostgreSQL requires:**

- POSTGRES_USER: Sets the database user/role for Gitea to connect with.

- POSTGRES_PASSWORD: Sets the password for the database user.

- POSTGRES_DB: Sets the initial database name Gitea will use.

**Gitea requires:**

- GITEA__database__TYPE: Set to postgres. Specifies the database driver.

- GITEA__database__HOST: Set to db:5432. Uses the service name and port for internal resolution.

- GITEA__database__USER: Must match POSTGRES_USER.

- GITEA__database__PASSWD: Must match POSTGRES_PASSWORD.

- GITEA__database__NAME: Must match POSTGRES_DB.

- GITEA__server__ROOT_URL: Set to http://localhost:3000/. Defines the URL Gitea uses for link generation.

- GITEA__server__SSH_PORT: Set to 2222. Configures Gitea to generate correct SSH clone URLs for the exposed host port.

How do you ensure passwords match?
By defining shared variables (e.g., DB_USER, DB_PASSWORD) in the .env file and referencing them in both the db service's POSTGRES_ variables and the gitea service's GITEA__database__ variables in docker-compose.yml.

Critical question: What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD?
The Gitea container will fail to authenticate with the PostgreSQL database. The Gitea logs will show a connection error like "FATAL: password authentication failed for user..." and the container will crash or restart in a loop.

## 3. Volumes

**PostgreSQL volume:**

- Volume name: postgres-data
- Container path: /var/lib/postgresql/data
- What is stored here? The entire state of the PostgreSQL database, including table data, schemas, and user metadata.

**Gitea volume:**

- Volume name: gitea-data
- Container path: /data
- What is stored here? Gitea's configuration file (app.ini), logs, and most critically, all Git repositories (/data/git/repositories).

**Question:** What happens to data if we don't use volumes? 
All data (repositories, user accounts, commit history) would be stored inside the container's writable layer. When the container is removed (docker compose down -v), all persistent data will be lost.

## 4. Networking

**How Gitea reaches PostgreSQL:**

- Database hostname in Gitea config: db

- Why not use "localhost"? localhost refers to the Gitea container itself. The PostgreSQL container is a separate entity on the custom Docker network.

- Why not use IP address?  IP addresses are dynamically assigned by Docker on container creation/restart and may change, breaking the configuration. The service name (db) acts as a stable internal DNS entry.

**Network name:** gitea_net

## 5. Startup Order

**Which service starts first?** The db (PostgreSQL) service must start first. Gitea is useless until it can connect to and query its persistence layer.

**How to ensure database is ready before Gitea starts?**
- Use Docker Compose depends_on with condition: service_healthy in Gitea service.

- Using the pg_isready command to configure PostgreSQL healthcheck .

- pg_isready -U $POSTGRES_USER -d $POSTGRES_DB(Checks if PostgreSQL is accepting connections).

- Docker Compose will wait until PostgreSQL healthcheck passes before starting Gitea.

**What command checks if PostgreSQL is ready?**
- pg_isready -U $POSTGRES_USER -d $POSTGRES_DB (Checks if PostgreSQL is accepting connections).

**What happens if Gitea starts before PostgreSQL is ready?** 
Gitea will repeatedly fail the database connection check on startup and enter a crash/restart loop, consuming resources and failing to serve the application until the PostgreSQL service finally becomes available and healthy.

## 6. Port Mappings

**Gitea Web UI:**

- Container port: 3000
- Host port: 3000

**Gitea SSH:**

- Container port: 22
- Host port: 2222
- Why can't we use port 22 on host? Port 22 on the host (VM) is typically reserved for the Host/VM's system SSH daemon, which is used for remote administration (like connecting to the VM). Mapping Gitea's SSH to 2222 avoids conflict.

**PostgreSQL:**

- Container port: 5432
- Host port: none(should not be exposed)
- Should it be exposed? Why/why not?No. It should not be exposed to the host because the database is only needed internally by the Gitea container. Not exposing it enhances security.

---

**This plan shows you understand the architecture before writing code!**