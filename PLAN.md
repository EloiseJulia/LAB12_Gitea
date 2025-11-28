# Architecture Plan - Gitea Deployment

**Student:** Tracy 
**Student ID:** 2023905331
1. Services Needed

PostgreSQL Database:

    Docker image: postgres:15-alpine

    Service name: db

    Why this image? Official PostgreSQL image, lightweight Alpine version, recommended for production environments

Gitea Application:

    Docker image: gitea/gitea:latest

    Service name: gitea

    Why this image? Official Gitea image, optimized for Docker containerization

2. Environment Variables

PostgreSQL requires:

    POSTGRES_USER - Database username

    POSTGRES_PASSWORD - Database password

    POSTGRES_DB - Database name

Gitea requires:

    GITEA__database__DB_TYPE - Database type (postgres)

    GITEA__database__HOST - Database host (db:5432)

    GITEA__database__NAME - Database name (must match PostgreSQL)

    GITEA__database__USER - Database user (must match PostgreSQL)

    GITEA__database__PASSWD - Database password (must match PostgreSQL)

    GITEA__server__ROOT_URL - Application root URL

    GITEA__server__SSH_PORT - SSH port inside container

    USER_UID - User ID for file permissions

    USER_GID - Group ID for file permissions

Critical question: If POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD, Gitea cannot connect to the database and will fail to start.
3. Volumes

PostgreSQL volume:

    Volume name: postgres-data

    Container path: /var/lib/postgresql/data

    What is stored here? Database tables, user data, configuration, and transaction logs

Gitea volume:

    Volume name: gitea-data

    Container path: /data

    What is stored here? Git repositories, user uploaded files, Gitea configuration, and session data

Question: Without volumes, all data would be lost when containers are destroyed (ephemeral storage).
4. Networking

How Gitea reaches PostgreSQL:

    Database hostname in Gitea config: db (Docker Compose service name)

    Why not use "localhost"? Each container has its own network namespace

    Why not use IP address? IP addresses can change, service names are stable

Network name: gitea-network (custom bridge network)
5. Startup Order

Which service starts first? PostgreSQL must start first to ensure database is available when Gitea starts.

How to ensure database is ready before Gitea starts?

    Use healthcheck with pg_isready command for PostgreSQL

    Configure depends_on with condition: service_healthy in Gitea service

    Healthcheck retries until database accepts connections

What happens if Gitea starts before PostgreSQL? Gitea will fail to connect to database, resulting in startup failure and continuous restart attempts.
6. Port Mappings

Gitea Web UI:

    Container port: 3000

    Host port: 3000

Gitea SSH:

    Container port: 22

    Host port: 2222

    Why can't we use port 22 on host? Port 22 is already used by system SSH service on the host machine

PostgreSQL:

    Container port: 5432

    Host port: Not exposed (internal only for security)

    Why not exposed? Database should only be accessible by Gitea container, not from host or external network
