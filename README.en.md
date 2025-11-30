# Lab 12 - Exercise 2: Gitea Git Server Deployment

## 🎯 Goal

Deploy a self-hosted Git server (Gitea) using Docker Compose, integrating it with a PostgreSQL database. This exercise focuses on multi-container orchestration, advanced port mapping (Web + SSH), data persistence (Volumes), and service health dependency.

## 🏗️ Project Setup

### Required Files

* `docker-compose.yml`: Defines the two services (`gitea` and `db`).
* `.env.example`: Defines all necessary environment variables (passwords, ports).
* `.gitignore`: Excludes the sensitive `.env` file and other transient data.

### Configuration

All required variables (e.g., `POSTGRES_USER`, `SSH_PORT`, `WEB_PORT`) are defined in the **`.env.example`** file.

* **Web Port:** Mapped from host `3000` to container `3000`.
* **SSH Port:** Mapped from host **`2222`** to container `22`.

## 🚀 Deployment Instructions

Follow these steps to deploy the Gitea server:

### Step 1: Prepare Environment Variables

Copy the example file to `.env` to load the configuration variables locally:

```bash
cp .env.example .env
```

### Step 2: Start the Services

Use Docker Compose to pull the necessary images and start the Gitea stack.

```bash
docker-compose up -d
```

### Step 3: Verify Status

Check the running containers. You should see both `gitea_db` and `gitea_app` running, and the database should transition to a `(healthy)` state.

```bash
docker compose ps
```

### Step 4: Access Gitea and Finalize Setup

1. Web Access: Open your browser and navigate to: `http://localhost:3000`

2. Installation: On the Gitea installation page, configure the database connection:

- Database Type: PostgreSQL

- Host: `db:5432` (Crucial: use the service name `db`)

- Database Name, User, Password: Use the values from your `.env.example` file.

3. Complete Installation: Finish the setup to access your private Git server.

## ⚙️ Service Management

| **Action**        | **Command**              | **Notes**                                                    |
| ----------------- | ------------------------ | ------------------------------------------------------------ |
| **Stop** services | `docker compose stop`    | Preserves container state and data.                          |
| **View** logs     | `docker compose logs -f` | Follows the logs for real-time debugging.                    |
| **Clean** up      | `docker compose down -v` | Stops, removes containers/network, **and deletes all Gitea/DB data** (use with caution). |

## 👥 Author

- Terry - 2023900899
