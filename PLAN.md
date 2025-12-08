# Architecture Plan - Gitea Deployment

**Student:** Ray  
**Student ID:** 2023900901

## 1. Services Needed

**PostgreSQL Database:**

- Docker image: `postgres:15-alpine`
- Service name: `db`
- Why this image? Official, lightweight, and production-ready PostgreSQL image with reduced attack surface due to Alpine base.

**Gitea Application:**

- Docker image: `gitea/gitea:latest`
- Service name: `gitea`
- Why this image? Official Gitea image from Docker Hub; includes built-in SSH server and supports environment-based configuration.

## 2. Environment Variables

**PostgreSQL requires:**

- `POSTGRES_USER` – sets the database username  
- `POSTGRES_PASSWORD` – sets the password for the user  
- `POSTGRES_DB` – name of the database to create on initialization  

**Gitea requires:**

- `GITEA__database__DB_TYPE=postgres` – specifies database type  
- `GITEA__database__HOST=db:5432` – hostname and port of PostgreSQL service  
- `GITEA__database__NAME` – must match `POSTGRES_DB`  
- `GITEA__database__USER` – must match `POSTGRES_USER`  
- `GITEA__database__PASSWD` – must match `POSTGRES_PASSWORD`  
- `GITEA__server__ROOT_URL=http://localhost:3000/` – public URL for web UI  
- `GITEA__server__SSH_PORT=2222` – SSH port shown in clone URLs  

**Critical question:** What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD?  
Gitea fails to connect to the database during startup and logs a connection/authentication error; the service may crash or hang.

## 3. Volumes

**PostgreSQL volume:**

- Volume name: `postgres_data`
- Container path: `/var/lib/postgresql/data`
- What is stored here? All database files, including tables, users, and Gitea metadata.

**Gitea volume:**

- Volume name: `gitea_data`
- Container path: `/data`
- What is stored here? Git repositories, SSH keys, configuration (`app.ini`), and logs.

**Question:** What happens to data if we don't use volumes?  
All data is lost when containers are removed or recreated, including repositories, users, and settings.

## 4. Networking

**How Gitea reaches PostgreSQL:**

- Database hostname in Gitea config: `db`
- Why not use "localhost"? Because "localhost" refers to the Gitea container itself, not the PostgreSQL container.
- Why not use IP address? Container IPs are ephemeral and change on restart; service names are stable in Docker Compose networks.

**Network name:** `gitea-net`

## 5. Startup Order

**Which service starts first?** PostgreSQL must start first because Gitea depends on it for authentication and metadata.  

**How to ensure database is ready before Gitea starts?**

- Use a `healthcheck` on the `db` service
- Use `depends_on` with `condition: service_healthy` in the `gitea` service  

- What command checks if PostgreSQL is ready? `pg_isready -U <user> -d <database>`

**What happens if Gitea starts before PostgreSQL is ready?** Gitea attempts to connect to a non-ready database, fails, and may exit or log repeated connection errors.

## 6. Port Mappings

**Gitea Web UI:**

- Container port: `3000`
- Host port: `3000`

**Gitea SSH:**

- Container port: `22`
- Host port: `2222`
- Why can't we use port 22 on host? Because port 22 is typically used by the host’s system SSH daemon for remote shell access; using it would cause a port conflict.

**PostgreSQL:**

- Container port: `5432`
- Host port: Should **not** be exposed. It only needs to be accessible internally to Gitea via the Docker network for security and simplicity.


