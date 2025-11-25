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