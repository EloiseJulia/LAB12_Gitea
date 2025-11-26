# Gitea 部署文档

| 项目信息       | 详情                |
|----------------|---------------------|
| 学生姓名       | Beluga              |
| 学生学号       | 2023905419          |
| 日期           | 2025-11-26          |
| 项目类型       | 自建 Git 服务部署   |


## 项目说明
本项目通过 Docker Compose 配置，部署基于 **Gitea** 的自建 Git 服务，并使用 **PostgreSQL** 作为后端数据库。核心功能包括：
- 基于网页的仓库管理（UI 界面映射到 3000 端口）
- 通过 SSH 实现安全的 Git 操作（映射到 2222 端口）
- 仓库与数据库数据的持久化存储
- 符合生产环境标准的安全配置（密钥管理、非 root 账户运行）


## 架构概览

| 组件          | 配置详情                                                                 |
|---------------|--------------------------------------------------------------------------|
| Gitea         | - 网页 UI：映射到主机 `3000` 端口<br>- SSH Git：映射到主机 `2222` 端口<br>- 以非 root 用户运行（UID=1000） |
| PostgreSQL    | - 内部数据库（不暴露到主机）<br>- 数据库凭证通过 `.env` 文件管理         |
| 数据卷        | - `gitea-data`：持久化存储仓库、用户数据及 Gitea 配置<br>- `postgres-data`：持久化存储 PostgreSQL 数据库 |
| 网络          | 自定义桥接网络 `gitea-net`，实现服务间隔离通信                           |
| 安全配置      | - 密钥存储在 `.env` 文件（已排除在 Git 跟踪外）<br>- 容器以非 root 权限运行 |


## 部署步骤

### 前置条件
- Docker Engine 版本 ≥ 20.10
- Docker Compose 版本 ≥ v2.0
- 操作系统：Linux/macOS（Windows 用户建议使用 WSL2）

💡 **注意**：确保主机的 `3000` 和 `2222` 端口未被占用（无其他服务使用）。

---

### 步骤 1：克隆并设置仓库
```bash
# 克隆项目仓库
git clone https://gitee.com/professor_baptiste/lab12-exercise2-gitea.git

# 进入项目目录
cd lab12-exercise2-gitea

# 切换到专属分支
git checkout 2023905419
```

---

### 步骤 2：配置环境变量
1. 复制示例 `.env` 文件，创建自定义环境配置文件（包含数据库凭证）：
   ```bash
   cp .env.example .env
   ```
2. 编辑 `.env` 文件，将 `changeme_postgres_password` 替换为高强度密码：
   ```bash
   nano .env  # 也可使用 vim、code 等任意文本编辑器
   ```

🔒 **安全提示**：切勿将 `.env` 文件提交到 Git —— 该文件已通过 `.gitignore` 排除，避免密钥泄露。

---

### 步骤 3：通过 Docker Compose 启动服务
```bash
# 以 detached 模式（后台运行）启动 Gitea 和 PostgreSQL
docker compose up -d
```

⌛ **等待**：首次启动需等待 10–20 秒，确保 PostgreSQL 初始化完成且 Gitea 服务启动成功。

---

### 步骤 4：完成 Gitea 初始化配置（网页端）
1. 打开浏览器，访问地址：  
   [http://localhost:3000](http://localhost:3000)
2. **数据库配置**：已通过 `.env` 文件自动填充，无需修改。
3. **必填配置项**：
   - 仓库根路径：`/_data/git/repositories`（默认值，保持不变）
   - 应用 URL：`http://localhost:3000/`（确保与主机访问地址一致）
   - 创建管理员账户（示例：用户名 `beluga`，密码设为高强度密码）
4. 点击 **Install Gitea** 完成配置。

✅ 配置完成后会自动跳转到登录页，使用刚创建的管理员账户登录即可。

---

### 步骤 5：添加 SSH 密钥用于 Git 认证
为实现基于 SSH 的安全、无密码 Git 操作，需将本地 SSH 密钥添加到 Gitea：

1. **生成 SSH 密钥**（若本地暂无）：
   ```bash
   ssh-keygen -t ed25519 -C "beluga@lab12"  # Ed25519 算法比 RSA 更安全
   ```
   - 按回车接受默认存储路径（`~/.ssh/id_ed25519`）
   - 可选：设置密钥密码以增强安全性。

2. **复制公钥内容**：
   ```bash
   cat ~/.ssh/id_ed25519.pub
   ```
   - 复制输出的全部内容（以 `ssh-ed25519` 开头）。

3. **在 Gitea 中添加公钥**：
   - 登录 Gitea → 点击头像 → **设置** → **SSH / GPG 密钥** → **添加密钥**
   - 粘贴复制的公钥 → 点击 **添加密钥**（标题可默认）。

---

### 步骤 6：功能测试
验证 Gitea 网页访问、SSH 认证及 Git 操作是否正常：

#### 1. 网页访问测试
```bash
# 检查 Gitea 网页端是否可访问（返回 200 表示成功）
curl -s -o /dev/null -w "%{http_code}" http://localhost:3000
```
⚠️ **说明**：若执行 `curl -I http://localhost:3000` 返回 `405 Method Not Allowed`，属于正常现象（Gitea 不支持对根路径的 `HEAD` 请求）。

#### 2. SSH 认证测试
```bash
# 测试与 Gitea 的 SSH 连接（端口 2222）
ssh -T -p 2222 git@localhost
```
**预期输出**：
```
Hi there, beluga! You've successfully authenticated, but Gitea does not provide shell access.
```

#### 3. Git 操作测试
1. **创建测试仓库**：
   - 在 Gitea 网页端 → 点击右上角 **+** → **新建仓库** → 仓库名设为 `test` → 点击 **创建仓库**。

2. **通过 SSH 克隆、提交并推送代码**：
   ```bash
   # 克隆测试仓库
   git clone ssh://git@localhost:2222/beluga/test.git

   # 进入仓库目录
   cd test

   # 创建 README 文件并提交
   echo "# 我的测试仓库" > README.md
   git add README.md
   git commit -m "初始化提交"

   # 推送到 Gitea 服务器
   git push origin main
   ```

✅ **验证成功**：刷新 Gitea 中 `test` 仓库的网页页面，可看到新增的 `README.md` 文件。

---

### 步骤 7：验证数据持久化
Docker 数据卷可确保容器重启后数据不丢失，测试方法如下：
```bash
# 停止所有服务
docker compose down

# 重新启动服务
docker compose up -d
```

重启后验证以下内容：
- 管理员账户可正常登录
- `test` 仓库及 `README.md` 文件仍存在
- SSH 密钥无需重新添加即可使用

上述内容正常，说明数据持久化配置生效。


## 常见问题与解决方案

| 问题现象                               | 原因                                  | 解决方案                                                                 |
|----------------------------------------|---------------------------------------|--------------------------------------------------------------------------|
| `Permission denied (publickey)`        | SSH 密钥未添加到 Gitea 或使用了错误密钥 | 1. 检查 Gitea 中 SSH 密钥配置（设置 → SSH/GPG 密钥）<br>2. 执行 `ssh -i ~/.ssh/id_ed25519 -T -p 2222 git@localhost` 指定密钥路径 |
| `Cannot find repository: Beluga/test`  | 用户名大小写不匹配（Gitea 区分大小写） | 使用小写用户名（例：`beluga/test` 而非 `Beluga/test`）                   |
| Gitea 启动失败（日志显示数据库错误）   | `.env` 文件中密码不匹配               | 确保 `.env` 文件中 `POSTGRES_PASSWORD` 与 `GITEA__database__PASSWD` 一致 |
| `Port is already allocated`            | 3000/2222 端口被其他服务占用          | 1. 停止占用端口的服务（用 `sudo lsof -i :3000` 查找占用服务）<br>2. 或修改 `docker-compose.yml` 中的端口映射（例：`3001:3000` 映射网页端口） |
| Gitea 网页无法加载                     | PostgreSQL 未完成初始化               | 等待 10–20 秒后刷新页面；用 `docker compose logs gitea` 查看启动日志     |


## 总结
本部署方案遵循自建 Git 服务的生产级最佳实践，包括：
- **安全密钥管理**：凭证存储在 `.env` 文件，避免硬编码
- **数据持久化**：通过数据卷确保仓库和数据库数据不丢失
- **网络隔离**：自定义网络限制服务间通信范围
- **非 root 运行**：降低容器被攻击后的风险

最终实现的 Gitea 服务功能完整、安全可靠，可满足个人开发、团队协作或教学场景的 Git 管理需求。


## 清理操作（可选）
若需停止并彻底删除所有服务、数据卷及网络（数据将不可逆删除），执行以下命令：
```bash
docker compose down -v --remove-orphans
```