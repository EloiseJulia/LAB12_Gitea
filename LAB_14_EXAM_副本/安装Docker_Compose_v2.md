# 在虚拟机中安装 Docker Compose v2 指南

## 📋 概述

Docker Compose v2 是 Docker CLI 的插件，使用 `docker compose` 命令（注意是空格，不是连字符）。本指南将帮助你在 Linux 虚拟机中安装 Docker Compose v2。

---

## 🔍 检查当前版本

首先检查是否已安装 Docker Compose：

```bash
# 检查 Docker Compose v2（推荐方式）
docker compose version

# 如果显示版本号（如 v2.x.x），说明已安装 v2
# 如果显示 "command not found"，需要安装
```

**区分 v1 和 v2：**
- v1 使用：`docker-compose`（带连字符）
- v2 使用：`docker compose`（空格）

---

## 🚀 安装方法

### 方法 1: 通过 Docker 官方仓库安装（推荐）

这是最简单且推荐的方法，适用于大多数 Linux 发行版。

#### 步骤 1: 安装 Docker Engine

如果还没有安装 Docker，先安装 Docker Engine：

**Ubuntu/Debian:**
```bash
# 更新包索引
sudo apt-get update

# 安装必要的依赖
sudo apt-get install -y \
    ca-certificates \
    curl \
    gnupg \
    lsb-release

# 添加 Docker 官方 GPG 密钥
sudo mkdir -p /etc/apt/keyrings
curl -fsSL https://download.docker.com/linux/ubuntu/gpg | sudo gpg --dearmor -o /etc/apt/keyrings/docker.gpg

# 设置仓库
echo \
  "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] https://download.docker.com/linux/ubuntu \
  $(lsb_release -cs) stable" | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null

# 安装 Docker Engine
sudo apt-get update
sudo apt-get install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin
```

**CentOS/RHEL/Fedora:**
```bash
# 安装必要的依赖
sudo yum install -y yum-utils

# 添加 Docker 仓库
sudo yum-config-manager --add-repo https://download.docker.com/linux/centos/docker-ce.repo

# 安装 Docker Engine 和 Compose 插件
sudo yum install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin

# 启动 Docker 服务
sudo systemctl start docker
sudo systemctl enable docker
```

#### 步骤 2: 验证安装

```bash
# 检查 Docker 版本
docker --version

# 检查 Docker Compose v2 版本
docker compose version

# 应该显示类似：
# Docker Compose version v2.xx.x
```

---

### 方法 2: 单独安装 Compose 插件（如果已安装 Docker）

如果已经安装了 Docker Engine，但缺少 Compose 插件：

**Ubuntu/Debian:**
```bash
sudo apt-get update
sudo apt-get install -y docker-compose-plugin
```

**CentOS/RHEL/Fedora:**
```bash
sudo yum install -y docker-compose-plugin
```

**验证：**
```bash
docker compose version
```

---

### 方法 3: 手动安装插件（高级用户）

如果上述方法不可用，可以手动下载并安装：

```bash
# 创建插件目录
mkdir -p ~/.docker/cli-plugins/

# 下载 Docker Compose v2（替换为最新版本号）
# 访问 https://github.com/docker/compose/releases 查看最新版本
DOCKER_COMPOSE_VERSION="v2.24.0"
curl -SL "https://github.com/docker/compose/releases/download/${DOCKER_COMPOSE_VERSION}/docker-compose-linux-x86_64" -o ~/.docker/cli-plugins/docker-compose

# 添加执行权限
chmod +x ~/.docker/cli-plugins/docker-compose

# 验证
docker compose version
```

**注意：** 如果使用系统级安装（所有用户可用）：
```bash
# 使用系统级目录
sudo mkdir -p /usr/local/lib/docker/cli-plugins
sudo curl -SL "https://github.com/docker/compose/releases/download/${DOCKER_COMPOSE_VERSION}/docker-compose-linux-x86_64" -o /usr/local/lib/docker/cli-plugins/docker-compose
sudo chmod +x /usr/local/lib/docker/cli-plugins/docker-compose
```

---

## ✅ 验证安装

安装完成后，运行以下命令验证：

```bash
# 1. 检查版本
docker compose version

# 2. 测试基本功能
docker compose --help

# 3. 如果项目中有 docker-compose.yml，可以测试
cd /path/to/your/project
docker compose config
```

**预期输出示例：**
```
Docker Compose version v2.24.0
```

---

## 🔧 配置用户权限（可选但推荐）

为了避免每次使用 `sudo`，将当前用户添加到 `docker` 组：

```bash
# 添加用户到 docker 组
sudo usermod -aG docker $USER

# 重新登录或执行以下命令使更改生效
newgrp docker

# 验证（应该不需要 sudo）
docker ps
docker compose version
```

---

## 🆚 从 v1 迁移到 v2

如果你之前使用的是 `docker-compose`（v1），迁移很简单：

1. **卸载旧版本（可选）：**
   ```bash
   # Ubuntu/Debian
   sudo apt-get remove docker-compose
   
   # 或如果通过 pip 安装
   pip uninstall docker-compose
   ```

2. **安装 v2**（使用上面的方法）

3. **更新脚本和命令：**
   - 将 `docker-compose` 替换为 `docker compose`
   - 语法基本相同，但有一些细微差别

**主要区别：**
- v1: `docker-compose up`
- v2: `docker compose up`
- v2 性能更好，与 Docker CLI 集成更紧密

---

## 🐛 常见问题排查

### 问题 1: `docker compose: command not found`

**解决方案：**
```bash
# 检查插件是否在正确位置
ls -la ~/.docker/cli-plugins/
# 或
ls -la /usr/local/lib/docker/cli-plugins/

# 检查 Docker 版本（需要 Docker 20.10+）
docker --version

# 重新安装插件
sudo apt-get install --reinstall docker-compose-plugin
```

### 问题 2: 权限被拒绝

**解决方案：**
```bash
# 添加用户到 docker 组
sudo usermod -aG docker $USER
newgrp docker

# 或使用 sudo（不推荐）
sudo docker compose version
```

### 问题 3: 版本不匹配

**解决方案：**
```bash
# 更新 Docker 和 Compose 插件
sudo apt-get update
sudo apt-get upgrade docker-ce docker-ce-cli containerd.io docker-compose-plugin
```

### 问题 4: 网络问题（无法下载）

如果在国内网络环境，可以使用镜像源：

**Ubuntu/Debian 使用阿里云镜像：**
```bash
# 备份原配置
sudo cp /etc/apt/sources.list /etc/apt/sources.list.bak

# 使用阿里云镜像（以 Ubuntu 20.04 为例）
sudo sed -i 's/archive.ubuntu.com/mirrors.aliyun.com/g' /etc/apt/sources.list
sudo sed -i 's/security.ubuntu.com/mirrors.aliyun.com/g' /etc/apt/sources.list

# 更新
sudo apt-get update
```

---

## 📚 使用示例

安装完成后，你可以使用以下命令：

```bash
# 启动服务
docker compose up -d

# 查看状态
docker compose ps

# 查看日志
docker compose logs -f

# 停止服务
docker compose down

# 构建并启动
docker compose up --build

# 验证配置文件
docker compose config
```

---

## 🔗 参考资源

- [Docker Compose 官方文档](https://docs.docker.com/compose/)
- [Docker Compose GitHub 发布页面](https://github.com/docker/compose/releases)
- [Docker 安装指南](https://docs.docker.com/engine/install/)

---

## ✅ 快速检查清单

安装完成后，确认以下项目：

- [ ] `docker --version` 显示 Docker 版本
- [ ] `docker compose version` 显示 v2.x.x
- [ ] `docker compose --help` 显示帮助信息
- [ ] 可以运行 `docker compose config`（如果有 docker-compose.yml）
- [ ] 用户已添加到 docker 组（可选但推荐）

---

**安装完成后，你就可以使用 `docker compose` 命令来管理你的容器服务了！** 🎉



