# Gitea Deployment

**Student:** Wren
**Student ID:** 2023905416

## Description
Deployed Gitea with PostgreSQL using Docker Compose.

## Steps
1. Created `docker-compose.yml` with Gitea and PostgreSQL.
2. Configured healthcheck and dependency.
3. Set up port mapping: Web on :3000, SSH on :2222.
4. Ran `docker-compose up -d`.
5. Completed web install at http://localhost:3000.
6. Added SSH key and tested clone.

## Verification
- Web UI: `curl -I http://localhost:3000` → HTTP 200
- SSH: `ssh -T git@localhost -p 2222` → success
- Git clone/push works

## Issues
- Initially had weak password → changed to strong one.
- Fixed port mapping for SSH.
