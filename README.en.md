1. # Architecture Plan - Gitea Deployment

   **Student:** Vernon **Student ID:** 2023905494

   ## 1. Services Needed

   **PostgreSQL Database:**

   - Docker image: `postgres:15-alpine`
   - Service name: `db`
   - Why this image? Official PostgreSQL image with Alpine Linux for lightweight and secure deployment.

   **Gitea Application:**

   - Docker image: `gitea/gitea:latest`
   - Service name: `gitea`
   - Why this image? Official Gitea image that provides a self-hosted Git server with all necessary features.

   ## 2. Environment Variables

   **PostgreSQL requires:**

   - `POSTGRES_USER`: Database username for authentication
   - `POSTGRES_PASSWORD`: Secure password for database access
   - `POSTGRES_DB`: Database name that Gitea will use

   **Gitea requires:**

   - `GITEA__database__DB_TYPE`: Database type (postgres)
   - `GITEA__database__HOST`: Database connection string (db:5432)
   - `GITEA__database__NAME`: Database name (must match POSTGRES_DB)
   - `GITEA__database__USER`: Database user (must match POSTGRES_USER)
   - `GITEA__database__PASSWD`: Database password (must match POSTGRES_PASSWORD)
   - `GITEA__server__ROOT_URL`: Application root URL
   - `GITEA__server__SSH_PORT`: SSH port for Git operations

   **Critical question:** If POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD, Gitea cannot connect to the database and will fail to start.

   ## 3. Volumes

   **PostgreSQL volume:**

   - Volume name: `postgres-data`
   - Container path: `/var/lib/postgresql/data`
   - What is stored here? All database tables, indexes, and metadata.

   **Gitea volume:**

   - Volume name: `gitea-data`
   - Container path: `/data`
   - What is stored here? Git repositories, user data, and Gitea configuration files.

   **Question:** Without volumes, all data would be stored in the container's writable layer and would be lost when the container is removed.

   ## 4. Networking

   **How Gitea reaches PostgreSQL:**

   - Database hostname in Gitea config: `db` (Docker Compose service name)
   - Why not use "localhost"? Each container has its own network namespace, so localhost refers to the container itself.
   - Why not use IP address? IP addresses are dynamic and can change when containers restart.

   **Network name:** `gitea-network`

   ## 5. Startup Order

   **Which service starts first?** PostgreSQL database must start first because Gitea depends on it.

   **How to ensure database is ready before Gitea starts?**

   - Use healthcheck with `pg_isready` command to verify PostgreSQL is accepting connections
   - Use `depends_on` with `condition: service_healthy` in Gitea service
   - Healthcheck retries until database is responsive

   **What happens if Gitea starts before PostgreSQL is ready?** Gitea will fail to connect to the database, resulting in startup failure and potential restart loops.

   ## 6. Port Mappings

   **Gitea Web UI:**

   - Container port: `3000`
   - Host port: `3000`

   **Gitea SSH:**

   - Container port: `22`
   - Host port: `2222`
   - Why can't we use port 22 on host? Port 22 is already used by the system SSH daemon for server access.

   **PostgreSQL:**

   - Container port: `5432`
   - Host port: Not exposed (internal only for security)
