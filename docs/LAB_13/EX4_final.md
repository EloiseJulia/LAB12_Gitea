# Lab 13 - Exercise 4: Complete CI/CD Pipeline with Docker

## ⚠️ Prerequisites

**You must use the Gitea server you created in Lab 12 Exercise 2.**

If you haven't completed Lab 12 Exercise 2, please do so first. You need a working Gitea instance with:

- Gitea server running (Docker or native installation)
- Your user account created
- Gitea Actions enabled (with act_runner configured)
- **Docker installed on your runner machine** (required for this exercise)

Your Gitea server URL should be something like: `http://YOUR_SERVER_IP:3000`

---

## 📋 Objectives

By completing this exercise, you will:

1. ✅ Create a Dockerfile for your Python application
2. ✅ Add a .dockerignore file
3. ✅ Build a Docker image using Gitea Actions
4. ✅ Create a complete 3-job workflow (lint → test → build)
5. ✅ Understand image tagging strategies
6. ✅ (Bonus) Push your image to Docker Hub

---

## 📚 Required Reading

Before starting, make sure you have read:

- **Lab 13 Session 4 Course** (Docker build in CI)
- Dockerfile Reference: https://docs.docker.com/engine/reference/builder/

---

## ⚠️ Important Reminders

### 1. Use YOUR Student ID Branch

```yaml
on:
  push:
    branches:
      - 20230000000 # ⚠️ Replace with YOUR student ID!
```

### 2. Workflow Location

```
LAB_13/
├── .gitea/
│   └── workflows/                ← Workflows here (at root)
│       ├── ex01-hello.yaml
│       ├── ex02-python.yaml
│       ├── ex03-multijob.yaml
│       └── ex04-docker.yaml      ← NEW
├── EX01/
├── EX02/
├── EX03/
└── EX04/                         ← Your code here
```

### 3. Always Checkout in Each Job

You must add `actions/checkout@v4` in **every job**:

```yaml
jobs:
  lint:
    steps:
      - uses: actions/checkout@v4   # Required!
      ...
  test:
    needs: lint
    steps:
      - uses: actions/checkout@v4   # Required!
      ...
  build:
    needs: test
    steps:
      - uses: actions/checkout@v4   # Required!
      ...
```

---

## Part 1: Create the Project

### Prerequisites

You must have completed Exercises 1, 2, and 3.

```bash
cd LAB_13
git checkout YOUR_STUDENT_ID      # Make sure you're on your branch
mkdir -p EX04/src EX04/tests
touch EX04/src/__init__.py EX04/tests/__init__.py
```

### Task 1.1: Project Structure

Create this structure:

```
LAB_13/
├── .gitea/
│   └── workflows/
│       ├── ex01-hello.yaml
│       ├── ex02-python.yaml
│       ├── ex03-multijob.yaml
│       └── ex04-docker.yaml      # NEW: 3-job workflow with Docker
├── EX01/
├── EX02/
├── EX03/
└── EX04/
    ├── src/
    │   ├── __init__.py
    │   └── validator.py          # Copy from EX03
    ├── tests/
    │   ├── __init__.py
    │   └── test_validator.py     # Copy from EX03
    ├── Dockerfile                # NEW
    ├── .dockerignore             # NEW
    ├── .flake8
    ├── requirements.txt
    ├── answers.md
    └── README.md
```

### Task 1.2: Copy Your Code from EX03

Copy your working code from Exercise 3:

```bash
cp EX03/src/validator.py EX04/src/
cp EX03/tests/test_validator.py EX04/tests/
cp EX03/.flake8 EX04/
cp EX03/requirements.txt EX04/
```

### Task 1.3: Verify Files

Make sure you have these files in EX04:

- `src/__init__.py` - Empty file (required for Python imports)
- `src/validator.py` - Your validation functions
- `tests/__init__.py` - Empty file (required for Python imports)
- `tests/test_validator.py` - Your tests
- `.flake8` - Linter configuration
- `requirements.txt` - Dependencies (pytest, flake8)

**⚠️ Important:** The `__init__.py` files must exist! If they don't:

```bash
touch EX04/src/__init__.py EX04/tests/__init__.py
```

---

## Part 2: Create the Dockerfile

### Task 2.1: Understand the Dockerfile

A Dockerfile tells Docker how to build your image. Here's what each instruction does:

| Instruction | Purpose                                   |
| ----------- | ----------------------------------------- |
| `FROM`      | Base image to start from                  |
| `WORKDIR`   | Set working directory inside container    |
| `COPY`      | Copy files from your machine to container |
| `RUN`       | Execute a command during build            |
| `CMD`       | Default command when container runs       |

### Task 2.2: Write the Dockerfile

Create `EX04/Dockerfile`:

```dockerfile
# Base image with Python
FROM python:3.9-slim

# Set working directory
WORKDIR /app

# Copy requirements first (for caching)
COPY requirements.txt .

# Install dependencies
RUN pip install --no-cache-dir -r requirements.txt

# Copy application code (includes __init__.py and validator.py)
COPY src/ ./src/

# Default command - test that the module loads correctly
CMD ["python", "-c", "from src.validator import is_valid_email; print('Validator module loaded successfully!')"]
```

**Note:** The `COPY src/ ./src/` command copies everything in the `src/` folder, including `__init__.py` and `validator.py`.

**Question 1:** Why do we copy `requirements.txt` BEFORE copying the source code? (Hint: think about Docker layer caching)

### Task 2.3: Create .dockerignore

Create `EX04/.dockerignore`:

```
# Python cache
__pycache__/
*.pyc
*.pyo
.pytest_cache/

# Virtual environment
venv/
.venv/

# Tests (not needed in production image)
tests/

# Git
.git/
.gitignore

# CI/CD
.gitea/

# IDE
.vscode/
.idea/

# Flake8 config (not needed in image)
.flake8
```

**Question 2:** Why do we exclude `tests/` from the Docker image?

---

## Part 3: Test Docker Locally (Optional)

If you have Docker installed on your machine, you can test locally.

**⚠️ Important:** You must run these commands from inside the `EX04/` folder!

```bash
cd LAB_13/EX04

# Build the image (the . means "current directory")
docker build -t validator:test .

# Run the image
docker run --rm validator:test

# Expected output: "Validator module loaded successfully!"
```

**Question 3:** If you tested locally, did the build succeed? What output did you see? (Write "Skipped" if you don't have Docker installed)

---

## Part 4: Create the Workflow

### Task 4.1: Understand Docker Build in Gitea Actions

In Gitea Actions, you build Docker images using shell commands:

```yaml
- name: Build Docker image
  run: |
    cd EX04
    docker build -t validator:latest -t validator:v1.0.0 .
```

### Task 4.2: Create the Workflow

Create `.gitea/workflows/ex04-docker.yaml` at the repository root.

**Fill in the blanks:**

```yaml
name: EX04-Docker

on:
  push:
    branches:
      - _____________ # ⚠️ Your student ID here!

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
    needs: _____ # ⚠️ Fill this blank!
    steps:
      - name: Checkout code
        uses: _____________ # ⚠️ Fill this blank!

      - name: Build Docker image
        run: |
          cd EX04
          docker build -t validator:latest -t validator:v1.0.0 .

      - name: Test Docker image
        run: |
          docker run --rm validator:latest
```

**Question 4:** What value did you put for `needs` in the build job? Why?

**Question 5:** Why do we need `actions/checkout@v4` in the build job, even though we already checked out in lint and test jobs?

**Question 6:** What do the two `-t` flags in the `docker build` command do?

---

## Part 5: Push and Observe

### Task 5.1: Commit and Push

```bash
cd LAB_13
git add .gitea/workflows/ex04-docker.yaml EX04/
git commit -m "EX04: Add complete CI/CD workflow with Docker"
git push
```

### Task 5.2: Watch the Workflow

1. Go to your repository on Gitea
2. Click on **Actions** tab
3. Click on your `EX04-Docker` workflow execution

**Question 7:** Answer these questions:

- Did Job lint pass?
- Did Job test pass?
- Did Job build pass?
- How long did each job take?

### Task 5.3: Analyze the Build Job

Look at the logs for the build job.

**Question 8:** Can you see:

- The Docker image being built?
- The base image being pulled (`python:3.9-slim`)?
- The "Validator module loaded successfully!" message?

---

## Part 6: Experience a Build Failure

### Task 6.1: Break the Dockerfile

Modify `EX04/Dockerfile` to introduce an error:

```dockerfile
# Change the first line to use a non-existent base image
FROM python:999.999-nonexistent

# ... rest of the file stays the same
```

### Task 6.2: Push and Observe

```bash
git add EX04/Dockerfile
git commit -m "EX04: Introduce Dockerfile error"
git push
```

### Task 6.3: Analyze the Failure

**Question 9:** Look at the workflow:

- Did lint pass? (Yes/No)
- Did test pass? (Yes/No)
- Did build fail? (Yes/No)
- What error message did you see?

### Task 6.4: Fix and Verify

Fix the Dockerfile (change back to `python:3.9-slim`) and push again.

```bash
git add EX04/Dockerfile
git commit -m "EX04: Fix Dockerfile"
git push
```

**Question 10:** After fixing, do all jobs pass?

---

## Part 7: Push to Registry (Bonus)

**This section is optional.** Complete it only if you have a Docker Hub account.

### Task 7.1: Create Docker Hub Account

If you don't have one: https://hub.docker.com/signup

### Task 7.2: Configure Secrets in Gitea

1. Go to your repository on Gitea
2. Click **Settings** → **Actions** → **Secrets**
3. Click **Add Secret**
4. Add:
   - Name: `DOCKER_USERNAME`, Value: your Docker Hub username
   - Name: `DOCKER_PASSWORD`, Value: your Docker Hub access token
5. Secrets are automatically hidden in logs!

### Task 7.3: Update the Workflow

Modify the build job to include registry push:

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

**Question 11 (Bonus):** Did the push succeed? What is the full image URL on Docker Hub?

---

## 📝 Deliverables

Your repository should have this structure:

```
LAB_13/
├── .gitea/
│   └── workflows/
│       ├── ex01-hello.yaml
│       ├── ex02-python.yaml
│       ├── ex03-multijob.yaml
│       └── ex04-docker.yaml
├── EX01/
├── EX02/
├── EX03/
└── EX04/
    ├── src/
    │   ├── __init__.py
    │   └── validator.py
    ├── tests/
    │   ├── __init__.py
    │   └── test_validator.py
    ├── Dockerfile
    ├── .dockerignore
    ├── .flake8
    ├── requirements.txt
    ├── answers.md
    └── README.md
```

### Create EX04/answers.md

```markdown
# Lab 13 Exercise 4 - Answers

**Student Name:** [Your name]
**Student ID:** [Your ID]
**Date:** [Date]

## Question 1: Why copy requirements.txt first?

[Your answer - hint: Docker layer caching]

## Question 2: Why exclude tests/ from Docker image?

[Your answer]

## Question 3: Local Docker test (if applicable)

[Your answer - or "Skipped, Docker not installed locally"]

## Question 4: needs value for build job

[Your answer]

## Question 5: Why checkout in build job?

[Your answer]

## Question 6: What do the two -t flags do?

[Your answer]

## Question 7: Workflow execution results

- Lint passed: [Yes/No]
- Test passed: [Yes/No]
- Build passed: [Yes/No]
- Job durations: Lint **_s, Test _**s, Build \_\_\_s

## Question 8: Build job logs

[Your answer - what did you see?]

## Question 9: Build failure analysis

- Lint passed: [Yes/No]
- Test passed: [Yes/No]
- Build failed: [Yes/No]
- Error message: [Copy the error]

## Question 10: After fixing Dockerfile

[Your answer]

## Question 11 (Bonus): Push to Docker Hub

[Your answer - or "Skipped"]

## Reflection

What did you learn about building Docker images in CI/CD? Why is the order Lint → Test → Build important?
```

### Create EX04/README.md

Create `EX04/README.md` with the following content:

```
# Exercise 4: Docker CI/CD Pipeline

A complete CI/CD pipeline with Docker build.

## Pipeline Jobs

1. **lint** - Check code style with flake8
2. **test** - Run tests with pytest
3. **build** - Build Docker image

## How to build locally

    cd EX04
    docker build -t validator:local .
    docker run --rm validator:local

## Author

[Your name] - [Your student ID]
```

---

## 🔧 Troubleshooting

### Docker build fails with "image not found"

Check that your `FROM` line uses a valid base image:

```dockerfile
# ✅ CORRECT
FROM python:3.9-slim

# ❌ WRONG
FROM python:999.999
```

### Docker build fails with "COPY failed"

Check that the files exist and paths are correct:

```dockerfile
# The file must exist in EX04/
COPY requirements.txt .
COPY src/ ./src/
```

### "docker: command not found"

Your runner doesn't have Docker installed. Solutions:

- Install Docker on your runner machine
- Use a runner with Docker pre-installed

### Import error: "No module named 'src'"

Make sure `__init__.py` exists:

```bash
touch EX04/src/__init__.py
```

### Job build doesn't wait for test

Check your `needs`:

```yaml
build:
  needs: test # Must match the job name exactly!
```

### Code not found in build job

Each job runs in a **fresh environment**. You must add `actions/checkout@v4` in **every job**!

### Workflow stuck in "Waiting" or "Pending"?

- Check that **act_runner** is running on your server (from Lab 12)
- Verify the runner is registered: go to **Site Administration → Actions → Runners**
- Check that your runner has the `ubuntu-latest` label
- Restart the runner if needed: `./act_runner daemon --config config.yaml`

---

## ⚠️ Common Mistakes

| Mistake                    | Solution                                   |
| -------------------------- | ------------------------------------------ |
| Using `.workflow/` (Gitee) | Use `.gitea/workflows/`                    |
| Using `master` branch      | Use YOUR student ID                        |
| Using `dependsOn:`         | Use `needs:` for Gitea Actions             |
| Using `step: build@docker` | Use `run: docker build` command            |
| Forgetting `needs: test`   | Add it to the build job                    |
| Hardcoding credentials     | Use `${{ secrets.DOCKER_USERNAME }}`       |
| Checkout only in first job | Add `actions/checkout@v4` in **every job** |
| Runner without Docker      | Install Docker on runner machine           |

---

## 📚 Reference

- Lab 13 Session 4 Course
- Docker documentation: https://docs.docker.com/
- Gitea Actions: https://docs.gitea.com/usage/actions/quickstart

---

## 🎯 Key Differences: Gitee Go vs Gitea Actions

| Feature        | Gitee Go                         | Gitea Actions                |
| -------------- | -------------------------------- | ---------------------------- |
| Folder         | `.workflow/`                     | `.gitea/workflows/`          |
| Trigger syntax | `triggers:`                      | `on:`                        |
| Jobs           | `stages:` → `stage:`             | `jobs:` → `job-name:`        |
| Dependencies   | `dependsOn: stage_name`          | `needs: job_name`            |
| Docker build   | `step: build@docker`             | `run: docker build`          |
| Docker params  | `dockerfile:`, `image:`, `tags:` | Command line arguments `-t`  |
| Secrets        | `$VARIABLE_NAME`                 | `${{ secrets.SECRET_NAME }}` |
| Auto clone     | Yes (with build@python)          | No (need actions/checkout)   |
| Version        | `version: "1.0"`                 | Not required                 |

---

**Congratulations!** You have built a complete CI/CD workflow:

- ✅ Lint (check code quality)
- ✅ Test (verify code works)
- ✅ Build (create deployable Docker image)
- ✅ Push (optional - share image to registry)

This is the foundation of modern DevOps practices!
