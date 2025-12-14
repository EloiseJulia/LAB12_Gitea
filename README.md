# Gitea Deployment

**Student:** daniel
**Student ID:** 2023902045


## Project Description

This project deploys a self-hosted Gitea Git server with PostgreSQL database. Gitea provides Git repository hosting with web interface, similar to GitHub or Gitee.

## Architecture

- **Gitea**: Git server with web interface
- **PostgreSQL**: Database for metadata storage
- **Port 3000**: Web UI access
- **Port 2222**: SSH access for Git operations
- **Named Volumes**: Data persistence

## Deployment Instructions

### Prerequisites

- Docker and Docker Compose installed
- Ports 3000 and 2222 available

### Step 1: Clone and Setup

```bash
git clone https://gitee.com/professor_baptiste/lab12_-gitea/blob/2023902045
cd lab12-exercise2-gitea
git checkout 2023902045
