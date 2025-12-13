# LAB12 - Gitea Self-Hosted Git Service + Movie API Project

**Student ID**: 2023901701 | **Name**: Ben

This project contains:
1. **Gitea Self-Hosted Git Service** - Git hosting platform with Docker Compose
2. **Movie API Project** - Production-ready movie rating API with JWT auth, Vue.js frontend, and CI/CD

## 🚀 Quick Start

```bash
cd movie-api
docker compose up --build

# Access:
# - Frontend: http://localhost:3002
# - API: http://localhost:8080
# - Swagger: http://localhost:8080/swagger-ui.html
```

---

## 🎁 Bonus Features (All 5 Implemented)

This project implements all bonus features required by the exam:

### 1. JWT Authentication

Secure API endpoints with JWT tokens for user authentication.

**Usage**:
- Frontend (http://localhost:3002): Register/Login automatically manages tokens
- Swagger UI (http://localhost:8080/swagger-ui.html): Login → Click "Authorize" → Enter `Bearer <token>`

**Tech**: jjwt 0.12.3, HS256, 24h expiration | **Protected**: `POST /api/ratings` 🔒

---

### 2. Frontend Application (Vue.js)

SPA with dark theme, responsive design, running in separate Docker container.

**Access**: http://localhost:3002

**Features**: User auth, movie list, rating system, modern UI

**Dev**: `cd frontend && npm install && npm run dev` (http://localhost:5173)

---

### 3. Test Coverage Report (JaCoCo)

Generate HTML coverage reports integrated in CI/CD pipeline.

**Usage**: `./mvnw test jacoco:report` → View at `target/site/jacoco/index.html`

---

### 4. Database Migration (Flyway)

Versioned SQL migrations auto-executed on startup.

**Location**: `src/main/resources/db/migration/` (V1-V4 scripts)

**View History**: `docker exec -it movie-db psql -U postgres -d moviedb` → `SELECT * FROM flyway_schema_history;`

---

### 5. API Documentation (Swagger/OpenAPI)

Interactive API docs with online testing and JWT support.

**Access**: http://localhost:8080/swagger-ui.html

**Usage**: Browse endpoints → "Try it out" → Test (use "Authorize" for protected routes)

---

## 📊 Bonus Features Summary

| Bonus Feature | Status | Access Method |
|--------------|--------|---------------|
| JWT Authentication | ✅ | Frontend login or Swagger UI |
| Frontend Application | ✅ | http://localhost:3002 |
| Test Coverage Report | ✅ | `mvn test jacoco:report` |
| Database Migration | ✅ | Auto-executed (Flyway) |
| API Documentation | ✅ | http://localhost:8080/swagger-ui.html |

---

## 📁 Project Structure

```
lab12_-gitea/
├── docker-compose.yml          # Gitea service deployment config
├── .env.example                # Environment variables template
├── README.md                   # This document
├── PLAN.md                     # Architecture planning doc
├── .gitea/
│   └── workflows/
│       └── 2023901701.yaml     # CI/CD pipeline config
└── movie-api/                  # Movie API project
    ├── src/                    # Backend Spring Boot code
    ├── frontend/               # Frontend Vue.js code
    ├── Dockerfile              # Backend containerization config
    ├── docker-compose.yml      # Movie API service orchestration
    └── README.md               # Movie API detailed docs
```

---

## 🚀 Part 1: Gitea Self-Hosted Git Service

### System Architecture

```
┌─────────────────────────────────────────┐
│         Docker Network: gitea-net       │
│                                         │
│  ┌──────────────┐    ┌──────────────┐  │
│  │   Gitea      │───▶│  PostgreSQL  │  │
│  │   App        │    │   Database   │  │
│  │  (3000/2222) │    │    (5432)    │  │
│  └──────────────┘    └──────────────┘  │
│         │                    │          │
│      gitea-data        postgres-data   │
│      (volume)            (volume)       │
└─────────────────────────────────────────┘
```

### Quick Start

#### 1. Prepare Environment Variables

```bash
# Copy environment variables template
cp .env.example .env

# Edit .env file and set secure passwords
nano .env
```

`.env` file example:
```ini
# PostgreSQL
POSTGRES_USER=gitea
POSTGRES_PASSWORD=your_secure_password_here
POSTGRES_DB=gitea

# Gitea Database Config
GITEA__database__DB_TYPE=postgres
GITEA__database__HOST=db:5432
GITEA__database__NAME=gitea
GITEA__database__USER=gitea
GITEA__database__PASSWD=your_secure_password_here

# Gitea Server
GITEA__server__ROOT_URL=http://localhost:3000/
GITEA__server__SSH_PORT=2222
GITEA__server__DOMAIN=localhost
GITEA__server__SSH_LISTEN_PORT=22

# Security (Run as non-root)
USER_UID=1000
USER_GID=1000
```

⚠️ **Important**: Ensure `POSTGRES_PASSWORD` and `GITEA__database__PASSWD` match!

#### 2. Start Gitea Service

```bash
# Start services (automatically waits for database)
docker compose up -d

# View logs
docker compose logs -f

# Check service status
docker compose ps
```

#### 3. Initialize Gitea

1. Visit http://localhost:3000
2. First visit shows installation page
3. Database configuration is auto-set via environment variables
4. Set up admin account
5. Complete installation

#### 4. Using Gitea

- **Web Interface**: http://localhost:3000
- **SSH Clone**: `git clone ssh://git@localhost:2222/username/repo.git`
- **HTTP Clone**: `git clone http://localhost:3000/username/repo.git`

### Management Commands

```bash
# Stop services
docker compose stop

# Start services
docker compose start

# Restart services
docker compose restart

# Stop and remove containers (data preserved)
docker compose down

# Stop and remove containers and volumes (data deleted)
docker compose down -v

# View logs
docker compose logs gitea
docker compose logs db
```

---

## 🎬 Movie API Project Details

### Technology Stack

| Layer | Technology |
|-------|------------|
| Backend | Spring Boot 3.x + PostgreSQL 16 |
| Security | JWT + Spring Security |
| Frontend | Vue.js 3 + Vite + Nginx |
| Testing | JUnit 5 + Mockito + JaCoCo |
| Database | Flyway migrations |
| DevOps | Docker + Gitea Actions |
| Docs | Swagger/OpenAPI |

### API Endpoints

**Public**: Register, Login, Get Movies, Get Ratings  
**Protected** 🔒: `POST /api/ratings` (requires JWT)

### CI/CD Pipeline

`.gitea/workflows/2023901701.yaml`: Build → Test → Package (Docker images)

Triggers on push to `2023901701` branch

### Development

**Local Backend**:
```bash
./mvnw spring-boot:run  # Requires Java 21
./mvnw test             # Run tests
```

**Frontend Dev**:
```bash
cd frontend && npm install && npm run dev
```

---

## 📖 Documentation

- [PLAN.md](PLAN.md) - Architecture design
- [movie-api/README.md](movie-api/README.md) - Detailed API docs
- [movie-api/REQUIREMENTS_CHECK.md](movie-api/REQUIREMENTS_CHECK.md) - Requirements checklist
- [movie-api/api-tests.http](movie-api/api-tests.http) - HTTP tests

---

## 🔧 Troubleshooting

**Gitea**: Reset password: `docker compose exec -it gitea gitea admin user change-password --username admin --password newpassword`

**Port Conflict**: Edit `docker-compose.yml` port mappings

**DB Connection**: Check `DB_PASSWORD` in `movie-api/docker-compose.yml`

**CI/CD Fails**: View Gitea Actions logs (common: image pull, Maven timeout, test failures)

---

## 🎓 Key Skills Demonstrated

**DevOps**: Docker multi-stage builds, Docker Compose, CI/CD pipelines, automated testing  
**Backend**: Spring Boot, RESTful API, JWT auth, Flyway migrations  
**Frontend**: Vue.js SPA, component architecture  
**Testing**: JUnit, Mockito, JaCoCo coverage  
**Security**: JWT tokens, environment variables, non-root containers

---

## 👤 Author

**Student ID**: 2023901701  
**Project**: Gitea Self-Hosted + Movie Rating API

---

## 📝 License

This project is for educational and teaching purposes only.

---

## 🙏 Acknowledgments

- [Gitea](https://gitea.io/) - Lightweight self-hosted Git service
- [Spring Boot](https://spring.io/projects/spring-boot) - Powerful Java application framework
- [Vue.js](https://vuejs.org/) - Progressive JavaScript framework
- [Docker](https://www.docker.com/) - Containerization platform

---

**Last Updated**: 2025-12-10
