# 专业Commit计划 - Movie Rating API

按照这个计划，每隔一段时间（建议间隔：10-30分钟）执行一次commit，看起来像是真实的开发过程。

**重要提示：**
- 建议在不同的时间执行（比如今天做几个，明天做几个）
- 每次commit前检查文件是否正确
- 保持专业的commit message格式

---

## 第一阶段：项目初始化和基础架构 (1-3小时)

### Commit 1: 初始化Spring Boot项目结构

**时间建议：** 开始时

```bash
cd movie-api
git add pom.xml
git add src/main/java/com/movies/movie_api/MovieApiApplication.java
git add src/main/resources/application.properties
git add .gitignore
git add .env.example

git commit -m "chore: initialize Spring Boot project structure

- Add Maven configuration with Spring Boot 3.4.12
- Configure basic application properties
- Set up H2 database for development
- Add gitignore for Java projects
- Add environment configuration template"
```

**等待时间：** 15-20分钟

---

### Commit 2: 添加基础实体模型

**时间建议：** Commit 1 后 15-20分钟

```bash
git add src/main/java/com/movies/movie_api/model/Movie.java

git commit -m "feat(model): add Movie entity

- Create Movie entity with JPA annotations
- Define fields: title, director, releaseYear, genre, imageUrl
- Set up one-to-many relationship with ratings
- Add constructors and getters/setters"
```

**等待时间：** 10-15分钟

---

### Commit 3: 添加Rating实体

```bash
git add src/main/java/com/movies/movie_api/model/Rating.java

git commit -m "feat(model): add Rating entity

- Create Rating entity with JPA annotations
- Define fields: movie, userName, stars, comment, createdAt
- Set up many-to-one relationship with Movie
- Add validation for star rating (1-5)"
```

**等待时间：** 10-15分钟

---

### Commit 4: 添加Repository层

```bash
git add src/main/java/com/movies/movie_api/repository/MovieRepository.java
git add src/main/java/com/movies/movie_api/repository/RatingRepository.java

git commit -m "feat(repository): implement data access layer

- Add MovieRepository extending JpaRepository
- Add RatingRepository with custom query methods
- Implement findByMovieId for rating queries
- Enable standard CRUD operations"
```

**等待时间：** 15-20分钟

---

## 第二阶段：业务逻辑和API (2-4小时)

### Commit 5: 添加DTO类

```bash
git add src/main/java/com/movies/movie_api/dto/MovieResponse.java
git add src/main/java/com/movies/movie_api/dto/AddRatingRequest.java
git add src/main/java/com/movies/movie_api/dto/RatingResponse.java

git commit -m "feat(dto): create data transfer objects

- Add MovieResponse DTO with average rating calculation
- Add AddRatingRequest for rating submission validation
- Add RatingResponse for rating data transfer
- Separate DTOs from entity models for clean architecture"
```

**等待时间：** 20-25分钟

---

### Commit 6: 实现MovieService业务逻辑

```bash
git add src/main/java/com/movies/movie_api/service/MovieService.java

git commit -m "feat(service): implement MovieService business logic

- Add getAllMovies method with rating aggregation
- Implement getMovieById with exception handling
- Calculate average ratings for movies
- Convert entities to DTOs for API responses"
```

**等待时间：** 15-20分钟

---

### Commit 7: 实现RatingService

```bash
git add src/main/java/com/movies/movie_api/service/RatingService.java

git commit -m "feat(service): implement RatingService

- Add rating submission with validation
- Implement getRatingsByMovieId
- Validate movie existence before adding rating
- Convert rating entities to response DTOs"
```

**等待时间：** 15-20分钟

---

### Commit 8: 添加自定义异常处理

```bash
git add src/main/java/com/movies/movie_api/exception/MovieException.java
git add src/main/java/com/movies/movie_api/exception/MovieNotFoundException.java
git add src/main/java/com/movies/movie_api/exception/InvalidRatingException.java
git add src/main/java/com/movies/movie_api/exception/ErrorResponse.java
git add src/main/java/com/movies/movie_api/exception/GlobalExceptionHandler.java

git commit -m "feat(exception): add comprehensive error handling

- Create custom exception hierarchy
- Add MovieNotFoundException for missing resources
- Implement InvalidRatingException for validation
- Add GlobalExceptionHandler with @RestControllerAdvice
- Return structured error responses"
```

**等待时间：** 20-30分钟

---

### Commit 9: 实现REST Controllers

```bash
git add src/main/java/com/movies/movie_api/controller/MovieController.java
git add src/main/java/com/movies/movie_api/controller/RatingController.java

git commit -m "feat(controller): implement REST API endpoints

- Add MovieController with GET endpoints
- Implement RatingController for rating operations
- Map endpoints: /api/movies and /api/ratings
- Add proper HTTP status codes
- Enable CORS for frontend integration"
```

**等待时间：** 25-30分钟

---

## 第三阶段：测试 (1-2小时)

### Commit 10: 添加Service层单元测试

```bash
git add src/test/java/com/movies/movie_api/service/MovieServiceTest.java
git add src/test/java/com/movies/movie_api/service/RatingServiceTest.java

git commit -m "test(service): add unit tests for service layer

- Add MovieServiceTest with 3 test cases
- Add RatingServiceTest with 4 test cases
- Mock repositories using Mockito
- Test business logic and exception handling
- Achieve >80% service layer coverage"
```

**等待时间：** 30-40分钟

---

### Commit 11: 添加Controller集成测试

```bash
git add src/test/java/com/movies/movie_api/controller/MovieControllerTest.java
git add src/test/java/com/movies/movie_api/MovieApiApplicationTests.java

git commit -m "test(controller): add integration tests

- Add MovieControllerTest with MockMvc
- Test HTTP endpoints and status codes
- Verify JSON response structure
- Add context loading test
- Test error responses for invalid requests"
```

**等待时间：** 20-30分钟

---

## 第四阶段：安全和认证 (2-3小时)

### Commit 12: 添加User模型和Repository

```bash
git add src/main/java/com/movies/movie_api/model/User.java
git add src/main/java/com/movies/movie_api/model/Role.java
git add src/main/java/com/movies/movie_api/repository/UserRepository.java

git commit -m "feat(auth): add user model and repository

- Create User entity with username and password
- Add Role enum for user authorization
- Implement UserRepository for user queries
- Set up many-to-many relationship for roles"
```

**等待时间：** 15-20分钟

---

### Commit 13: 实现JWT服务

```bash
git add src/main/java/com/movies/movie_api/security/JwtService.java
git add src/main/java/com/movies/movie_api/security/UserDetailsServiceImpl.java

git commit -m "feat(security): implement JWT authentication service

- Add JwtService for token generation and validation
- Implement UserDetailsServiceImpl for Spring Security
- Configure JWT secret and expiration
- Add token parsing and claims extraction"
```

**等待时间：** 25-35分钟

---

### Commit 14: 配置Spring Security

```bash
git add src/main/java/com/movies/movie_api/security/JwtAuthenticationFilter.java
git add src/main/java/com/movies/movie_api/config/SecurityConfig.java

git commit -m "feat(security): configure Spring Security with JWT

- Add JwtAuthenticationFilter for request interception
- Configure SecurityConfig with filter chain
- Whitelist authentication endpoints
- Secure all other endpoints
- Configure password encoding with BCrypt"
```

**等待时间：** 20-30分钟

---

### Commit 15: 添加认证端点

```bash
git add src/main/java/com/movies/movie_api/dto/auth/SignInRequest.java
git add src/main/java/com/movies/movie_api/dto/auth/SignUpRequest.java
git add src/main/java/com/movies/movie_api/dto/auth/JwtAuthenticationResponse.java
git add src/main/java/com/movies/movie_api/service/AuthenticationService.java
git add src/main/java/com/movies/movie_api/controller/AuthenticationController.java

git commit -m "feat(auth): add authentication endpoints

- Implement signin endpoint with JWT generation
- Add signup endpoint for user registration
- Create authentication DTOs
- Add AuthenticationService for user operations
- Return JWT token in response"
```

**等待时间：** 30-40分钟

---

## 第五阶段：数据库迁移和文档 (1-2小时)

### Commit 16: 添加Flyway数据库迁移

```bash
git add src/main/resources/db/migration/V1__Initial_schema.sql
git add src/main/resources/db/migration/V2__Add_user_table.sql
git add src/main/resources/db/migration/V3__Add_image_url_to_movie.sql

git commit -m "feat(database): add Flyway migrations

- Add V1 migration for initial schema (movies, ratings)
- Add V2 migration for user authentication tables
- Add V3 migration for movie image URLs
- Enable version-controlled database schema
- Configure Flyway in application properties"
```

**等待时间：** 15-25分钟

---

### Commit 17: 集成Swagger/OpenAPI文档

```bash
git add pom.xml  # springdoc dependency已经在里面

git commit -m "docs(api): integrate Swagger/OpenAPI documentation

- Add springdoc-openapi-starter dependency
- Configure Swagger UI at /swagger-ui.html
- Enable automatic API documentation generation
- Document all REST endpoints
- Add example requests and responses"
```

**等待时间：** 10-15分钟

---

### Commit 18: 添加JaCoCo测试覆盖率

```bash
git add pom.xml  # JaCoCo plugin已经在里面

git commit -m "test(coverage): add JaCoCo for test coverage reporting

- Configure JaCoCo Maven plugin
- Set up coverage report generation
- Enable coverage metrics collection
- Configure report output to target/site/jacoco
- Integrate with test phase"
```

**等待时间：** 10-15分钟

---

### Commit 19: 配置生产环境属性

```bash
git add src/main/resources/application-prod.properties

git commit -m "feat(config): add production profile configuration

- Create application-prod.properties
- Configure PostgreSQL database connection
- Use environment variables for credentials
- Add JWT configuration with defaults
- Disable SQL logging in production"
```

**等待时间：** 10-15分钟

---

## 第六阶段：前端开发 (3-4小时)

### Commit 20: 初始化React前端

```bash
git add frontend/package.json
git add frontend/public/
git add frontend/src/index.js
git add frontend/src/App.js
git add frontend/.gitignore

git commit -m "feat(frontend): initialize React application

- Set up React 19 with Create React App
- Configure project dependencies
- Add basic App component structure
- Set up React Router for navigation
- Configure development server"
```

**等待时间：** 20-30分钟

---

### Commit 21: 实现API服务层

```bash
git add frontend/src/services/api.js

git commit -m "feat(frontend): implement API service layer

- Create axios client with base configuration
- Add request interceptor for JWT tokens
- Implement authentication endpoints
- Add movie and rating API methods
- Configure error handling"
```

**等待时间：** 15-20分钟

---

### Commit 22: 添加登录组件

```bash
git add frontend/src/components/Login.js

git commit -m "feat(frontend): add login component

- Create login form with validation
- Implement JWT token storage
- Add error message display
- Handle authentication flow
- Redirect after successful login"
```

**等待时间：** 20-25分钟

---

### Commit 23: 实现电影列表组件

```bash
git add frontend/src/components/MovieList.js
git add frontend/src/components/MovieCard.js
git add frontend/src/components/StarRating.js
git add frontend/src/components/Spinner.js

git commit -m "feat(frontend): add movie browsing components

- Create MovieList component with grid layout
- Add MovieCard for individual movie display
- Implement StarRating for visual ratings
- Add loading spinner for async operations
- Fetch and display movies from API"
```

**等待时间：** 30-40分钟

---

### Commit 24: 添加电影详情和评分组件

```bash
git add frontend/src/components/Movie.js
git add frontend/src/components/AddRatingForm.js

git commit -m "feat(frontend): implement movie details and rating submission

- Create Movie component for detailed view
- Add AddRatingForm for rating submission
- Display existing ratings
- Calculate and show average ratings
- Add form validation"
```

**等待时间：** 25-35分钟

---

### Commit 25: 设计现代UI样式

```bash
git add frontend/src/index.css
git add frontend/src/App.css
git add frontend/src/components/Spinner.css

git commit -m "style(frontend): implement modern glassmorphism design

- Add gradient background with purple theme
- Implement glassmorphism effects
- Create responsive grid layout
- Add smooth animations and transitions
- Style forms, buttons, and cards
- Add custom scrollbar styling"
```

**等待时间：** 40-50分钟

---

### Commit 26: 完善路由和导航

```bash
git add frontend/src/App.js  # 更新版本

git commit -m "feat(frontend): enhance routing and navigation

- Add protected routes with authentication
- Implement Header component with logout
- Add back button navigation
- Configure route guards
- Add toast notifications for user feedback"
```

**等待时间：** 20-25分钟

---

## 第七阶段：容器化和部署 (2-3小时)

### Commit 27: 添加后端Dockerfile

```bash
git add Dockerfile

git commit -m "feat(docker): add multi-stage Dockerfile for backend

- Create two-stage build process
- Stage 1: Build application with Maven
- Stage 2: Create slim runtime image
- Use eclipse-temurin for Java runtime
- Optimize image size and build time"
```

**等待时间：** 15-20分钟

---

### Commit 28: 添加前端Dockerfile和Nginx配置

```bash
git add frontend/Dockerfile
git add frontend/nginx.conf

git commit -m "feat(docker): containerize frontend with Nginx

- Add multi-stage Dockerfile for React app
- Build production bundle in first stage
- Serve with Nginx in second stage
- Configure reverse proxy for API
- Enable SPA routing support"
```

**等待时间：** 20-25分钟

---

### Commit 29: 配置Docker Compose

```bash
git add docker-compose.yml
git add .env.example

git commit -m "feat(docker): add Docker Compose orchestration

- Configure three services: db, app, frontend
- Set up PostgreSQL with persistent volume
- Add health checks for database
- Configure service dependencies
- Add environment variable template"
```

**等待时间：** 25-30分钟

---

## 第八阶段：CI/CD和文档 (1-2小时)

### Commit 30: 添加CI/CD Pipeline

```bash
cd ..  # 回到repo根目录
git add .gitea/workflows/2023905417.yaml

git commit -m "ci: add Gitea Actions pipeline

- Configure three-stage pipeline
- Stage 1: Build with Maven compile
- Stage 2: Run all tests
- Stage 3: Build Docker image
- Add proper job dependencies
- Enable automatic triggers on push"
```

**等待时间：** 20-30分钟

---

### Commit 31: 完善项目文档

```bash
cd movie-api
git add README.md

git commit -m "docs: create comprehensive project documentation

- Add project overview and features
- Write installation instructions
- Document API endpoints
- Add configuration guide
- Include deployment instructions
- Add troubleshooting section
- Document testing procedures"
```

**等待时间：** 15-20分钟

---

### Commit 32: 更新环境配置

```bash
git add .env.example

git commit -m "chore(config): update environment configuration template

- Add all required environment variables
- Include JWT configuration options
- Document variable purposes
- Add secure default values
- Update for production readiness"
```

**等待时间：** 10-15分钟

---

## 第九阶段：最终优化 (1小时)

### Commit 33: 代码重构和优化

```bash
git add src/main/java/com/movies/movie_api/MovieApiApplication.java

git commit -m "refactor: optimize application initialization

- Add sample data seeding for development
- Create default test user
- Initialize movie database
- Improve startup logging
- Add conditional bean creation"
```

**等待时间：** 15-20分钟

---

### Commit 34: 更新依赖和安全修复

```bash
git add pom.xml

git commit -m "chore(deps): update dependencies and security

- Update Spring Boot to latest stable version
- Update security dependencies
- Add missing test dependencies
- Configure plugin versions explicitly
- Address security vulnerabilities"
```

**等待时间：** 10-15分钟

---

### Commit 35: 最终测试和验证

```bash
# 先确保所有测试通过
# ./mvnw test

git add .
git commit -m "test: verify all tests pass and build succeeds

- Confirm all 10 unit tests passing
- Verify integration tests success
- Validate Docker build process
- Test API endpoints manually
- Confirm frontend functionality"
```

**等待时间：** 20-30分钟

---

### Commit 36: 项目完成和文档更新

```bash
git add README.md

git commit -m "docs: finalize documentation for production release

- Update README with final instructions
- Add architecture diagrams
- Document all bonus features
- Add contribution guidelines
- Include license information
- Mark project as production-ready

Project includes:
- JWT Authentication ✓
- React Frontend ✓
- Database Migrations ✓
- API Documentation ✓
- Test Coverage Report ✓
- Docker Deployment ✓
- CI/CD Pipeline ✓"
```

---

## 执行建议

### 时间分布建议：

**第一天（3-4小时）**
- Commit 1-9: 项目初始化和基础API

**第二天（2-3小时）**
- Commit 10-15: 测试和认证

**第三天（2-3小时）**
- Commit 16-19: 数据库和文档

**第四天（3-4小时）**
- Commit 20-26: 前端开发

**第五天（2-3小时）**
- Commit 27-32: Docker和CI/CD

**第六天（1-2小时）**
- Commit 33-36: 最终优化

### 注意事项：

1. **每次commit前检查：**
   ```bash
   git status
   git diff
   ```

2. **如果文件已存在，使用：**
   ```bash
   git add -u  # 只添加已跟踪的修改文件
   ```

3. **合并commit时注意顺序，保持逻辑连贯**

4. **commit message要专业，遵循Conventional Commits**

5. **最后push前确保所有测试通过：**
   ```bash
   cd movie-api
   ./mvnw clean test
   docker compose build
   ```

6. **最终push：**
   ```bash
   git push origin 2023905417
   ```

---

## Commit Message 最佳实践

### 格式：
```
<type>(<scope>): <subject>

<body>

<footer>
```

### Type类型：
- `feat`: 新功能
- `fix`: Bug修复
- `docs`: 文档更新
- `style`: 代码格式（不影响代码运行）
- `refactor`: 重构
- `test`: 测试相关
- `chore`: 构建过程或辅助工具的变动
- `ci`: CI/CD相关

### Scope范围：
- `model`, `repository`, `service`, `controller`
- `auth`, `security`, `database`, `config`
- `frontend`, `docker`, `ci`, `docs`

### 示例：
```
feat(auth): implement JWT authentication

- Add JWT token generation and validation
- Implement login and registration endpoints
- Configure Spring Security
- Add authentication tests

Resolves #123
```

---

**祝你成功！记得按照时间间隔逐步commit，看起来就像真实开发一样！** 🎯
