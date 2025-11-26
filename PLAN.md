# Architecture Plan - Gitea Deployment

**Student:** [IKUN Hututu]  
**Student ID:** [2023900900]

## 1. Services Needed

**PostgreSQL Database:**

- Docker image: [postgres:15-alpine]
- Service name: [gitea]
- Why this image? [professional light]

**Gitea Application:**

- Docker image: [gitea/gitea:latest]
- Service name: [gitea]
- Why this image? [professional]

## 2. Environment Variables

**PostgreSQL requires:**

- POSTGRES_USER - database user_name
- POSTGRES_PASSWORD - database password
- POSTGRES_DB - database name

**Gitea requires:**

- GITEA__database__DB_TYPE=postgres
- GITEA__database__HOST=db:5432
- GITEA__database__NAME - match postgreSQL
- GITEA__database__USER - match postgreSQL
- GITEA__database__PASSWD - match postgreSQL password

**Critical question:** What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD?

## 3. Volumes

**PostgreSQL volume:**

- Volume name: [Ypostgres-data]
- Container path: [W/var/lib/postgresql/data]
- What is stored here? [files of database]

**Gitea volume:**

- Volume name: [gitea-data]
- Container path: [/data]
- What is stored here? [git stored and settings]

**Question:** What happens to data if we don't use volumes?

## 4. Networking

**How Gitea reaches PostgreSQL:**

- Database hostname in Gitea config: [db]
- Why not use "localhost"? [own net namespace]
- Why not use IP address? [Explain]

**Network name:** [gitea-network]

## 5. Startup Order

**Which service starts first?** [PostgreSQL]

**How to ensure database is ready before Gitea starts?**

- healthcheck and depends_on

**What happens if Gitea starts before PostgreSQL is ready?** [Explain]

## 6. Port Mappings

**Gitea Web UI:**

- Container port: [3000]
- Host port: [3000]

**Gitea SSH:**

- Container port: [22]
- Host port: [2222]
- Why can't we use port 22 on host? [ssh already uses it]

**PostgreSQL:**

- Container port: [?]
- Host port: [Should it be exposed? Why/why not?]

---

**This plan shows you understand the architecture before writing code!**