# Architecture Plan - Gitea Deployment

**Student:** Terry  
**Student ID:** 2023900899  
**Date:** December 8, 2025

---

## 1. Services Needed

### PostgreSQL Database

**Docker image:** `postgres:15-alpine`

**Service name:** `db`

**Why this image?**
- **PostgreSQL 15:** Latest stable version with improved performance and security features
- **Alpine variant:** Lightweight Linux distribution (~5MB base) resulting in smaller image size and faster deployment
- **Official image:** Maintained by Docker and PostgreSQL community, ensuring reliability and security updates
- **Production-ready:** Widely used in production environments, well-documented, and battle-tested

**Purpose:** Stores all Gitea metadata including user accounts, repository information, issues, pull requests, and authentication data.

---

### Gitea Application

**Docker image:** `gitea/gitea:latest`

**Service name:** `gitea`

**Why this image?**
- **Official Gitea image:** Built and maintained by the Gitea team
- **Latest tag:** Ensures we have the most recent features and security patches
- **Pre-configured:** Includes all necessary dependencies (Git, SSH server, web server)
- **Lightweight:** Based on Alpine Linux, optimized for container deployment
- **Production-ready:** Designed specifically for containerized deployments with proper signal handling and graceful shutdowns

**Purpose:** Provides the Git server functionality including web UI, Git repository hosting, SSH access, and API endpoints.

---

## 2. Environment Variables

### PostgreSQL Requires

| Variable | Purpose | Example Value | Critical Notes |
|----------|---------|---------------|----------------|
| `POSTGRES_USER` | Creates the initial superuser account | `gitea` | Must match `DB_USER` in Gitea config |
| `POSTGRES_PASSWORD` | Sets the password for the superuser | `YourSecureGiteaPassword123` | **Must match `DB_PASSWD`** - Authentication will fail if different |
| `POSTGRES_DB` | Creates the initial database | `gitea_db` | Must match `DB_NAME` in Gitea config |

**How PostgreSQL uses these:**
- On first container startup, PostgreSQL initialization scripts read these variables
- Creates the specified user with the specified password
- Creates the specified database and grants all privileges to the user
- These values are only used during initial setup (first run)

---

### Gitea Requires

| Variable | Purpose | Example Value | Why It's Needed |
|----------|---------|---------------|-----------------|
| `DB_TYPE` | Specifies database engine | `postgres` | Tells Gitea which database driver to use |
| `DB_HOST` | Database connection endpoint | `db:5432` | Service name + port for Docker network communication |
| `DB_NAME` | Target database name | `${POSTGRES_DB}` | Must reference the database created by PostgreSQL |
| `DB_USER` | Database authentication username | `${POSTGRES_USER}` | Must match the PostgreSQL user |
| `DB_PASSWD` | Database authentication password | `${POSTGRES_PASSWORD}` | Must match the PostgreSQL password exactly |
| `SSH_PORT` | Host port for SSH access | `2222` | Exposes Git SSH on a non-standard port |
| `WEB_PORT` | Host port for web UI | `3000` | Exposes Gitea web interface |

**How to ensure passwords match:**
- Use variable substitution: `DB_PASSWD=${POSTGRES_PASSWORD}`
- This ensures both services read from the same source value
- Single point of truth prevents configuration drift
- Changing the password in one place updates both services

---

### Critical Question: What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD?

**Answer:**

1. **Connection Failure:** Gitea will fail to authenticate with PostgreSQL
2. **Error Message:** `pq: password authentication failed for user "gitea"`
3. **Container Behavior:** Gitea container will continuously restart, trying to connect
4. **Web UI Impact:** Gitea web interface becomes inaccessible
5. **Data Loss Risk:** If Gitea cannot write to database, repository operations fail

**Debugging Process:**
```bash
# Check Gitea logs for authentication errors
docker compose logs gitea | grep -i "password\|authentication"

# Verify environment variables match
docker compose exec gitea env | grep DB_PASSWD
docker compose exec db env | grep POSTGRES_PASSWORD
```

**Prevention Strategy:**
- Use variable substitution (`${POSTGRES_PASSWORD}`) to ensure consistency
- Never hardcode passwords separately in docker-compose.yml
- Test connection after any password changes

---

## 3. Volumes

### PostgreSQL Volume

**Volume name:** `gitea_postgres_data`

**Container path:** `/var/lib/postgresql/data`

**What is stored here?**
- **Database files:** All PostgreSQL data files (tables, indexes, schemas)
- **Transaction logs:** Write-Ahead Logging (WAL) files for crash recovery
- **Configuration:** Runtime configuration changes made to PostgreSQL
- **User data:** All Gitea application data (users, repos, issues, etc.)

**Why this path?**
- `/var/lib/postgresql/data` is the default PostgreSQL data directory
- Official PostgreSQL Docker image expects data at this location
- Contains the actual database storage engine files

---

### Gitea Volume

**Volume name:** `gitea_data`

**Container path:** `/data`

**What is stored here?**
- **Git repositories:** All repository data (commits, branches, tags)
- **Configuration files:** Gitea's `app.ini` configuration
- **Attachments:** Uploaded files (images, documents, release binaries)
- **LFS objects:** Git Large File Storage data
- **Session data:** User sessions and temporary files
- **Logs:** Application logs and audit trails

**Why this path?**
- `/data` is the standard path defined by Gitea's official Docker image
- Gitea expects to find and write all persistent data here
- Simplifies backup: single directory contains all Gitea data

---

### Question: What happens to data if we don't use volumes?

**Answer:**

**Container Data Storage Without Volumes:**
- Data is stored in the container's writable layer
- This layer is ephemeral (temporary) and tied to the container lifecycle

**Problems:**

1. **Data Loss on Container Removal:**
   ```bash
   docker compose down  # All data is permanently deleted!
   ```

2. **Data Loss on Container Recreation:**
   ```bash
   docker compose up --force-recreate  # All data is lost!
   ```

3. **Update Challenges:**
   - Cannot update Gitea image without losing all repositories
   - Database updates would wipe all user data

4. **Backup Impossibility:**
   - No easy way to backup data
   - Data exists only inside running container

5. **Performance Issues:**
   - Container storage layer is slower than volumes
   - Database performance suffers significantly

**Real-world Impact:**
- Losing months of development work (all repositories)
- Losing all user accounts and authentication data
- Losing all issues, pull requests, and project management data

**Volumes Solve These Problems:**
- Data persists independently of container lifecycle
- Can rebuild/update containers without data loss
- Easy to backup (just backup the volume)
- Better I/O performance

---

## 4. Networking

### How Gitea reaches PostgreSQL

**Database hostname in Gitea config:** `db:5432`

**Why this works:**
- Docker Compose creates a custom bridge network automatically
- Each service is assigned a hostname matching its service name
- Docker's internal DNS resolves `db` to the PostgreSQL container's IP address

---

### Why not use "localhost"?

**Answer:**

"localhost" refers to the **container's own network namespace**, not the host machine or other containers.

**What happens if we use `localhost`:**
```yaml
DB_HOST=localhost:5432  # ❌ WRONG!
```

**Result:**
- Gitea tries to connect to port 5432 **inside its own container**
- PostgreSQL is running in a **different container**
- Connection fails: `connection refused` error

**Analogy:**
- It's like trying to call your neighbor by calling your own phone
- Each container is a separate "house" with its own "phone line"

---

### Why not use IP address?

**Answer:**

**Problems with hardcoding IP addresses:**

1. **Dynamic Assignment:**
   - Docker assigns container IPs dynamically from a subnet pool
   - IP addresses change on container restart
   - IP can be different across environments (dev, staging, production)

2. **Example failure scenario:**
   ```yaml
   DB_HOST=172.18.0.2:5432  # ❌ FRAGILE!
   ```
   - First run: PostgreSQL gets 172.18.0.2 ✅
   - After restart: PostgreSQL gets 172.18.0.3 ❌ Gitea can't connect!

3. **Portability Issues:**
   - IP range varies by Docker installation
   - Configuration breaks when moving between machines
   - Difficult to share docker-compose.yml with team

4. **Maintenance Nightmare:**
   - Must update configuration every time network changes
   - Requires manual tracking of IP assignments

**Service Names Solve This:**
- Docker DNS automatically resolves `db` to current container IP
- Works reliably regardless of IP changes
- Configuration is portable across all environments

---

### Network Name

**Network name:** `default` (created automatically by Docker Compose)

**How it works:**
- Docker Compose creates a network named `<project>_default`
- Project name defaults to directory name: `lab12_-gitea_default`
- All services join this network automatically
- Services can communicate using service names as hostnames

**Advanced (not used here, but good to know):**
If we wanted to define a custom network explicitly:
```yaml
networks:
  gitea-network:
    driver: bridge

services:
  db:
    networks:
      - gitea-network
  gitea:
    networks:
      - gitea-network
```

**Why we don't need it for this setup:**
- Default network works perfectly for simple multi-container apps
- Custom networks are useful for complex architectures with multiple isolated networks
- Keeps configuration simpler and more maintainable

---

## 5. Startup Order

### Which service starts first?

**Answer: PostgreSQL (`db`) must start first.**

**Reasoning:**

1. **Dependency Relationship:**
   - Gitea is a **dependent service** (client)
   - PostgreSQL is a **dependency** (service provider)
   - The client cannot function without the service

2. **What Gitea Needs:**
   - Database connection for authentication
   - Schema initialization on first run
   - Persistent storage for all operations

3. **Failure Scenario (if Gitea starts first):**
   ```
   [Gitea] Starting...
   [Gitea] Connecting to database at db:5432...
   [Gitea] ERROR: dial tcp: lookup db: no such host
   [Gitea] Retrying in 5 seconds...
   [Gitea] ERROR: connection refused (PostgreSQL not ready yet)
   ```

---

### How to ensure database is ready before Gitea starts?

**Mechanism used:** `depends_on` with healthcheck

**Docker Compose configuration:**
```yaml
services:
  db:
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U $$POSTGRES_USER -d $$POSTGRES_DB"]
      interval: 5s
      timeout: 5s
      retries: 5
      start_period: 10s

  gitea:
    depends_on:
      db:
        condition: service_healthy
```

**How this works:**

1. **PostgreSQL Healthcheck:**
   - Runs `pg_isready` command every 5 seconds
   - Checks if PostgreSQL is accepting connections
   - Must succeed 5 times before marking as "healthy"
   - Allows 10 seconds initial startup time

2. **Gitea Dependency:**
   - `depends_on` with `condition: service_healthy` tells Docker:
     - Start `db` service first
     - Wait for `db` to become healthy
     - Only then start `gitea` service

3. **Command Explanation:**
   ```bash
   pg_isready -U $$POSTGRES_USER -d $$POSTGRES_DB
   ```
   - `pg_isready`: PostgreSQL utility to check server status
   - `-U $$POSTGRES_USER`: Connect as the gitea user (double $$ escapes in YAML)
   - `-d $$POSTGRES_DB`: Check the gitea_db database specifically
   - Exit code 0 = ready, non-zero = not ready

**Why this is better than just `depends_on` without condition:**
- `depends_on` alone only ensures start order, not readiness
- PostgreSQL container might be "running" but database not accepting connections
- Healthcheck ensures PostgreSQL is **actually ready** to handle queries

---

### What happens if Gitea starts before PostgreSQL is ready?

**Answer:**

**Immediate Effects:**

1. **Connection Errors:**
   ```
   2025/12/08 10:30:15 ...dules/setting/log.go:105:newLogService() 
   [I] Failed to connect database: dial tcp 172.18.0.2:5432: connect: connection refused
   ```

2. **Startup Failures:**
   - Gitea cannot initialize its configuration
   - Web server fails to start
   - SSH server cannot bind to port

3. **Container Behavior:**
   - Gitea container enters a crash loop
   - Restarts continuously (due to `restart: always`)
   - Each restart attempt creates error logs

**Timeline of Events:**
```
T=0s:   Gitea starts, attempts database connection
T=1s:   Connection fails (PostgreSQL still initializing)
T=2s:   Gitea crashes and exits
T=3s:   Docker restarts Gitea container (restart: always)
T=4s:   Gitea attempts connection again... still fails
T=5s:   PostgreSQL becomes ready (but Gitea is crashing)
T=6s:   Gitea finally connects on Nth retry
```

**Problems with this approach:**
- Wastes resources on failed connection attempts
- Creates misleading error logs
- Delays application availability
- Puts unnecessary load on PostgreSQL during initialization

**Why healthcheck prevents this:**
- Gitea only starts after PostgreSQL confirms readiness
- No wasted connection attempts
- Clean startup sequence
- Faster time to operational state

**Emergency Recovery (if this happens):**
```bash
# Stop everything
docker compose down

# Start with explicit order
docker compose up db      # Start database first
sleep 30                  # Wait for initialization
docker compose up gitea   # Then start Gitea
```

---

## 6. Port Mappings

### Gitea Web UI

**Container port:** `3000`

**Host port:** `3000`

**Mapping in docker-compose.yml:**
```yaml
ports:
  - "${WEB_PORT}:3000"  # Where WEB_PORT=3000 from .env
```

**Why port 3000?**
- Gitea's default web server port
- Standard convention in Gitea documentation
- Easy to remember and commonly used in development

**Access:** `http://localhost:3000`

---

### Gitea SSH

**Container port:** `22`

**Host port:** `2222`

**Mapping in docker-compose.yml:**
```yaml
ports:
  - "${SSH_PORT}:22"  # Where SSH_PORT=2222 from .env
```

---

### Why can't we use port 22 on host?

**Answer:**

**Port 22 is Already Occupied:**

1. **System SSH Server:**
   - macOS/Linux systems run SSH server (sshd) for remote access
   - This server binds to port 22 by default
   - Used for: `ssh user@hostname` connections to the machine

2. **Port Conflict:**
   ```
   If we try: "22:22"
   Error: bind: address already in use
   ```

3. **What Each SSH Does:**
   ```
   Port 22 (Host): System SSH
   - Purpose: Remote login to the physical/virtual machine
   - Example: ssh username@192.168.1.100
   
   Port 2222 (Host → Container:22): Gitea SSH
   - Purpose: Git operations (clone, push, pull)
   - Example: git clone ssh://git@localhost:2222/user/repo.git
   ```

4. **Real-world Usage:**
   ```bash
   # SSH into the machine itself
   ssh terry@192.168.1.100
   # Uses port 22 (system SSH)
   
   # Clone a Git repository from Gitea
   git clone ssh://git@localhost:2222/terry/myproject.git
   # Uses port 2222 (Gitea SSH → container port 22)
   ```

**Why 2222 specifically?**
- Convention: Common alternate SSH port
- Easy to remember: Just add a "2" to "22"
- Avoids conflicts with system services
- Keeps both SSH services functional simultaneously

---

### PostgreSQL

**Container port:** `5432`

**Host port:** *(Not exposed)*

**Why PostgreSQL is NOT exposed to host:**

**Security Principle: Minimal Attack Surface**

1. **No External Access Needed:**
   - Only Gitea needs to connect to PostgreSQL
   - Communication happens within Docker network
   - No legitimate reason for external connections

2. **Security Benefits:**
   ```
   Without port exposure:
   ✅ Database inaccessible from host machine
   ✅ Protected from external network attacks
   ✅ Cannot be accidentally exposed to internet
   ✅ Reduced attack surface
   
   If we exposed it (e.g., "5432:5432"):
   ❌ Database accessible from host
   ❌ Potential target for brute force attacks
   ❌ Risk of accidental internet exposure
   ❌ More ports to secure and monitor
   ```

3. **Internal Network Communication:**
   ```
   Gitea → Docker Network → PostgreSQL
   
   This happens entirely within Docker's internal network.
   No need for host ports!
   ```

**When you WOULD expose PostgreSQL port:**
- Development: Need to use database GUI tools (pgAdmin, DBeaver)
- Debugging: Want to run SQL queries directly
- Migration: Importing data from external sources

**How to temporarily expose for development:**
```yaml
# Add this to db service:
ports:
  - "5432:5432"  # Only for development!

# Remember to remove before production deployment!
```

**Best Practice:**
- Keep databases unexposed by default
- Use Docker exec for database access when needed:
  ```bash
  docker compose exec db psql -U gitea -d gitea_db
  ```

---

## Architecture Summary

```
┌─────────────────────────────────────────────────────────┐
│                    Host Machine                          │
│                                                          │
│  Browser → http://localhost:3000 ──────────┐            │
│                                             │            │
│  Git CLI → ssh://git@localhost:2222 ───────┤            │
│                                             ▼            │
│  ┌──────────────────────────────────────────────────┐   │
│  │           Docker Network (bridge)                │   │
│  │                                                  │   │
│  │   ┌─────────────┐          ┌─────────────┐     │   │
│  │   │   Gitea     │          │ PostgreSQL  │     │   │
│  │   │  Container  │─────────▶│  Container  │     │   │
│  │   │             │  db:5432 │             │     │   │
│  │   │  Port 3000  │          │  Port 5432  │     │   │
│  │   │  Port 22    │          │ (internal)  │     │   │
│  │   └──────┬──────┘          └──────┬──────┘     │   │
│  │          │                        │            │   │
│  │          ▼                        ▼            │   │
│  │   gitea_data              gitea_postgres_data │   │
│  │   (volume)                     (volume)       │   │
│  └──────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────┘

Data Flow:
1. User → Browser/Git → Host Ports (3000, 2222)
2. Host Ports → Docker → Container Ports (3000, 22)
3. Gitea → Docker DNS → db:5432 → PostgreSQL
4. Data → Volumes → Host Filesystem (persistent storage)
```

---

## Risk Assessment and Mitigation

### Identified Risks

1. **Database Connection Failure**
   - Mitigation: Healthcheck ensures PostgreSQL is ready
   - Mitigation: `depends_on` enforces correct startup order

2. **Password Mismatch**
   - Mitigation: Use variable substitution (`${POSTGRES_PASSWORD}`)
   - Mitigation: Single source of truth in .env file

3. **Data Loss**
   - Mitigation: Named volumes persist data
   - Mitigation: Volumes survive container recreation

4. **Port Conflicts**
   - Mitigation: Use non-standard port 2222 for SSH
   - Mitigation: Document port requirements

5. **Secrets Exposure**
   - Mitigation: .env file excluded via .gitignore
   - Mitigation: .env.example contains no real secrets

---

## Conclusion

This architecture provides:
- ✅ **Reliable startup:** Healthchecks prevent race conditions
- ✅ **Data persistence:** Volumes ensure data survives container lifecycle
- ✅ **Security:** Database not exposed, secrets in .env file
- ✅ **Maintainability:** Service names instead of hardcoded IPs
- ✅ **Portability:** Configuration works across different environments

The design follows Docker and Gitea best practices for production deployments.
