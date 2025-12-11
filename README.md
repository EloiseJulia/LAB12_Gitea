# Gitea Deployment with Docker Compose  
**CI Pipeline – Final Project**

This project contains a fully functional self-hosted Git server using **Gitea**, deployed via **Docker Compose** with a **PostgreSQL** database backend.  
The goal of this assignment is to demonstrate the ability to design, plan, deploy, and document a working Git service using containers.

---

## 🚀 Project Structure

```

lab12-gitea/
├── docker-compose.yml
├── .env.example
├── PLAN.md
└── README.md

```

---

## 📦 Docker Services Overview

### 1. **PostgreSQL (Database)**
- Image: `postgres:15-alpine`
- Internal port: **5432**
- Stores all Gitea metadata (users, repos, issues, settings)
- Mounted volume: `postgres-data`

### 2. **Gitea (Web UI + Git SSH)**
- Image: `gitea/gitea:latest`
- Exposes:
  - **3000:** Gitea Web UI  
  - **2222:** SSH Git access (mapped to container port 22)
- Mounted volume: `gitea-data`
- Depends on PostgreSQL

---

## ⚙️ Environment Variables

The project includes an `.env.example` file that shows the required environment values:

```
POSTGRES_USER=gitea
POSTGRES_PASSWORD=SuperSecret1234567890!@#
POSTGRES_DB=gitea


```

You must copy the example file:

```

cp .env.example .env

````

Then update the values according to your deployment.

---

## ▶️ How to Run the Project

### **1. Start Docker Services**

```bash
docker compose up -d
````

### **2. Check container status**

```bash
docker compose ps
```

You should see:

* `gitea` → running
* `db` → running

### **3. Access Gitea Web Interface**

Open browser:

```
http://localhost:3000
```

### **4. First-Time Setup (Initial Configuration)**

When Gitea starts for the first time:

1. Choose database: **PostgreSQL**
2. Host: `db:5432`
3. Database name: `gitea`
4. Username: `gitea`
5. Password: whatever you set in `.env`
6. Site Title: choose anything you like
7. SSH Port: **22** (container internal)
8. HTTP Port: **3000**

Then click **Install Gitea**.

---

## 🔑 Using Git over SSH

Since the container SSH port is mapped 2222 → 22, your clone command will look like this:

```bash
git clone ssh://git@localhost:2222/yourusername/yourrepo.git
```

---

## 🛠 Troubleshooting

### ❌ 1. Port 2222 Already in Use

Symptoms:

```
Error starting userland proxy: listen tcp 0.0.0.0:2222: bind: address already in use
```

Fix:

* Check what's using it

  ```bash
  netstat -ano | find "2222"
  ```
* Modify `docker-compose.yml`:

```yaml
  - "2022:22"
```

---

### ❌ 2. Gitea Cannot Connect to PostgreSQL

Error in logs:

```
connection refused
no pg_hba.conf entry
```

Fix:

* Ensure database container is healthy
* Ensure your `.env` values match both services
* Restart:

```bash
docker compose down
docker compose up -d
```

---

### ❌ 3. Cannot Clone via SSH

Check logs:

```bash
docker logs gitea
```

Add SSH key in:

> Settings → SSH Keys → Add Key

Ensure you clone with port:

```bash
git clone ssh://git@localhost:2222/user/repo.git
```

---

## 🧹 How to Reset Everything

```bash
docker compose down -v
```

This removes:

* containers
* networks
* volumes (all Gitea + PostgreSQL data)

---

## 📘 References

* Gitea Docs: [https://docs.gitea.com/](https://docs.gitea.com/)
* Docker Docs: [https://docs.docker.com/](https://docs.docker.com/)
* PostgreSQL Docs: [https://www.postgresql.org/docs/](https://www.postgresql.org/docs/)

---

## ✅ Conclusion

This deployment provides:

* A reproducible Gitea server using Docker Compose
* A persistent PostgreSQL backend
* Full Git features (SSH + HTTP)
* Proper documentation (PLAN.md + README.md + .env.example)



