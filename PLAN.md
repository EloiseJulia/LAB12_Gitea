# 🎯Architecture Plan - Gitea Deployment

**Student:** Peggy  
**Student ID:** 2023903694

## 📋 1. Services Needed

**PostgreSQL Database:**
- Docker image: postgres:15-alpine
- Service name: db
- Why this image?<br>  Official PostgreSQL image, lightweight Alpine version

**Gitea Application:**
- Docker image: gitea/gitea:latest
- Service name: gitea
- Why this image? <br> Official Gitea image, regularly updated

## 🗂️ 2. Environment Variables

**PostgreSQL requires:**
- POSTGRES_USER - database username
- POSTGRES_PASSWORD - database password  
- POSTGRES_DB - database name

**Gitea requires:**
- USER_UID=1000 - run as non-root user for security
- USER_GID=1000 - run as non-root group
- GITEA__database__DB_TYPE=postgres - database type
- GITEA__database__HOST=db:5432 - database host and port
- GITEA__database__NAME=gitea - database name (must match POSTGRES_DB)
- GITEA__database__USER=gitea - database user (must match POSTGRES_USER)
- GITEA__database__PASSWD=secure_password - database password (must match POSTGRES_PASSWORD)
- GITEA__server__ROOT_URL=http://localhost:3000/ - web interface URL
- GITEA__server__SSH_PORT=22 - SSH port inside container

**Critical question:** What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD?
- Gitea cannot connect to database, startup fails

## 🚀 3. Volumes

**PostgreSQL volume:**
- Volume name: postgres-data
- Container path: /var/lib/postgresql/data
- What is stored here? <br> Database files and metadata

**Gitea volume:**
- Volume name: gitea-data  
- Container path: /data
- What is stored here? <br> Gitea configuration, repositories, user data

**Question:** What happens to data if we don't use volumes?
- Data is stored in container's writable layer and lost when container is removed

## 📚  4. Networking

**How Gitea reaches PostgreSQL:**
- Database hostname in Gitea config: db (Docker service name)
- Why not use "localhost"? <br> Each container has its own localhost
- Why not use IP address? <br> IP addresses change when containers restart

**Network name:** gitea-network

## 💡 5. Startup Order

**Which service starts first?** PostgreSQL should start first

**How to ensure database is ready before Gitea starts?**
- Use depends_on with healthcheck condition
- PostgreSQL healthcheck with pg_isready command

**What happens if Gitea starts before PostgreSQL is ready?**
- Gitea fails to connect to database and may crash

## 🧪 6. Port Mappings

**Gitea Web UI:**
- Container port: 3000
- Host port: 3000

**Gitea SSH:**
- Container port: 22
- Host port: 2222
- Why can't we use port 22 on host? <br> Host port 22 is used by system SSH

**PostgreSQL:**
- Container port: 5432
- Host port: Not exposed (internal only for security)

---
