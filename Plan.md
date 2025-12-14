# Docker 网络连接问题解决方案

## 问题诊断

当前无法连接到 Docker Hub，可能的原因：
1. 网络连接问题
2. VPN 配置问题
3. 防火墙阻止
4. 需要使用国内镜像源

## 解决方案

### 方案 1: 配置 Docker 使用国内镜像源（推荐）

1. **打开 Docker Desktop**
2. **进入设置** → **Docker Engine**
3. **添加以下配置**：

```json
{
  "registry-mirrors": [
    "https://docker.mirrors.ustc.edu.cn",
    "https://hub-mirror.c.163.com",
    "https://mirror.baidubce.com"
  ]
}
```

4. **点击 "Apply & Restart"**
5. **等待 Docker 重启完成**

### 方案 2: 使用国内镜像源构建（临时方案）

已创建使用国内镜像的配置文件：
- `Dockerfile.cn` - 使用阿里云镜像
- `docker-compose.cn.yml` - 使用国内镜像源

**使用方法：**
```powershell
docker compose -f docker-compose.cn.yml up -d --build
```

### 方案 3: 检查 VPN/网络设置

如果使用 VPN：
1. 确保 VPN 允许 Docker 流量通过
2. 检查 VPN 是否阻止了 Docker Hub 访问
3. 尝试暂时关闭 VPN 测试

### 方案 4: 手动拉取镜像

如果可以访问其他网络，可以：
1. 使用代理工具
2. 手动下载镜像文件
3. 导入到 Docker

## 测试网络连接

```powershell
# 测试 Docker Hub 连接
Test-NetConnection -ComputerName docker.io -Port 443

# 测试国内镜像源
Test-NetConnection -ComputerName docker.mirrors.ustc.edu.cn -Port 443
```

## 推荐操作步骤

1. **首先尝试方案 1**（配置镜像源）
2. **如果方案 1 不行，使用方案 2**（国内镜像）
3. **检查 VPN 设置**（如果使用 VPN）
4. **联系网络管理员**（如果在公司/学校网络）

## 验证配置

配置完成后，测试：
```powershell
docker pull python:3.11-slim
```

如果成功拉取，说明配置正确。

