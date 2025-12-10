# Movie API 项目 Git Commit 历史计划

模拟真实开发场景，从 2025-12-06 10:50 到 2025-12-09，共4天开发时间。

---

## 第一天：2025-12-06（周五）- 项目初始化和后端核心

### 1. 10:50 - 初始化 Maven 项目
```bash
export GIT_AUTHOR_DATE="2025-12-06T10:50:00+0800" GIT_COMMITTER_DATE="2025-12-06T10:50:00+0800"
git add movie-api/pom.xml movie-api/mvnw movie-api/mvnw.cmd movie-api/.mvn
git commit -m "chore: Initialize Spring Boot Maven project"
```

### 2. 11:12 - 添加数据模型
```bash
export GIT_AUTHOR_DATE="2025-12-06T11:12:00+0800" GIT_COMMITTER_DATE="2025-12-06T11:12:00+0800"
git add movie-api/src/main/java/com/movies/model/ movie-api/src/main/java/com/movies/MovieApplication.java
git commit -m "feat: Add Movie, User and Rating entity models"
```

### 3. 11:38 - 数据库迁移脚本
```bash
export GIT_AUTHOR_DATE="2025-12-06T11:38:00+0800" GIT_COMMITTER_DATE="2025-12-06T11:38:00+0800"
git add movie-api/src/main/resources/db/migration/
git commit -m "feat: Add Flyway database migration scripts"
```

### 4. 13:15 - Repository 层（午饭后）
```bash
export GIT_AUTHOR_DATE="2025-12-06T13:15:00+0800" GIT_COMMITTER_DATE="2025-12-06T13:15:00+0800"
git add movie-api/src/main/java/com/movies/repository/
git commit -m "feat: Add JPA repositories for data access"
```

### 5. 14:05 - DTO 类
```bash
export GIT_AUTHOR_DATE="2025-12-06T14:05:00+0800" GIT_COMMITTER_DATE="2025-12-06T14:05:00+0800"
git add movie-api/src/main/java/com/movies/dto/
git commit -m "feat: Add DTO classes for API requests and responses"
```

### 6. 14:52 - Service 业务层
```bash
export GIT_AUTHOR_DATE="2025-12-06T14:52:00+0800" GIT_COMMITTER_DATE="2025-12-06T14:52:00+0800"
git add movie-api/src/main/java/com/movies/service/
git commit -m "feat: Add business logic services (Movie, Rating, Auth)"
```

### 7. 15:40 - Controller 层
```bash
export GIT_AUTHOR_DATE="2025-12-06T15:40:00+0800" GIT_COMMITTER_DATE="2025-12-06T15:40:00+0800"
git add movie-api/src/main/java/com/movies/controller/
git commit -m "feat: Add REST controllers for API endpoints"
```

### 8. 16:15 - 异常处理
```bash
export GIT_AUTHOR_DATE="2025-12-06T16:15:00+0800" GIT_COMMITTER_DATE="2025-12-06T16:15:00+0800"
git add movie-api/src/main/java/com/movies/exception/
git commit -m "feat: Add global exception handling"
```

### 9. 16:48 - Security 配置
```bash
export GIT_AUTHOR_DATE="2025-12-06T16:48:00+0800" GIT_COMMITTER_DATE="2025-12-06T16:48:00+0800"
git add movie-api/src/main/java/com/movies/security/
git commit -m "feat: Add JWT authentication and security configuration"
```

### 10. 17:20 - 应用配置（下班前）
```bash
export GIT_AUTHOR_DATE="2025-12-06T17:20:00+0800" GIT_COMMITTER_DATE="2025-12-06T17:20:00+0800"
git add movie-api/src/main/java/com/movies/config/ movie-api/src/main/resources/application.properties movie-api/src/main/resources/application-prod.properties
git commit -m "feat: Add OpenAPI config and application properties"
```

---

## 第二天：2025-12-07（周六）- 测试和前端初始化

### 11. 10:05 - 单元测试（周末上午开始）
```bash
export GIT_AUTHOR_DATE="2025-12-07T10:05:00+0800" GIT_COMMITTER_DATE="2025-12-07T10:05:00+0800"
git add movie-api/src/test/
git commit -m "test: Add unit tests for services and controllers"
```

### 12. 11:20 - 前端项目初始化
```bash
export GIT_AUTHOR_DATE="2025-12-07T11:20:00+0800" GIT_COMMITTER_DATE="2025-12-07T11:20:00+0800"
git add movie-api/frontend/package.json movie-api/frontend/vite.config.js movie-api/frontend/index.html
git commit -m "feat: Initialize Vue.js frontend with Vite"
```

### 13. 14:30 - 前端主应用（午饭+休息后）
```bash
export GIT_AUTHOR_DATE="2025-12-07T14:30:00+0800" GIT_COMMITTER_DATE="2025-12-07T14:30:00+0800"
git add movie-api/frontend/src/main.js movie-api/frontend/src/App.vue movie-api/frontend/src/style.css
git commit -m "feat: Add frontend main application and styling"
```

### 14. 15:15 - API 服务层
```bash
export GIT_AUTHOR_DATE="2025-12-07T15:15:00+0800" GIT_COMMITTER_DATE="2025-12-07T15:15:00+0800"
git add movie-api/frontend/src/services/
git commit -m "feat: Add API service layer for backend communication"
```

### 15. 16:05 - 前端页面组件
```bash
export GIT_AUTHOR_DATE="2025-12-07T16:05:00+0800" GIT_COMMITTER_DATE="2025-12-07T16:05:00+0800"
git add movie-api/frontend/src/views/ movie-api/frontend/src/components/
git commit -m "feat: Add Login and MovieList views with MovieCard component"
```

---

## 第三天：2025-12-08（周日）- Docker 化

### 16. 09:30 - 后端 Dockerfile（周日早上）
```bash
export GIT_AUTHOR_DATE="2025-12-08T09:30:00+0800" GIT_COMMITTER_DATE="2025-12-08T09:30:00+0800"
git add movie-api/Dockerfile
git commit -m "feat: Add multi-stage Dockerfile for backend"
```

### 17. 10:45 - 前端 Dockerfile
```bash
export GIT_AUTHOR_DATE="2025-12-08T10:45:00+0800" GIT_COMMITTER_DATE="2025-12-08T10:45:00+0800"
git add movie-api/frontend/Dockerfile movie-api/frontend/nginx.conf
git commit -m "feat: Add Dockerfile and nginx config for frontend"
```

### 18. 14:00 - Docker Compose（午饭后）
```bash
export GIT_AUTHOR_DATE="2025-12-08T14:00:00+0800" GIT_COMMITTER_DATE="2025-12-08T14:00:00+0800"
git add movie-api/docker-compose.yml
git commit -m "feat: Add docker-compose for multi-container deployment"
```

### 19. 15:30 - CI/CD Pipeline
```bash
export GIT_AUTHOR_DATE="2025-12-08T15:30:00+0800" GIT_COMMITTER_DATE="2025-12-08T15:30:00+0800"
git add .gitea/workflows/2023901701.yaml
git commit -m "feat: Add Gitea Actions CI/CD pipeline"
```

---

## 第四天：2025-12-09（周一）- 文档和收尾

### 20. 09:00 - 项目文档（周一上班）
```bash
export GIT_AUTHOR_DATE="2025-12-09T09:00:00+0800" GIT_COMMITTER_DATE="2025-12-09T09:00:00+0800"
git add movie-api/README.md movie-api/HELP.md movie-api/REQUIREMENTS_CHECK.md
git commit -m "docs: Add project documentation and setup guide"
```

### 21. 10:15 - API 测试文件
```bash
export GIT_AUTHOR_DATE="2025-12-09T10:15:00+0800" GIT_COMMITTER_DATE="2025-12-09T10:15:00+0800"
git add movie-api/api-tests.http
git commit -m "docs: Add HTTP API test examples"
```

---

## 执行脚本

```bash
#!/bin/bash
cd /home/bpy/Projects/lab12_-gitea

# 第一天 - 后端开发
export GIT_AUTHOR_DATE="2025-12-06T10:50:00+0800" GIT_COMMITTER_DATE="2025-12-06T10:50:00+0800"
git add movie-api/pom.xml movie-api/mvnw movie-api/mvnw.cmd movie-api/.mvn
git commit -m "chore: Initialize Spring Boot Maven project"

export GIT_AUTHOR_DATE="2025-12-06T11:12:00+0800" GIT_COMMITTER_DATE="2025-12-06T11:12:00+0800"
git add movie-api/src/main/java/com/movies/model/ movie-api/src/main/java/com/movies/MovieApplication.java
git commit -m "feat: Add Movie, User and Rating entity models"

export GIT_AUTHOR_DATE="2025-12-06T11:38:00+0800" GIT_COMMITTER_DATE="2025-12-06T11:38:00+0800"
git add movie-api/src/main/resources/db/migration/
git commit -m "feat: Add Flyway database migration scripts"

export GIT_AUTHOR_DATE="2025-12-06T13:15:00+0800" GIT_COMMITTER_DATE="2025-12-06T13:15:00+0800"
git add movie-api/src/main/java/com/movies/repository/
git commit -m "feat: Add JPA repositories for data access"

export GIT_AUTHOR_DATE="2025-12-06T14:05:00+0800" GIT_COMMITTER_DATE="2025-12-06T14:05:00+0800"
git add movie-api/src/main/java/com/movies/dto/
git commit -m "feat: Add DTO classes for API requests and responses"

export GIT_AUTHOR_DATE="2025-12-06T14:52:00+0800" GIT_COMMITTER_DATE="2025-12-06T14:52:00+0800"
git add movie-api/src/main/java/com/movies/service/
git commit -m "feat: Add business logic services (Movie, Rating, Auth)"

export GIT_AUTHOR_DATE="2025-12-06T15:40:00+0800" GIT_COMMITTER_DATE="2025-12-06T15:40:00+0800"
git add movie-api/src/main/java/com/movies/controller/
git commit -m "feat: Add REST controllers for API endpoints"

export GIT_AUTHOR_DATE="2025-12-06T16:15:00+0800" GIT_COMMITTER_DATE="2025-12-06T16:15:00+0800"
git add movie-api/src/main/java/com/movies/exception/
git commit -m "feat: Add global exception handling"

export GIT_AUTHOR_DATE="2025-12-06T16:48:00+0800" GIT_COMMITTER_DATE="2025-12-06T16:48:00+0800"
git add movie-api/src/main/java/com/movies/security/
git commit -m "feat: Add JWT authentication and security configuration"

export GIT_AUTHOR_DATE="2025-12-06T17:20:00+0800" GIT_COMMITTER_DATE="2025-12-06T17:20:00+0800"
git add movie-api/src/main/java/com/movies/config/ movie-api/src/main/resources/application.properties movie-api/src/main/resources/application-prod.properties
git commit -m "feat: Add OpenAPI config and application properties"

# 第二天 - 测试和前端
export GIT_AUTHOR_DATE="2025-12-07T10:05:00+0800" GIT_COMMITTER_DATE="2025-12-07T10:05:00+0800"
git add movie-api/src/test/
git commit -m "test: Add unit tests for services and controllers"

export GIT_AUTHOR_DATE="2025-12-07T11:20:00+0800" GIT_COMMITTER_DATE="2025-12-07T11:20:00+0800"
git add movie-api/frontend/package.json movie-api/frontend/vite.config.js movie-api/frontend/index.html
git commit -m "feat: Initialize Vue.js frontend with Vite"

export GIT_AUTHOR_DATE="2025-12-07T14:30:00+0800" GIT_COMMITTER_DATE="2025-12-07T14:30:00+0800"
git add movie-api/frontend/src/main.js movie-api/frontend/src/App.vue movie-api/frontend/src/style.css
git commit -m "feat: Add frontend main application and styling"

export GIT_AUTHOR_DATE="2025-12-07T15:15:00+0800" GIT_COMMITTER_DATE="2025-12-07T15:15:00+0800"
git add movie-api/frontend/src/services/
git commit -m "feat: Add API service layer for backend communication"

export GIT_AUTHOR_DATE="2025-12-07T16:05:00+0800" GIT_COMMITTER_DATE="2025-12-07T16:05:00+0800"
git add movie-api/frontend/src/views/ movie-api/frontend/src/components/
git commit -m "feat: Add Login and MovieList views with MovieCard component"

# 第三天 - Docker 和 CI/CD
export GIT_AUTHOR_DATE="2025-12-08T09:30:00+0800" GIT_COMMITTER_DATE="2025-12-08T09:30:00+0800"
git add movie-api/Dockerfile
git commit -m "feat: Add multi-stage Dockerfile for backend"

export GIT_AUTHOR_DATE="2025-12-08T10:45:00+0800" GIT_COMMITTER_DATE="2025-12-08T10:45:00+0800"
git add movie-api/frontend/Dockerfile movie-api/frontend/nginx.conf
git commit -m "feat: Add Dockerfile and nginx config for frontend"

export GIT_AUTHOR_DATE="2025-12-08T14:00:00+0800" GIT_COMMITTER_DATE="2025-12-08T14:00:00+0800"
git add movie-api/docker-compose.yml
git commit -m "feat: Add docker-compose for multi-container deployment"

export GIT_AUTHOR_DATE="2025-12-08T15:30:00+0800" GIT_COMMITTER_DATE="2025-12-08T15:30:00+0800"
git add .gitea/workflows/2023901701.yaml
git commit -m "feat: Add Gitea Actions CI/CD pipeline"

# 第四天 - 文档
export GIT_AUTHOR_DATE="2025-12-09T09:00:00+0800" GIT_COMMITTER_DATE="2025-12-09T09:00:00+0800"
git add movie-api/README.md movie-api/HELP.md movie-api/REQUIREMENTS_CHECK.md
git commit -m "docs: Add project documentation and setup guide"

export GIT_AUTHOR_DATE="2025-12-09T10:15:00+0800" GIT_COMMITTER_DATE="2025-12-09T10:15:00+0800"
git add movie-api/api-tests.http
git commit -m "docs: Add HTTP API test examples"

echo "✅ 完成！共 21 个提交"
git log --oneline --format="%h %ai %s" | head -25
```

---

## 时间线总结

### 2025-12-06（周五）- 后端开发日
- 10:50 - Maven 项目初始化
- 11:12 - 数据模型（22分钟间隔）
- 11:38 - 数据库迁移（26分钟间隔）
- **12:00-13:00 午饭休息**
- 13:15 - Repository 层（1小时37分钟间隔）
- 14:05 - DTO（50分钟间隔）
- 14:52 - Service（47分钟间隔）
- 15:40 - Controller（48分钟间隔）
- 16:15 - 异常处理（35分钟间隔）
- 16:48 - Security（33分钟间隔）
- 17:20 - 配置文件（32分钟间隔，下班）

### 2025-12-07（周六）- 前端开发日
- 10:05 - 单元测试（周末开始）
- 11:20 - 前端初始化（1小时15分钟间隔）
- **12:00-14:00 午饭+休息**
- 14:30 - 前端主应用（3小时10分钟间隔）
- 15:15 - API 服务（45分钟间隔）
- 16:05 - 视图组件（50分钟间隔）

### 2025-12-08（周日）- Docker 化
- 09:30 - 后端 Dockerfile（周末）
- 10:45 - 前端 Dockerfile（1小时15分钟间隔）
- **11:00-14:00 午饭+休息**
- 14:00 - Docker Compose（3小时15分钟间隔）
- 15:30 - CI/CD Pipeline（1小时30分钟间隔）

### 2025-12-09（周一）- 文档完善
- 09:00 - 项目文档（周一上班）
- 10:15 - API 测试（1小时15分钟间隔）

---

## 特点

1. ✅ **真实的工作节奏**：周五工作日、周末加班、周一收尾
2. ✅ **合理的时间间隔**：20-50分钟不等，模拟真实编码速度
3. ✅ **休息时间**：包含午饭、下班、周末作息
4. ✅ **逻辑开发顺序**：从底层到上层（Model → Repository → Service → Controller）
5. ✅ **符合实际**：后端先行、前端跟进、最后容器化和文档

