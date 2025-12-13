# LAB12_Gitea

#### Description
Lab 12 environment with a self-hosted Gitea setup plus the movie-api exam project.

#### Software Architecture
- Gitea + PostgreSQL via docker-compose (root).
- `movie-api/`: Spring Boot REST API with JWT, JPA, PostgreSQL (prod), H2 (tests), Dockerfile, docker-compose, Gitea Actions CI.

#### Installation
1. Copy `.env.example` to `.env` in `movie-api/` and fill DB/JWT secrets.
2. Build & start app + DB: `cd movie-api && docker compose up --build`.

#### Instructions
1. Run tests: `cd movie-api && mvn test`.
2. Start locally without Docker: `cd movie-api && mvn spring-boot:run` (uses H2).
3. CI: push to branch `2023905495` to trigger `.gitea/workflows/2023905495.yaml` (build/test/docker build).

#### Contribution
1. Fork the repository.
2. Create branch `feat_xxx`.
3. Commit your code.
4. Create Pull Request.

#### Gitee Feature
1. Use localized README files (e.g., `README_en.md`, `README_zh.md`).
2. Gitee blog: https://blog.gitee.com
3. Explore projects: https://gitee.com/explore
4. GVP projects: https://gitee.com/gvp
5. Help docs: https://gitee.com/help
6. Popular members: https://gitee.com/gitee-stars/
 not only mastered the core usage of Docker Compose but also developed a DevOps mindset — treating application deployment as an "configurable, reproducible, and maintainable" project rather than simple command execution. In the future, I will focus on improving my documentation and troubleshooting skills to lay a foundation for operation and maintenance work in complex production environments.
```
