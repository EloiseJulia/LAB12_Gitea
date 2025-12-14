# Docker 镜像加速器配置说明

为了加速 Docker 镜像的下载，建议配置 Docker 镜像加速器。

## 配置方法

### macOS / Linux

编辑或创建 `/etc/docker/daemon.json` 文件（如果不存在）：

```json
{
  "registry-mirrors": [
    "https://docker.mirrors.ustc.edu.cn",
    "https://hub-mirror.c.163.com",
    "https://mirror.baidubce.com"
  ]
}
```

或者使用阿里云镜像加速器（需要登录阿里云获取专属加速地址）：
```json
{
  "registry-mirrors": [
    "https://your-id.mirror.aliyuncs.com"
  ]
}
```

### Windows (Docker Desktop)

1. 打开 Docker Desktop
2. 进入 Settings → Docker Engine
3. 在 JSON 配置中添加：

```json
{
  "registry-mirrors": [
    "https://docker.mirrors.ustc.edu.cn",
    "https://hub-mirror.c.163.com",
    "https://mirror.baidubce.com"
  ]
}
```

4. 点击 "Apply & Restart"

### 配置完成后

重启 Docker 服务：

```bash
# Linux
sudo systemctl restart docker

# macOS (Docker Desktop)
# 通过 Docker Desktop 界面重启
```

验证配置：

```bash
docker info | grep -A 10 "Registry Mirrors"
```

## 常用镜像加速器地址

- 中科大镜像：`https://docker.mirrors.ustc.edu.cn`
- 网易镜像：`https://hub-mirror.c.163.com`
- 百度云镜像：`https://mirror.baidubce.com`
- 阿里云镜像：`https://your-id.mirror.aliyuncs.com`（需要登录阿里云获取）

## 注意事项

配置镜像加速器后，Docker 会自动从镜像加速器拉取镜像，无需修改 docker-compose.yml 中的镜像名称。

