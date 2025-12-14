# Gitea 配置完成指南

## ✅ 已完成的配置

### 1. Gitea 服务器
- ✅ Gitea 已安装：`C:\gitea\gitea.exe`
- ✅ Gitea 运行中：http://localhost:3000
- ✅ 数据库已配置：PostgreSQL (localhost:5433)
- ✅ 配置文件：`C:\gitea\app.ini`

### 2. Git 远程仓库
- ✅ 已添加 Gitea 远程仓库
- 当前配置：`http://localhost:3000/admin/lab12_-gitea.git`
- ⚠️ **如果用户名不是 'admin'，需要更新：**
  ```powershell
  git remote set-url gitea http://localhost:3000/你的用户名/lab12_-gitea.git
  ```

### 3. Act Runner 准备
- ✅ 目录已创建：`C:\act-runner`
- ✅ 配置脚本已创建：
  - `register-runner.ps1` - 注册脚本
  - `start-runner.ps1` - 启动脚本

---

## 📋 待完成步骤

### 步骤 1: 在 Gitea 中创建仓库

1. 访问 http://localhost:3000
2. 登录你的账号
3. 点击右上角 **"+"** → **"新建仓库"**
4. 填写信息：
   - **仓库名称**：`lab12_-gitea`
   - **描述**：可选
   - **可见性**：私有或公开
   - **初始化仓库**：可以勾选"添加 README 文件"
5. 点击 **"创建仓库"**

### 步骤 2: 更新 Git 远程仓库（如果需要）

如果你的 Gitea 用户名不是 'admin'，执行：

```powershell
git remote set-url gitea http://localhost:3000/你的用户名/lab12_-gitea.git
```

验证配置：
```powershell
git remote -v
```

### 步骤 3: 推送代码到 Gitea

```powershell
# 确保在正确的分支
git checkout 2023901700

# 推送代码
git push -u gitea 2023901700
```

如果推送失败（仓库不存在），先创建仓库（见步骤 1）。

### 步骤 4: 启用 Actions 功能

1. 在 Gitea 中进入你的仓库：`http://localhost:3000/你的用户名/lab12_-gitea`
2. 点击 **"Settings"** (设置)
3. 左侧菜单找到 **"Actions"**
4. 确保 **"Enable Actions"** 已启用
5. 点击 **"保存"**

### 步骤 5: 下载 Act Runner

由于网络问题，需要手动下载：

1. 访问：https://github.com/go-gitea/act_runner/releases/latest
2. 下载：`act_runner-windows-amd64.exe`
3. 保存到：`C:\act-runner\act_runner.exe`

或者使用 PowerShell：

```powershell
# 方法 1: 使用 GitHub API 获取最新版本
$latest = (Invoke-RestMethod https://api.github.com/repos/go-gitea/act_runner/releases/latest).tag_name
$url = "https://github.com/go-gitea/act_runner/releases/download/$latest/act_runner-windows-amd64.exe"
Invoke-WebRequest -Uri $url -OutFile "C:\act-runner\act_runner.exe"

# 方法 2: 直接下载（如果知道版本号）
Invoke-WebRequest -Uri "https://github.com/go-gitea/act_runner/releases/download/v0.3.0/act_runner-windows-amd64.exe" -OutFile "C:\act-runner\act_runner.exe"
```

### 步骤 6: 获取 Runner 注册令牌

1. 在 Gitea 中进入你的仓库：`http://localhost:3000/你的用户名/lab12_-gitea`
2. 点击 **"Settings"** → **"Actions"** → **"Runners"**
3. 复制 **"Registration Token"**（注册令牌）

### 步骤 7: 注册 Act Runner

```powershell
cd C:\act-runner
.\register-runner.ps1 -Token "你的注册令牌" -RunnerName "my-windows-runner"
```

或者手动注册：

```powershell
cd C:\act-runner
.\act_runner.exe register `
  --instance http://localhost:3000 `
  --token 你的注册令牌 `
  --name my-windows-runner `
  --labels self-hosted,windows,amd64
```

注册过程中会询问：
- **是否属于组织**：选择 `N`（仓库级别）
- **是否使用默认配置**：选择 `Y`
- **是否使用默认容器**：选择 `Y`

### 步骤 8: 启动 Act Runner

**前台运行（用于测试）：**
```powershell
cd C:\act-runner
.\start-runner.ps1
```

**后台运行（推荐）：**
```powershell
cd C:\act-runner
Start-Job -ScriptBlock { 
    cd C:\act-runner
    .\act_runner.exe daemon 
}
```

### 步骤 9: 验证 Runner 状态

1. 在 Gitea Web 界面：
   - 进入仓库 → **Settings** → **Actions** → **Runners**
   - 应该看到你的 Runner 显示为 **"在线"**（绿色）

2. 命令行检查：
```powershell
Get-Process | Where-Object {$_.ProcessName -like "*act_runner*"}
```

---

## 🧪 测试 CI/CD 管道

### 推送代码触发工作流

```powershell
# 修改代码后
git add .
git commit -m "测试 CI/CD 管道"
git push gitea 2023901700
```

### 查看工作流执行结果

1. 在 Gitea Web 界面：
   - 进入仓库：`http://localhost:3000/你的用户名/lab12_-gitea`
   - 点击顶部 **"Actions"** 标签
   - 查看工作流运行记录

2. 工作流应该包含三个阶段：
   - ✅ **Build** - 编译项目
   - ✅ **Test** - 运行测试
   - ✅ **Package** - 构建 Docker 镜像

---

## 🔧 常用管理命令

### Gitea 管理

```powershell
# 停止 Gitea
Stop-Process -Name gitea

# 启动 Gitea（后台）
C:\gitea\start-gitea-background.ps1

# 启动 Gitea（前台）
C:\gitea\start-gitea.ps1

# 查看 Gitea 日志
Get-Content C:\gitea\logs\*.log -Tail 50
```

### Act Runner 管理

```powershell
# 停止 Runner
Get-Process | Where-Object {$_.ProcessName -like "*act_runner*"} | Stop-Process

# 查看 Runner 进程
Get-Process | Where-Object {$_.ProcessName -like "*act_runner*"}

# 查看 Runner 配置
Get-Content C:\act-runner\config.yaml
```

### Git 操作

```powershell
# 查看远程仓库
git remote -v

# 更新 Gitea 远程地址
git remote set-url gitea http://localhost:3000/用户名/仓库名.git

# 推送代码
git push gitea 2023901700

# 拉取代码
git pull gitea 2023901700
```

---

## 📝 配置文件位置

- **Gitea 程序**：`C:\gitea\gitea.exe`
- **Gitea 配置**：`C:\gitea\app.ini`
- **Gitea 数据**：`C:\gitea\data`
- **Gitea 日志**：`C:\gitea\logs`
- **Act Runner**：`C:\act-runner\act_runner.exe`
- **Act Runner 配置**：`C:\act-runner\config.yaml`
- **工作流文件**：`.gitea/workflows/2023901700.yaml`

---

## ⚠️ 常见问题

### 问题 1: Git 推送失败

**错误**：`remote: Repository not found`

**解决**：
- 确认仓库已在 Gitea 中创建
- 确认用户名和仓库名正确
- 确认有推送权限

### 问题 2: Runner 显示离线

**解决**：
- 确认 Runner 进程正在运行
- 检查 Runner 日志
- 确认 Runner 可以访问 Gitea 服务器

### 问题 3: 工作流不触发

**解决**：
- 确认工作流文件路径：`.gitea/workflows/2023901700.yaml`
- 确认文件已提交到 Git
- 确认推送到正确的分支
- 确认 Runner 在线

---

## ✅ 配置检查清单

- [ ] Gitea 服务器运行正常
- [ ] 在 Gitea 中创建了仓库
- [ ] Git 远程仓库配置正确
- [ ] 代码已推送到 Gitea
- [ ] Actions 功能已启用
- [ ] Act Runner 已下载
- [ ] Act Runner 已注册
- [ ] Act Runner 正在运行
- [ ] Runner 在 Gitea 中显示为在线
- [ ] 工作流可以正常触发和执行

---

**配置完成后，你的 CI/CD 管道就可以正常工作了！** 🎉

