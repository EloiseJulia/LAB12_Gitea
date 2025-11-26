# Lab 12 Exercise 2: Gitea Deployment Report

**Student:** Katie
**Student ID:** 2023905318
**Date:** 2025-11-26

## 1. Project Overview
This project successfully deploys a self-hosted Git service using **Gitea** and **PostgreSQL** containers orchestrated by Docker Compose. The setup includes persistent storage for data safety and a custom SSH port mapping (host port 2222 to container port 22) to enable secure Git operations over SSH without conflicting with the host system's SSH daemon.

## 2. Architecture Components
- **Services**:
    - `gitea`: The main web application and git server, running the latest official Gitea image. It is accessible via web UI on port 3000 and via SSH on port 2222.
    - `db`: A PostgreSQL 15 database (alpine image) acting as the backend storage for Gitea's metadata. It is accessible only within the internal Docker network.
- **Network**: A custom bridge network named `gitea-net` facilitates secure, internal communication between the Gitea and database services.
- **Persistence**:
    - `gitea-data`: A named volume mounted to `/data` in the Gitea container, storing Git repositories, user uploads, and configurations.
    - `postgres-data`: A named volume mounted to `/var/lib/postgresql/data` in the DB container, persisting database files.

## 3. Deployment Instructions
1.  **Preparation**: Created the necessary configuration files in a working directory, including `docker-compose.yml` for service definitions and `.env` for secure environment variables.
2.  **Configuration**: Configured secure database credentials and essential Gitea environment variables (including database connection details and SSH port settings) in the `.env` file.
3.  **Launch**: Executed `docker-compose up -d` to start the services in the background. The `depends_on` and `healthcheck` configuration ensured Gitea waited for PostgreSQL to be fully ready before starting.
4.  **Initialization**: Accessed the Gitea setup wizard at `http://localhost:3000`. The database configuration was automatically populated from environment variables. Completed the setup by creating an admin account.

## 4. SSH Configuration and Testing
1.  **Key Generation**: Generated an ED25519 SSH key pair on the host machine using `ssh-keygen -t ed25519 -C "gitea_lab_test"`.
2.  **Adding Public Key**: Copied the public key content (`cat ~/.ssh/id_ed25519.pub`) and added it to the Gitea admin user's SSH settings with the key name "**Katie**".
3.  **Connectivity Test**: Verified SSH connectivity by running `ssh -T -p 2222 git@localhost`. Received the successful authentication message: "Hi there, Katie! You've successfully authenticated with the key named katie, but Gitea does not provide shell access.".

## 5. Validation: Git Operations Workflow
1.  **Repository Creation**: Created a new repository named `test` via the Gitea web UI, initialized with a README.
2.  **Cloning**: Successfully cloned the repository using the SSH URL: `git clone ssh://git@localhost:2222/Katie/test.git`.
3.  **Modifying and Pushing**:
    - Entered the cloned directory: `cd test`
    - Added content to `README.md`: `echo "Test" >> README.md`
    - Created a new file: `echo "test" > file.txt`
    - Staged changes: `git add file.txt`
    - Staged changes: `git add README.md`
    - Committed changes: `git commit -m "Test commit"`
    - Pushed changes back to the server: `git push origin main`
4.  **Result**: The push was successful, confirming that full Git read/write operations via SSH on the custom port 2222 are working correctly.

## 6. Reflection
This exercise provided valuable hands-on experience with deploying a multi-container application that requires complex networking and configuration. The most significant learning points were understanding how to map host ports to container ports to avoid conflicts (specifically mapping host port 2222 to container port 22 for SSH) and using Docker Compose's `healthcheck` and `depends_on` features to manage service startup dependencies effectively. Successfully configuring SSH access and performing a full Git workflow validated the entire deployment architecture.