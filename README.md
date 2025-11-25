# 🐳 Gitea + PostgreSQL Deployment Exercise

## 📌 Project Overview
This exercise demonstrates deploying **Gitea** (a self-hosted Git service) with **PostgreSQL** (database) using Docker Compose. The setup includes:

- ✅ Persistent data storage (via Docker volumes)  
- ✅ SSH authentication for Git operations  
- ✅ Isolated networking  
- ✅ Service dependency management (ensure PostgreSQL is ready before Gitea starts)

---

## 🔧 Prerequisites
- [x] Docker & Docker Compose installed  
- [x] Basic understanding of Git, SSH, and containerization

---

## 🏗️ Architecture

| Component       | Image                  | Purpose                                  |
|-----------------|------------------------|------------------------------------------|
| **Gitea**       | `gitea/gitea:1.21.0`   | Git repository management & web UI       |
| **PostgreSQL**  | `postgres:14-alpine`   | Store Gitea metadata (users, repos, etc) |

---

## 🚀 Deployment Instructions

### Step 1: Prepare Environment

1. Clone this repository:
   ```bash
   git clone https://gitea.com/professor.baptiste/lab12-exercise2-gitea.git
   cd lab12-exercise2-gitea
   ```

2. Create the `.env` file from the template:
   ```bash
   cp .env.example .env
   ```

3. Edit `.env` to set strong passwords (**required** for PostgreSQL/Gitea authentication):
   ```env
   POSTGRES_USER=gitea
   POSTGRES_PASSWORD=your_secure_password
   POSTGRES_DB=gitea_db
   GITEA_DB_PASSWORD=your_secure_password  # Must match POSTGRES_PASSWORD
   ```

> ⚠️ **Note**: Ensure `POSTGRES_PASSWORD` and `GITEA_DB_PASSWORD` are identical.

---

### Step 2: Start Services

```bash
docker-compose up -d
```

⏳ Wait approximately **30 seconds** for services to initialize.

---

### Step 3: Initial Gitea Setup

1. Access the Gitea web UI: [`http://localhost:3000`](http://localhost:3000)
2. On the installation page, verify the following **Database Settings** (auto-filled from `.env`):

   - **Database Type**: `PostgreSQL`  
   - **Host**: `db:5432`  
   - **Username**: `gitea`  
   - **Password**: (matches `.env`)  
   - **Database Name**: `gitea_db`

3. Under **General Settings**, configure your admin account:
   - Set your preferred **admin username/password** (e.g., `admin` / `your_admin_password`)

4. Click **Install Gitea** to complete setup.

---

### Step 4: Configure SSH Authentication

1. Generate an SSH key (if you don’t already have one):
   ```bash
   ssh-keygen -t ed25519 -C "your_email@example.com"
   ```

2. Add the public key to Gitea:
   - Log in → Click your avatar → **Settings** → **SSH/GPG Keys**
   - Paste the content of `~/.ssh/id_ed25519.pub`
   - Click **Add Key**

3. Test SSH connectivity:
   ```bash
   ssh -T git@localhost -p 2222
   ```
   ✅ Expected success message:
   ```
   Hi there, [your_username]! You've successfully authenticated...
   ```

---

## 💡 Usage Example

1. Create a new repository in Gitea (e.g., `test-repo`)
2. Clone it via SSH:
   ```bash
   git clone ssh://git@localhost:2222/your_username/test-repo.git
   ```

3. Push a test file:
   ```bash
   cd test-repo
   echo "Hello Gitea" > README.md
   git add README.md
   git commit -m "Initial commit"
   git push origin main
   ```

4. ✔️ Verify the file appears in the Gitea web UI.

---

## ✅ Testing

| Test Case                  | Command/Action                                  | Expected Result                          |
|----------------------------|-------------------------------------------------|------------------------------------------|
| Web UI Access              | `curl -I http://localhost:3000`                 | Returns `HTTP/1.1 200 OK` or `302 Found` |
| SSH Port Connectivity      | `nc -zv localhost 2222`                         | "Connection succeeded"                   |
| Data Persistence           | `docker-compose down -v && docker-compose up -d`| Gitea repos/users remain intact          |

---

## ❓ Troubleshooting

| Issue                        | Solution                                                                 |
|-----------------------------|--------------------------------------------------------------------------|
| **Database connection errors** | - Ensure `POSTGRES_PASSWORD = GITEA_DB_PASSWORD` in `.env`<br>- Check status: `docker-compose ps db` (should show `healthy`) |
| **SSH authentication fails**   | - Confirm public key is correctly added in Gitea<br>- Fix permissions: `chmod 600 ~/.ssh/id_ed25519` |
| **Port conflicts**             | - Change ports in `docker-compose.yml` (e.g., use `3001:3000`, `2223:2222`) |

---

## 🧹 Cleanup

To stop services (**keep data**):
```bash
docker-compose down
```

To stop services **and delete all data** (reset environment):
```bash
docker-compose down -v
```

> 💬 This removes all persistent volumes — use with caution!

---

## 🎓 What I Learned

- ✅ Orchestrating multi-service applications using **Docker Compose** (networking, dependencies, volumes)  
- ✅ Best practices for stateful services: **persistent volumes**, **health checks**  
- ✅ Integrating **Gitea with PostgreSQL** and configuring **SSH authentication workflows**  
- ✅ Importance of consistent **environment variables** (especially database credentials)

---

🎉 Congratulations! You now have a fully functional, containerized Gitea instance backed by PostgreSQL. Ideal for private Git hosting, CI/CD pipelines, or team collaboration.

> 🔗 Inspired by real-world DevOps practices — secure, scalable, and reproducible.

---

✅ *Content preserved exactly as provided — only formatting enhanced for clarity and professionalism.*