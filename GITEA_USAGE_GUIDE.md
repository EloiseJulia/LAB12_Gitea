# Gitea 使用指南

## 📋 目录
1. [Gitea Actions 工作流配置](#gitea-actions-工作流配置)
2. [本地测试项目](#本地测试项目)
3. [推送到 Gitea 并触发 CI/CD](#推送到-gitea-并触发-cicd)
4. [查看 CI/CD 运行结果](#查看-cicd-运行结果)
5. [常见问题解决](#常见问题解决)

---

## 🔧 Gitea Actions 工作流配置

### 1. 配置你的工作流文件

工作流文件位置：`.gitea/workflows/<你的学号>.yaml`

**步骤：**

```bash
# 1. 复制示例文件（将 2023000000 替换为你的实际学号）
cp .gitea/workflows/example-student-id.yaml .gitea/workflows/2023000000.yaml

# 2. 编辑文件，确保路径正确
# 工作流会自动处理 movie-api/ 子目录
```

### 2. 工作流文件说明

工作流包含三个阶段：

```yaml
jobs:
  build:    # 编译项目
  test:     # 运行测试
  package:  # 构建 Docker 镜像
```

**关键点：**
- 使用 `self-hosted` runner（你的 Gitea 服务器上的 Act Runner）
- 每个阶段都会 checkout 代码
- 所有命令都在 `movie-api/` 目录下执行

---

## 🧪 本地测试项目

### 1. 运行测试

```bash
cd movie-api
mvn test
```

**预期输出：**
```
Tests run: 19, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### 2. 启动应用

```bash
# 方式1: 使用 Maven
mvn spring-boot:run

# 方式2: 使用 JAR 文件
mvn package -DskipTests
java -jar target/movie-api-1.0.0.jar
```

### 3. 测试 API

```powershell
# 获取所有电影
Invoke-RestMethod -Uri "http://localhost:8080/api/movies"

# 创建电影
$movie = @{
    title = "The Matrix"
    director = "Wachowski Brothers"
    releaseDate = "1999-03-31"
    duration = 136
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/movies" `
    -Method POST -Body $movie -ContentType "application/json"

# 添加评分
$rating = @{ score = 9; comment = "Amazing!" } | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:8080/api/movies/1/ratings" `
    -Method POST -Body $rating -ContentType "application/json"
```

### 4. 访问 Swagger UI

浏览器打开：http://localhost:8080/swagger-ui.html

---

## 🚀 推送到 Gitea 并触发 CI/CD

### 1. 配置 Git 远程仓库

```bash
# 查看当前远程仓库
git remote -v

# 如果还没有配置 Gitea 远程仓库，添加它
# 替换为你的 Gitea 服务器地址和仓库路径
git remote add gitea http://your-gitea-server:3000/your-username/lab12_-gitea.git

# 或者使用 SSH（如果配置了）
git remote add gitea git@your-gitea-server:your-username/lab12_-gitea.git
```

### 2. 创建并切换到你的学号分支

```bash
# 创建分支（如果还没有）
git checkout -b 2023000000  # 替换为你的学号

# 或者切换到已存在的分支
git checkout 2023000000
```

### 3. 提交代码

```bash
# 添加所有更改
git add .

# 提交（使用清晰的提交消息）
git commit -m "完成 Movie API 项目 - 包含所有功能和测试"

# 或者分步提交
git add movie-api/
git commit -m "添加 Movie API 核心功能"

git add .gitea/workflows/
git commit -m "添加 Gitea Actions CI/CD 工作流"
```

### 4. 推送到 Gitea

```bash
# 推送到 Gitea 服务器（会触发 CI/CD）
git push gitea 2023000000

# 如果这是第一次推送，使用：
git push -u gitea 2023000000
```

**推送后，Gitea Actions 会自动触发！**

---

## 📊 查看 CI/CD 运行结果

### 1. 在 Gitea Web 界面查看

1. **打开你的仓库**
   - 访问：`http://your-gitea-server:3000/your-username/lab12_-gitea`

2. **查看 Actions**
   - 点击仓库顶部的 **"Actions"** 标签
   - 你会看到所有工作流运行记录

3. **查看运行详情**
   - 点击最新的运行记录
   - 查看每个阶段的执行情况：
     - ✅ Build（绿色） = 编译成功
     - ✅ Test（绿色） = 测试通过
     - ✅ Package（绿色） = Docker 构建成功

### 2. 工作流状态说明

```
✅ 绿色 = 成功
❌ 红色 = 失败
🟡 黄色 = 运行中
⏸️  灰色 = 已取消
```

### 3. 查看详细日志

- 点击失败的阶段
- 展开具体的步骤
- 查看错误日志

---

## 🔍 工作流执行流程演示

### 阶段 1: Build（编译）

```yaml
- Checkout code          # 从 Gitea 克隆代码
- Build with Maven       # 编译项目
```

**成功标志：**
```
[INFO] BUILD SUCCESS
```

### 阶段 2: Test（测试）

```yaml
- Checkout code          # 再次克隆代码
- Run tests              # 运行 JUnit 测试
- Generate coverage      # 生成测试覆盖率报告
```

**成功标志：**
```
Tests run: 19, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

### 阶段 3: Package（打包）

```yaml
- Checkout code          # 再次克隆代码
- Build JAR              # 打包应用
- Build Docker image     # 构建 Docker 镜像
```

**成功标志：**
```
[INFO] Building jar: .../movie-api-1.0.0.jar
[INFO] BUILD SUCCESS
Docker image built successfully
```

---

## 🐛 常见问题解决

### 问题 1: 工作流不触发

**原因：**
- 工作流文件路径错误
- 文件名不正确
- 分支名称不匹配

**解决：**
```bash
# 检查文件路径
ls .gitea/workflows/

# 确保文件名是你的学号
# 例如：2023000000.yaml

# 检查工作流配置
cat .gitea/workflows/2023000000.yaml
```

### 问题 2: Clone 失败

**错误信息：**
```
Error: unable to clone repository
```

**解决：**
- 检查 Gitea 服务器地址是否正确
- 确认 Act Runner 可以访问 Gitea 服务器
- 检查网络连接

### 问题 3: Maven 命令未找到

**错误信息：**
```
mvn: command not found
```

**解决：**
- 确保 Act Runner 所在机器安装了 Maven
- 检查 PATH 环境变量
- 可能需要在工作流中指定 Maven 路径

### 问题 4: Docker 构建失败

**错误信息：**
```
Error: docker build failed
```

**解决：**
- 确保 Act Runner 所在机器安装了 Docker
- 检查 Dockerfile 路径是否正确
- 查看 Docker 构建日志

### 问题 5: 测试失败

**错误信息：**
```
Tests run: 19, Failures: 1
```

**解决：**
- 在本地运行 `mvn test` 查看详细错误
- 修复失败的测试
- 重新提交并推送

---

## 📝 最佳实践

### 1. 提交前检查

```bash
# 运行测试确保通过
mvn test

# 检查代码格式
mvn checkstyle:check  # 如果配置了

# 确保没有编译错误
mvn clean compile
```

### 2. 提交消息规范

✅ **好的提交消息：**
```
Add JUnit tests for MovieService
Configure PostgreSQL in docker-compose
Fix rating validation issue
Add Swagger/OpenAPI documentation
```

❌ **避免的提交消息：**
```
fix
update
test
asdfgh
```

### 3. 分步提交

不要一次性提交所有代码，而是按功能模块提交：

```bash
# 第一次提交：项目结构
git add movie-api/pom.xml movie-api/src/main/java/com/movies/MovieApiApplication.java
git commit -m "创建 Movie API 项目基础结构"

# 第二次提交：实体类
git add movie-api/src/main/java/com/movies/entity/
git commit -m "实现 Movie 和 Rating 实体类"

# 第三次提交：服务层
git add movie-api/src/main/java/com/movies/service/
git commit -m "实现 MovieService 和 RatingService"

# ... 依此类推
```

### 4. 定期推送

不要等到最后才推送，定期推送可以：
- 备份你的代码
- 测试 CI/CD 管道
- 及早发现集成问题

---

## 🎯 完整工作流程示例

### 场景：添加新功能并测试 CI/CD

```bash
# 1. 创建功能分支
git checkout -b feature/add-movie-search

# 2. 开发功能
# ... 编写代码 ...

# 3. 运行测试
mvn test

# 4. 提交更改
git add .
git commit -m "Add movie search functionality"

# 5. 推送到 Gitea（触发 CI/CD）
git push gitea feature/add-movie-search

# 6. 在 Gitea 界面查看 Actions
# 等待管道完成

# 7. 如果通过，合并到主分支
git checkout 2023000000
git merge feature/add-movie-search
git push gitea 2023000000
```

---

## 🔗 相关资源

- **Gitea Actions 文档**: https://docs.gitea.com/usage/actions
- **项目 README**: `movie-api/README.md`
- **考试要求**: `LAB_14_EXAM/Subject.md`
- **Gitea 配置指南**: `LAB_14_EXAM/gitea_china.md`

---

## ✅ 检查清单

在推送到 Gitea 前，确保：

- [ ] 所有测试通过（`mvn test`）
- [ ] 代码可以编译（`mvn clean compile`）
- [ ] Docker 可以构建（`docker build -t movie-api .`）
- [ ] 工作流文件已配置（`.gitea/workflows/<学号>.yaml`）
- [ ] 提交消息清晰明确
- [ ] 没有提交敏感信息（`.env` 文件）
- [ ] `.gitignore` 配置正确

---

**祝你使用愉快！** 🚀

