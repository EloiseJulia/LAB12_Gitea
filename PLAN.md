# Architecture Plan - Gitea Deployment

**Student:** Link  
**Student ID:** 2023902039

## 1. Services Needed

**PostgreSQL Database:**

- Docker image: postgres:15-alpine
- Service name: lab12-postgres
- Why this image?
- Answer: The alpine version is smaller, lightweight, and more secure (smaller attack surface). Version 15 is stable, avoiding compatibility issues that might arise from using latest

**Gitea Application:**

- Docker image: gitea/gitea:latest
- Service name: lab12-gitea
- Why this image? 
- Answer: This is the official image containing all dependencies to run Gitea.

## 2. Environment Variables

**PostgreSQL requires:**

- POSTGRES_USER: appuser
- POSTGRES_PASSWORD: apppass
- POSTGRES_DB: appdb

**Gitea requires:**

- USER_UID=1000
- USER_GID=1000
- GITEA__database__DB_TYPE=postgres
- GITEA__database__HOST=db:5432
- GITEA__database__NAME=gitea
- GITEA__database__USER=gitea
- GITEA__database__PASSWD=gitea
- How do you ensure passwords match?
- Answer: Hardcode the same string in docker-compose.yml, or use a .env file to define a variable (e.g., DB_PASS) and reference it in both services.

**Critical question:** What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD?
- Answer: Authentication Failed. Gitea cannot connect to the database, and the container will throw an error and exit/crash.

## 3. Volumes

**PostgreSQL volume:**

- Volume name: postgres-data
- Container path: /var/lib/postgresql/data
- What is stored here? 
- Answer: It stores the actual database files, tables, user data, and schemas.

**Gitea volume:**

- Volume name: gitea-data
- Container path: /data
- What is stored here?
- Answer: It stores the Git repositories, user uploads (avatars), SSH keys, and the Gitea configuration files (sqlite db)

**Question:** What happens to data if we don't use volumes?
- Answer: Data is lost when the container is removed.

## 4. Networking

**How Gitea reaches PostgreSQL:**

- Database hostname in Gitea config: lab12-postgres
- Why not use "localhost"?
-Answer: Because inside the container, localhost refers to the Gitea container itself, not the database container.
- Why not use IP address?
- Answer: IP addresses are dynamic and may change on restart. Using the service name allows Docker to automatically resolve the correct IP.

**Network name:** lab12-network

## 5. Startup Order

**Which service starts first?** 
- Answer: PostgreSQL. Because Gitea needs to connect to the database for initialization upon startup; if the database isn't ready, Gitea will fail.

**How to ensure database is ready before Gitea starts?**

- [What mechanism will you use?]
- Answer: Use depends_on with condition: service_healthy.
- [What command checks if PostgreSQL is ready?]
- Answer: pg_isready -U appuser -d appdb

**What happens if Gitea starts before PostgreSQL is ready?** - Answer: Gitea will throw a "Connection Refused" error and crash. Although Docker will try to restart it, this makes the startup process unstable.

## 6. Port Mappings

**Gitea Web UI:**

- Container port: 3000
- Host port: 3000

**Gitea SSH:**

- Container port: 22
- Host port: 2222
- Why can't we use port 22 on host? 
- Answer: The host's port 22 is already occupied by the system's own SSH service, which would cause a port conflict.

**PostgreSQL:**

- Container port: 5432
- Host port: [Should it be exposed? Why/why not?]
- Answer: It should not be exposed. For security reasons, the database only needs to be accessed internally by Gitea and should not be exposed to the outside internet.
---

**This plan shows you understand the architecture before writing code!**