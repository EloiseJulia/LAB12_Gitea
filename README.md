# Gitea Deployment

**Student:** Lucas
**Student ID:** 2023901562
**Date:** November 26, 2025

## Project Description

This project documents the deployment of a self-hosted Git service, Gitea, using Docker Compose. The setup utilizes two containers: one for the **Gitea application** and one for a **PostgreSQL database**. The primary goal was to establish a stable, persistent, and fully accessible Git platform (both via HTTP and SSH) for version control.

## Architecture

The deployment consists of the following components defined in `docker-compose.yml`:

* **Services:**
    * `gitea_app`: Uses the `gitea/gitea:latest` image.
    * `gitea_db`: Uses the `postgres:15-alpine` image.
* **Ports:**
    * HTTP/Web Access: Host port `3000` is mapped to container port `3000`.
    * SSH Access: Host port `2222` is mapped to container port `22`.
* **Volumes:**
    * `lab12-work_gitea_data`: Used for Gitea configuration and repository storage.
    * `lab12-work_postgres_data`: Used for persistent PostgreSQL database files.
* **Networking:** All services are connected via the default Docker bridge network (`lab12-work_gitea_net`).

## Deployment Instructions

### Prerequisites

* Docker and Docker Compose installed (version 2 or higher).
* A pre-configured `.env` file containing strong passwords for the database (`POSTGRES_PASSWORD`), user (`POSTGRES_USER`), and database name (`POSTGRES_DB`).

### Step 1: Clone and Setup

```bash
# Clone the repository (if necessary, otherwise skip)
# cd ~/lab12-work

# Create the .env file from the example
cp .env.example .env

# Edit the .env file to set secure credentials
nano .env
