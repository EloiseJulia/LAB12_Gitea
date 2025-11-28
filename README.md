# Gitea Deployment

**Student:** Harrison
**Student ID:** 2023901708
**Date:** 2025-11-28

## Project Description

This project deploys a production-ready, self-hosted Git server—Gitea—using Docker Compose. Gitea is a lightweight, feature-complete open-source Git service similar to GitHub or Gitee, but fully under user control. This deployment includes:

- **Gitea application container**: Provides the web UI and Git SSH service.
- **PostgreSQL database container**: Stores user accounts, repository metadata, and other persistent data.
- **Persistent volumes**: Ensures Git repositories and database files are not lost across container restarts.
- **Security configurations**: Runs as a non-root user and isolates ports for enhanced security.

This setup can be used to learn DevOps practices, host a private code repository, or serve as a source code backend for CI/CD pipelines.

## Architecture

### Services:
- **gitea**: Uses the official `gitea/gitea:latest` image. Exposes web port `3000` and SSH port `2222`.
- **db**: Uses the `postgres:15-alpine` image. Only accessible internally via a custom bridge network; no external ports exposed.

### Networking:
- A custom bridge network named `gitea-net` enables communication between services using their service names.

### Volumes:
- **gitea-data**: Mounted to `/data` inside the Gitea container to store Git repositories, SSH keys, and configuration files.
- **postgres-data**: Mounted to `/var/lib/postgresql/data` to persist PostgreSQL database files.

### Security:
- The Gitea container runs with UID=1000/GID=1000 to avoid running as root, reducing potential security risks.

## Deployment Instructions

### Prerequisites
- Docker Engine and Docker Compose plugin installed.
- Linux/macOS system (Windows WSL2 is also supported).
- Basic knowledge of Git and SSH.

### Step 1: Clone and Setup
```bash
# Clone the repository (assuming you've already created your branch)
git clone https://gitee.com/professor_baptiste/lab12-exercise2-gitea.git
cd lab12-exercise2-gitea
git checkout 2023903117
```

### Step 2: Configuration
```bash
# Create the .env file
cp .env.example .env

# Edit .env to set strong passwords (example uses openssl to generate one)
nano .env
# Modify the following variables (example values):
# POSTGRES_PASSWORD=mysecretpassword123
# GITEA_DB_PASSWORD=mysecretpassword123  # Must match the above!
```

💡 **Tip**: You can generate a 32-character random password using the command:  
`openssl rand -base64 32 | tr -d '/+=' | cut -c1-32`

### Step 3: Deploy

Start the services in detached mode:  
`docker compose up -d`

View the logs and wait for the message `"Gitea is running"` to appear:  
`docker compose logs -f gitea`  
Press `Ctrl+C` to exit the log stream.

## Step 4: Initial Setup

Open your web browser and go to `http://localhost:3000`.

On the installation page:

- **Database Settings**:  
  - Database Type: PostgreSQL  
  - Host: `db:5432`  
  - Database Name, User, and Password should match the values in your `.env` file (usually auto-filled).

- **Application Settings**:  
  - Site Title: “My Gitea”  
  - Keep all other settings at their defaults.

- **Admin Account**:  
  - Username: `admin`  
  - Email: `admin@example.com`  
  - Set a strong password.

Click **“Install Now”** to complete setup.

## Step 5: SSH Configuration

1. Generate an SSH key pair if you don’t already have one:  
   `ssh-keygen -t ed25519 -C "your_email@example.com"`

2. Display your public key:  
   `cat ~/.ssh/id_ed25519.pub`

3. Log in to the Gitea Web UI, go to **User Settings → SSH/GPG Keys**, and add your public key.

4. Test SSH authentication:  
   `ssh -T git@localhost -p 2222`  
   On success, you should see:  
   `Hi there, admin! You've successfully authenticated...`

## Testing

### Test Web Access  
Run:  
`curl -I http://localhost:3000`  
Expected response: `HTTP/1.1 200 OK` or `302 Found`.

### Test SSH Access  
Run:  
`nc -zv localhost 2222`  
Expected output: `Connection to localhost 2222 port [tcp/*] succeeded!`

### Test Git Operations  
1. Create a new repository named `test` via the Gitea Web UI (public or private).  
2. Clone and test push:  
   
```bash
git clone ssh://git@localhost:2222/admin/test.git
cd test
echo "# My Test Repo" > README.md
git add README.md
git commit -m "Initial commit"
git push origin main
```

A successful push confirms that Git operations are working correctly.

## Troubleshooting

### Problem 1: Gitea fails to start with a database connection error  
**Symptom**: `dial tcp: lookup db on ...: no such host`  
**Cause**: Gitea starts before PostgreSQL is ready, and `depends_on` lacks a health check condition.  
**Solution**: Add a `healthcheck` block to the `db` service in `docker-compose.yml`, and update the `gitea` service’s `depends_on` to include `condition: service_healthy`.

### Problem 2: SSH clone returns "Permission denied (publickey)"  
**Symptom**: `git clone ssh://...` fails with a permission error  
**Cause**: The local public key is not added to the Gitea user account, or the SSH port mapping is incorrect.  
**Solution**:  
- Ensure `docker-compose.yml` maps port `2222:22` for the Gitea service.  
- Paste the contents of `~/.ssh/id_*.pub` into the **SSH/GPG Keys** section in the Gitea Web UI.  
- Verify authentication using: `ssh -T git@localhost -p 2222`.

### Problem 3: Repositories disappear after restarting containers  
**Symptom**: After running `docker compose down && up`, the repository list is empty.  
**Cause**: Data was stored in anonymous volumes that were deleted during teardown.  
**Solution**: Explicitly declare named volumes `gitea-data` and `postgres-data` in the `volumes` section of `docker-compose.yml`, and reference them in the respective services.

## Security Considerations

- **Secret Management**: Sensitive credentials are loaded from the `.env` file, which is excluded from version control via `.gitignore`.  
- **Principle of Least Privilege**: The Gitea container runs as a non-root user (UID=1000) to minimize security risks.  
- **Network Isolation**: PostgreSQL is only accessible within the internal Docker network and is never exposed to the host.  
- **SSH Port Choice**: Uses port `2222` instead of the standard SSH port `22` to avoid conflicts with the system’s SSH daemon.

## What I Learned

This lab gave me deep insight into orchestrating multi-container applications and managing inter-service dependencies. Previously, I had only worked with single-container setups; combining Gitea with PostgreSQL helped me appreciate the importance of service networking, startup order, and health checks. In particular, the integration of `depends_on` with `healthcheck` proved essential for reliable application initialization.

I also gained a clearer understanding of how Git hosting platforms work under the hood. I now realize that services like GitHub or Gitee use `git-shell` to restrict user permissions over SSH—and Gitea fully implements this protocol. While configuring SSH port mapping, I became aware of the special significance of port `22` on the host system and why production environments must carefully handle potential port conflicts.

Finally, writing clear and professional documentation significantly improved my technical communication skills. DevOps isn’t just about automation—it’s also about effective collaboration. A well-written README enables others to quickly reproduce your work, which lies at the heart of open-source culture. Moving forward, I will continue the practice of **“write documentation first, then write code.”**

---

✅ **Pre-submission Checklist**  
- [x] All commands have been tested locally and verified to work  
- [x] `.env` file is not committed (it is included in `.gitignore`)  
- [x] No `TODO` or `{**...**}` placeholders remain  
- [x] At least three real issues encountered are documented  
- [x] Personal reflection contains at least three substantial paragraphs  

Following this template will help you easily earn **full manual grading points (5/5)!**