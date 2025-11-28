# Architecture Plan - Gitea Deployment

**Student:** Mercury
**Student ID:** 2023900906

## 1. Services Needed

**PostgreSQL Database:**

- Docker image: `postgres:15-alpine`
- Service name: `db`
- Why this image?
 The Alpine version is more lightweight 
PostgreSQL 15 is the stable version.
Supports the health check command pg_isready.

**Gitea Application:**

- Docker image: `gitea/gitea:latest`
- Service name: `gitea`
- Why this image? 
Officially maintained image  
Continuously updated with security patches  
Built-in with all necessary components

## 2. Environment Variables

**PostgreSQL requires:**

- 'POSTGRES_USER=gitea'  - Database username  

- 'POSTGRES_PASSWORD=secure_password_123'  - Database password (requires a strong password)  

- 'POSTGRES_DB=gitea'  -  Default database name

**Gitea requires:**
- 'GITEA__database__DB_TYPE=postgres'  - Database type specification  

- 'GITEA__database__HOST=db:5432'  - Database connection address (service name:port)  

- 'GITEA__database__NAME=gitea'  - Database name (must match POSTGRES_DB)  

- 'GITEA__database__USER=gitea'  - Database user (must match POSTGRES_USER)  

- 'GITEA__database__PASSWD=secure_password_123'   - Database password (must match POSTGRES_PASSWORD)  

- 'USER_UID=1000'   - Run as non-root user (security measure)  

- 'USER_GID=1000'  - Run as non-root group (security measure)

**Critical question:** What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD?
If the 'POSTGRES_PASSWORD' and 'GITEA__database__PASSWD' do not match, Gitea will be unable to connect to the database, causing the service to fail to start.

## 3. Volumes

**PostgreSQL volume:**

- Volume name: `postgres-data`
- Container path: `/var/lib/postgresql/data`
- What is stored here? 
-All database table data  

-User account information  

-Repository metadata  

-Configuration information

**Gitea volume:**

- Volume name: `gitea-data`  
- Container path: `/data`
- What is stored here? 
-Git code repository (actual code files)  

-User uploaded files    

-Log files    

-Temporary files

**Question:** What happens to data if we don't use volumes?
If volumes are not used, all data (users, repositories, configurations) will be lost after the container restarts!
## 4. Networking

**How Gitea reaches PostgreSQL:**

- Database hostname in Gitea config: `db`
- Why not use "localhost"? 
Each Docker container has its own network namespace
- "localhost" inside container refers to the container itself, not other services
- Docker Compose provides internal DNS resolution for service names
- Why not use IP address? [Explain]
- IP addresses are dynamically assigned and can change between container restarts
- Using service names (`db`) provides stable, predictable connectivity
- Docker's internal DNS automatically resolves service names to current IPs

**Network name:** `gitea-network`

## 5. Startup Order

**Which service starts first?** 
PostgreSQL database service must start first because Gitea depends on having a functional database to initialize properly.


**How to ensure database is ready before Gitea starts?**

- **What mechanism will you use?**
  - Docker Compose `depends_on` with `condition: service_healthy`
  - PostgreSQL healthcheck configuration
  - Proper service dependency ordering

- **What command checks if PostgreSQL is ready?**
 ```yaml
  healthcheck:
    test: ["CMD-SHELL", "pg_isready -U ${POSTGRES_USER} -d ${POSTGRES_DB}"]
    interval: 10s
    timeout: 5s
    retries: 5

**What happens if Gitea starts before PostgreSQL is ready?** 
Gitea container will fail to start with database connection errors
Application will throw exceptions like "connection refused" or "database not available"
Container may enter a crash-restart loop
Gitea initialization will be incomplete, requiring manual intervention
User data and repository configurations may be corrupted

## 6. Port Mappings

**Gitea Web UI:**

- Container port: 3000 (Gitea's default web interface port)
- Host port: 3000 (direct mapping for easy browser access)

**Gitea SSH:**

- Container port: 22 (standard SSH port inside container)
- Host port: 2222 (alternative port on host machine)
- Why can't we use port 22 on host?
Port 22 on the host is already occupied by the system's SSH daemon

Binding to an occupied port would cause conflict and service failure

Using port 2222 avoids this conflict while maintaining SSH functionality

This is a standard practice for containerized SSH services

**PostgreSQL:**

- Container port: 5432 (PostgreSQL's default port)

- Host port: NOT EXPOSED (internal access only)
Why not expose PostgreSQL port?

Security: Database should not be directly accessible from host network

Isolation: Only Gitea service needs database access internally

Best Practice: Follow principle of least privilege - expose only necessary services

Network Security: Reduces attack surface by keeping database internal
---

**This plan shows you understand the architecture before writing code!**
