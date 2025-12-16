# Gitea Git Server Deployment

**Student:** zima
**Student ID:** 2023902042  
**Date:** 12.14

## Project Description

This project deploys a self-hosted Gitea Git server, providing code hosting functionality similar to GitHub/Gitee. Gitea is a lightweight Git service that can be deployed on your own server.

## Architecture

### Service Components
1. **PostgreSQL 15** - Database, stores metadata
2. **Gitea** - Git server and web interface

### Port Mappings
- Web UI: `http://localhost:3000`
- SSH Git: `ssh://git@localhost:2222/username/repo.git`
- HTTP Git: `http://localhost:3000/username/repo.git`

### Data Persistence
- `gitea-postgres-data`: PostgreSQL database data
- `gitea-data`: Gitea configuration and repository data

## Deployment Instructions

### Prerequisites

- Docker Engine 20.10+
- Docker Compose 2.0+
- Git client
- SSH client

### Step 1: Clone and Setup

```bash
# Clone repository (assuming you're on your branch)
git clone https://gitee.com/professor_baptiste/lab12_-gitea.git
cd lab12_-gitea
git checkout 2023902042

# Create environment file
cp .env.example .env