# File: PLAN.md
# Architecture Plan - Gitea Deployment

**Student:** lucas
**Student ID:** 2023901562

## 1. Services Needed

**PostgreSQL Database:**
- Docker image: [postgres:15-alpine]
- Service name: [db]
- Why this image? [It is a lightweight and stable version, suitable for production-level database service.]

**Gitea Application:**
- Docker image: [gitea/gitea:latest]
- Service name: [gitea]
- Why this image? [The official Gitea image provides all necessary runtime components and is easy to deploy.]

## 2. Environment Variables

**PostgreSQL requires:**
- [POSTGRES_USER] - Username for the database superuser.
- [POSTGRES_PASSWORD] - Password for the database superuser.
- [POSTGRES_DB] - The name of the database Gitea will connect to.

**Gitea requires:**
- [GITEA__database__DB_TYPE] - Specifies the database type as postgres.
- [GITEA__database__HOST] - The database service address (db:5432).
- [GITEA__database__PASSWD] - The password for the database connection.

**Critical question:** What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD?
- [Gitea will fail to connect to PostgreSQL due to authentication failure, leading to the container repeatedly restarting (CrashLoopBackOff).]

## 3. Volumes

**PostgreSQL volume:**
- Volume name: [postgres_data]
- Container path: [/var/lib/postgresql/data]
- What is stored here? [All database files and metadata for the PostgreSQL instance.]

**Gitea volume:**
- Volume name: [gitea_data]
- Container path: [/var/lib/gitea]
- What is stored here? [Gitea's configuration, logs, SSH keys, and all Git repository data.]

**Question:** What happens to data if we don't use volumes?
- [All data, including Git repositories and user data, will be permanently lost when the containers are stopped or removed.]

## 4. Networking

**How Gitea reaches PostgreSQL:**
- Database hostname in Gitea config: [db]
- Why not use "localhost"? [In a Docker Compose network, localhost refers to the Gitea container itself, not the 'db' container.]
- Why not use IP address? [Docker dynamically assigns IP addresses. Using the service name (db) is a more robust and self-discovering method.]

**Network name:** [gitea_net]

## 5. Startup Order


**Which service starts first?** [db (PostgreSQL)] **Explain why** [The database must be fully started and ready to accept connections before Gitea can initialize its database schema.]

**How to ensure database is ready before Gitea starts?**
- [Define a `healthcheck` in the 'db' service (using `pg_isready`), and use the `depends_on: service_healthy` condition on the 'gitea' service to wait for the database to be healthy.]

**What happens if Gitea starts before PostgreSQL is ready?**
- [Gitea will attempt to connect immediately and fail, causing the process to exit and re-enter a restart loop until the connection succeeds.]

## 6. Port Mappings

**Gitea Web UI:**
- Container port: [3000]
- Host port: [3000]

**Gitea SSH:**
- Container port: [22]
- Host port: [2222]
- Why can't we use port 22 on host? [Host port 22 is typically reserved for the system's SSH service, which would cause a port conflict.]

**PostgreSQL:**
- Container port: [5432]
- Host port: [(none)]
- Should it be exposed? Why/why not? [It should NOT be exposed. PostgreSQL is only accessed by Gitea internally; not exposing it reduces the attack surface and improves security.]
