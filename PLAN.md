# Architecture Plan - Gitea Deployment

**Student ID:** 2023905328

## 1. Services
* **PostgreSQL**: Stores Gitea metadata. Using `postgres:15-alpine` for small size.
* **Gitea**: The Git server application. Using `gitea/gitea:latest`.

## 2. Environment Variables
* PostgreSQL needs user, password, and db name.
* Gitea needs database connection details (host, user, pass) matching PostgreSQL.

## 3. Volumes
* `postgres-data`: Persists database files so we don't lose user data on restart.
* `gitea-data`: Persists git repositories and configuration.

## 4. Networking
* Custom bridge network `gitea-net`.
* Gitea connects to DB via hostname `db`.

## 5. Port Mappings
* **Web UI**: Map host 3000 -> container 3000.
* **SSH**: Map host 2222 -> container 22. (Host port 22 is already taken by system SSH).
