# Gitea Deployment

**Student:** Katie
**Student ID:** 2023905318
**Date:** 2025-11-26

## Project Description
This project deploys a self-hosted Git service using **Gitea** and **PostgreSQL** via Docker Compose. It provides a private, secure, and customizable alternative to public Git hosting services like GitHub or Gitee. The deployment includes a full-featured Web UI for repository management and a custom SSH configuration to allow secure Git operations over SSH without conflicting with the host system's SSH daemon. This setup is designed to be portable, persistent, and easy to deploy in any Docker environment.
## Architecture

The architecture consists of two main services orchestrated by Docker Compose, communicating over a private bridge network:



1.  **Services**:
    * `gitea`: The application service running the latest official Gitea image. It handles web requests and Git operations.
    * `db`: The database service running PostgreSQL 15 (alpine version), used by Gitea to store metadata, users, and settings. It is only accessible internally by the Gitea service.

2.  **Ports Strategy**:
    * **Web UI**: Host port `3000` is mapped to container port `3000`. Accessible at `http://localhost:3000`.
    * **SSH Access**: Host port `2222` is mapped to container port `22`. This is a critical configuration to avoid conflict with the host's default SSH port (22). Git clone URLs will use `ssh://git@localhost:2222/...`.

3.  **Persistence (Volumes)**:
    * `gitea-data`: A named volume mounted to `/data` inside the Gitea container, storing repositories, Git LFS objects, and custom configurations.
    * `postgres-data`: A named volume mounted to `/var/lib/postgresql/data` inside the DB container, ensuring database persistence across restarts.

## Deployment Instructions

### Prerequisites

* Docker (version 20.10+) and Docker Compose (version 2.0+ or legacy 1.29+).
* Git installed on the host machine.
* Basic understanding of terminal commands.

### Step 1: Clone and Setup

Clone the repository to your local machine and enter the directory.

```bash
git clone https://gitee.com/professor_baptiste/lab12_-gitea.git
mkdir -p ~/lab12-work
cd ~/lab12-work
touch docker-compose.yml
touch .env.example
touch .gitignore
touch README.md
touch PLAN.md
```
### Step 2: Configuration

Create a .env file from the provided template to configure environment variables and set secure passwords.and made Plan.md,.gitignore,docker-compose

```bash
nano PLAN.md
nano .env.example
cp .env.example .env
# 'changeme_placeholder' values with the my password
nano .env
nano .gitignore
nano docker-compose.yml
# Inspection configuration
docker compose config
```

### Step 3: Deploy

Start the services in detached mode using Docker Compose. Gitea is configured to wait until the database is healthy before starting.

```bash
docker compose up -d
```

### step 4:Initial Setup   
* Go to http://localhost:3000.
* The Gitea installation page. 
* The database configuration .
* To Admin Account Settings and create an administrator account ( username: katie).
* Click the Install Gitea button .

### Step 5: SSH Configuration

To enable Git operations via SSH, to add the public SSH key to Gitea.

1. **Generate an SSH key:**
```bash
ssh-keygen -t ed25519 -C "gitea_admin"
```
2. **Copy public key:**
```bash
cat ~/.ssh/id_ed25519.pub
```
3. **Add key to Gitea:**

* Log in to the Gitea Web UI.
* Go to Settings-SSH / GPG Keys.
* Add Key, give it a name(katie), paste public key content

## Testing
### Test SSH Access
Verify SSH connectivity to the Gitea server on the custom port.
```bash
ssh -T -p 2222 git@localhost
```

## Test Git Operations
```bash 
git clone ssh://git@localhost:2222/admin/test.git
cd test
echo "Test" >> README.md
echo "test" >> file.txt
git add README.md
git add file.txt
git commit -m "Test"
git push origin main
```
## Troubleshooting
### Problem 1: SSH Connection Refused on Port 22

* Symptom: Trying to clone using a standard SSH URL resulted in "Connection refused" or prompted for the host system's user password. 
* Cause: The command was trying to connect to the host's default SSH port (22), which is managed by the system's SSH daemon, not the Gitea container. 
* Solution: I ensured that my docker-compose.yml correctly mapped host port 2222 to container port 22. I then had to exclusively use the -p 2222 flag for SSH commands or use the specific URL provided by Gitea

### Problem 2: Gitea Failed to Connect to Database on Startup

* Symptom: The Gitea container logs showed errors like "dial tcp: lookup db on ...: no such host" or "connection refused" immediately after docker compose up. 
* Cause: The Gitea service was attempting to start and connect to the database before the PostgreSQL service was fully initialized and ready to accept connections.
* Solution: I implemented a healthcheck in the db service definition in docker-compose.yml using pg_isready. I then added depends_on: db: condition: service_healthy to the gitea service. This forced Gitea to wait until Postgres reported it was healthy before starting.
### Problem 3: Data Lost After Container Restart

* Symptom: After running docker compose down and then docker compose up -d, all my repositories, users, and configurations were gone, and I had to reinstall Gitea. 
* Cause: I had not initially configured volumes in my docker-compose.yml. Without volumes, data inside containers is ephemeral and is lost when the container is removed.
* Solution: I defined two named volumes, gitea-data and postgres-data, at the top level of docker-compose.yml and mounted them to the appropriate data directories inside the gitea (/data) and db (/var/lib/postgresql/data) services, ensuring data persistence.

## Security Considerations

1. **Non-Root User**: The Gitea container is configured to run as a non-root user (UID:GID 1000:1000) by setting USER_UID and USER_GID environment variables. This reduces the potential impact of a security vulnerability in Gitea.

2.**Secrets Management**: Sensitive data, such as database passwords, are not hardcoded in the docker-compose.yml file. Instead, they are stored in a separate .env file, which is excluded from version control via .gitignore.

3.**Network Isolation**: The PostgreSQL database service is on a private Docker network and does not expose its port (5432) to the host machine. It is only accessible by the Gitea service within the container network.
## What I Learned
This exercise was a highly valuable simulation of a real-world DevOps task. I learned that deploying an application is far more than just running a container; it involves careful planning of networking, storage, and service dependencies. The most significant technical challenge was understanding and configuring the SSH port mapping. I realized that simply exposing a port isn't enough; I had to understand the difference between the host's SSH daemon and the container's internal SSH server, and how to direct traffic correctly using a custom port.

Another key takeaway was the importance of robust service orchestration. My initial attempts failed because Gitea started too quickly. Learning to use Docker Compose's healthcheck and depends_on features to create a reliable startup sequence was a crucial lesson in building resilient systems. It showed me that assuming services will just "work" together is not a viable strategy for production deployments.

Finally, this project reinforced the importance of security by design. Implementing practices like running as a non-root user, hiding the database behind a private network, and managing secrets with .env files are no longer just theoretical concepts for me, but practical skills I've applied. Writing this documentation also highlighted the importance of clear communication in DevOps, ensuring that the deployment is repeatable and understandable by others.