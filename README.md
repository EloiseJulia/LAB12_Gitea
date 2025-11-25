# LAB12_Gitea

**Student:** Charles
**Student ID:** 2023900902

#### Description
This project deploys a production-ready Git service (Gitea) using Docker Compose. It includes a PostgreSQL database backend, persistent storage, and custom SSH port configuration to run alongside the host system.

The goal is to demonstrate infrastructure-as-code skills by deploying a multi-container application with complex networking requirements.

#### Software Architecture

**Services:**
1.  **Gitea (`gitea-app`)**: The main web application and Git server.
2.  **PostgreSQL (`gitea-db`)**: Stores user data, repositories metadata, and configurations.

**Networking:**
*   **Network**: `gitea-net` (Bridge driver).
*   **Web Port**: Host `3000` -> Container `3000`.
*   **SSH Port**: Host `2222` -> Container `22`. (Mapped to avoid conflict with host SSH).

**Persistence:**
*   `postgres-data`: Persists database files.
*   `gitea-data`: Persists git repositories and custom configuration.

#### Installation

1.  **Clone the repository**
    ```bash
    git clone https://gitee.com/professor_baptiste/lab12_-gitea.git
    cd lab12_-gitea
    ```

2.  **Configure Environment**
    Create the `.env` file from the template:
    ```bash
    cp .env.example .env
    # Note: .env contains secrets and is ignored by git
    ```

3.  **Start Services**
    ```bash
    docker compose up -d
    ```

#### Instructions

**1. Initial Setup**
*   Open browser to `http://localhost:3000`.
*   Click **"Install Gitea"**.
    *   *Note: Database configuration is automatically loaded from environment variables.*
*   Register the first user (`admin`) which becomes the system administrator.

**2. SSH Configuration**
*   Generate SSH key on host: `ssh-keygen -t ed25519`.
*   Add public key (`cat ~/.ssh/id_ed25519.pub`) to Gitea: **Settings -> SSH / GPG Keys**.

**3. Cloning Repositories**
*   **HTTP**: `git clone http://localhost:3000/admin/test-repo.git`
*   **SSH**: `git clone ssh://git@localhost:2222/admin/test-repo.git`

#### Testing Results

**Web Connectivity:**
```bash
$ curl -I http://localhost:3000
HTTP/1.1 200 OK
SSH Connectivity:

code
Bash
$ ssh -T git@localhost -p 2222
Hi there, admin! You've successfully authenticated, but Gitea does not provide shell access.
Troubleshooting
Issue 1: Gitea Container Crash Loop (Address already in use)
Symptom: The container kept restarting, logs showed listen tcp :22: bind: address already in use.
Cause: Conflict between the container's built-in OpenSSH server and Gitea's internal SSH server both trying to bind port 22 inside the container.
Solution: Modified docker-compose.yml environment variables to set GITEA__server__START_SSH_SERVER=false. This forces Gitea to use the existing system SSH server inside the container.