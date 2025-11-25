
# Gitea Deployment (Lab 12 - Exercise 2)

**Student:** LEO 周逸朗

**Student ID:** 2023905934

**Date:** 2025-11-24

## Project Description

This project deploys a self-hosted Git service using **Gitea** and **PostgreSQL** within Docker containers. It demonstrates how to manage multi-container applications, configure persistent storage, and handle complex network port mappings (specifically segregating the host's SSH service from the container's Git-over-SSH service).

## Architecture

The deployment consists of two main services defined in `docker-compose.yml`:

1.  **Database (`gitea_db`)**:
    *   Image: `postgres:15-alpine`
    *   Network: Internal backend network only.
    *   Volume: `postgres-data` for data persistence.

2.  **Application (`gitea_app`)**:
    *   Image: `gitea/gitea:latest`
    *   Ports:
        *   `3000:3000` for Web UI.
        *   `2222:22` for SSH Git operations (mapped to 2222 to avoid conflict with host SSH on port 22).
    *   Depends on: `gitea_db` (waits for healthcheck).
    * **Volume:** `gitea-data`
    * **Purpose:** Ensures **persistence** for all Gitea assets, including Git repositories, configuration files, and indexes. This is typically mounted to the container path `/var/lib/gitea`.

## Deployment Instructions

### Prerequisites
*   Docker & Docker Compose installed.
*   Git installed on the host.

### Step 1: Clone and Setup (Added)

Clone the repository and switch to your designated branch (replace `2023000000` with your actual student ID).

```bash
# Clone the repository (Use your actual clone command here)
git clone [https://gitee.com/professor_baptiste/lab12-exercise2-gitea.git]
cd lab12-exercise2-gitea

# Create and checkout YOUR branch (using your Student ID)
git checkout -b 2023000000
```
### Step 2: Configuration
1.  Copy the example environment file:
    ```bash
    cp .env.example .env
    ```
2.  Edit `.env` to set strong passwords for `POSTGRES_PASSWORD` and `GITEA_DB_PASSWORD`.

### Step 3: Deploy Services
Start the containers in detached mode:
```bash
docker compose up -d
```

### Step 4: Initial Gitea Setup
1.  Open a browser and navigate to `http://localhost:3000`.
2.  **Database Settings**:
    *   Database Type: `PostgreSQL`
    *   Host: `gitea_db:5432` (Using the service name defined in docker-compose).
3.  **General Settings**:
    *   **SSH Server Port**: Changed from `22` to **`2222`** (Critical for Docker mapping).
    *   Gitea Base URL: `http://localhost:3000/`
4.  Create an administrator account and finish installation.

### Step 5: SSH Configuration
1.  Generate an SSH key on the host (if not exists):
    ```bash
    ssh-keygen -t ed25519 -C "lab12@example.com"
    ```
2.  Copy the public key:
    ```bash
    cat ~/.ssh/id_ed25519.pub
    ```
3.  Add the key to Gitea: **Settings -> SSH / GPG Keys -> Add Key**.

## Testing

### 1. Test Web Access
Command:
```bash
curl -I http://localhost:3000
```
**Result**: Returns `HTTP/1.1 200 OK`, confirming the web server is running.

### 2. Test SSH Connection
Command:
```bash
ssh -p 2222 git@localhost
```
**Result**:
> "Hi there, leo! You've successfully authenticated, but Gitea does not provide shell access."

This confirms port 2222 is correctly forwarding to the container's port 22.

### 3. Test Git Operations
```bash
# Clone a test repository via SSH (using port 22)
git clone ssh://git@localhost:2222/leo/test.git

# Push a change
cd test
touch test.txt
git add .
git commit -m "Test commit"
git push
```
**Result**: Successfully pushed to the remote master branch.

## Troubleshooting (Real Issues Encountered)

During this lab, I encountered significant issues related to the Snap version of Docker on Ubuntu.

### Problem 1: Docker Zombie Containers & Permission Denied
**Symptom:**
When trying to stop containers using `docker-compose down`, I received:
`Error response from daemon: cannot stop container ... permission denied`.
Even `sudo kill -9 <PID>` failed with "Permission denied".

**Cause:**
The Snap version of Docker has strict AppArmor confinement rules. When a container process gets stuck or enters an inconsistent state, AppArmor prevents even the root user from killing the process directly, leading to a deadlock.

**Solution:**
I had to restart the Docker Snap service entirely to release the kernel locks:
```bash
sudo snap stop docker
sudo snap start docker
# Then remove the container
sudo docker rm -f <container_id>
```

### Problem 2: Corrupted Volume Mounts
**Symptom:**
After forcibly removing the zombie containers, `docker-compose up` failed with:
`failed to fulfil mount request: open .../_data: no such file or directory`.

**Cause:**
The force removal of the container left the Docker volume metadata pointing to a directory that no longer existed on the host filesystem (due to the Snap isolation layer corruption).

**Solution:**
I had to manually remove the specific volume to force Docker to recreate it:
```bash
sudo docker volume rm lab12_-gitea_gitea-data
# Or prune all unused volumes
sudo docker volume prune -f
```

### Problem 3: SSH "Permission denied (publickey)"
**Symptom:**
`ssh -p 2222 git@localhost` returned "Permission denied (publickey)".

**Cause:**
This was actually a **success indicator** for the network. It meant I could reach the Gitea server via port 2222, but I hadn't uploaded my public key to the Gitea user account yet.

**Solution:**
Logged into the Gitea Web UI and added my `~/.ssh/id_ed25519.pub` content to the user settings.

## Security Considerations

1.  **Secrets Management**: Database passwords are stored in a `.env` file, which is added to `.gitignore` to prevent leaking secrets to the repository.
2.  **Least Privilege**: Gitea runs as a specific user (UID 1000) inside the container rather than root, reducing the impact of potential container breakouts.
3.  **Port Isolation**: The database port (5432) is **not** exposed to the host machine, making it accessible only to the Gitea application within the Docker network.

## What I Learned

This exercise taught me that **Docker is not magic**—it relies heavily on the host kernel. I learned the hard way that:
1.  **Snap vs. Native Docker**: Snap versions can introduce complex permission layers (AppArmor) that make debugging difficult compared to native apt installations.
2.  **SSH Port Mapping**: Mapping port 2222 is essential because port 22 is reserved for the host. If we don't change the `SSH_PORT` setting in Gitea's config, the clone URLs it generates will be wrong.
3.  **Persistence**: Deleting a container does not delete its data if volumes are used, which is critical for databases.


