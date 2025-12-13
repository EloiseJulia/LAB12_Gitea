# Lab 13 - Session 4: Docker Build and Complete CI/CD Pipeline

**Duration:** 1h30

---

## ⚠️ Prerequisites

**You must use the Gitea server you created in Lab 12 Exercise 2.**

If you haven't completed Lab 12 Exercise 2, please do so first. You need a working Gitea instance with:

- Gitea server running (Docker or native installation)
- Your user account created
- Gitea Actions enabled (with act_runner configured)

Your Gitea server URL should be something like: `http://YOUR_SERVER_IP:3000`

---

# Part 1: Recap from Sessions 1, 2, and 3

## 1.1 What We Learned

| Session | What you learned                                                   |
| ------- | ------------------------------------------------------------------ |
| 1       | Workflow basics, `.gitea/workflows/` folder, triggers, `on:`, jobs |
| 2       | pytest, exit codes, debugging logs, `sys.path.insert`              |
| 3       | Multi-job workflows, `needs`, flake8 linting                       |

**Session 4:** You will learn to build Docker images in CI and create a complete professional workflow.

## 1.2 Current Workflow (2 Jobs)

From Exercise 3, you have:

```
Job 1: lint
     │
     ↓ needs
Job 2: test
     │
     ↓ needs
Job 3: ???
```

This is good, but incomplete. What happens after tests pass?

---

# Part 2: The Complete CI/CD Pipeline

## 2.1 What's Missing?

After tests pass, we need to:

1. **Package** the application (create a Docker image)
2. **Store** the image somewhere (push to a registry)
3. **Deploy** the application (not covered in this lab)

## 2.2 The Complete Pipeline (4 Jobs)

```
Job 1: lint
     │
     ↓ needs
Job 2: test
     │
     ↓ needs
Job 3: build (Docker)
     │
     ↓ needs
Job 4: push (to Registry)
```

| Job   | Tool         | Duration | Purpose             |
| ----- | ------------ | -------- | ------------------- |
| lint  | flake8       | ~5 sec   | Check code style    |
| test  | pytest       | ~30 sec  | Verify code works   |
| build | docker build | ~1 min   | Create Docker image |
| push  | docker push  | ~30 sec  | Upload to registry  |

---

# Part 3: Why Build Docker in CI?

## 3.1 The Problem: "Works on My Machine"

```
Developer's machine:
- Python 3.11
- All dependencies installed
- Correct config
- ✅ App works!

Production server:
- Python 3.9
- Missing dependencies
- Different config
- ❌ App crashes!
```

## 3.2 The Solution: Docker Images

A Docker image contains:

- Your application code
- All dependencies
- The correct Python version
- The correct configuration

```
Docker image runs the same everywhere:
- Developer machine ✅
- Test server ✅
- Production ✅
```

## 3.3 Benefits of Building Docker in CI

| Benefit          | Explanation                 |
| ---------------- | --------------------------- |
| **Consistency**  | Same image everywhere       |
| **Automation**   | No manual docker build      |
| **Verification** | Build only after tests pass |
| **Traceability** | Each commit = one image     |

---

# Part 4: Docker Registries

## 4.1 What is a Registry?

A **Docker Registry** is storage for Docker images.

```
Build Image → Push to Registry → Pull from Registry → Run Container
                    │
                    ↓
              ┌──────────────┐
              │   Registry   │
              │              │
              │  myapp:v1    │
              │  myapp:v2    │
              │  myapp:latest│
              └──────────────┘
```

## 4.2 Popular Registries

| Registry                     | Description                        |
| ---------------------------- | ---------------------------------- |
| **Docker Hub**               | Most popular, free tier available  |
| **Gitea Container Registry** | Integrated with Gitea (if enabled) |
| **Alibaba Cloud Registry**   | Good for China                     |

## 4.3 Image Naming Convention

```
registry/username/image:tag

Examples:
- docker.io/myuser/myapp:v1.0    (Docker Hub)
- registry.cn-hangzhou.aliyuncs.com/myuser/myapp:v1  (Alibaba)
```

---

# Part 5: Docker Build in CI

## 5.1 The Dockerfile

A Dockerfile tells Docker how to build your image:

```dockerfile
# EX04/Dockerfile

# Base image with Python
FROM python:3.9-slim

# Set working directory
WORKDIR /app

# Copy requirements first (for caching)
COPY requirements.txt .

# Install dependencies
RUN pip install --no-cache-dir -r requirements.txt

# Copy application code
COPY src/ ./src/

# Default command (can be overridden)
CMD ["python", "-c", "from src.validator import is_valid_email; print('Validator module loaded successfully!')"]
```

**Note:** This Dockerfile creates an image with your code. The CMD is just for testing that the image works. In a real application, you would have a proper entry point (like a Flask server or a CLI tool).

## 5.2 Docker Build Commands

```bash
# Build an image with a tag
docker build -t myapp:v1 .

# Build with the Dockerfile in a specific folder
docker build -t myapp:v1 -f EX04/Dockerfile EX04/
```

## 5.3 Testing Docker Locally (Optional)

Before pushing to CI, you can test your Docker build locally:

```bash
cd EX04

# Build the image
docker build -t myapp:test .

# Run the image to verify it works
docker run --rm myapp:test

# Check image size
docker images | grep myapp
```

**Note:** This requires Docker installed on your machine. If you don't have Docker, you can skip this step and test directly in CI.

## 5.4 Image Tagging Strategies

| Strategy       | Tag Example    | Use Case          |
| -------------- | -------------- | ----------------- |
| **Version**    | `myapp:v1.0.0` | Release versions  |
| **Latest**     | `myapp:latest` | Most recent build |
| **Commit SHA** | `myapp:abc123` | Traceability      |

**Best Practice:** Use a version number + `latest` for convenience.

---

# Part 6: The .dockerignore File

## 6.1 What is .dockerignore?

Like `.gitignore`, it tells Docker what NOT to include:

```
# EX04/.dockerignore

# Python cache
__pycache__/
*.pyc
*.pyo
venv/
.pytest_cache/

# Git
.git/
.gitignore

# CI/CD
.gitea/

# Tests (not needed in production)
tests/

# IDE
.vscode/
.idea/
```

## 6.2 Why Use .dockerignore?

| Without                          | With              |
| -------------------------------- | ----------------- |
| Image includes tests, cache, git | Only needed files |
| Larger image                     | Smaller image     |
| Slower builds                    | Faster builds     |

**Note:** We exclude `tests/` from the Docker image because:

- Tests are not needed to run the application in production
- It makes the image smaller
- Tests are already run in Job 2 (test) before building the image

---

# Part 7: Gitea Actions Docker Build

## 7.1 Docker Build in Gitea Actions

In Gitea Actions (like GitHub Actions), you build Docker images using shell commands or dedicated actions:

**Method 1: Using shell commands (simpler)**

```yaml
- name: Build Docker image
  run: |
    cd EX04
    docker build -t validator:latest -t validator:v1.0.0 .
```

**Method 2: Using docker/build-push-action (more features)**

```yaml
- name: Build Docker image
  uses: docker/build-push-action@v5
  with:
    context: ./EX04
    file: ./EX04/Dockerfile
    push: false
    tags: |
      validator:latest
      validator:v1.0.0
```

## 7.2 Complete 3-Job Workflow Example

```yaml
name: EX04-Docker

on:
  push:
    branches:
      - 20230000000 # ⚠️ Replace with YOUR student ID!

jobs:
  # Job 1: Lint
  lint:
    runs-on: ubuntu-latest
    steps:
      - name: Checkout code
        uses: actions/checkout@v4

      - name: Set up Python
        uses: actions/setup-python@v5
        with:
          python-version: "3.9"

      - name: Install flake8
        run: pip install flake8

      - name: Run flake8
        run: |
          cd EX04
          flake8 src/ tests/

  # Job 2: Test
  test:
    runs-on: ubuntu-latest
    needs: lint
    steps:
      - name: Checkout code
        uses: actions/checkout@v4

      - name: Set up Python
        uses: actions/setup-python@v5
        with:
          python-version: "3.9"

      - name: Install dependencies
        run: |
          cd EX04
          pip install -r requirements.txt

      - name: Run tests
        run: |
          cd EX04
          python -m pytest tests/ -v

  # Job 3: Build Docker Image
  build:
    runs-on: ubuntu-latest
    needs: test
    steps:
      - name: Checkout code
        uses: actions/checkout@v4

      - name: Build Docker image
        run: |
          cd EX04
          docker build -t validator:latest -t validator:v1.0.0 .

      - name: Test Docker image
        run: |
          docker run --rm validator:latest
```

**Note:** Job 4 (Push to registry) is optional. See Part 9.

## 7.3 Important: Docker Must Be Available on Runner

For Docker commands to work, your **act_runner** must have Docker installed and accessible. If you're using the default act_runner setup from Lab 12, Docker should already be available.

If Docker is not available, you'll see an error like:

```
docker: command not found
```

**Solution:** Install Docker on your runner machine or use a runner with Docker pre-installed.

---

# Part 8: Environment Variables and Secrets

## 8.1 Built-in Variables

Gitea Actions provides automatic variables:

| Variable                   | Value               |
| -------------------------- | ------------------- |
| `${{ github.sha }}`        | Current commit SHA  |
| `${{ github.ref_name }}`   | Current branch name |
| `${{ github.repository }}` | Repository name     |

**Note:** Gitea Actions uses the same syntax as GitHub Actions for compatibility.

## 8.2 The Problem: Credentials

To push to a registry, you need:

- Username
- Password or Access Token

**NEVER put credentials in your code!**

```yaml
# ❌ BAD - credentials visible in repository!
- name: Login to Docker Hub
  run: docker login -u myuser -p mypassword123
```

## 8.3 The Solution: Secrets

Use secrets that are injected at runtime:

```yaml
# ✅ GOOD - credentials hidden
- name: Login to Docker Hub
  run: |
    echo "${{ secrets.DOCKER_PASSWORD }}" | docker login -u "${{ secrets.DOCKER_USERNAME }}" --password-stdin
```

**Note:** Always use `--password-stdin` instead of `-p PASSWORD`. Passing the password as an argument exposes it in process history and logs.

## 8.4 Configuring Secrets in Gitea

1. Go to your repository on Gitea
2. Click on **Settings** → **Actions** → **Secrets**
3. Click **Add Secret**
4. Add your secrets:
   - Name: `DOCKER_USERNAME`, Value: your Docker Hub username
   - Name: `DOCKER_PASSWORD`, Value: your Docker Hub token
5. Secrets are automatically hidden in logs!

---

# Part 9: Push to Registry (Optional)

## 9.1 Adding Registry Push

With Docker commands, you can build AND push:

```yaml
# Job 3: Build AND Push Docker Image
build:
  runs-on: ubuntu-latest
  needs: test
  steps:
    - name: Checkout code
      uses: actions/checkout@v4

    - name: Login to Docker Hub
      run: |
        echo "${{ secrets.DOCKER_PASSWORD }}" | docker login -u "${{ secrets.DOCKER_USERNAME }}" --password-stdin

    - name: Build Docker image
      run: |
        cd EX04
        docker build -t ${{ secrets.DOCKER_USERNAME }}/validator:latest -t ${{ secrets.DOCKER_USERNAME }}/validator:v1.0.0 .

    - name: Push Docker image
      run: |
        docker push ${{ secrets.DOCKER_USERNAME }}/validator:latest
        docker push ${{ secrets.DOCKER_USERNAME }}/validator:v1.0.0
```

**Key points:**

- Use `--password-stdin` for secure login (don't pass password as argument)
- Use secrets for username and password
- Tag images with your Docker Hub username: `username/imagename:tag`

## 9.2 Docker Hub Account

Creating a Docker Hub account is free: https://hub.docker.com/signup

**Note for students in China:** Docker Hub may be slow or blocked. You can:

- Skip the push step (just build locally, don't push)
- Use Alibaba Cloud Container Registry instead

---

# Part 10: Common Mistakes

## 10.1 Building Before Testing

```
❌ WRONG order:
Build → Test → Push
(You might push a broken image!)

✅ CORRECT order:
Test → Build → Push
(Only build if tests pass)
```

## 10.2 Hardcoded Credentials

```yaml
# ❌ WRONG - password visible!
run: docker login -u myuser -p password123

# ✅ CORRECT - use secrets
run: echo "${{ secrets.DOCKER_PASSWORD }}" | docker login -u "${{ secrets.DOCKER_USERNAME }}" --password-stdin
```

## 10.3 Missing .dockerignore

```
❌ WITHOUT .dockerignore:
Image contains .git, tests, __pycache__, secrets...

✅ WITH .dockerignore:
Image contains only production code
```

## 10.4 Forgetting `needs`

```yaml
# ❌ WRONG - build might run before test!
jobs:
  test:
    ...
  build:
    # No needs!
    ...

# ✅ CORRECT
jobs:
  test:
    ...
  build:
    needs: test    # Waits for test
    ...
```

## 10.5 Forgetting `actions/checkout@v4`

Each job runs in a fresh environment. You must checkout in **every job**:

```yaml
# ❌ WRONG - no code in build job!
jobs:
  test:
    steps:
      - uses: actions/checkout@v4
      ...
  build:
    needs: test
    steps:
      - run: docker build .  # Error: no Dockerfile!

# ✅ CORRECT
jobs:
  test:
    steps:
      - uses: actions/checkout@v4
      ...
  build:
    needs: test
    steps:
      - uses: actions/checkout@v4  # Checkout again!
      - run: docker build .
```

## 10.6 Docker Not Available on Runner

If you see `docker: command not found`, your runner doesn't have Docker installed.

**Solutions:**

- Install Docker on your runner machine
- Use a Docker-in-Docker (DinD) setup
- Use a runner image with Docker pre-installed

---

# Part 11: Summary

## Complete Workflow Flow

```
git push
    ↓
Job 1: lint (flake8)
    ↓ needs
Job 2: test (pytest)
    ↓ needs
Job 3: build (docker build)
    ↓ (optional: with registry push)
Push to Registry
```

## Key Concepts

| Concept             | Meaning                                   |
| ------------------- | ----------------------------------------- |
| **Docker Build**    | Create image from Dockerfile              |
| **Docker Registry** | Storage for images                        |
| **Image Tag**       | Version identifier (e.g., `v1`, `latest`) |
| **.dockerignore**   | Exclude files from image                  |
| **Secrets**         | Secure storage for credentials            |

## Docker Build in Gitea Actions

```yaml
# Simple build
- run: docker build -t myapp:latest .

# Build with multiple tags
- run: |
    docker build -t myapp:latest -t myapp:v1.0.0 .

# Build and push
- run: |
    echo "${{ secrets.DOCKER_PASSWORD }}" | docker login -u "${{ secrets.DOCKER_USERNAME }}" --password-stdin
    docker build -t username/myapp:latest .
    docker push username/myapp:latest
```

## Workflow Dependencies

| Job   | needs  |
| ----- | ------ |
| lint  | (none) |
| test  | lint   |
| build | test   |

---

## 🎯 Key Differences: Gitee Go vs Gitea Actions

| Feature        | Gitee Go                         | Gitea Actions                 |
| -------------- | -------------------------------- | ----------------------------- |
| Folder         | `.workflow/`                     | `.gitea/workflows/`           |
| Trigger syntax | `triggers:`                      | `on:`                         |
| Jobs           | `stages:` → `stage:`             | `jobs:` → `job-name:`         |
| Dependencies   | `dependsOn: stage_name`          | `needs: job_name`             |
| Docker build   | `step: build@docker`             | `run: docker build` or action |
| Docker params  | `dockerfile:`, `image:`, `tags:` | Command line arguments        |
| Secrets        | `$VARIABLE_NAME`                 | `${{ secrets.SECRET_NAME }}`  |
| Auto clone     | Yes (with build@python)          | No (need actions/checkout)    |

---

## ⚠️ Remember: Use YOUR Student ID Branch!

```yaml
on:
  push:
    branches:
      - YOUR_STUDENT_ID # e.g., 20230000000
```

---

## 📚 Documentation

- Gitea Actions: https://docs.gitea.com/usage/actions/quickstart
- Docker Hub: https://hub.docker.com/
- Dockerfile Reference: https://docs.docker.com/engine/reference/builder/

---

**Next:** Complete Exercise 4 to build a complete CI/CD pipeline with Docker!
