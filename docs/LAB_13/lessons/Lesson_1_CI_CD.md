# Lab 13 - Session 1: Introduction to CI/CD with Gitea Actions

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

# Part 1: What is a Pipeline?

## 1.1 The Problem: Manual Work

Every time you write code, you need to:

1. Run tests to check if your code works
2. Build your application
3. Deploy it to a server

**Without automation:**

```
You push code
     ↓
You run tests manually      → "I forgot..."
     ↓
You build manually          → "Wrong command..."
     ↓
You deploy manually         → "Typo in config..."
     ↓
BUG IN PRODUCTION 💥
```

**With a pipeline:**

```
You push code
     ↓
Pipeline runs automatically
     ↓
Tests    → ✅
Build    → ✅
Deploy   → ✅
     ↓
You drink coffee ☕ while waiting
```

---

## 1.2 Definition

> **A pipeline is a list of commands that run automatically on a server when you push code.**

Simple as that.

- **You** write code and push
- **Pipeline** executes commands (tests, build, deploy...)
- **You** get notified if something fails

---

## 1.3 Pipeline vs Docker

Students often confuse these two. They solve **different problems**:

|                       | Pipeline                   | Docker                              |
| --------------------- | -------------------------- | ----------------------------------- |
| **What is it?**       | A robot that runs commands | A container for your app            |
| **Problem solved**    | "I forgot to test"         | "Works on my machine but not yours" |
| **When does it run?** | When you push code         | When you deploy your app            |
| **Analogy**           | Factory robot 🤖           | Shipping container 📦               |

**How they work together:**

```
PIPELINE (robot)          DOCKER (container)
     |                          |
     | 1. Run tests             |
     | 2. Build Docker image ---+--> Creates container with:
     | 3. Push to registry      |    - Your app
     | 4. Deploy                |    - Dependencies
     |                          |    - OS
```

**Important:** A pipeline can use Docker, but it doesn't have to. The default Gitea Actions Python workflow runs Python directly on the runner, **without Docker**.

---

## 1.4 CI/CD Vocabulary

| Term                            | Definition                                                  |
| ------------------------------- | ----------------------------------------------------------- |
| **CI** (Continuous Integration) | Automatically test code when you push                       |
| **CD** (Continuous Deployment)  | Automatically deploy when tests pass                        |
| **Workflow**                    | The list of automated commands (defined in a YAML file)     |
| **Job**                         | A group of related tasks (e.g., "Build", "Test", "Deploy")  |
| **Step**                        | One task inside a job                                       |
| **Trigger**                     | The event that starts the workflow (push, PR, schedule...)  |
| **Runner**                      | The server that executes the commands (act_runner in Gitea) |

---

# Part 2: Gitea Actions

## 2.1 What is Gitea Actions?

Gitea Actions is the CI/CD service built into Gitea (version 1.19.0+). It is **compatible with GitHub Actions** syntax. When you enable it:

- Gitea uses **runners** (act_runner) to run your workflows
- You define workflows in **YAML files** (in the `.gitea/workflows/` folder)
- Workflows run **automatically** when triggered

> **Note:** `.yml` and `.yaml` are the same format. Both work with Gitea Actions.

### ⚠️ Important: Runner Configuration

For workflows to run, you need:

1. **act_runner** installed and registered with your Gitea server (done in Lab 12 Exercise 2)
2. The runner must have **labels** that match your `runs-on:` value
3. The runner must have **Internet access** to download actions from GitHub (like `actions/checkout`)

If you configured your runner with the default labels in Lab 12, it should support `ubuntu-latest`.

---

## 2.2 Gitea Actions vs GitHub Actions

Gitea Actions is designed to be **compatible** with GitHub Actions:

| Feature          | GitHub Actions       | Gitea Actions                  |
| ---------------- | -------------------- | ------------------------------ |
| Workflow folder  | `.github/workflows/` | `.gitea/workflows/`            |
| Context variable | `github.*`           | `gitea.*` (or `github.*`)      |
| Runner           | GitHub-hosted        | Self-hosted (act_runner)       |
| Actions registry | GitHub Marketplace   | Can use GitHub + Gitea actions |

Most GitHub Actions workflows work with minimal changes in Gitea!

---

## 2.3 How Triggers Work

Each workflow defines **when** it should run using the `on:` keyword:

**Trigger on push to a specific branch:**

```yaml
on:
  push:
    branches:
      - 20230000000 # Your student ID branch
```

**Trigger on push to multiple branches:**

```yaml
on:
  push:
    branches:
      - 20230000000
      - 20230000001
```

**Trigger on all branches:**

```yaml
on: [push]
```

**Trigger on Pull Request:**

```yaml
on:
  pull_request:
    branches:
      - master
```

**⚠️ Important:** In this course, you work on your own branch named with your **student ID** (e.g., `20230000000`). Replace the branch name in all examples with YOUR student ID!

---

# Part 3: Workflow Structure

## 3.1 Minimum Required Fields

For a workflow to work, you need these fields:

```yaml
name: My Workflow # Display name of the workflow

on: # Trigger: when to run
  push:
    branches:
      - 20230000000 # ⚠️ Replace with YOUR student ID!

jobs: # At least one job
  build: # Job name (identifier)
    runs-on: ubuntu-latest # Runner environment
    steps: # At least one step
      - name: Checkout code # Step name (optional but recommended)
        uses: actions/checkout@v4 # Use an action

      - name: Say Hello
        run: echo "Hello, World!" # Run a command
```

## 3.2 Required Fields Summary

| Field     | Required | Description                                            |
| --------- | -------- | ------------------------------------------------------ |
| `name`    | ✅       | Display name for the workflow                          |
| `on`      | ✅       | Defines when the workflow runs (trigger)               |
| `jobs`    | ✅       | At least one job                                       |
| `runs-on` | ✅       | Specifies the runner environment (e.g., ubuntu-latest) |
| `steps`   | ✅       | At least one step per job                              |

## 3.3 Steps: Actions vs Commands

There are two types of steps:

**1. Using an action (with `uses:`):**

```yaml
- name: Checkout code
  uses: actions/checkout@v4

- name: Setup Python
  uses: actions/setup-python@v5
  with:
    python-version: "3.9"
```

> **Note:** Actions like `actions/checkout@v4` and `actions/setup-python@v5` are downloaded from GitHub. Your runner needs Internet access to use them. Gitea Actions is compatible with most GitHub Actions!

**2. Running commands (with `run:`):**

```yaml
- name: Install dependencies
  run: pip install -r requirements.txt

- name: Run tests
  run: python -m pytest
```

**Multiple commands in one step:**

```yaml
- name: Build and test
  run: |
    pip install -r requirements.txt
    python -m pytest
    python main.py
```

---

# Part 4: Before Creating a Workflow

## 4.1 Required Files in Your Repository

Your workflow will run commands on your code. **These files must exist before creating a workflow!**

In the exercise, you will create these files inside an `EX01/` folder.

### `EX01/main.py`

```python
def greet(name):
    return f"Hello, {name}!"

def add(a, b):
    return a + b

if __name__ == "__main__":
    print(greet("Gitea Actions"))
    print(f"2 + 3 = {add(2, 3)}")
```

### `EX01/requirements.txt`

```
pytest==7.4.0
```

### `EX01/test_main.py` (optional, for testing)

```python
from main import greet, add

def test_greet():
    assert greet("World") == "Hello, World!"

def test_add():
    assert add(2, 3) == 5
```

### Repository structure (before adding workflow)

```
your-repository/
└── EX01/
    ├── main.py
    ├── requirements.txt
    └── test_main.py
```

**Commit these files first:**

```bash
git add EX01/
git commit -m "Add Python files"
git push
```

> **Note:** Since files are in a subfolder, your workflow commands will need to `cd EX01` first!

---

# Part 5: Creating a Workflow

## 5.1 Two Methods

There are two ways to create a workflow:

| Method               | How                                         | Best for   |
| -------------------- | ------------------------------------------- | ---------- |
| **Web Interface**    | Actions → New Workflow → Edit and commit    | Beginners  |
| **Push a YAML file** | Create `.gitea/workflows/xxx.yaml` and push | Developers |

Both methods create the same result: a YAML file in `.gitea/workflows/`.

---

## 5.2 Method 1: Web Interface

1. Go to your repository on Gitea
2. Click on the **Actions** tab
3. If Actions are not enabled, go to **Settings → Repository → Actions** and enable them
4. Create a new file in `.gitea/workflows/` via the web interface

---

## 5.3 Method 2: Push a YAML File

1. Create the file locally:

```
your-repo/
└── .gitea/
    └── workflows/
        └── my-workflow.yaml
```

2. Write the YAML content (see section 3.1)

3. Commit and push:

```bash
git add .gitea/workflows/my-workflow.yaml
git commit -m "Add my workflow"
git push
```

4. **Gitea automatically detects the new workflow!**

Go to Actions tab → Your workflow appears and runs.

---

# Part 6: Complete Example

## 6.1 Simple Python Workflow

```yaml
name: Python CI

on:
  push:
    branches:
      - 20230000000 # ⚠️ Replace with YOUR student ID!

jobs:
  build:
    runs-on: ubuntu-latest

    steps:
      - name: Checkout code
        uses: actions/checkout@v4

      - name: Set up Python
        uses: actions/setup-python@v5
        with:
          python-version: "3.9"

      - name: Install dependencies
        run: |
          python -m pip install --upgrade pip
          pip install -r requirements.txt

      - name: Run tests
        run: python -m pytest

      - name: Run application
        run: python main.py
```

**What each step does:**

| Step                      | Purpose                    |
| ------------------------- | -------------------------- |
| `actions/checkout@v4`     | Clone your repository      |
| `actions/setup-python@v5` | Install Python 3.9         |
| Install dependencies      | Update pip, install pytest |
| Run tests                 | Execute unit tests         |
| Run application           | Execute your program       |

## 6.2 What This Workflow Does

```
When you push to your branch:

JOB: build
│
├── Step 1: Checkout code                    ✅
├── Step 2: Set up Python                    ✅
├── Step 3: Install dependencies             ✅
├── Step 4: Run tests                        ✅
└── Step 5: Run application                  ✅

Result: Workflow SUCCESS ✅
```

**If any step fails → Workflow STOPS → You get notified**

---

# Part 7: Common Errors

## Error: Workflow not running

| Cause                           | Solution                              |
| ------------------------------- | ------------------------------------- |
| Actions not enabled             | Go to Settings → Repository → Actions |
| File not in `.gitea/workflows/` | Move file to correct folder           |
| Wrong extension                 | Use `.yaml` or `.yml`                 |
| Wrong branch in trigger         | Check `branches:` matches your branch |

## Error: YAML syntax error

| Cause                 | Solution                         |
| --------------------- | -------------------------------- |
| Wrong indentation     | Use spaces (2 spaces), not tabs! |
| Missing colon         | Check all key: value pairs       |
| Missing dash for list | Steps must start with `-`        |

Use a YAML validator: https://www.yamllint.com/

## Error: Workflow doesn't trigger

| Cause                   | Solution                                  |
| ----------------------- | ----------------------------------------- |
| Wrong branch in trigger | Check `branches:` matches YOUR student ID |
| Pushed to wrong branch  | Push to YOUR student ID branch            |

## Error: Step fails

| Cause                      | Solution                                |
| -------------------------- | --------------------------------------- |
| Missing `requirements.txt` | Create the file                         |
| Missing `main.py`          | Create the file                         |
| Test fails                 | Fix your code or tests                  |
| Command error              | Read the error message in workflow logs |

## Error: Workflow stuck in "Waiting" or "Pending"

| Cause                 | Solution                                      |
| --------------------- | --------------------------------------------- |
| No runner available   | Check that act_runner is running (Lab 12)     |
| Runner label mismatch | Check `runs-on:` matches your runner's labels |
| Runner not connected  | Restart act_runner: `./act_runner daemon`     |

## Error: Action not found / Cannot download action

| Cause                    | Solution                                         |
| ------------------------ | ------------------------------------------------ |
| No Internet access       | Runner needs Internet to download GitHub actions |
| Firewall blocking GitHub | Allow access to github.com                       |

---

# Part 8: Multi-Job Workflows

## 8.1 Sequential Jobs

Jobs run in **parallel by default**. To run them sequentially, use `needs:`:

```yaml
name: Build and Deploy

on:
  push:
    branches:
      - 20230000000

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - name: Build
        run: echo "Building..."

  test:
    runs-on: ubuntu-latest
    needs: build # Waits for 'build' to complete
    steps:
      - uses: actions/checkout@v4
      - name: Test
        run: echo "Testing..."

  deploy:
    runs-on: ubuntu-latest
    needs: test # Waits for 'test' to complete
    steps:
      - name: Deploy
        run: echo "Deploying..."
```

## 8.2 Job Dependencies

```
build ──────► test ──────► deploy
        needs        needs
```

If `build` fails, `test` and `deploy` won't run.

---

# Part 9: Summary

## What is a workflow?

A list of commands that run automatically when you push code.

## Pipeline vs Docker

- Pipeline = automation robot (runs commands)
- Docker = container (packages your app)
- They can work together, but are independent concepts

## Gitea Actions folder

- Workflows go in `.gitea/workflows/`
- Files must have `.yaml` or `.yml` extension

## Required fields in a workflow

1. `name:` - display name
2. `on:` - trigger (when to run)
3. `jobs:` - at least one job
4. `runs-on:` - runner environment
5. `steps:` - at least one step per job

## Two ways to create a workflow

1. Web interface on Gitea
2. Push a YAML file to `.gitea/workflows/` (auto-detected)

## ⚠️ Remember: Use YOUR Student ID Branch!

You don't have access to `master`. Always use your student ID as the branch name:

```yaml
on:
  push:
    branches:
      - 20230000000 # Your student ID here!
```

---

## 📚 Documentation

- Gitea Actions Quick Start: https://docs.gitea.com/usage/actions/quickstart
- Gitea Actions Overview: https://docs.gitea.com/usage/actions/overview
- GitHub Actions Reference (compatible): https://docs.github.com/en/actions

---

**Next:** Complete the exercise to create your first workflow!
