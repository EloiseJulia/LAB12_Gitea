# Gitea Deployment

**Student:** Yogafire
**Student ID:** 2023901565
**Date:** 11.29

## Project Description
Deploy a self-hosted Gitea Git server with PostgreSQL backend using Docker Compose. Includes web UI and SSH access.

## Architecture
- Services: Gitea (web + SSH), PostgreSQL
- Volumes: gitea-data (repos), postgres-data (metadata)
- Network: gitea-net
- Ports: 3000 (web), 2222 (SSH)

## Deployment Instructions

### Prerequisites
- Docker & Docker Compose installed
- Internet connection to pull images

### Step 1: Setup
```bash
git clone <repo_url>
cd <repo_folder>
cp .env.example .env
nano .env  # Optional: change passwords
