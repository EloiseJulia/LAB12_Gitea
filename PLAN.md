# Architecture Plan - Gitea Deployment

**Student:** [Your Name]  
**Student ID:** [Your ID]

## 1. Services Needed

**PostgreSQL Database:**

- Docker image: postgres:15-alpine
- Service name: db
- Why this image? Lightweight, stable, official PostgreSQL image suitable for production.

**Gitea Application:**

- Docker image: gitea/gitea:latest
- Service name: gitea
- Why this image? Official Gitea Docker image recommended in documentation.

## 2. Environment Variables

**PostgreSQL requires:**

- POSTGRES_USER — database username  
- POSTGRES_PASSWORD — database password  
- POSTGRES_DB — database name  

**Gitea requires:**

- GITEA__database__DB_TYPE — must be postgres  
- GITEA__database__HOST — hostname of PostgreSQL service (db:5432)  
- GITEA__database__NAME — must match POSTGRES_DB  
- GITEA__database__USER — must match POSTGRES_USER  
- GITEA__database__PASSWD — must match POSTGRES_PASSWORD  
- GITEA__server__ROOT_URL — http://localhost:3000/  
- GITEA__server__SSH_PORT — 2222

**Critical question:**  
If POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD → Gitea cannot connect to the database and will fail to start.

## 3. Volumes

**PostgreSQL volume:**

- Volume name: postgres-data  
- Container path: /var/lib/postgresql/data  
- What is stored here? All PostgreSQL database files.

**Gitea volume:**

- Volume name: gitea-data  
- Container path: /data  
- What is stored here? Repositories, configurations, SSH keys, user data.

**Question:**  
What happens if we don't use volumes?  
→ All data will be lost every time containers are removed.

## 4. Networking

**How Gitea reaches PostgreSQL:**

- Database hostname in Gitea config: db  
- Why not use "localhost"?  
  Because "localhost" refers to inside the Gitea container itself, not the PostgreSQL container.  
- Why not use IP address?  
  IP may change; Docker DNS provides stable service names.

**Network name:** gitea-net

## 5. Startup Order

**Which service starts first?**  
PostgreSQL must start first because Gitea depends on the database.

**How to ensure database is ready before Gitea starts?**  

- Use a PostgreSQL healthcheck (`pg_isready`)  
- Use `depends_on: condition: service_healthy`

**What happens if Gitea starts before PostgreSQL is ready?**  
→ Gitea will fail to initialize and exit with connection errors.

## 6. Port Mappings

**Gitea Web UI:**

- Container port: 3000  
- Host port: 3000  

**Gitea SSH:**

- Container port: 22  
- Host port: 2222  
- Why can't we use port 22 on host?  
  Because host port 22 is already used by the system SSH service.

**PostgreSQL:**

- Container port: 5432  
- Host port: (not exposed)  
  PostgreSQL is only needed internally and must not be exposed for security reasons.
