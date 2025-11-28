# Architecture Plan - Gitea Deployment

**Student:** [Verena]  
**Student ID:** [2023905495]

## 1. Required Services

**PostgreSQL Database:**
- Docker Image: `postgres:15-alpine`
- Service Name: `db`
- Rationale: Lightweight, officially maintained, suitable for containerized deployment.

**Gitea Application:**
- Docker Image: `gitea/gitea:latest`
- Service Name: `gitea`
- Rationale: Official image, continuously updated, with built-in Git service.

## 2. Environment Variables

**For PostgreSQL:**
- `POSTGRES_USER`: Database username (e.g., `gitea`)
- `POSTGRES_PASSWORD`: Database password
- `POSTGRES_DB`: Database name (e.g., `giteadb`)

**For Gitea:**
- `GITEA__database__DB_TYPE`: `postgres`
- `GITEA__database__HOST`: `db:5432`
- `GITEA__database__NAME`: Matches `POSTGRES_DB`
- `GITEA__database__USER`: Matches `POSTGRES_USER`
- `GITEA__database__PASSWD`: Matches `POSTGRES_PASSWORD`
- `GITEA__server__ROOT_URL`: `http://localhost:3000/`
- `GITEA__server__SSH_PORT`: `2222`

**Key Issue:**
If `POSTGRES_PASSWORD` does not match `GITEA__database__PASSWD`, Gitea will fail to connect to the database, resulting in startup failure.

## 3. Volumes

**PostgreSQL Volume:**
- Volume Name: `postgres-data`
- Container Path: `/var/lib/postgresql/data`
- Stored Content: Database tables, user data, etc.

**Gitea Volume:**
- Volume Name: `gitea-data`
- Container Path: `/data`
- Stored Content: Code repositories, configuration files, SSH keys, etc.

**Issue:**
If volumes are not used, all data will be lost when the container is deleted.

## 4. Network Configuration

**How Gitea Connects to PostgreSQL:**
- Database Hostname: `db` (service name acts as a DNS alias)
- Why not `localhost`: `localhost` refers to the container itself, not the database service.
- Why not an IP address: IP addresses can change when containers restart; service names are more stable.

**Network Name:** `gitea-network`

## 5. Startup Order

**Service to Start First:**
`db` (The database must be ready to accept connections first.)

**Methods to Ensure Database Readiness:**
- Use a `healthcheck` to monitor the `pg_isready` command.
- Set `condition: service_healthy` in `depends_on`.

**Issue:**
If Gitea starts first, it will crash or retry repeatedly due to failed database connections.

## 6. Port Mapping

**Gitea Web UI:**
- Container Port: `3000`
- Host Port: `3000`

**Gitea SSH:**
- Container Port: `22`
- Host Port: `2222`
- Why not use host port `22`: The system's SSH service already occupies this port.

**PostgreSQL:**
- Container Port: `5432`
- Host Port: Not exposed (Only accessible via the internal network for better security.)
