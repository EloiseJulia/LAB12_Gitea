# LAB12_Gitea

自建 Git 服务是在企业内网或高校实验中常见的需求。本实验通过 Docker Compose 快速拉起一套轻量级的 Gitea 平台，帮助你熟悉服务器部署、管理员初始化、仓库托管与推送的完整流程。

## 软件架构

| 组件 | 镜像 | 作用 |
| --- | --- | --- |
| `lab12-gitea` | `gitea/gitea:1.21.11-rootless` | 提供 Web/SSH Git 服务，数据持久化到命名卷 `gitea_data` |
| `lab12-gitea-db` | `postgres:15-alpine` | 保存 Gitea 元数据，数据持久化到命名卷 `postgres_data` |
| `lab12-gitea-net` | 自定义桥接网络 | 让两个容器在隔离网络中通过服务名通信 |

所有可调参数集中在 `.env` 中，通过环境变量注入到容器，支持按需调整端口、Root URL、是否允许注册等行为。

## 环境依赖

- Docker Desktop ≥ 4.x（或任意支持 Compose v2 的发行版）
- `docker compose` CLI（Docker Desktop 自带）
- 可选：`make`，用于调用常用命令

## 快速开始

1. 克隆仓库并进入目录。
2. 复制默认配置：`cp .env.example .env`，按需修改端口、ROOT_URL、管理员信息。
3. 启动服务：`make up` 或 `docker compose up -d`。
4. 打开 `http://localhost:3000`（默认 Root URL），按向导完成首次安装。
5. 创建管理员：`make admin` 会在 Gitea 内创建 `.env` 中声明的账号（若已存在会忽略报错）。
6. 将本地项目添加为远程：`git remote add gitea ssh://git@localhost:3022/<user>/<repo>.git` 并推送。

## 使用说明

- **实验任务建议**
  - 完成首次登录后关闭开放注册（`.env` 默认已禁用匿名注册）。
  - 创建一个组织（例如 `lab12-demo`）和至少一个示例仓库，并通过 SSH 推送一条提交。
  - 在仓库 Settings 中配置一个 Webhook，指向自建的 HTTP 端点或 [Webhook.site](https://webhook.site) 以验证触发能力。
- **常用命令**

| 命令 | 说明 |
| --- | --- |
| `make up` | 后台启动/更新全部容器 |
| `make down` | 停止并保留数据卷 |
| `make restart` | 重启服务，用于修改配置后应用 |
| `make logs` | 仅查看 Gitea 容器日志 |
| `make status` | 查看运行状态与端口映射 |
| `make admin` | 按 `.env` 中的值创建（或复用）管理员账号 |
| `make clean` | 停止容器并清空 `docker/` 下的数据（谨慎使用） |

- **目录结构**

```
.
├── docker-compose.yml    # 定义 Gitea + PostgreSQL
├── .env.example          # 复制为 .env 以覆盖默认参数
├── .gitignore           # Git 忽略文件（包含 .env）
└── Makefile              # 常用管理命令
```

**注意**: 数据持久化使用 Docker 命名卷（`postgres_data` 和 `gitea_data`），而不是本地目录挂载。

- **常见排障**
  - `make status` 中端口未开放：确认本机是否占用 `3000/3022`，必要时修改 `.env` 并 `make restart`。
  - `make admin` 报错 `user already exists`：说明管理员已初始化，可忽略。
  - PostgreSQL 启动失败：检查 `.env` 中的密码是否包含特殊字符，必要时用引号包裹或更换。

## 参与贡献

1. Fork 项目后新建功能分支（如 `feat/docs`）。
2. 按需扩展 Compose 服务或补充实验指导。
3. 提交 Pull Request，并在描述中附上本地测试方式。

## 实验拓展

- 将数据库切换为 MySQL 或 SQLite，比较性能与易用性差异。
- 配置外部对象存储（如 MinIO）托管 LFS 资源。
- 使用 Gitea Actions Runner 集成简单 CI 流水线，完成 push 自动化校验。

> 完整英文说明见 `README.en.md`。
