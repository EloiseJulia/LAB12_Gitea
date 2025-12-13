# Flask Docker Compose Lab - Starter

**CHU 2025-2026 | Lab 12 Starter Code**

This is the starter code for Lab 12. The Flask application is pre-written so you can focus on Docker Compose.

---

## 🎯 Your Mission

Complete this project by creating the following files:

- [ ✅ ] `Dockerfile` - Container definition for Flask app
- [ ✅ ] `docker-compose.yml` - Multi-container orchestration (Flask + PostgreSQL)
- [ ✅ ] `.env.example` - Environment variables template
- [ ✅ ] Complete this README with deployment instructions

---

## 📋 What's Already Done

✅ **Flask application** (`app.py`)
- Simple REST API with 3 endpoints
- PostgreSQL connection
- Basic error handling

✅ **Dependencies** (`requirements.txt`)
- Flask 3.0.0
- psycopg2-binary (PostgreSQL driver)

✅ **Git configuration** (`.gitignore`)
- Excludes Python cache, virtual env, .env

---

## 🚀 Prerequisites

Before starting, ensure you have:

- Docker installed (version 20.10+)
- Docker Compose installed (version 2.0+)
- Git (for cloning this repository)

---

## 🏗️ Project Structure

```
lab12-starter/
├── app.py                   # Flask application (PROVIDED)
├── requirements.txt         # Python dependencies (PROVIDED)
├── .gitignore              # Git ignore rules (PROVIDED)
├── Dockerfile              # TODO: You create this
├── docker-compose.yml      # TODO: You create this
├── .env.example            # TODO: You create this
└── README.md               # TODO: Complete this file
```

---

## 📝 TODO: Add Quick Start Instructions

After creating your `Dockerfile` and `docker-compose.yml`, document how to run the project:

### 1. Clone the repository

```bash
# TODO: Add git clone command
git clone -b 2023905937 git@gitee.com:professor_baptiste/lab12_-starter.git
```

### 2. Create environment file

```bash
# TODO: Add instructions for .env
cd lab12_-starter
cp .env.example .env
```

### 3. Build and run

```bash
# TODO: Add docker compose commands
mv "lab12_-starter" "lab12_starter"  #if unable to get image
docker compose up -d
```

### 4. Test the application

```bash
# TODO: Add curl commands to test endpoints
### 1. Test Basic Connection
curl http://localhost:5000/

### 2. Check Health Status
curl http://localhost:5000/health

### 3. Create a New User
curl -X POST http://localhost:5000/users \
  -H "Content-Type: application/json" \
  -d '{"username": "alice", "email": "alice@example.com"}'

### 4. Retrieve All Users
curl http://localhost:5000/users
```

---

## 📡 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/` | Welcome message |
| GET | `/health` | Health check (includes DB connection test) |
| GET | `/users` | Get all users |
| POST | `/users` | Create new user |

### Example: Create a user

```bash
curl -X POST http://localhost:5000/users \
  -H "Content-Type: application/json" \
  -d '{"username": "alice", "email": "alice@example.com"}'
```

### Example: Get all users

```bash
curl http://localhost:5000/users
```

---

## 🐳 TODO: Add Docker Commands

Document the essential Docker Compose commands:

```bash
# TODO: Start services
docker compose up -d

# TODO: Stop services
docker compose down

# TODO: View logs
docker compose logs
docker compose logs -f

# TODO: Rebuild after changes
docker compose up -d --build

```

---

## 🔧 TODO: Add Troubleshooting Section

Common issues you might encounter:

**Issue 1: Port already in use**
```bash
# TODO: Add solution
sudo lsof -i :5000
sudo kill -9 <PID>
# Or change ports in docker-compose.yml
```

**Issue 2: Database connection failed**
```bash
# TODO: Add solution
docker compose logs db
docker compose restart db
cp .env.example .env
```

---

## 📚 Technologies Used

- **Python 3.11** - Programming language
- **Flask 3.0** - Web framework
- **PostgreSQL 15** - Database
- **Docker** - Containerization
- **Docker Compose** - Multi-container orchestration

---

## 👥 Author

- **Leah** - CHU Student 2025-2026

---

## 📖 Lab Instructions

For complete lab instructions, refer to the Lab 12 course document.

**Key tasks:**
1. Create `Dockerfile` to containerize the Flask app
2. Create `docker-compose.yml` to orchestrate Flask + PostgreSQL
3. Create `.env.example` with required environment variables
4. Test that `docker compose up -d` works
5. Complete this README with all TODO sections
6. Push to your Gitee repository

---

**Good luck!** 🚀
