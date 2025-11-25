
# Gitea Project Deployment Plan

## 1. Services Required
* **db:** PostgreSQL database service (using `postgres:15-alpine` or similar).
* **gitea:** Gitea application service (using the official `gitea/gitea` image).

## 2. Environment Variables
* **For PostgreSQL (DB_):**
    * `DB_USER=gitea`
    * `DB_PASSWD=secret_db_password`
    * `DB_NAME=gitea`
* **For Gitea (GITEA_):**
    * `GITEA_DB_TYPE=postgres`
    * `GITEA_DB_HOST=db:5432` (Uses the service name 'db' for internal communication)
    * `GITEA_DB_NAME`, `GITEA_DB_USER`, `GITEA_DB_PASSWD` (Should match the `DB_` variables)
    * `GITEA_ROOT_URL=http://localhost:3000/`
    * `SSH_PORT=2222` (This is the host port)

## 3. Volumes (Persistent Data)
* **postgres-data:** For PostgreSQL database data, mapped to `/var/lib/postgresql/data`.
* **gitea-data:** For Gitea repositories, configuration, and index, mapped to `/var/lib/gitea`.

## 4. Port Mapping
* **Gitea Web UI:** `3000:3000`
* **Gitea SSH:** `2222:22` (Host port 2222 mapped to container port 22, to avoid conflict with host SSH)

## 5. Startup Order (Dependency)
* Gitea **must** wait for the `db` service to be fully started and confirmed available via a **healthcheck** before starting. This is achieved by using `depends_on: condition: service_healthy` in the `gitea` service definition.

