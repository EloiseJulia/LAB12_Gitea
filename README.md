# Lab 12 Exercise 2: Gitea Deployment with Docker Compose

Student: Wade

Student ID: 2023903989

Date: 2025-11-26

## 1. Project Description

This project demonstrates the deployment of a self-hosted Git service (Gitea) paired with a PostgreSQL database using Docker Compose. The setup simulates a production environment featuring:

- **Service Orchestration**: Managing dependencies between the application and database.
- **Data Persistence**: Ensuring user data and repositories survive container restarts.
- **Custom Networking**: Isolating the database from external access.
- **SSH Port Mapping**: Solving port conflicts between the host and container.

## 2. Architecture

### Services

| **Service** | **Image**            | **Internal Port** | **Host Port** | **Description**                                              |
| ----------- | -------------------- | ----------------- | ------------- | ------------------------------------------------------------ |
| **db**      | `postgres:15-alpine` | 5432              | (Not Exposed) | Database backend. Only accessible by Gitea via Docker network. |
| **gitea**   | `gitea/gitea:latest` | 3000              | **3000**      | Web Interface.                                               |
| **gitea**   | `gitea/gitea:latest` | 22                | **2222**      | SSH Passthrough for Git operations.                          |

### Volumes & Network

- **Network**: `gitea-net` (Bridge network for internal communication).
- **Volumes**:
  - `postgres-data`: Persists database records.
  - `gitea-data`: Persists Git repositories and configuration.

## 3. Deployment Instructions

### Prerequisites

- Docker & Docker Compose installed.
- Git installed.

### Step 1: Configuration

The project uses environment variables for security.

1. Copy the example file:

   ```
   cp .env.example .env
   ```

2. Edit `.env` and set a strong password for `POSTGRES_PASSWORD` and `GITEA__database__PASSWD`.

### Step 2: Launch Services

Start the containers in detached mode:

```
docker compose up -d
```

### Step 3: Initialization

1. Visit `http://localhost:3000`.
2. The installation page will appear (pre-filled with `.env` values).
3. Register the first user (e.g., `admin`), who will automatically become the administrator.

### Step 4: SSH Setup

1. Add your public SSH key (`~/.ssh/id_ed25519.pub`) to **Settings > SSH / GPG Keys** in Gitea.
2. Verify connection: `ssh -T -p 2222 git@localhost`.

## 4. Testing Results

### Web Access

- Command: `curl -I http://localhost:3000`
- Result: **HTTP 200 OK**. Validated via browser access.

### SSH Connectivity

- Command: `ssh -T -p 2222 git@localhost`
- Result: **Authenticated successfully**.

### Data Persistence Test

1. Stopped containers: `docker compose down`.
2. Restarted containers: `docker compose up -d`.
3. **Result**: The `test-repo` created before the restart was still present, confirming that named volumes are working correctly.

## 5. Troubleshooting

### Issue 1: "Connection Refused" on Git Clone

- **Symptom**: `git clone git@localhost:username/repo.git` failed.
- **Cause**: I was trying to connect to port 22 (Host SSH) instead of the Gitea container's mapped port.
- **Solution**: Explicitly used port 2222: `git clone ssh://git@localhost:2222/username/repo.git`.

### Issue 2: Database Connection Error

- **Symptom**: Gitea container kept restarting or logged "Connection refused" to DB.
- **Cause**: Gitea attempted to connect before PostgreSQL was fully initialized.
- **Solution**: Added a `healthcheck` to the `db` service and `depends_on: condition: service_healthy` to the `gitea` service.

## 6. What I Learned

Through this exercise, I mastered the use of **Docker Volumes** to separate data from container lifecycles. I also gained a deep understanding of **Port Mapping**, specifically why mapping `2222:22` is necessary when the host's port 22 is occupied. Finally, I learned how to use `.env` files to manage secrets securely instead of hardcoding passwords in `docker-compose.yml`.