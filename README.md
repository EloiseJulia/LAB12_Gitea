# Gitea Docker 部署

使用 Docker Compose 部署 Gitea（自托管 Git 服务）的完整配置，包含 PostgreSQL 数据库。

## 功能特性

- **Gitea**: 最新版本的 Gitea Git 服务
- **PostgreSQL**: PostgreSQL 15 Alpine 作为数据库后端
- **Docker Compose**: 一键部署
- **健康检查**: 自动数据库健康监控
- **持久化存储**: 数据库和 Gitea 数据的数据卷

## 前置要求

- Docker Engine 20.10 或更高版本
- Docker Compose 2.0 或更高版本

## 快速开始

1. **克隆或下载此仓库**

2. **创建环境变量文件**

   `.env` 文件应该已经创建并包含默认值。如果没有，请创建包含以下变量的文件：

   ```env
   # PostgreSQL 数据库配置
   POSTGRES_USER=gitea
   POSTGRES_PASSWORD=gitea_db_password
   POSTGRES_DB=gitea

   # Gitea 用户配置
   USER_UID=501
   USER_GID=20

   # Gitea 数据库连接配置
   GITEA__database__DB_TYPE=postgres
   GITEA__database__HOST=db:5432
   GITEA__database__NAME=gitea
   GITEA__database__USER=gitea
   GITEA__database__PASSWD=gitea_db_password

   # Gitea 服务器配置
   GITEA__server__ROOT_URL=http://localhost:3000
   GITEA__server__SSH_PORT=2222
   ```

3. **启动服务**

   ```bash
   docker compose up -d
   ```

4. **访问 Gitea**

   在浏览器中打开 `http://localhost:3000`

   完成初始设置向导以配置您的 Gitea 实例。

## 配置说明

### 环境变量

编辑 `.env` 文件以自定义您的部署：

- **POSTGRES_USER**: PostgreSQL 数据库用户
- **POSTGRES_PASSWORD**: PostgreSQL 数据库密码（生产环境请务必修改！）
- **POSTGRES_DB**: PostgreSQL 数据库名称
- **USER_UID/GID**: 文件权限的用户 ID 和组 ID
- **GITEA__server__ROOT_URL**: Gitea 实例的公共 URL
- **GITEA__server__SSH_PORT**: Git 操作的 SSH 端口

### 端口

- **3000**: HTTP Web 界面
- **2222**: Git 操作的 SSH 端口

### 数据卷

- `postgres_data`: PostgreSQL 数据库文件
- `gitea_data`: Gitea 应用程序数据、仓库和配置

## 管理命令

### 启动服务
```bash
docker compose up -d
```

### 停止服务
```bash
docker compose down
```

### 查看日志
```bash
docker compose logs -f
```

### 检查服务状态
```bash
docker compose ps
```

### 重启服务
```bash
docker compose restart
```

## 安全注意事项

⚠️ **重要提示**: `.env` 文件中的默认密码仅用于开发环境。生产环境部署时请：

1. 将 `POSTGRES_PASSWORD` 更改为强密码
2. 将 `GITEA__database__PASSWD` 设置为与 PostgreSQL 密码一致
3. 通过配置反向代理（nginx、Traefik 等）使用 HTTPS
4. 将 `GITEA__server__ROOT_URL` 更新为您的实际域名

## 故障排除

### 数据库连接错误

如果遇到数据库连接错误：

1. 检查数据库容器是否健康：
   ```bash
   docker compose ps
   ```

2. 验证环境变量是否正确设置：
   ```bash
   docker compose config
   ```

3. 查看数据库日志：
   ```bash
   docker compose logs db
   ```

### 端口冲突

如果端口 3000 或 2222 已被占用，请在 `docker-compose.yml` 中修改端口映射：

```yaml
ports:
  - "3001:3000"  # 将 3000 改为 3001
  - "2223:22"    # 将 2222 改为 2223
```

别忘了相应地更新 `.env` 文件中的 `GITEA__server__ROOT_URL`。

## 备份与恢复

### 备份

```bash
# 备份 Gitea 数据
docker run --rm -v lab12_gitea_data:/data -v $(pwd):/backup alpine tar czf /backup/gitea_backup.tar.gz /data

# 备份 PostgreSQL 数据
docker run --rm -v lab12_postgres_data:/data -v $(pwd):/backup alpine tar czf /backup/postgres_backup.tar.gz /data
```

### 恢复

```bash
# 恢复 Gitea 数据
docker run --rm -v lab12_gitea_data:/data -v $(pwd):/backup alpine tar xzf /backup/gitea_backup.tar.gz -C /

# 恢复 PostgreSQL 数据
docker run --rm -v lab12_postgres_data:/data -v $(pwd):/backup alpine tar xzf /backup/postgres_backup.tar.gz -C /
```

## 许可证

此部署配置按原样提供。Gitea 本身采用 MIT 许可证。

## 支持

有关 Gitea 相关问题，请访问：
- [Gitea 文档](https://docs.gitea.io/)
- [Gitea GitHub](https://github.com/go-gitea/gitea)

