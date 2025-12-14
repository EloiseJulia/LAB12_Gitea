# Gitea Docker Deployment

A complete Docker Compose setup for deploying Gitea, a self-hosted Git service, with PostgreSQL database.

## Features

- **Gitea**: Latest version of Gitea Git service
- **PostgreSQL**: PostgreSQL 15 Alpine as the database backend
- **Docker Compose**: Easy deployment with a single command
- **Health Checks**: Automatic database health monitoring
- **Persistent Storage**: Data volumes for database and Gitea data

## Prerequisites

- Docker Engine 20.10 or later
- Docker Compose 2.0 or later

## Quick Start

1. **Clone or download this repository**

2. **Create environment file**

   The `.env` file should already be created with default values. If not, create it with the following variables:

   ```env
   # PostgreSQL Database Configuration
   POSTGRES_USER=gitea
   POSTGRES_PASSWORD=gitea_db_password
   POSTGRES_DB=gitea

   # Gitea User Configuration
   USER_UID=501
   USER_GID=20

   # Gitea Database Connection Configuration
   GITEA__database__DB_TYPE=postgres
   GITEA__database__HOST=db:5432
   GITEA__database__NAME=gitea
   GITEA__database__USER=gitea
   GITEA__database__PASSWD=gitea_db_password

   # Gitea Server Configuration
   GITEA__server__ROOT_URL=http://localhost:3000
   GITEA__server__SSH_PORT=2222
   ```

3. **Start the services**

   ```bash
   docker compose up -d
   ```

4. **Access Gitea**

   Open your browser and navigate to `http://localhost:3000`

   Complete the initial setup wizard to configure your Gitea instance.

## Configuration

### Environment Variables

Edit the `.env` file to customize your deployment:

- **POSTGRES_USER**: PostgreSQL database user
- **POSTGRES_PASSWORD**: PostgreSQL database password (change this in production!)
- **POSTGRES_DB**: PostgreSQL database name
- **USER_UID/GID**: User ID and Group ID for file permissions
- **GITEA__server__ROOT_URL**: Public URL of your Gitea instance
- **GITEA__server__SSH_PORT**: SSH port for Git operations

### Ports

- **3000**: HTTP web interface
- **2222**: SSH for Git operations

### Volumes

- `postgres_data`: PostgreSQL database files
- `gitea_data`: Gitea application data, repositories, and configuration

## Management Commands

### Start services
```bash
docker compose up -d
```

### Stop services
```bash
docker compose down
```

### View logs
```bash
docker compose logs -f
```

### Check service status
```bash
docker compose ps
```

### Restart services
```bash
docker compose restart
```

## Security Notes

⚠️ **Important**: The default password in `.env` is for development only. For production deployments:

1. Change `POSTGRES_PASSWORD` to a strong password
2. Change `GITEA__database__PASSWD` to match the PostgreSQL password
3. Use HTTPS by configuring a reverse proxy (nginx, Traefik, etc.)
4. Update `GITEA__server__ROOT_URL` to your actual domain

## Troubleshooting

### Database connection errors

If you see database connection errors:

1. Check that the database container is healthy:
   ```bash
   docker compose ps
   ```

2. Verify environment variables are set correctly:
   ```bash
   docker compose config
   ```

3. Check database logs:
   ```bash
   docker compose logs db
   ```

### Port conflicts

If ports 3000 or 2222 are already in use, modify the port mappings in `docker-compose.yml`:

```yaml
ports:
  - "3001:3000"  # Change 3000 to 3001
  - "2223:22"    # Change 2222 to 2223
```

Don't forget to update `GITEA__server__ROOT_URL` in `.env` accordingly.

## Backup and Restore

### Backup

```bash
# Backup Gitea data
docker run --rm -v lab12_gitea_data:/data -v $(pwd):/backup alpine tar czf /backup/gitea_backup.tar.gz /data

# Backup PostgreSQL data
docker run --rm -v lab12_postgres_data:/data -v $(pwd):/backup alpine tar czf /backup/postgres_backup.tar.gz /data
```

### Restore

```bash
# Restore Gitea data
docker run --rm -v lab12_gitea_data:/data -v $(pwd):/backup alpine tar xzf /backup/gitea_backup.tar.gz -C /

# Restore PostgreSQL data
docker run --rm -v lab12_postgres_data:/data -v $(pwd):/backup alpine tar xzf /backup/postgres_backup.tar.gz -C /
```

## License

This deployment configuration is provided as-is. Gitea itself is licensed under the MIT License.

## Support

For Gitea-specific issues, visit:
- [Gitea Documentation](https://docs.gitea.io/)
- [Gitea GitHub](https://github.com/go-gitea/gitea)

