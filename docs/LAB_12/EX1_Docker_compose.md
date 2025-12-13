# Lab 12: Docker Compose & Project Deployment

**CHU 2025-2026 | DevOps & System Administration Course**

---

## 📦 Starter Repository

**Before starting this lab, you MUST access the starter code:**

**Repository URL:**  
https://gitee.com/professor_baptiste/lab12_-starter

**⚠️ IMPORTANT: Join the repository (within 48 hours)**  
Use this invitation link to get access:  
https://gitee.com/professor_baptiste/lab12_-starter/invite_link?invite=6955991ca0cc86b6b524b9da4d402fd98ce79db06e42b01ee511b1509403e86e73f12fe2dba300d05a8eecda7e932207
**Once you have access:**

1. **Clone the repository:**

   ```bash
   git clone https://gitee.com/professor_baptiste/lab12_-starter.git
   cd lab12_-starter
   ```

2. **Create YOUR branch (use your student ID):**

   ```bash
   # Replace 2023000000 with YOUR student ID
   git checkout -b 2023000000

   # Example: If your student ID is 2023123456
   # git checkout -b 2023123456
   ```

3. **Work ONLY on your branch, NOT on master!**

**What's in the starter:**

- ✅ `app.py` - Complete Flask application (you don't need to modify this)
- ✅ `requirements.txt` - Python dependencies
- ✅ `.gitignore` - Git configuration
- ✅ `README.md` - Template with TODOs for you to complete

**What you will create:**

- ⚠️ `Dockerfile` - Container definition
- ⚠️ `docker-compose.yml` - Multi-container orchestration
- ⚠️ `.env.example` - Environment variables template
- ⚠️ Complete the README documentation

**Submission:** Push to YOUR branch (your student ID), NOT to master!

---

## 🎯 Learning Objectives

By the end of this lab, you will be able to:

- ✅ Understand multi-container applications with Docker Compose
- ✅ Write and configure `docker-compose.yml` files
- ✅ Prepare professional projects for Gitee submission
- ✅ Write comprehensive README files with deployment instructions
- ✅ Manage environment variables and secrets securely
- ✅ Deploy complete applications with one command
- ✅ **Understand the foundation for CI/CD pipelines** (next lab!)

**Why this matters for CI/CD:**

- Docker Compose is used in CI/CD pipelines to test applications
- Professional project structure is required for automated deployments
- Environment management is critical for different environments (dev/staging/prod)
- This lab prepares you for **Lab 13: CI/CD with Gitee**

---

## 📚 Prerequisites

**Before starting this lab:**

- ✅ **Lab 10 complete** - Docker basics, containers, images
- ✅ **Lab 11 complete** - Dockerfile creation, image building
- ✅ Understand how to build images from Dockerfile
- ✅ Know basic networking concepts (ports, localhost)

**Quick Review Check:**

```bash
# Can you do these without looking?
docker build -t myapp:1.0 .
docker run -d -p 5000:5000 myapp:1.0
docker ps
docker logs <container-id>
```

If you struggle with the above, **review Lab 11 first!**

---

## Part 1: Why Docker Compose? (15 minutes)

### 1.1 The Problem with Multiple Containers

**Scenario:** You have a Flask web application that needs:

- A Flask app container (your code)
- A PostgreSQL database container

**Without Docker Compose, you'd need:**

```bash
# Create network
docker network create myapp-network

# Start database
docker run -d \
  --name postgres \
  --network myapp-network \
  -e POSTGRES_PASSWORD=secret \
  -e POSTGRES_DB=mydb \
  -v postgres-data:/var/lib/postgresql/data \
  postgres:15

# Build and start app
docker build -t myapp:1.0 .
docker run -d \
  --name webapp \
  --network myapp-network \
  -p 5000:5000 \
  -e DATABASE_URL=postgresql://postgres:secret@postgres:5432/mydb \
  myapp:1.0
```

**Problems with this approach:**

- 😵 Too many commands to remember
- 🐛 Easy to make mistakes in environment variables
- 🔄 Hard to reproduce on other machines
- 📝 Difficult to document and share
- ⏰ Takes time to start everything

### 1.2 The Docker Compose Solution

**With Docker Compose, all of the above becomes:**

```bash
docker compose up -d
```

**That's it!** 🎉

Docker Compose uses a **YAML file** (`docker-compose.yml`) to define:

- All your services (containers)
- Networks between them
- Volumes for data persistence
- Environment variables
- Dependencies and startup order

**Visual representation:**

```
┌─────────────────────────────────────────────────┐
│           docker-compose.yml                    │
│  Defines everything in one file!                │
└───────────────────┬─────────────────────────────┘
                    │
        ┌───────────┴───────────┐
        ▼                       ▼
    ┌──────┐              ┌──────┐
    │  db  │◄─────────────│ web  │
    │(DB)  │              │(API) │
    └──────┘              └──────┘
        │                     │
        ▼                     ▼
    postgres-             (exposed)
     data                 port 5000
    (volume)

All services communicate via service names!
Example: web connects to database using "db:5432"
```

---

## Part 2: Understanding docker-compose.yml (30 minutes)

### 2.1 Basic Structure

A `docker-compose.yml` file has this structure:

```yaml
version: "3.8" # Docker Compose version

services: # Define your containers here
  service1:
    # Configuration for first container

  service2:
    # Configuration for second container

networks:# Define custom networks (optional)
  # Network definitions

volumes:# Define named volumes (optional)
  # Volume definitions
```

### 2.2 Simple Example: Flask + PostgreSQL

Let's break down a complete example:

```yaml
version: "3.8"

services:
  # Database service
  db:
    image: postgres:15
    container_name: myapp-postgres
    environment:
      POSTGRES_USER: appuser
      POSTGRES_PASSWORD: apppass
      POSTGRES_DB: appdb
    volumes:
      - postgres-data:/var/lib/postgresql/data
    networks:
      - backend
    restart: unless-stopped

  # Web application service
  web:
    build: . # Build from Dockerfile in current directory
    container_name: myapp-web
    ports:
      - "5000:5000"
    environment:
      DATABASE_URL: postgresql://appuser:apppass@db:5432/appdb
      FLASK_ENV: production
    depends_on:
      - db
    networks:
      - backend
    restart: unless-stopped

networks:
  backend:
    driver: bridge

volumes:
  postgres-data:
```

**Let's understand each part:**

#### Service Definition: `db`

```yaml
db:
  image: postgres:15 # Use official PostgreSQL 15 image
  container_name: myapp-postgres # Custom name for the container
  environment: # Environment variables for PostgreSQL
    POSTGRES_USER: appuser
    POSTGRES_PASSWORD: apppass
    POSTGRES_DB: appdb
  volumes: # Persist data even if container stops
    - postgres-data:/var/lib/postgresql/data
  networks:
    - backend # Connect to 'backend' network
  restart: unless-stopped # Auto-restart if crashes
```

**Key concepts:**

- `image:` - Which Docker Hub image to use (no build needed)
- `container_name:` - Friendly name instead of random ID
- `environment:` - Pass configuration to container
- `volumes:` - Save data permanently
- `networks:` - How containers communicate
- `restart:` - What to do if container stops

#### Service Definition: `web`

```yaml
web:
  build: . # Build from Dockerfile in current directory
  container_name: myapp-web
  ports:
    - "5000:5000" # Map host:container ports
  environment:
    DATABASE_URL: postgresql://appuser:apppass@db:5432/appdb
  depends_on:
    - db # Start 'db' before 'web'
  networks:
    - backend
  restart: unless-stopped
```

**Key concepts:**

- `build: .` - Build custom image from `./Dockerfile`
- `ports:` - Expose container port to host machine
- `depends_on:` - Start database before web app
- **Notice:** We use `db` as hostname (not localhost or IP!)

### 2.3 Understanding Service Communication

**Important concept:** Containers can talk to each other using **service names** as hostnames!

```yaml
services:
  db:
    # PostgreSQL running here

  web:
    environment:
      # We use 'db' (the service name) as hostname!
      DATABASE_URL: postgresql://user:pass@db:5432/dbname
        ^^
        service name = hostname
```

**Why does this work?**

- Docker Compose creates a custom network
- All services in the same network can resolve each other by name
- Service name `db` → IP address of database container
- This works automatically! No need for manual networking

### 2.4 Volumes vs Bind Mounts

**Named volumes** (recommended for data persistence):

```yaml
volumes:
  - postgres-data:/var/lib/postgresql/data
```

- Data stored in Docker-managed location
- Survives container deletion
- Portable across systems

**Bind mounts** (useful for development):

```yaml
volumes:
  - ./app:/app # Mount local directory into container
```

- Direct access to host filesystem
- Changes reflected immediately (hot reload)
- Good for development, not production

---

## Part 3: Hands-On Example - Using the Starter Code (40 minutes)

### 3.0 Important: We're Using a Starter Repository

**Why a starter code?**

- The Flask application is pre-written so you can **focus on Docker Compose**
- This lab teaches DevOps skills, not Flask development
- In real companies, you often containerize existing applications

**What's provided:**

- ✅ Complete Flask application (`app.py`)
- ✅ Dependencies list (`requirements.txt`)
- ✅ Git configuration (`.gitignore`)
- ✅ README template to complete

**What you create:**

- ⚠️ `Dockerfile` - Your container definition
- ⚠️ `docker-compose.yml` - Multi-container orchestration (main goal!)
- ⚠️ `.env.example` - Environment variables template
- ⚠️ Complete the README with your documentation

---

### 3.1 Join the Repository and Create Your Branch

**Step 1: Accept the invitation (DEADLINE: 48 hours)**

Click on this invitation link to join the repository:

```
https://gitee.com/professor_baptiste/lab12_-starter/invite_link?invite=6955991ca0cc86b6b524b9da4d402fd940ddcf430bc31442e511b1509403e86e73f12fe2dba300d05a8eecda7e932207
```

⚠️ **Important:** You have **48 hours** to accept the invitation!

**Step 2: Clone the repository**

```bash
# Clone the starter repository
git clone https://gitee.com/professor_baptiste/lab12_-starter.git
cd lab12_-starter
```

**Step 3: Create your personal branch**

⚠️ **CRITICAL:** You must work on your own branch named with your **student ID**

```bash
# Create and switch to your branch
# Replace 2023000000 with YOUR student ID
git checkout -b 2023000000

# Example if your student ID is 2023123456:
# git checkout -b 2023123456
```

**Why your own branch?**

- Each student works independently
- Prevents conflicts with other students
- Easy for instructor to review your work
- Professional Git workflow practice

**Verify your branch:**

```bash
# Check you're on your branch
git branch
# You should see: * 2023000000 (with a star)
```

---

### 3.2 Understand the Provided Application (5 minutes)

**Read `app.py` to understand what the application does:**

```bash
# View the application code
cat app.py
```

**Key points to notice:**

- Simple Flask app with 4 endpoints (/, /health, /users GET, /users POST)
- Uses `psycopg2` to connect to PostgreSQL (not SQLAlchemy ORM)
- Gets database URL from environment variable `DATABASE_URL`
- Creates users table automatically if it doesn't exist

**Test your understanding:**

- What port does Flask run on? (5000)
- What environment variable contains the database connection? (DATABASE_URL)
- What happens when you access `/health`? (Tests database connection)

### 3.3 Step 1: Create Dockerfile (10 minutes)

Now create your `Dockerfile` to containerize the Flask application.

**File: `Dockerfile`**

```dockerfile
# Use Python 3.11 slim image as base
FROM python:3.11-slim

# Set working directory
WORKDIR /app

# Install system dependencies for PostgreSQL
RUN apt-get update && apt-get install -y \
    gcc \
    postgresql-client \
    && rm -rf /var/lib/apt/lists/*

# Copy requirements file
COPY requirements.txt .

# Install Python dependencies
RUN pip install --no-cache-dir -r requirements.txt

# Copy application code
COPY app.py .

# Expose Flask port
EXPOSE 5000

# Run the application
CMD ["python", "app.py"]
```

**Why each instruction:**

- `FROM python:3.11-slim` - Lightweight Python base image
- `WORKDIR /app` - All commands run in /app directory
- `RUN apt-get...` - Install PostgreSQL client libraries (required by psycopg2)
- `COPY requirements.txt` - Copy dependencies first (layer caching!)
- `RUN pip install` - Install Flask and psycopg2
- `COPY app.py` - Copy application code
- `EXPOSE 5000` - Document which port Flask uses
- `CMD ["python", "app.py"]` - Run the Flask application

### 3.4 Step 2: Create docker-compose.yml (15 minutes)

### 3.4 Step 2: Create docker-compose.yml (15 minutes)

This is the **main focus** of this lab! Create `docker-compose.yml` to orchestrate Flask + PostgreSQL.

**File: `docker-compose.yml`**

```yaml
version: "3.8"

services:
  # PostgreSQL Database
  db:
    image: postgres:15-alpine
    container_name: lab12-postgres
    environment:
      POSTGRES_USER: appuser
      POSTGRES_PASSWORD: apppass
      POSTGRES_DB: appdb
    volumes:
      - postgres-data:/var/lib/postgresql/data
    networks:
      - app-network
    restart: unless-stopped
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U appuser -d appdb"]
      interval: 10s
      timeout: 5s
      retries: 5

  # Flask Web Application
  web:
    build:
      context: .
      dockerfile: Dockerfile
    container_name: lab12-web
    ports:
      - "5000:5000"
    environment:
      DATABASE_URL: postgresql://appuser:apppass@db:5432/appdb
    depends_on:
      db:
        condition: service_healthy
    networks:
      - app-network
    restart: unless-stopped

networks:
  app-network:
    driver: bridge

volumes:
  postgres-data:
```

**Understanding each section:**

**Database service (db):**

- `image: postgres:15-alpine` - Use official PostgreSQL image (no need to build!)
- `environment:` - PostgreSQL configuration variables
- `volumes:` - Persist database data even when container stops
- `healthcheck:` - Checks if database is actually ready (not just started!)
- **Critical:** Service name is `db` - this becomes the hostname!

**Web application service (web):**

- `build: .` - Build from our Dockerfile in current directory
- `ports: "5000:5000"` - Map container port 5000 to host port 5000
- `environment:` - Pass DATABASE_URL to Flask app
- **Notice:** DATABASE_URL uses `db` as hostname (not localhost!)
- `depends_on: db: condition: service_healthy` - Wait until database is healthy before starting

**Why `condition: service_healthy` is important:**

- **Without it:** Web starts immediately, database not ready → connection errors!
- **With it:** Web waits for database healthcheck to pass → always works!

### 3.5 Step 3: Create .env.example (3 minutes)

Create an environment variables template.

**File: `.env.example`**

```bash
# PostgreSQL Configuration
POSTGRES_USER=appuser
POSTGRES_PASSWORD=apppass
POSTGRES_DB=appdb

# Flask Configuration
DATABASE_URL=postgresql://appuser:apppass@db:5432/appdb
```

**Why .env.example (not .env)?**

- `.env.example` is a template (safe to commit to Git)
- `.env` contains real secrets (NEVER commit to Git!)
- In .gitignore, `.env` is excluded

### 3.6 Step 4: Test Your Setup (7 minutes)

**File: `docker-compose.yml`**

```yaml
version: "3.8"

services:
  # PostgreSQL Database
  db:
    image: postgres:15-alpine
    container_name: flask-postgres
    environment:
      POSTGRES_USER: appuser
      POSTGRES_PASSWORD: apppass
      POSTGRES_DB: appdb
    volumes:
      - postgres-data:/var/lib/postgresql/data
    networks:
      - app-network
    restart: unless-stopped
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U appuser -d appdb"]
      interval: 10s
      timeout: 5s
      retries: 5

  # Flask Web Application
  web:
    build:
      context: .
      dockerfile: Dockerfile
    container_name: flask-web
    ports:
      - "5000:5000"
    environment:
      DATABASE_URL: postgresql://appuser:apppass@db:5432/appdb
      FLASK_ENV: production
    depends_on:
      db:
        condition: service_healthy
    networks:
      - app-network
    restart: unless-stopped

networks:
  app-network:
    driver: bridge

volumes:
  postgres-data:
```

**Advanced features explained:**

**Healthcheck:**

```yaml
healthcheck:
  test: ["CMD-SHELL", "pg_isready -U appuser -d appdb"]
  interval: 10s
  timeout: 5s
  retries: 5
```

- **Why it matters:** Checks if PostgreSQL is actually ready (not just started)
- **Problem without healthcheck:** Web app starts before database is ready → connection errors!
- **How it works:** Docker runs `pg_isready` command every 10s
- **Result:** Docker Compose waits for "healthy" status before starting `web`

**depends_on with condition:**

```yaml
depends_on:
  db:
    condition: service_healthy
```

- **Old way:** Start db, then immediately start web → might fail if db not ready!
- **New way:** Wait until db is healthy, then start web → always works!
- **This is critical for production!**

### 3.7 Step 5: Complete the README (10 minutes)

Now that your Docker setup works, complete the README template:

1. Open `README.md` in your editor
2. Find all sections marked with `TODO`
3. Fill them in with the commands YOU used
4. Add any troubleshooting tips from your experience

**Important:** Don't just copy-paste. Use YOUR actual commands and experience!

### 3.8 Step 6: Push Your Work to Your Branch

**Ready to submit? Push to your branch!**

```bash
# 1. Check you're on YOUR branch
git branch
# Should show: * 2023000000 (your student ID)

# 2. Add all your created files
git add Dockerfile docker-compose.yml .env.example README.md

# 3. Check what will be committed
git status
# Should show: Dockerfile, docker-compose.yml, .env.example, README.md

# 4. Commit with a clear message
git commit -m "Complete Lab 12: Docker Compose with Flask + PostgreSQL

- Created Dockerfile for Flask app
- Created docker-compose.yml with Flask + PostgreSQL
- Configured healthcheck for database
- Created .env.example for environment variables
- Completed README documentation
- Tested successfully: all endpoints working"

# 5. Push to YOUR branch (replace 2023000000 with YOUR student ID!)
git push origin 2023000000

# Example: If your student ID is 2023123456:
# git push origin 2023123456
```

**If this is your first push, Git might ask you to set upstream:**

```bash
# Use this command instead
git push -u origin 2023000000
```

**Verify your submission:**

1. Go to: https://gitee.com/professor_baptiste/lab12_-starter
2. Click "Branches" (分支)
3. Find YOUR branch (your student ID)
4. Verify your 4 files are there:
   - ✅ Dockerfile
   - ✅ docker-compose.yml
   - ✅ .env.example
   - ✅ README.md (completed)

**⚠️ Common mistakes:**

- ❌ Pushing to `master` branch (wrong! use YOUR student ID branch)
- ❌ Not committing all files (check with `git status`)
- ❌ Forgetting to complete README (it will have TODO sections)

---

## Part 4: Complete Your README (10 minutes)

### 4.1 Why README Matters for DevOps

The README template in the starter has TODO sections. You need to fill them in with:

- The commands you just used
- Any issues you encountered and how you solved them
- Clear instructions for someone else to run your project

**This is important for CI/CD (Lab 13):**

- Your CI/CD pipeline will follow your README instructions
- If your README is unclear, automation will fail
- Good documentation = good DevOps practice

### 4.2 Sections to Complete

Open `README.md` in the starter and fill in these TODO sections:

**1. Quick Start Instructions**

````markdown
## 🚀 Quick Start

### 1. Clone the repository

```bash
git clone https://gitee.com/your-username/lab12-submission.git
cd lab12-submission
```
````

### 2. Create environment file

```bash
cp .env.example .env
# Edit .env if needed (optional)
```

### 3. Build and run

```bash
docker compose up -d
sleep 10  # Wait for healthcheck
```

### 4. Test the application

```bash
curl http://localhost:5000/health
```

````

**2. Docker Commands Section**
```markdown
## 🐳 Docker Commands

```bash
# Start services
docker compose up -d

# Stop services
docker compose down

# View logs
docker compose logs -f

# Rebuild after changes
docker compose up -d --build

# Remove everything including volumes
docker compose down -v
````

```

**3. Troubleshooting Section**
Add any issues YOU encountered and how you solved them. Examples:
- Port 5000 already in use → Solution you used
- Database connection failed → How you debugged it
- Build errors → What you checked

### 4.3 README Best Practices

**DO:**
- ✅ Use the commands you actually tested
- ✅ Include error messages you saw
- ✅ Write instructions someone else can follow
- ✅ Test your README on a fresh clone

**DON'T:**
- ❌ Copy-paste without testing
- ❌ Skip the troubleshooting section
- ❌ Write "it should work" without testing

---

## Part 5: Testing Your Project (10 minutes)

### 5.0 Common Student Mistakes (Learn from others!)

Before testing, avoid these common errors:

**❌ Mistake 1: Forgetting main.py**
```

Error: No module named 'main'
Solution: Make sure main.py exists in project root!

````

**❌ Mistake 2: Wrong indentation in docker-compose.yml**
```yaml
# WRONG (services not indented)
services:
db:
  image: postgres

# CORRECT
services:
  db:
    image: postgres
````

**❌ Mistake 3: Using localhost instead of service name**

```python
# WRONG - won't work in Docker!
DATABASE_URL = "postgresql://user:pass@localhost:5432/db"

# CORRECT - use service name
DATABASE_URL = "postgresql://user:pass@db:5432/db"
```

**❌ Mistake 4: Not waiting for database**

```bash
# If you get "Connection refused", wait a few seconds!
docker compose up -d
sleep 10  # Give database time to start
curl http://localhost:5000/health
```

### 5.1 Complete Testing Checklist

```bash
# 1. Build everything
docker compose build

# 2. Start services
docker compose up -d

# 3. Wait a moment for services to start
sleep 5

# 4. Check all containers are running
docker compose ps
# All should show "running" status

# 5. Test health endpoint
curl http://localhost:5000/health
# Should return: {"status": "healthy", "database": "connected"}

# 6. Test creating a user
curl -X POST http://localhost:5000/users \
  -H "Content-Type: application/json" \
  -d '{"username": "test", "email": "test@example.com"}'

# 7. Test getting all users
curl http://localhost:5000/users

# 8. Check logs for errors
docker compose logs

# 9. Clean up
docker compose down -v
```

### 5.2 Common Issues and Solutions

**Issue 1: "Connection refused"**

```bash
# Solution: Wait for database to be ready
docker compose logs db
# Look for: "database system is ready to accept connections"
```

**Issue 2: "Can't build image"**

```bash
# Solution: Check Dockerfile syntax
docker compose build --no-cache
```

**Issue 3: "Port 5000 already in use"**

```bash
# Solution: Change port in docker-compose.yml
ports:
  - "5001:5000"
```

---

## 📝 Submission Checklist for Gitee

Before pushing to Gitee, verify:

### Files Required:

- ✅ `README.md` - Complete with all sections
- ✅ `Dockerfile` - Builds successfully
- ✅ `docker-compose.yml` - Starts all services
- ✅ `.gitignore` - Excludes secrets and cache
- ✅ `.env.example` - Template for environment variables
- ✅ Application code (`app/` directory)
- ✅ `requirements.txt` - All dependencies listed

### Files NOT to commit:

- ❌ `.env` - Contains secrets
- ❌ `__pycache__/` - Python cache
- ❌ `*.pyc` - Compiled Python files
- ❌ `venv/` - Virtual environment

### Testing before submission:

```bash
# 1. Clone your repo fresh (simulate instructor)
cd /tmp
git clone https://gitee.com/your-username/project.git
cd project

# 2. Follow your own README instructions
docker compose up -d

# 3. Test all endpoints
curl http://localhost:5000/health

# 4. If everything works, you're good! ✅
```

### Quality Checks:

- ✅ README has clear instructions
- ✅ `docker compose up -d` works without errors
- ✅ All API endpoints respond correctly
- ✅ No hardcoded passwords in code
- ✅ Comments explain complex parts
- ✅ Git commit messages are meaningful

---

## 🎓 Key Takeaways

After completing Lab 12, you should understand:

### Docker Compose Concepts (Foundation for CI/CD):

✅ **One command deployment**

```bash
docker compose up -d  # Starts everything!
# This will be used in your CI/CD pipeline!
```

✅ **Services communicate by name**

```yaml
DATABASE_URL: postgresql://user:pass@db:5432/dbname
  ^^
  service name, not IP!
```

✅ **Volumes persist data**

```yaml
volumes:
  - postgres-data:/var/lib/postgresql/data # Data survives restart!
```

✅ **Healthchecks prevent failures**

```yaml
depends_on:
  db:
    condition: service_healthy # Wait until DB is ready!
# Critical for CI/CD: ensures tests run only when DB is ready
```

### Professional Project Structure (Required for CI/CD):

✅ **What to commit:**

- ✅ Dockerfile, docker-compose.yml, requirements.txt
- ✅ Application code (app/ directory)
- ✅ .gitignore, .env.example, README.md
- ✅ **These files will be used by Gitee CI/CD in Lab 13!**

✅ **What NOT to commit:**

- ❌ .env (contains secrets!)
- ❌ **pycache**/ (Python cache)
- ❌ venv/ (virtual environment)

✅ **README must include:**

- Prerequisites (Docker version, system requirements)
- Quick start (copy-paste commands) → **CI will follow these steps!**
- API documentation (endpoints + examples)
- Troubleshooting (common errors + solutions)

### DevOps Skills Acquired:

✅ **Infrastructure as Code** - docker-compose.yml defines your infrastructure
✅ **Environment Management** - .env files for different environments
✅ **Reproducible Deployments** - Same commands work everywhere
✅ **Documentation** - Clear README for team members and CI/CD
✅ **Security Best Practices** - No secrets in Git

### Commands You Should Know:

```bash
# Essential Docker Compose commands
docker compose up -d          # Start in background
docker compose down           # Stop and remove
docker compose ps             # List containers
docker compose logs -f        # Follow logs
docker compose build          # Rebuild images
docker compose restart        # Restart services
docker compose exec web bash  # Access container shell
```

---

## 🔄 How This Prepares You for CI/CD (Lab 13 Preview)

### What is CI/CD?

**CI (Continuous Integration):**

- Automatically test your code when you push to Gitee
- Build Docker images automatically
- Run tests in containers
- Catch bugs early!

**CD (Continuous Deployment):**

- Automatically deploy to test/production environments
- No manual steps!
- Faster releases

### How Lab 12 Skills Apply to CI/CD:

**1. Docker Compose in CI:**

```yaml
# In Lab 13, Gitee CI will run:
docker compose up -d    # Start your app + database
docker compose exec web pytest  # Run tests
docker compose down     # Clean up
```

**2. Dockerfile for Building:**

```yaml
# Gitee CI will build your image:
docker build -t my-app:${CI_COMMIT_SHA} .
docker push registry.gitee.com/username/my-app:${CI_COMMIT_SHA}
```

**3. Environment Variables:**

```yaml
# Different environments in CI/CD:
- Development: .env.dev
- Staging: .env.staging
- Production: .env.prod
```

**4. Professional README:**

- CI/CD pipeline reads your README
- Clear instructions = easier automation
- Documentation is part of DevOps!

### Example CI/CD Workflow (Lab 13):

```
Developer pushes code to Gitee
         ↓
Gitee CI detects push
         ↓
CI builds Docker image
         ↓
CI starts containers (docker-compose.yml)
         ↓
CI runs tests
         ↓
Tests pass? → Deploy to staging
         ↓
Tests fail? → Notify developer
```

**This is why your docker-compose.yml must work perfectly!**

---

## 📝 Final Exam Preparation Checklist

Your final exam will test these skills:

### Part 1: Docker Skills (Lab 10, 11, 12)

- [ ] Create Dockerfile for Python application
- [ ] Write docker-compose.yml for multi-container app
- [ ] Configure environment variables
- [ ] Use volumes for data persistence
- [ ] Write professional README

### Part 2: CI/CD Skills (Lab 13)

- [ ] Create `.gitee-ci.yml` pipeline file
- [ ] Configure automated testing
- [ ] Set up automated deployment
- [ ] Manage secrets in CI/CD
- [ ] Debug pipeline failures

---

## 🚀 Next Steps

**For next lab (Lab 13 - CI/CD with Gitee):**

You will learn how to:

- ✅ Set up **Gitee CI/CD pipelines** (`.gitee-ci.yml`)
- ✅ Automatically test your Docker application on each push
- ✅ Build and publish Docker images automatically
- ✅ Deploy applications to test/production environments
- ✅ Use environment variables for different stages (dev/staging/prod)

**Why Lab 12 prepares you for CI/CD:**

- Your `docker-compose.yml` will be used in CI/CD pipelines
- Your `Dockerfile` will be built automatically by Gitee CI
- Your tests will run in containers during CI
- Professional project structure makes automation possible

**Practice homework to prepare for Lab 13:**

- ✅ Make sure your project runs with **one command**: `docker compose up -d`
- ✅ Document all steps clearly in README (CI will follow these!)
- ✅ Test your project on a fresh machine/VM (simulate CI environment)
- ✅ Make sure `.env.example` is complete (CI needs to know what variables to set)
- ✅ Push your project to Gitee (required for next lab!)

**Final exam preparation:**

> Your final exam will be: Deploy a simple Python+Docker project with CI/CD pipeline on Gitee.
> Lab 12 + Lab 13 give you all the skills you need! 🎯

---

## 📚 Additional Resources

- **Docker Compose Docs:** https://docs.docker.com/compose/
- **Flask Tutorial:** https://flask.palletsprojects.com/
- **PostgreSQL Docker:** https://hub.docker.com/_/postgres
- **README Best Practices:** https://github.com/matiassingers/awesome-readme

---

**Good luck with your Docker Compose project!** 🐳

Remember: The best way to learn is by doing. Don't just read - build something!
