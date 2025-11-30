# LAB12_Gitea

**Student ID:** 2023905328

#### 介绍
本项目使用 Docker Compose 部署生产级 Git 服务（Gitea）。包含 PostgreSQL 数据库后端、持久化存储和自定义 SSH 端口配置。

目标是展示基础设施即代码（Infrastructure as Code）技能，部署具有复杂网络需求的多容器应用。

#### 软件架构

**服务组成：**
1. **Gitea (`gitea-app`)**: 主要的 Web 应用和 Git 服务器
2. **PostgreSQL (`gitea-db`)**: 存储用户数据、仓库元数据和配置信息

**网络配置：**
- **网络**: `gitea-net` (Bridge 驱动)
- **Web 端口**: 主机 `3000` -> 容器 `3000`
- **SSH 端口**: 主机 `2222` -> 容器 `22` (映射以避免与主机 SSH 冲突)

**数据持久化：**
- `postgres-data`: 持久化数据库文件
- `gitea-data`: 持久化 Git 仓库和自定义配置

#### 安装教程

1. **克隆仓库**
    ```bash
    git clone https://gitee.com/professor_baptiste/lab12_-gitea.git
    cd lab12_-gitea
    ```

2. **配置环境变量**
    ```bash
    cp .env.example .env
    # 注意: .env 包含敏感信息，已被 git 忽略
    ```

3. **启动服务**
    ```bash
    docker compose up -d
    ```

#### 使用说明

**1. 初始化设置**
- 浏览器访问 `http://localhost:3000`
- 点击 **"Install Gitea"**
    - *注意: 数据库配置会自动从环境变量加载*
- 注册第一个用户（`admin`），该用户将成为系统管理员

**2. SSH 配置**
- 在主机生成 SSH 密钥: `ssh-keygen -t ed25519`
- 将公钥添加到 Gitea: **Settings -> SSH / GPG Keys**
    ```bash
    cat ~/.ssh/id_ed25519.pub
    ```

**3. 克隆仓库**
- **HTTP**: `git clone http://localhost:3000/admin/test-repo.git`
- **SSH**: `git clone ssh://git@localhost:2222/admin/test-repo.git`

#### 测试结果

**Web 连通性测试:**
```bash
$ curl -I http://localhost:3000
HTTP/1.1 200 OK
```

**SSH 连通性测试:**
```bash
$ ssh -T git@localhost -p 2222
Hi there, admin! You've successfully authenticated, but Gitea does not provide shell access.
```

#### 故障排除

**问题: Gitea 容器崩溃循环 (Address already in use)**
- **症状**: 容器持续重启，日志显示 `listen tcp :22: bind: address already in use`
- **原因**: 容器内置 OpenSSH 服务器与 Gitea 内部 SSH 服务器都尝试绑定端口 22
- **解决方案**: 修改 `docker-compose.yml` 环境变量，设置 `GITEA__server__START_SSH_SERVER=false`，强制 Gitea 使用容器内已有的系统 SSH 服务器
