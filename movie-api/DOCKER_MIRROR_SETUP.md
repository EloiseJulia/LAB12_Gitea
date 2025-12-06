# Docker 镜像源配置指南 (macOS)

## 问题
Docker 镜像拉取失败，因为当前配置的镜像源（ustc.edu.cn）无法访问。

## 解决方案：在 Docker Desktop 中配置镜像源

### 方法 1: 通过 Docker Desktop GUI 配置（推荐）

1. **打开 Docker Desktop**
2. **点击右上角的设置图标（齿轮）**
3. **选择 "Docker Engine"**
4. **在 JSON 配置中添加或修改 `registry-mirrors`**：

```json
{
  "builder": {
    "gc": {
      "defaultKeepStorage": "20GB",
      "enabled": true
    }
  },
  "experimental": false,
  "registry-mirrors": [
    "https://9cpn8tt6.mirror.aliyuncs.com",
    "https://registry.docker-cn.com",
    "https://mirror.ccs.tencentyun.com",
    "https://docker.m.daocloud.io",
    "https://hub-mirror.c.163.com",
    "https://mirror.baidubce.com"
  ]
}
```

5. **点击 "Apply & Restart"**
6. **等待 Docker 重启完成**

### 方法 2: 直接编辑配置文件

```bash
# 在 macOS 上，Docker Desktop 的配置文件位置
open ~/Library/Containers/com.docker.docker/Data/database/com.docker.driver.amd64-linux/Docker.qcow2

# 或者直接编辑（如果存在）
nano ~/.docker/daemon.json
```

**注意：** 在 macOS 上，Docker Desktop 使用虚拟机，配置可能不在标准位置。

### 验证配置

重启 Docker Desktop 后，运行：

```bash
docker info | grep -A 10 "Registry Mirrors"
```

应该看到新的镜像源列表。

### 测试镜像拉取

```bash
# 测试拉取镜像
docker pull maven:3.9-eclipse-temurin-17
docker pull eclipse-temurin:17-jre-alpine
```

如果成功，继续执行：

```bash
cd /Users/Zhuanz/Desktop/2025_autumn/lab12_-gitea/movie-api
docker compose up --build
```

## 如果镜像源仍然无法使用

### 临时解决方案：使用官方源（如果网络允许）

如果学校网络允许访问 Docker Hub，可以临时移除镜像源配置，直接使用官方源。

### 或者：使用其他镜像源

尝试这些镜像源：

- `https://dockerproxy.com`
- `https://docker.nju.edu.cn`
- `https://docker.mirrors.sjtug.sjtu.edu.cn`

## 常见问题

**Q: 配置后仍然无法拉取镜像？**

A: 
1. 确保 Docker Desktop 已完全重启
2. 检查网络连接
3. 尝试使用 VPN（如果允许）
4. 联系网络管理员

**Q: 如何知道哪个镜像源最快？**

A: Docker 会自动按顺序尝试镜像源，选择第一个可用的。你可以将最快的镜像源放在列表最前面。

