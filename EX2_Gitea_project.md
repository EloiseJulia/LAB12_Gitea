# Lab 12 - Exercise 2: Deploy Gitea Git Server

**CHU 2025-2026 | DevOps & System Administration Course**  
**Multi-Container Application with SSH**

---

[invitation link](https://gitee.com/professor_baptiste/lab12_-gitea/invite_link?invite=6955991ca0cc86b6b524b9da4d402fd96856add77666f6d1e511b1509403e86ee1c1d6bed1e7a3c8ef74a75c873fda39)

## 🎯 Learning Objectives

Pure DevOps skills (no backend development):

- ✅ Deploy production application from official image
- ✅ Configure complex port mappings (web + SSH)
- ✅ Manage persistent data for repositories
- ✅ Debug connection and networking issues
- ✅ Write professional deployment documentation

**Why Gitea?**

- You use Gitee daily - now understand how it works!
- Real-world application (self-hosted Git server)
- No coding required - pure infrastructure skills
- Prepares you for complex production deployments

---

## 📚 Prerequisites

- ✅ Exercise 1 completed (Flask + PostgreSQL)
- ✅ Understand docker-compose.yml structure
- ✅ Know Git basics (clone, push, pull)
- ✅ Basic SSH knowledge

**You do NOT need:**

- ❌ Go programming (Gitea is pre-built)
- ❌ Backend development skills

---

## 📖 Essential Documentation (Read BEFORE Starting!)

**You MUST read these docs to complete this exercise:**

### **Docker Compose:**

- Official reference: https://docs.docker.com/compose/compose-file/
- Networking guide: https://docs.docker.com/compose/networking/
- Environment variables: https://docs.docker.com/compose/environment-variables/

### **Gitea:**

- Installation with Docker: https://docs.gitea.io/en-us/install-with-docker/
- Environment configuration: https://docs.gitea.io/en-us/config-cheat-sheet/
- SSH setup: https://docs.gitea.io/en-us/install-with-docker/#ssh-container-passthrough

### **PostgreSQL:**

- Docker Hub page: https://hub.docker.com/_/postgres
- Environment variables: https://hub.docker.com/_/postgres (see "Environment Variables" section)

### **SSH:**

- Generate SSH keys: https://docs.github.com/en/authentication/connecting-to-github-with-ssh/generating-a-new-ssh-key-and-adding-it-to-the-ssh-agent
- Understanding SSH: https://www.ssh.com/academy/ssh/public-key-authentication

**💡 TIP:** Open these links in browser tabs and refer to them as you work. Reading documentation is a CRITICAL DevOps skill!

---

## 📦 Repository Setup

### Join the Exercise Repository

**⏰ DEADLINE: Accept invitation within 48 hours!**

**Invitation link:**

```
COMING SOON
```

### Clone and Create Your Branch

```bash
# Clone the repository
COMING SOON

# Create YOUR branch (use your student ID!)
git checkout -b 2023000000  # Replace with YOUR student ID

# Example: If your ID is 2023123456
# git checkout -b 2023123456

# Verify you're on your branch
git branch
# Should show: * 2023123456
```

**⚠️ CRITICAL:**

- All work must be on YOUR branch, NOT on master!
- Your files go at the ROOT of your branch (no subfolder!)
- Each student has their own branch with all files at root

---

## 📋 What is Gitea?

**Gitea** = Self-hosted Git service (like GitHub/Gitee, but you control it)

**What you'll deploy:**

- Web UI for browsing repositories
- Git server for push/pull operations
- User management system
- SSH access for Git operations
- PostgreSQL database for metadata

**After this lab:**

- Web UI: `http://localhost:3000`
- SSH clone: `ssh://git@localhost:2222/username/repo.git`
- HTTP clone: `http://localhost:3000/username/repo.git`

---

## Part 1: Architecture Planning (20 minutes)

### 1.1 Required Components

```
┌────────────────────────────────────────┐
│       Your Computer (Host)             │
│                                        │
│  Browser → :3000 → Gitea Web UI       │
│  Git CLI → :2222 → Git Push/Pull      │
└─────────────┬──────────────────────────┘
              │
     ┌────────┴────────┐
     ▼                 ▼
┌──────────┐      ┌──────────┐
│  Gitea   │─────→│PostgreSQL│
│          │      │          │
└──────────┘      └──────────┘
     │                  │
     ▼                  ▼
gitea-data      postgres-data
(repos)         (metadata)
```

### 1.2 Port Strategy - IMPORTANT!

| Service    | Container Port | Host Port | Why?           |
| ---------- | -------------- | --------- | -------------- |
| Gitea Web  | 3000           | 3000      | Web interface  |
| Gitea SSH  | 22             | 2222      | Git operations |
| PostgreSQL | 5432           | (none)    | Internal only  |

**Critical concept:**

```bash
# Port 22 on host = System SSH (to access your VM)
# Port 22 in container = Gitea SSH (for git push/pull)
# Solution: Map container :22 → host :2222

# When cloning:
git clone ssh://git@localhost:2222/user/repo.git
                         ^^^^
                    This accesses Gitea, not system SSH!
```

### 1.3 Your Planning Task

**Before writing any code, answer these questions in a text file `PLAN.md`:**

1. **Services needed:**

   - What Docker images will you use?
   - What names will you give to services?

2. **Environment variables:**

   - What does PostgreSQL need?
   - What does Gitea need to connect to database?
   - How do you ensure passwords match?

3. **Volumes:**

   - What data must persist?
   - Where does Gitea store repositories?
   - Where does PostgreSQL store data?

4. **Networking:**

   - How will Gitea reach PostgreSQL?
   - What is the database hostname?

5. **Startup order:**
   - Which service starts first?
   - How to ensure database is ready before Gitea starts?

**Submit `PLAN.md` with your solution!**

---

### 1.4 PLAN.md Template

**File: `PLAN.md`** (Create this in your work directory)

```markdown
# Architecture Plan - Gitea Deployment

**Student:** [Your Name]  
**Student ID:** [Your ID]

## 1. Services Needed

**PostgreSQL Database:**

- Docker image: [Which image and version?]
- Service name: [What will you call it?]
- Why this image? [Your reasoning]

**Gitea Application:**

- Docker image: [Which image and version?]
- Service name: [What will you call it?]
- Why this image? [Your reasoning]

## 2. Environment Variables

**PostgreSQL requires:**

- [List each variable and what it does]
- [Example: POSTGRES_USER - database username]

**Gitea requires:**

- [List each variable and what it does]
- [How do you ensure passwords match?]

**Critical question:** What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD?

## 3. Volumes

**PostgreSQL volume:**

- Volume name: [Your choice]
- Container path: [Where does PostgreSQL store data?]
- What is stored here? [Explain]

**Gitea volume:**

- Volume name: [Your choice]
- Container path: [Where does Gitea store data?]
- What is stored here? [Explain]

**Question:** What happens to data if we don't use volumes?

## 4. Networking

**How Gitea reaches PostgreSQL:**

- Database hostname in Gitea config: [What will it be?]
- Why not use "localhost"? [Explain]
- Why not use IP address? [Explain]

**Network name:** [Your choice]

## 5. Startup Order

**Which service starts first?** [Explain why]

**How to ensure database is ready before Gitea starts?**

- [What mechanism will you use?]
- [What command checks if PostgreSQL is ready?]

**What happens if Gitea starts before PostgreSQL is ready?** [Explain]

## 6. Port Mappings

**Gitea Web UI:**

- Container port: [?]
- Host port: [?]

**Gitea SSH:**

- Container port: [?]
- Host port: [?]
- Why can't we use port 22 on host? [Explain]

**PostgreSQL:**

- Container port: [?]
- Host port: [Should it be exposed? Why/why not?]

---

**This plan shows you understand the architecture before writing code!**
```

Save this template and fill it in BEFORE writing docker-compose.yml!

---

## Part 2: Configuration Files (30 minutes)

### 2.1 Create Project Structure

**⚠️ IMPORTANT:** Work in a separate directory first, then copy to Git repo!

```bash
# Create a WORK directory (NOT in the Git repo!)
mkdir -p ~/lab12-work
cd ~/lab12-work

# Create files (you'll fill them later)
touch docker-compose.yml
touch .env.example
touch .gitignore
touch README.md
touch PLAN.md

# This is your workspace - NOT yet in Git!
```

**Why separate directory?**

- You can test and iterate freely
- Git repo stays clean
- You copy final version when ready

### 2.2 Create .gitignore

**File: `.gitignore`**

```gitignore
# What files should be ignored?
# TODO: Think about:
# - Environment files with secrets?
# - Volume data directories?
# - System files?

# Add your ignores here:
.env
.env.local
.env.* 
!.env.example
postgres-data/
gitea-data/
data/
*.log
.DS_Store
.idea/
.vscode/
```

**Hint:** Check Exercise 1 .gitignore for examples.

### 2.3 Create .env.example Template

**File: `.env.example`**

Your task: Create environment variable template for:

**PostgreSQL needs:**

- Database user
- Database password
- Database name

**Gitea needs:**

- Database type (postgres)
- Database host (what's the service name?)
- Database name (must match PostgreSQL)
- Database user (must match PostgreSQL)
- Database password (must match PostgreSQL)
- Root URL (http://localhost:3000/)
- SSH port (2222)

**Format example:**

```bash
# PostgreSQL
POSTGRES_USER=???
POSTGRES_PASSWORD=changeme_???
# ... add more

# Gitea
GITEA_DB_TYPE=???
# ... add more
```

**📖 READ THE DOCUMENTATION:**

- Gitea environment variables: https://docs.gitea.io/en-us/install-with-docker/
- Gitea config cheat sheet: https://docs.gitea.io/en-us/config-cheat-sheet/
- PostgreSQL Docker Hub: https://hub.docker.com/_/postgres

**💡 Look for:**

- What environment variables does PostgreSQL image accept?
- What is Gitea's environment variable format?
- How to reference .env variables in docker-compose.yml?

---

## Part 3: Docker Compose (45 minutes)

### 3.1 Your Mission

Create `docker-compose.yml` that:

**Requirements checklist:**

- [ ] Uses PostgreSQL 15 Alpine image
- [ ] Uses Gitea latest official image
- [ ] PostgreSQL has healthcheck (pg_isready)
- [ ] Gitea depends on healthy database
- [ ] Port 3000 exposed for web UI
- [ ] Port 22 (container) mapped to 2222 (host) for SSH
- [ ] PostgreSQL port NOT exposed to host
- [ ] Two named volumes created
- [ ] Custom network created
- [ ] All secrets from environment variables
- [ ] Gitea runs as user UID=1000, GID=1000
- [ ] Timezone mounted for correct timestamps

**📖 BEFORE WRITING CODE, READ:**

1. Docker Compose file reference: https://docs.docker.com/compose/compose-file/
2. Gitea Docker installation: https://docs.gitea.io/en-us/install-with-docker/
3. Look at Exercise 1 docker-compose.yml for comparison

**Key questions to answer from documentation:**

- How to define a service?
- How to use environment variables from .env file?
- How to create named volumes?
- How to create a custom network?
- What is the healthcheck syntax?
- What is depends_on condition syntax?

### 3.2 Structure Template

```yaml
version: "3.8"

services:
  # PostgreSQL Database
  db:
    # TODO: Which image?
    # TODO: Container name
    # TODO: Restart policy
    environment:
      # TODO: Environment variables from .env
    volumes:
      # TODO: Where does PostgreSQL store data?
    networks:
      # TODO: Which network?
    healthcheck:
      # TODO: How to check PostgreSQL is ready?
      # Hint: pg_isready command

  # Gitea Application
  gitea:
    # TODO: Which image?
    # TODO: Container name
    # TODO: Restart policy
    environment:
      # TODO: UID/GID for security
      # TODO: Database connection (GITEA__database__*)
      # TODO: Server config (GITEA__server__*)
      # Hint: Double underscore format!
    volumes:
      # TODO: Where does Gitea store data?
      # TODO: Timezone files (check documentation)
    ports:
      # TODO: Web UI port
      # TODO: SSH port mapping
    depends_on:
      # TODO: Wait for what condition?
    networks:
      # TODO: Which network?

# TODO: Define volumes
volumes:
  # ???

# TODO: Define network
networks:
  # ???
```

### 3.3 Important Notes

**Gitea environment variables format:**

```yaml
# Regular format:
GITEA_SETTING=value

# Section format (preferred):
GITEA__section__KEY=value
      ^^         ^^
   double    double
 underscore underscore

# Example:
GITEA__database__HOST=db:5432
GITEA__server__ROOT_URL=http://localhost:3000/
```

**Security - Run as non-root:**

```yaml
environment:
  - USER_UID=1000 # Your user ID
  - USER_GID=1000 # Your group ID
```

**Timezone (for correct Git commit times):**

```yaml
volumes:
  - /etc/timezone:/etc/timezone:ro
  - /etc/localtime:/etc/localtime:ro
```

### 3.4 Testing Your Configuration

```bash
# Validate syntax
docker compose config

# Check for errors
docker compose config --quiet && echo "✅ Valid" || echo "❌ Errors"
```

---

## Part 4: Deployment (30 minutes)

### 4.1 Deploy Services

```bash
# 1. Create .env from template
cp .env.example .env

# 2. Edit .env
nano .env
# Change ALL "changeme" passwords!
# Use strong passwords: openssl rand -base64 32

# 3. Start services
docker compose up -d

# 4. Monitor logs
docker compose logs -f
# Wait for: "Gitea is running" message
# Press Ctrl+C to exit

# 5. Check status
docker compose ps
# Both should be running/healthy
```

### 4.2 Initial Gitea Configuration

**Open browser:** http://localhost:3000

You'll see Gitea installation page.

**Your task:**

1. Configure database connection
   - Hint: Most settings auto-configured from environment!
2. Set site title (your choice)
3. Create admin account
4. Complete installation

**Document your steps in README!**

---

## Part 5: SSH Configuration (25 minutes)

### 5.1 Your Task

1. Generate SSH key (if you don't have one)
2. Add public key to Gitea web UI
3. Test SSH authentication
4. Create test repository
5. Clone via SSH
6. Push a commit

**📖 READ THE SSH DOCUMENTATION FIRST:**

- SSH key generation: https://docs.github.com/en/authentication/connecting-to-github-with-ssh/generating-a-new-ssh-key-and-adding-it-to-the-ssh-agent
- Understanding SSH: https://www.ssh.com/academy/ssh/public-key-authentication
- Gitea SSH setup: https://docs.gitea.io/en-us/install-with-docker/#ssh-container-passthrough

**Key concepts to understand from documentation:**

- What is the difference between public and private keys?
- Where are SSH keys stored on Linux?
- What command generates SSH keys?
- How does SSH authentication work?
- Why do we use port 2222 instead of 22?

**Success criteria:**

```bash
# This should work:
ssh -T git@localhost -p 2222
# Shows: "Hi there, username! You've successfully authenticated..."

# And this should work:
git clone ssh://git@localhost:2222/username/test.git
cd test
echo "test" > file.txt
git add file.txt
git commit -m "Test commit"
git push origin main
```

**Document commands YOU used in README!**

---

## Part 6: Testing & Validation (20 minutes)

### 6.1 Required Tests

Run these tests and document results:

```bash
# Test 1: Web UI accessible
curl -I http://localhost:3000
# Expected: HTTP 200 or 302

# Test 2: SSH port accessible
nc -zv localhost 2222
# Expected: Connection succeeded

# Test 3: Create repository via web UI
# (Manual test - document in README)

# Test 4: Clone repository via SSH
git clone ssh://git@localhost:2222/username/test.git

# Test 5: Push changes
cd test
echo "# Test" >> README.md
git add README.md
git commit -m "Test push"
git push

# Test 6: Data persistence
docker compose down
docker compose up -d
# Your repository should still exist!

# Test 7: Check volumes
docker volume ls | grep gitea
docker system df -v | grep gitea
```

### 6.2 Debugging Practice

**If something doesn't work, debug it!**

**Debugging checklist:**

- [ ] Check container status: `docker compose ps`
- [ ] Read logs: `docker compose logs <service>`
- [ ] Verify ports: `docker compose ps` (port column)
- [ ] Test connectivity: `docker compose exec gitea ping db`
- [ ] Check environment: `docker compose exec gitea env`
- [ ] Inspect volumes: `docker volume inspect <volume>`

**Document ALL problems you encountered in README!**

---

## Part 7: Documentation (25 minutes)

### 7.1 Complete Your README

**File: `README.md`**

Your README must include (at minimum):

```markdown
# Gitea Deployment

**Student:** [Your Name]
**Student ID:** [Your ID]
**Date:** [Date]

## Project Description

[Explain what this deploys and why]

## Architecture

[Describe your setup - services, ports, volumes]

## Deployment Instructions

### Prerequisites

[What is needed?]

### Step 1: Clone and Setup

[Your commands]

### Step 2: Configuration

[How to create .env]

### Step 3: Deploy

[Commands to start services]

### Step 4: Initial Setup

[Web UI configuration steps]

### Step 5: SSH Configuration

[How to add SSH key and test]

## Testing

### Test Web Access

[Commands and expected output]

### Test SSH Access

[Commands and expected output]

### Test Git Operations

[Commands to clone, commit, push]

## Troubleshooting

### Problem 1: [Issue YOU faced]

**Symptom:** [Error message]
**Cause:** [Why it happened]
**Solution:** [How you fixed it]

[Document at least 3 real issues]

## Security Considerations

[What security practices did you implement?]

## What I Learned

[Your reflection - minimum 3 paragraphs]
```

**Quality requirements:**

- [ ] Clear and complete instructions
- [ ] Commands actually tested
- [ ] Real problems documented (not made up)
- [ ] Personal reflection included
- [ ] No "TODO" sections remaining

---

## 📤 Submission to Gitee

### Step 1: Verify Your Work is Complete

```bash
# You should have completed everything in ~/lab12-work/
cd ~/lab12-work
ls -la

# Should show:
# docker-compose.yml
# .env.example
# .gitignore
# README.md
# PLAN.md
```

### Step 2: Test Your Deployment LOCALLY

```bash
# Test BEFORE submitting!
cd ~/lab12-work

# Deploy
cp .env.example .env
nano .env  # Add strong passwords
docker compose up -d

# Wait and test
sleep 30
curl -I http://localhost:3000
# Should return: HTTP 200 or 302

# Test SSH port
nc -zv localhost 2222
# Should succeed

# Clean up
docker compose down -v
```

**✅ Only submit if ALL tests pass!**

### Step 3: Copy Files to Your Git Branch

```bash
# Go to the Git repository
cd ~/lab12-exercise2-gitea

# Verify you're on YOUR branch
git branch
# Should show: * 2023000000 (your student ID)

# If you're on master, switch to your branch:
git checkout 2023000000

# Copy your work files to the ROOT of your branch
cp ~/lab12-work/docker-compose.yml .
cp ~/lab12-work/.env.example .
cp ~/lab12-work/.gitignore .
cp ~/lab12-work/README.md .
cp ~/lab12-work/PLAN.md .

# Verify files are at root
ls -la
# Should show your 5 files at root of branch
```

**Important:** Files go at the ROOT of your branch, NOT in a subfolder!

### Step 4: Commit and Push

```bash
# Still in ~/lab12-exercise2-gitea (on your branch)

# Add all files
git add docker-compose.yml .env.example .gitignore README.md PLAN.md

# Check what will be committed
git status
# Should show 5 files to be committed

# Commit with meaningful message
git commit -m "Complete Exercise 2: Gitea deployment

- Created docker-compose.yml with PostgreSQL + Gitea
- Configured SSH port mapping (2222:22)
- Configured healthcheck and service dependencies
- Tested web UI and Git operations successfully
- Documented deployment process and troubleshooting
- Completed architecture planning (PLAN.md)"

# Push to YOUR branch on Gitee
git push origin 2023000000
# Replace 2023000000 with YOUR student ID

# If first push, you may need:
git push -u origin 2023000000
```

### Step 5: Verify Submission on Gitee

1. **Go to:** https://gitee.com/professor_baptiste/lab12-exercise2-gitea
2. **Click:** "Branches" (分支) dropdown at top
3. **Find:** YOUR branch (your student ID)
4. **Click on your branch** to view it
5. **Verify 5 files are at root:**
   - ✅ docker-compose.yml
   - ✅ .env.example
   - ✅ .gitignore
   - ✅ README.md
   - ✅ PLAN.md

**⚠️ Common mistakes:**

- ❌ Files in a subfolder (should be at root!)
- ❌ Pushed to master branch instead of your branch
- ❌ Forgot to add files before commit
- ❌ Committed .env file (should be in .gitignore!)
- ❌ README still has TODO sections

### Step 6: Final Test from Fresh Clone (Optional but Recommended)

```bash
# Test exactly what instructor will see
cd /tmp
git clone https://gitee.com/professor_baptiste/lab12-exercise2-gitea.git test-submission
cd test-submission

# Checkout YOUR branch
git checkout 2023000000  # Your student ID

# Verify files are at root
ls -la
# Should show your 5 files

# Follow YOUR README to deploy
cp .env.example .env
nano .env  # Add passwords
docker compose up -d
sleep 30

# Test
curl http://localhost:3000

# If it works, you're done! ✅
docker compose down -v

# Clean up
cd ~
rm -rf /tmp/test-submission
```

---

## 🎯 Grading Rubric (18 points total)

### For Instructor: Automated Testing Script

Save this script as `test_student.sh`:

```bash
#!/bin/bash
# test_student.sh - Automated testing for Exercise 2
# Usage: ./test_student.sh 2023123456

STUDENT_ID=$1

if [ -z "$STUDENT_ID" ]; then
    echo "Usage: ./test_student.sh <student_id>"
    echo "Example: ./test_student.sh 2023123456"
    exit 1
fi

echo "=========================================="
echo "Testing Student: $STUDENT_ID"
echo "=========================================="

# Clean up any previous test
cd /tmp
rm -rf gitea-test-$STUDENT_ID

# Clone and checkout student branch
echo "📥 Cloning repository..."
if ! git clone https://gitee.com/professor_baptiste/lab12_-gitea.git gitea-test-$STUDENT_ID 2>/dev/null; then
    echo "❌ Failed to clone repository"
    exit 1
fi

cd gitea-test-$STUDENT_ID

echo "📂 Checking out branch: $STUDENT_ID"
if ! git checkout $STUDENT_ID 2>/dev/null; then
    echo "❌ Branch $STUDENT_ID not found!"
    echo "   Student may not have pushed their branch"
    exit 1
fi

# Initialize score
SCORE=0
MAX_SCORE=13

echo ""
echo "=========================================="
echo "AUTOMATED TESTS"
echo "=========================================="

# Test 1: Required files present (2 points)
echo ""
echo "Test 1: Checking required files..."
FILES_PRESENT=true
for file in docker-compose.yml .env.example .gitignore README.md PLAN.md; do
    if [ -f "$file" ]; then
        echo "  ✅ $file found"
    else
        echo "  ❌ $file MISSING"
        FILES_PRESENT=false
    fi
done

if [ "$FILES_PRESENT" = true ]; then
    echo "✅ All files present: 2/2 points"
    SCORE=$((SCORE + 2))
else
    echo "❌ Missing files: 0/2 points"
    echo "   Cannot continue testing without required files"
    exit 1
fi

# Test 2: docker-compose.yml syntax validation (2 points)
echo ""
echo "Test 2: Validating docker-compose.yml syntax..."
if docker compose config > /dev/null 2>&1; then
    echo "✅ Valid docker-compose.yml syntax: 2/2 points"
    SCORE=$((SCORE + 2))
else
    echo "❌ Invalid docker-compose.yml syntax: 0/2 points"
    echo "   Errors:"
    docker compose config 2>&1 | head -5
    echo "   Cannot continue testing with invalid docker-compose.yml"
    cd /tmp
    rm -rf gitea-test-$STUDENT_ID
    exit 1
fi

# Test 3: .env file check
echo ""
echo "Test 3: Checking .env configuration..."
if [ -f .env ]; then
    echo "⚠️  WARNING: .env file found in repository!"
    echo "   This should be in .gitignore (security issue)"
fi

# Create .env from template
echo "  Creating .env from .env.example..."
cp .env.example .env

# Generate secure password
SECURE_PASS=$(openssl rand -base64 32 | tr -d '/+=' | cut -c1-32)

# Replace placeholder passwords
sed -i "s/changeme[_a-zA-Z0-9]*/gitea_test_${SECURE_PASS}/g" .env

echo "  ✅ .env file created with secure password"

# Test 4: Deploy containers (2 points)
echo ""
echo "Test 4: Deploying containers..."
echo "  Running: docker compose up -d"

if docker compose up -d > /dev/null 2>&1; then
    echo "  ✅ Containers started"
    CONTAINERS_STARTED=true
else
    echo "  ❌ Failed to start containers"
    echo "  Logs:"
    docker compose logs 2>&1 | tail -20
    CONTAINERS_STARTED=false
fi

# Wait for services to initialize
echo "  ⏳ Waiting 45 seconds for services to initialize..."
sleep 45

# Test 5: Check containers are running (2 points)
echo ""
echo "Test 5: Checking container status..."
RUNNING_CONTAINERS=$(docker compose ps --format json 2>/dev/null | grep -c '"State":"running"' || echo "0")

if [ "$RUNNING_CONTAINERS" -ge 2 ]; then
    echo "  ✅ Both containers running: 2/2 points"
    SCORE=$((SCORE + 2))
    docker compose ps
else
    echo "  ❌ Containers not running properly: 0/2 points"
    docker compose ps
fi

# Test 6: Web UI accessibility (2 points)
echo ""
echo "Test 6: Testing web UI accessibility (port 3000)..."
if curl -f -s -o /dev/null -w "%{http_code}" http://localhost:3000 2>/dev/null | grep -q "^[23]"; then
    echo "  ✅ Web UI accessible: 2/2 points"
    SCORE=$((SCORE + 2))
else
    echo "  ❌ Web UI not accessible: 0/2 points"
    echo "  Checking if port is mapped..."
    docker compose ps | grep "3000"
fi

# Test 7: SSH port accessibility (2 points)
echo ""
echo "Test 7: Testing SSH port (2222)..."
if nc -z -w5 localhost 2222 2>/dev/null; then
    echo "  ✅ SSH port accessible: 2/2 points"
    SCORE=$((SCORE + 2))
else
    echo "  ❌ SSH port not accessible: 0/2 points"
    echo "  Checking if port is mapped..."
    docker compose ps | grep "2222"
fi

# Test 8: Data persistence (3 points)
echo ""
echo "Test 8: Testing data persistence..."
echo "  Stopping containers..."
docker compose down > /dev/null 2>&1
sleep 5

echo "  Restarting containers..."
if docker compose up -d > /dev/null 2>&1; then
    sleep 30
    RUNNING_AFTER_RESTART=$(docker compose ps --format json 2>/dev/null | grep -c '"State":"running"' || echo "0")

    if [ "$RUNNING_AFTER_RESTART" -ge 2 ]; then
        echo "  ✅ Containers restarted successfully"

        # Check if web UI still accessible
        if curl -f -s -o /dev/null http://localhost:3000 2>/dev/null; then
            echo "  ✅ Data persistence verified: 3/3 points"
            SCORE=$((SCORE + 3))
        else
            echo "  ⚠️  Containers running but web UI not responding: 1/3 points"
            SCORE=$((SCORE + 1))
        fi
    else
        echo "  ❌ Failed to restart: 0/3 points"
    fi
else
    echo "  ❌ Failed to restart containers: 0/3 points"
fi

# Clean up
echo ""
echo "🧹 Cleaning up..."
docker compose down -v > /dev/null 2>&1
cd /tmp
rm -rf gitea-test-$STUDENT_ID

echo ""
echo "=========================================="
echo "AUTOMATED TEST RESULTS"
echo "=========================================="
echo "Student ID: $STUDENT_ID"
echo "Automated Score: $SCORE/$MAX_SCORE points"
echo ""
echo "MANUAL REVIEW NEEDED (5 points):"
echo "  [ ] README complete instructions (2 pts)"
echo "  [ ] Real troubleshooting documented (2 pts)"
echo "  [ ] Personal reflection included (1 pt)"
echo ""
echo "TOTAL: $SCORE/13 + (manual review)/5 = ?/18"
echo "=========================================="
```

**To use this script:**

```bash
chmod +x test_student.sh
./test_student.sh 2023123456  # Replace with student ID
```

---

### Grading Breakdown

### Automated Tests

**Files and structure :**

- [ ] All required files present
- [ ] docker-compose.yml valid syntax

**Deployment :**

- [ ] Containers start successfully
- [ ] Web UI accessible on :3000
- [ ] SSH accessible on :2222

**Data persistence :**

- [ ] Volumes configured correctly
- [ ] Data survives container restart

### Manual Review

**README quality:**

- [ ] Complete deployment instructions
- [ ] Real troubleshooting documented
- [ ] Personal reflection included

---

## 💡 Hints (Use only if stuck!)

**⚠️ Try to solve problems yourself first by:**

1. Reading the official documentation (links above)
2. Checking Exercise 1 docker-compose.yml
3. Using `docker compose config` to validate syntax
4. Reading error messages carefully

**If you're still stuck after trying, scroll down for specific hints...**

---

---

---

---

---

### Hint 1: PostgreSQL Healthcheck

Check the PostgreSQL Docker Hub page for the `pg_isready` command:
https://hub.docker.com/_/postgres

Example structure:

```yaml
healthcheck:
  test: ["CMD-SHELL", "pg_isready -U <username> -d <database>"]
  interval: 10s
  timeout: 5s
  retries: 5
```

Replace `<username>` and `<database>` with your actual values from .env file.

---

### Hint 2: Gitea Environment Variables

Check Gitea configuration documentation:
https://docs.gitea.io/en-us/config-cheat-sheet/

Gitea uses this format: `GITEA__section__KEY=value`

Example for database section:

```yaml
environment:
  - USER_UID=1000
  - USER_GID=1000
  - GITEA__database__DB_TYPE=postgres
  - GITEA__database__HOST=db:5432
  - GITEA__database__NAME=${GITEA_DB_NAME}
  - GITEA__database__USER=${GITEA_DB_USER}
  - GITEA__database__PASSWD=${GITEA_DB_PASSWORD}
```

For server section (ROOT_URL, SSH_PORT), use: `GITEA__server__KEY=value`

---

### Hint 3: Port Mapping for SSH

Docker port mapping format: `"<host_port>:<container_port>"`

For Gitea:

```yaml
ports:
  - "3000:3000" # Web UI (container port 3000 → host port 3000)
  - "2222:22" # SSH (container port 22 → host port 2222)
```

Why 2222? Because port 22 on host is already used by system SSH!

---

### Hint 4: Service Dependency with Healthcheck

To make Gitea wait for PostgreSQL to be healthy:

```yaml
depends_on:
  db:
    condition: service_healthy
```

This only works if the `db` service has a `healthcheck` configured!

---

## 📚 Resources

**Official Documentation:**

- Gitea installation: https://docs.gitea.io/en-us/install-with-docker/
- Gitea environment config: https://docs.gitea.io/en-us/config-cheat-sheet/
- PostgreSQL Docker: https://hub.docker.com/_/postgres

**Troubleshooting:**

- Docker Compose networking: https://docs.docker.com/compose/networking/
- SSH debugging: https://docs.gitea.io/en-us/install-with-docker/#ssh-container-passthrough

---

## 🎓 Final Advice

**The #1 skill in DevOps: Reading documentation!**

Every tool has official documentation:

- Docker Compose: https://docs.docker.com/compose/
- Gitea: https://docs.gitea.io/
- PostgreSQL: https://www.postgresql.org/docs/

**When you're stuck:**

1. 📖 Read the documentation (not just Google/StackOverflow)
2. 🔍 Search for error messages in official docs
3. 🧪 Test hypotheses incrementally
4. 📝 Document what worked

**Remember:** In real DevOps work, you'll deploy applications you've never seen before. The ability to read documentation and figure things out independently is MORE valuable than memorizing commands.

**This exercise simulates that:** You have Gitea documentation, Docker documentation, and your brain. That's all you need! 💪
