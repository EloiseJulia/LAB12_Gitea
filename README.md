# Gitea Deployment

**Student:** Danny  
**Student ID:** 2023905333  
**Date:** 2025-11-25

## Overview
Deployed a self-hosted Git service using Gitea + PostgreSQL via Docker Compose.

## Architecture
- `gitea`: Web UI + Git SSH (`:3000`, `:2222`)
- `db`: PostgreSQL backend (internal only)
- Named volumes for persistence
- Custom Docker network `gitea_net`

## Deployment

### Prerequisites
- Docker Engine & Docker Compose v2
- Git client

### Steps
```bash
git clone <repo-url>
cd lab12-exercise2-gitea
git checkout 2023905333

cp .env.example .env
# Edit .env: replace 'changeme_...' with strong passwords

docker compose up -d

The local test showing:
danny@danny-VirtualBox:~/桌面/code/lab12_-gitea$ curl -I http://localhost:3000
HTTP/1.1 200 OK
Date: Wed, 26 Nov 2025 06:42:29 GMT

danny@danny-VirtualBox:~/桌面/code/lab12_-gitea$ nc -zv localhost 2222
Connection to localhost (127.0.0.1) 2222 port [tcp/*] succeeded!
danny@danny-VirtualBox:~/桌面/code/lab12_-gitea$ docker compose down -v
[+] Running 5/5
 ✔ Container gitea-app                  Removed                            0.3s 
 ✔ Container gitea-db                   Removed                            0.2s 
 ✔ Volume lab12_-gitea_gitea_           Re...                              0.0s 
 ✔ Volume lab12_-gitea_gitea_postgres_  Removed                            0.1s 
 ✔ Network lab12_-gitea_gitea_net       Removed                            0.1s 
danny@danny-VirtualBox:~/桌面/code/lab12_-gitea$ docker compose up -d
[+] Running 5/5
 ✔ Network lab12_-gitea_gitea_net       Created                            0.1s 
 ✔ Volume lab12_-gitea_gitea_           Cr...                              0.0s 
 ✔ Volume lab12_-gitea_gitea_postgres_  Created                            0.0s 
 ✔ Container gitea-db                   Healthy                            5.8s 
 ✔ Container gitea-app                  Started                            6.2s 

