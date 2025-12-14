# Gitea 使用演示指南

## 🎯 演示目标

展示如何使用 Gitea Actions 进行 CI/CD 自动化，包括：
1. 配置工作流
2. 推送代码触发管道
3. 查看执行结果

---

## 📋 前置准备

### 1. 确认 Gitea 服务器运行

确保你的 Gitea 服务器（Lab 12 中配置的）正在运行，并且 Act Runner 已配置。

### 2. 确认项目状态

```bash
# 检查项目是否可以编译
cd movie-api
mvn clean compile

# 检查测试是否通过
mvn test
```

---

## 🚀 步骤 1: 配置工作流文件

### 1.1 复制工作流文件

```bash
# 在项目根目录执行
cp .gitea/workflows/example-student-id.yaml .gitea/workflows/2023000000.yaml

# 将 2023000000 替换为你的实际学号
```

### 1.2 工作流文件位置

```
lab12_-gitea/
└── .gitea/
    └── workflows/
        ├── example-student-id.yaml  # 示例文件
        └── 2023000000.yaml          # 你的工作流文件（学号）
```

### 1.3 工作流内容说明

工作流文件 `.gitea/workflows/2023000000.yaml` 包含：

```yaml
name: Movie API CI/CD

on:
  push:
    branches: ["*"]  # 推送到任何分支都会触发

jobs:
  build:   # 阶段1: 编译
  test:    # 阶段2: 测试
  package: # 阶段3: 打包
```

---

## 🔧 步骤 2: 配置 Git 远程仓库

### 2.1 添加 Gitea 远程仓库

```bash
# 查看当前远程仓库
git remote -v

# 添加 Gitea 远程仓库
# 替换为你的实际 Gitea 服务器地址
git remote add gitea http://your-gitea-server:3000/your-username/lab12_-gitea.git

# 或者使用 IP 地址
git remote add gitea http://10.0.0.1:3000/your-username/lab12_-gitea.git
```

### 2.2 验证远程仓库

```bash
git remote -v

# 应该看到：
# origin  https://gitee.com/professor_baptiste/lab12_-gitea.git
# gitea   http://your-gitea-server:3000/your-username/lab12_-gitea.git
```

---

## 📤 步骤 3: 创建分支并提交代码

### 3.1 创建学号分支

```bash
# 创建并切换到你的学号分支
git checkout -b 2023000000

# 或者如果分支已存在
git checkout 2023000000
```

### 3.2 提交代码

```bash
# 添加所有文件
git add .

# 提交（使用清晰的提交消息）
git commit -m "完成 Movie API 项目 - 包含所有功能和测试"

# 或者分步提交（推荐）
git add movie-api/
git commit -m "添加 Movie API 核心功能"

git add .gitea/workflows/
git commit -m "添加 Gitea Actions CI/CD 工作流"
```

### 3.3 推送到 Gitea

```bash
# 推送到 Gitea（这会触发 CI/CD）
git push gitea 2023000000

# 如果是第一次推送，使用：
git push -u gitea 2023000000
```

**推送后，Gitea Actions 会自动触发！**

---

## 📊 步骤 4: 查看 CI/CD 执行结果

### 4.1 在 Gitea Web 界面查看

1. **打开你的仓库**
   ```
   http://your-gitea-server:3000/your-username/lab12_-gitea
   ```

2. **点击 Actions 标签**
   - 在仓库顶部导航栏
   - 你会看到所有工作流运行记录

3. **查看运行详情**
   - 点击最新的运行记录
   - 查看每个阶段的执行状态

### 4.2 工作流执行流程

```
推送代码
    ↓
触发工作流
    ↓
┌─────────────────────────────────────┐
│  阶段 1: Build（编译）                │
│  ✓ Checkout code                    │
│  ✓ Build with Maven                 │
└─────────────────────────────────────┘
    ↓ (成功)
┌─────────────────────────────────────┐
│  阶段 2: Test（测试）                 │
│  ✓ Checkout code                    │
│  ✓ Run tests                        │
│  ✓ Generate coverage report         │
└─────────────────────────────────────┘
    ↓ (成功)
┌─────────────────────────────────────┐
│  阶段 3: Package（打包）              │
│  ✓ Checkout code                    │
│  ✓ Build JAR                         │
│  ✓ Build Docker image               │
└─────────────────────────────────────┘
    ↓
✓ 所有阶段完成
```

### 4.3 状态图标说明

- ✅ **绿色勾号** = 阶段成功
- ❌ **红色叉号** = 阶段失败
- 🟡 **黄色圆圈** = 正在运行
- ⏸️ **灰色暂停** = 已取消

---

## 🔍 步骤 5: 查看详细日志

### 5.1 查看阶段日志

1. 点击失败的阶段（如果有）
2. 展开具体的步骤
3. 查看错误信息

### 5.2 常见日志内容

**Build 阶段成功：**
```
[INFO] BUILD SUCCESS
[INFO] Total time: X.XXX s
```

**Test 阶段成功：**
```
Tests run: 19, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
Test coverage report generated at target/site/jacoco/index.html
```

**Package 阶段成功：**
```
[INFO] Building jar: .../movie-api-1.0.0.jar
[INFO] BUILD SUCCESS
Docker image built successfully
```

---

## 🎬 完整演示流程

### 场景：从零开始配置并运行 CI/CD

```bash
# 1. 配置工作流
cp .gitea/workflows/example-student-id.yaml .gitea/workflows/2023000000.yaml

# 2. 配置远程仓库
git remote add gitea http://your-gitea-server:3000/your-username/lab12_-gitea.git

# 3. 创建分支
git checkout -b 2023000000

# 4. 提交代码
git add .
git commit -m "完成 Movie API 项目"

# 5. 推送到 Gitea（触发 CI/CD）
git push gitea 2023000000

# 6. 在浏览器中查看
# http://your-gitea-server:3000/your-username/lab12_-gitea/actions
```

---

## 📸 Gitea 界面截图说明

### Actions 页面布局

```
┌─────────────────────────────────────────────┐
│  Repository: lab12_-gitea                   │
│  [Code] [Issues] [Actions] [Settings] ...   │
└─────────────────────────────────────────────┘

Actions 标签页内容：

┌─────────────────────────────────────────────┐
│  Movie API CI/CD                            │
│  ┌───────────────────────────────────────┐  │
│  │ ✓ Build  ✓ Test  ✓ Package           │  │
│  │ Commit: abc123                        │  │
│  │ Branch: 2023000000                    │  │
│  │ Time: 2 minutes ago                   │  │
│  └───────────────────────────────────────┘  │
│                                             │
│  ┌───────────────────────────────────────┐  │
│  │ ✓ Build  ✗ Test  ⏸ Package           │  │
│  │ Commit: def456                        │  │
│  │ Branch: 2023000000                    │  │
│  │ Time: 5 minutes ago                   │  │
│  └───────────────────────────────────────┘  │
└─────────────────────────────────────────────┘
```

### 点击运行记录后

```
┌─────────────────────────────────────────────┐
│  Movie API CI/CD - Run #123                 │
│  Commit: abc123 | Branch: 2023000000        │
│                                             │
│  Jobs:                                      │
│  ┌───────────────────────────────────────┐ │
│  │ ✓ Build                               │ │
│  │   ✓ Checkout code                     │ │
│  │   ✓ Build with Maven                  │ │
│  └───────────────────────────────────────┘ │
│  ┌───────────────────────────────────────┐ │
│  │ ✓ Test                                │ │
│  │   ✓ Checkout code                     │ │
│  │   ✓ Run tests                         │ │
│  │   ✓ Generate coverage report          │ │
│  └───────────────────────────────────────┘ │
│  ┌───────────────────────────────────────┐ │
│  │ ✓ Package                             │ │
│  │   ✓ Checkout code                     │ │
│  │   ✓ Build JAR                         │ │
│  │   ✓ Build Docker image                │ │
│  └───────────────────────────────────────┘ │
└─────────────────────────────────────────────┘
```

---

## 🛠️ 故障排除

### 问题 1: 工作流不触发

**检查清单：**
- [ ] 工作流文件路径：`.gitea/workflows/<学号>.yaml`
- [ ] 文件名正确（你的学号）
- [ ] 文件已提交到 Git
- [ ] 推送到正确的分支

### 问题 2: Clone 失败

**可能原因：**
- Gitea 服务器地址错误
- Act Runner 无法访问 Gitea
- 网络连接问题

**解决：**
```bash
# 检查 Gitea 服务器是否可访问
ping your-gitea-server

# 检查 Act Runner 配置
# 确保 runner 可以访问 Gitea 服务器
```

### 问题 3: Maven 命令失败

**可能原因：**
- Maven 未安装在 runner 机器上
- PATH 环境变量未配置

**解决：**
- 在 runner 机器上安装 Maven
- 或在工作流中指定 Maven 完整路径

### 问题 4: Docker 构建失败

**可能原因：**
- Docker 未安装
- Dockerfile 路径错误

**解决：**
- 确保 runner 机器安装了 Docker
- 检查 Dockerfile 在 `movie-api/` 目录下

---

## ✅ 成功标准

工作流成功完成的标志：

1. **所有阶段显示绿色 ✓**
   - Build: ✓
   - Test: ✓
   - Package: ✓

2. **测试通过**
   ```
   Tests run: 19, Failures: 0, Errors: 0
   ```

3. **Docker 镜像构建成功**
   ```
   Docker image built successfully
   ```

---

## 📚 相关文件

- **工作流文件**: `.gitea/workflows/example-student-id.yaml`
- **项目 README**: `movie-api/README.md`
- **详细使用指南**: `GITEA_USAGE_GUIDE.md`
- **考试要求**: `LAB_14_EXAM/Subject.md`

---

**现在你可以按照这个指南配置和使用 Gitea Actions 了！** 🚀

