# Gitea Deployment

**Student:** [Rayne Gao]  
**Student ID:** [2023903116]  
**Date:** [2025/11/25]

---

## 1. Project Description

This project deploys a fully functional, self-hosted Gitea Git server using Docker Compose.  
The deployment consists of two main services:

- **Gitea** – A lightweight Git hosting platform providing Web UI, SSH/HTTP Git operations, repository management, and user authentication.  
- **PostgreSQL** – A relational database used to store metadata such as users, repositories, issues, and configuration.

The goal is to simulate real-world DevOps practices by learning:

- Multi-container orchestration using Docker Compose  
- Service dependencies and health checks  
- Port mapping between host and containers (3000 → Web, 2222 → SSH)  
- Persistent data storage using named Docker volumes  
- Debugging using logs and connectivity tests  
- Performing Git operations (clone, commit, push) through SSH

After deployment:

- Web UI is available at: **http://localhost:3000**
- SSH clone URL follows the format:  
  `ssh://git@localhost:2222/<username>/<repo>.git`

This setup mirrors an enterprise-grade Git server used in actual software development workflows.

---

## 2. Architecture

### 2.1 Components

- **Gitea:** Main Git service (web interface + SSH)
- **PostgreSQL:** Metadata storage
- **Volumes:**  
  - `gitea-data`: stores repositories and Gitea configuration  
  - `postgres-data`: stores database files  
- **Docker network:** `gitea-net`, allowing the services to communicate internally

---

### 2.2 Ports

| Service      | Container Port | Host Port | Purpose                  |
|--------------|----------------|-----------|---------------------------|
| Gitea (Web)  | 3000           | 3000      | Access Web UI             |
| Gitea (SSH)  | 22             | 2222      | SSH Git clone/push        |
| PostgreSQL   | 5432           | (not exposed) | Internal only       |

---

### 2.3 Data Persistence

- `gitea-data` → repository data, configs, SSH keys  
- `postgres-data` → all PostgreSQL database files  

Both volumes ensure that the data remains available after container restarts.

---

## 3. Deployment Instructions

### 3.1 Prerequisites

- Docker  
- Docker Compose  
- Git installed  
- Port 3000 and 2222 unused on host

---

### 3.2 Step 1: Clone and Setup

```bash
git clone <your-gitee-repository-link>
cd lab12_-gitea
git checkout <your-student-id>
````

---

### 3.3 Step 2: Create `.env`

```bash
cp .env.example .env
```

Then edit `.env` and set strong passwords:

```
POSTGRES_PASSWORD=123456123
GITEA_DB_PASSWORD=123456123
```

---

### 3.4 Step 3: Start Services

```bash
docker compose up -d
docker compose ps
docker compose logs -f
```

Wait until:

* `db` shows **(healthy)**
* `gitea` shows **Up**

---

### 3.5 Step 4: Initial Web Configuration

Access:
**[http://localhost:3000](http://localhost:3000)**

Fill in:

**Database Settings**

* Type: `PostgreSQL`
* Host: `db:5432`
* User: `gitea_user`
* Password: (from .env)
* DB Name: `gitea_db`
* SSL: disable

**Application Configuration**

* Site Title: `Rayne Gitea Server`
* SSH Port: `2222`
* HTTP Port: `3000`
* ROOT_URL: `http://localhost:3000/`
* Run As Username: `git`

**Admin Account**

* Username: `rayne`
* Password: (your choice)
* Email: anything

Click **Install**.

---

### 3.6 Step 5: SSH Configuration

#### Add SSH Public Key

Show your key:

```bash
cat ~/.ssh/2023903116.pub
```

Copy the output and add it in:

```
Settings → SSH Keys → Add Key
```

#### Test SSH authentication

```bash
ssh -T git@localhost -p 2222
```

Expected Output:

```
Hi there, rayne! You've successfully authenticated, but Gitea does not provide shell access.
```

(Successfully verified.)

---

## 4. Testing

### 4.1 Test Web Access

```bash
curl -I http://localhost:3000
```

**Expected:** HTTP 200 / 302
**Actual:** Works successfully.

---

### 4.2 Test SSH Access

```bash
nc -zv localhost 2222
```

**Expected:** “succeeded”
**Actual:** SSH port open and reachable.

---

### 4.3 Git Operations Test

Create a repository inside Gitea named `test`.

Clone via SSH:

```bash
git clone ssh://git@localhost:2222/rayne/test.git
cd test
echo "hello gitea" > demo.txt
git add demo.txt
git commit -m "test commit"
git push origin main
```

**Actual:** Push succeeded and the file appears in Gitea.

---

### 4.4 Data Persistence Test

Stop containers:

```bash
docker compose down
```

Start again:

```bash
docker compose up -d
```

Check Gitea Web UI → file `demo.txt` still exists.

**Actual:** Data persistence confirmed.

---

## 5. Troubleshooting

### Problem 1: SSH key not found

**Symptom:** `id_ed25519.pub` missing
**Cause:** Key stored under different filename
**Solution:** Located key under `~/.ssh/2023903116.pub` and used it.

---

### Problem 2: Database not ready

**Symptom:** Gitea tries connecting but DB not ready
**Cause:** Startup timing
**Solution:** PostgreSQL healthcheck + `depends_on: service_healthy` fixed it.

---

### Problem 3: Port conflict

**Symptom:** SSH port 22 already in use
**Cause:** Host SSH service occupies port 22
**Solution:** Mapped container port 22 → host port 2222.

---

## 6. Security Considerations

* `.env` is excluded from Git using `.gitignore`, preventing password leaks
* PostgreSQL port is **not exposed**, reducing attack surface
* Gitea runs with non-root UID/GID (1000) for safer isolation
* SSH keys are used for authentication instead of raw passwords
* Volumes ensure data safety and avoid accidental deletion

---

## 7. What I Learned

I learned how to deploy a real-world application using Docker Compose and how multiple containers communicate through networks and environment variables. Understanding how Gitea connects to PostgreSQL reinforced my knowledge of service linking and how to correctly configure database hosts inside containers.

I also learned the importance of health checks. Without PostgreSQL being healthy, Gitea would fail during initialization. Configuring `depends_on` with `service_healthy` ensured reliable start-up and reproduced real DevOps behavior.

Finally, I gained hands-on experience using SSH for secure Git operations, configuring public keys, pushing repositories, and ensuring data persistence with Docker volumes. This project closely reflects real enterprise DevOps processes and significantly improved my practical deployment skills.

