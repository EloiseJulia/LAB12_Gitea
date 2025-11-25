# **Gitea**
**name:**
David 陈萌航
**student_id:**
2023905931

## **1. Services**

**PostgreSQL:**

* Image: `postgres:15-alpine`
* Service name: `db`

**Gitea:**

* Image: `gitea/gitea:latest`
* Service name: `gitea`

---

## **2. Environment Variables**

PostgreSQL required variables:

* `POSTGRES_USER`, `POSTGRES_PASSWORD`, `POSTGRES_DB`

Gitea database connection variables (format `GITEA__database__XXX`):

* `DB_TYPE`, `HOST`, `NAME`, `USER`, `PASSWD`

Password consistency:
All variables are loaded from the same `.env` file.

---

## **3. Volumes**

**PostgreSQL:**

* Volume name: `postgres_data`
* Mount path: `/var/lib/postgresql/data`

**Gitea:**

* Volume name: `gitea_data`
* Mount path: `/data`

If you do NOT use volumes:
All repositories and user data will be lost once the containers are deleted!

---

## **4. Network**

* Network name: `gitea_network`
* Database hostname inside Gitea: `db` (service name)

  * **Must NOT use `localhost` or an IP address**

---

## **5. Startup Order**

Start **PostgreSQL first**, then start **Gitea**.
Guarantee this using:

* PostgreSQL `healthcheck`
* Gitea `depends_on` with `condition: service_healthy`

---

## **6. Port Mapping**

* Web: `3000:3000`
* SSH: `2222:22`
* PostgreSQL: **do not expose the port**


