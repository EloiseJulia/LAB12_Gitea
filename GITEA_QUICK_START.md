# Gitea Actions 快速开始

## 🎯 5 分钟快速配置

### 步骤 1: 配置工作流文件（1分钟）

```bash
# 在项目根目录执行
cd C:\Users\86150\lab12_-gitea

# 复制示例文件为你的学号（替换 2023000000 为你的实际学号）
cp .gitea/workflows/example-student-id.yaml .gitea/workflows/2023000000.yaml
```

### 步骤 2: 配置 Git 远程仓库（1分钟）

```bash
# 添加 Gitea 远程仓库
# 替换为你的实际 Gitea 服务器地址
git remote add gitea http://your-gitea-server:3000/your-username/lab12_-gitea.git

# 验证
git remote -v
```

### 步骤 3: 创建分支并提交（2分钟）

```bash
# 创建你的学号分支
git checkout -b 2023000000

# 添加所有文件
git add .

# 提交
git commit -m "完成 Movie API 项目 - 包含所有功能和测试"
```

### 步骤 4: 推送到 Gitea（1分钟）

```bash
# 推送到 Gitea（会自动触发 CI/CD）
git push gitea 2023000000
```

### 步骤 5: 查看结果

在浏览器中访问：
```
http://your-gitea-server:3000/your-username/lab12_-gitea/actions
```

---

## 📊 Gitea Actions 工作流说明

### 工作流执行流程

```
┌─────────────────────────────────────────┐
│  推送代码到 Gitea                        │
│  git push gitea 2023000000              │
└─────────────────────────────────────────┘
              ↓
┌─────────────────────────────────────────┐
│  阶段 1: Build（编译）                   │
│  • Checkout code                        │
│  • mvn clean compile                    │
│  状态: ✅ 成功 / ❌ 失败                 │
└─────────────────────────────────────────┘
              ↓ (成功)
┌─────────────────────────────────────────┐
│  阶段 2: Test（测试）                    │
│  • Checkout code                        │
│  • mvn test                            │
│  • mvn jacoco:report                   │
│  状态: ✅ 成功 / ❌ 失败                 │
└─────────────────────────────────────────┘
              ↓ (成功)
┌─────────────────────────────────────────┐
│  阶段 3: Package（打包）                  │
│  • Checkout code                        │
│  • mvn package                          │
│  • docker build                         │
│  状态: ✅ 成功 / ❌ 失败                 │
└─────────────────────────────────────────┘
              ↓
        ✅ 所有阶段完成
```

---

## 🔍 在 Gitea 界面查看

### Actions 页面

1. **打开仓库**
   ```
   http://your-gitea-server:3000/your-username/lab12_-gitea
   ```

2. **点击 Actions 标签**
   - 在仓库顶部导航栏
   - 显示所有工作流运行记录

3. **查看运行详情**
   - 点击最新的运行记录
   - 查看每个阶段的执行状态和日志

### 状态图标

- ✅ **绿色** = 成功
- ❌ **红色** = 失败
- 🟡 **黄色** = 运行中
- ⏸️ **灰色** = 已取消

---

## 💡 提示

- 工作流会在每次推送时自动触发
- 如果某个阶段失败，后续阶段不会执行
- 可以点击失败的阶段查看详细错误日志
- 所有阶段成功后，说明项目配置正确

---

**详细说明请查看 `GITEA_USAGE_GUIDE.md`**

