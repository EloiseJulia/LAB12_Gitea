# Lab14: CI/CD Pipeline for Movie API

A complete practice project of CI/CD workflow for a Spring Boot-based movie rating API, covering unit testing, Docker containerization, Gitea Actions automation, and remote deployment to Gitee.

## 📋 Project Overview

### Objective

Implement end-to-end CI/CD for a movie API service, including:

- Unit test development (25% assessment weight)
- Docker containerization & orchestration
- Gitea Actions pipeline automation
- Code synchronization to Gitee remote repository

### Project Structure

```plaintext
lab14/
├── movie-api/                # Core Spring Boot API service
│   ├── src/                  # Source code & unit tests
│   ├── Dockerfile            # API service Docker build config
│   └── docker-compose.yml    # API + PostgreSQL orchestration
├── .gitea/
│   └── workflows/
│       └── lab14-ci.yml      # Gitea Actions CI/CD pipeline
├── .gitignore                # Optimized ignore rules
└── README.md                 # Lab14 documentation
```

## 🔄 CI/CD Pipeline (Gitea Actions)

### Pipeline Stages

| Stage    | Purpose                              | Key Commands                                                 |
| -------- | ------------------------------------ | ------------------------------------------------------------ |
| `test`   | Run unit tests (ensure code quality) | `cd movie-api && mvn clean test`                             |
| `build`  | Build artifact & Docker image        | `cd movie-api && mvn package -DskipTests && docker build -t movie-api:latest .` |
| `deploy` | Deploy containers (API + PostgreSQL) | `cd movie-api && docker-compose up -d`                       |

### Trigger Rules

- Automatic trigger on `push` to `2023905416` branch
- Manual trigger via Gitea Actions UI → `Run workflow`

## 📊 Assessment Completion

| Module            | Weight | Status | Verification Method                                          |
| ----------------- | ------ | ------ | ------------------------------------------------------------ |
| Unit Tests        | 25%    | ✅ Done | `mvn test` in movie-api (100% pass rate)                     |
| Docker Deployment | 30%    | ✅ Done | `docker-compose up -d` → API accessible at `localhost:8080/api/movies` |
| CI/CD Pipeline    | 30%    | ✅ Done | Gitea Actions runs successfully (test → build → deploy)      |
| Gitee Submission  | 5%     | ✅ Done | Code synced to Gitee `2023905416` branch                     |
| Documentation     | 10%    | ✅ Done | Detailed READMEs (root + movie-api)                          |

## 🚀 Quick Start

### 1. Clone Repository

```bash
git clone https://gitee.com/professor_baptiste/lab12_-gitea.git
cd lab12_-gitea
git checkout 2023905416
```

### 2. Run Local Tests

```bash
cd movie-api
mvn test  # Execute all unit tests
```

### 3. Trigger CI/CD Pipeline

#### Option 1: Automatic (Push Code)

```bash
git add .
git commit -m "Lab14: Complete CI/CD workflow"
git push gitee 2023905416
```

#### Option 2: Manual (Gitea UI)

1. Go to Gitea repo → `Actions` tab
2. Select `Lab14 CI/CD Pipeline` → `Run workflow`
3. Choose `2023905416` branch → Click `Run`

### 4. Verify Deployment

```bash
# Check running containers
docker-compose ps -a

# Test API endpoint
curl http://localhost:8080/api/movies
```

## ❗ Common Issues & Fixes

| Issue                               | Solution                                                     |
| ----------------------------------- | ------------------------------------------------------------ |
| Pipeline stuck in `Waiting`         | Check Gitea Runner status (Admin → Runners); restart if inactive |
| Docker container fails to start     | Check port conflicts (8080/5432); view logs: `docker-compose logs` |
| Gitee push rejected (`fetch first`) | Run: `git pull gitee 2023905416 --rebase` then `git push`    |

## 📞 Project Info

- **Branch**: `2023905416`
- **Gitee Repo**: https://gitee.com/professor_baptiste/lab12_-gitea
- **Last Updated**: 2025-12-13
