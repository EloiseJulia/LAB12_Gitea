# Lab 13 - Exercise 1: Your First CI/CD Pipeline with Gitea Actions

## ⚠️ Prerequisites

**You must use the Gitea server you created in Lab 12 Exercise 2.**

If you haven't completed Lab 12 Exercise 2, please do so first. You need a working Gitea instance with:

- Gitea server running (Docker or native installation)
- Your user account created
- Gitea Actions enabled (with act_runner configured)

Your Gitea server URL should be something like: `http://YOUR_SERVER_IP:3000`

---

## 📋 Objectives

By completing this exercise, you will:

1. ✅ Create a repository on Gitea with Actions enabled
2. ✅ Understand the structure of a Gitea Actions workflow file
3. ✅ Write a workflow YAML file
4. ✅ Trigger a workflow and interpret the logs
5. ✅ Debug and fix a failing workflow

---

## 📚 Required Reading

Before starting, make sure you have read:

- **Lab 13 Course** (the theory document)
- Gitea Actions Quick Start: https://docs.gitea.com/usage/actions/quickstart

---

## Part 1: Setup

### Task 1.1: Create a Gitea Repository

1. Go to your Gitea server from Lab 12 Exercise 2 (e.g., `http://YOUR_SERVER_IP:3000`)
2. Log in with your account
3. Create a new repository named `LAB_13`
4. Initialize it with a README file

### Task 1.2: Enable Gitea Actions

1. In your repository, go to **Settings** (gear icon)
2. Look for **Repository** section, then **Actions** (or directly **Actions** depending on your Gitea version)
3. Enable **Repository Actions** (check the box "Enable Repository Actions")
4. Save the settings

> **⚠️ Important:** For workflows to run, your Gitea server must have:
>
> - **act_runner** installed and running (configured in Lab 12 Exercise 2)
> - The runner registered with your Gitea instance
> - The runner must support the `ubuntu-latest` label (default configuration)

**Question 1:** What do you see in the Actions tab after enabling it? Is there any default workflow?

### Task 1.3: Clone Your Repository and Create Your Branch

```bash
git clone http://YOUR_SERVER_IP:3000/YOUR_USERNAME/LAB_13.git
cd LAB_13
git checkout -b YOUR_STUDENT_ID    # e.g., git checkout -b 20230000000
mkdir EX01
```

**⚠️ Important:** Replace `YOUR_STUDENT_ID` with your actual student ID (e.g., `20230000000`). You will work on this branch throughout the lab.

---

## Part 2: Create Required Files

Before creating a workflow, you need files for the workflow to work with.

### Task 2.1: Create Python Files

Create these three files in the `EX01/` folder:

**EX01/main.py**

```python
def greet(name):
    return f"Hello, {name}!"

def add(a, b):
    return a + b

if __name__ == "__main__":
    print(greet("Gitea Actions"))
    print(f"2 + 3 = {add(2, 3)}")
```

**EX01/requirements.txt**

```
pytest==7.4.0
```

**EX01/test_main.py**

```python
from main import greet, add

def test_greet():
    assert greet("World") == "Hello, World!"

def test_add():
    assert add(2, 3) == 5
```

### Task 2.2: Commit and Push

```bash
git add EX01/
git commit -m "Add EX01 Python files"
git push -u origin YOUR_STUDENT_ID    # e.g., git push -u origin 20230000000
```

**Question 2:** Why do we need to create these files BEFORE creating the workflow?

---

## Part 3: Create Your First Workflow

### Task 3.1: Create the Workflow Folder

Gitea Actions workflow files must be in a specific folder at the **root** of your repository.

**Question 3:** What is the name of this folder? (Hint: check the course)

Create the folder structure:

```bash
mkdir -p .gitea/workflows
```

### Task 3.2: Write Your Workflow

Create a file `.gitea/workflows/ex01-hello.yaml` with the following content.

**Fill in the blanks:**

```yaml
name: _____________

on:
  push:
    branches:
      - _____________ # ⚠️ Your student ID here!

jobs:
  build:
    runs-on: _____________

    steps:
      - name: Checkout code
        uses: actions/checkout@v4

      - name: Set up Python
        uses: actions/setup-python@v5
        with:
          python-version: "_____"

      - name: Install dependencies
        run: |
          cd EX01
          python -m pip install --upgrade pip
          pip install -r requirements.txt

      - name: Run tests
        run: |
          cd EX01
          python -m pytest

      - name: Run application
        run: |
          cd EX01
          python main.py
```

**⚠️ Important:** The branch name must be YOUR student ID (e.g., `20230000000`), not `master`!

**Question 4:** What values did you use to fill the blanks? Explain each choice.

### Task 3.3: Commit and Push

```bash
git add .gitea/workflows/ex01-hello.yaml
git commit -m "Add EX01 workflow"
git push
```

**Note:** After the first push with `-u origin YOUR_STUDENT_ID`, you can just use `git push`.

---

## Part 4: Observe Your Workflow

### Task 4.1: Find Your Workflow

1. Go to your Gitea repository in a browser
2. Click on the **Actions** tab
3. Find your workflow execution

**Question 5:** Is your workflow running? What status does it show?

### Task 4.2: Read the Logs

Click on the workflow execution to see the logs.

**Question 6:** List 3 things you can see in the workflow logs.

**Question 7:** How long did your workflow take to execute?

**Question 8:** Did all tests pass? How can you tell?

---

## Part 5: Create a Failing Workflow

Understanding failures is essential for debugging.

### Task 5.1: Make a Test Fail

Modify `EX01/test_main.py` to have a failing test:

```python
from main import greet, add

def test_greet():
    assert greet("World") == "Hello, World!"

def test_add():
    assert add(2, 3) == 5

def test_fail():
    assert 1 == 2    # This will fail!
```

### Task 5.2: Push and Observe

```bash
git add EX01/test_main.py
git commit -m "Add failing test"
git push
```

**Question 9:** What happens to the workflow when a test fails?

**Question 10:** What color/icon does Gitea show for a failed workflow?

**Question 11:** After the "Run tests" step fails, does the "Run application" step run? Why or why not?

### Task 5.3: Fix the Workflow

Remove or fix the failing test, commit, and push again.

**Question 12:** After fixing, does the workflow pass?

---

## Part 6: Add a Second Job

### Task 6.1: Modify Your Workflow

Edit `.gitea/workflows/ex01-hello.yaml` to have TWO jobs:

```yaml
name: EX01-TwoJobs

on:
  push:
    branches:
      - 20230000000 # ⚠️ Replace with YOUR student ID!

jobs:
  # Job 1: Build and Test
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
          cd EX01
          python -m pip install --upgrade pip
          pip install -r requirements.txt

      - name: Run tests
        run: |
          cd EX01
          python -m pytest

  # Job 2: Run Application
  run-app:
    runs-on: ubuntu-latest
    needs: build # This job waits for 'build' to complete

    steps:
      - name: Checkout code
        uses: actions/checkout@v4

      - name: Set up Python
        uses: actions/setup-python@v5
        with:
          python-version: "3.9"

      - name: Run application
        run: |
          cd EX01
          echo "Running the application..."
          python main.py
          echo "Done!"
```

### Task 6.2: Push and Observe

```bash
git add .gitea/workflows/ex01-hello.yaml
git commit -m "Add second job"
git push
```

**Question 13:** Do jobs run in parallel or sequentially? How can you tell from the logs?

**Question 14:** If Job 1 (build) fails, does Job 2 (run-app) execute? Why?

---

## 📝 Deliverables

Your repository should have this structure:

```
LAB_13/
├── .gitea/
│   └── workflows/
│       └── ex01-hello.yaml          # Your workflow
├── EX01/
│   ├── main.py
│   ├── requirements.txt
│   ├── test_main.py
│   ├── answers.md
│   └── README.md
└── README.md
```

**⚠️ Important:**

- The `.gitea/workflows/` folder must be at the **root** of `LAB_13/`
- Your Python files go inside `EX01/`
- Your workflow file is at `.gitea/workflows/ex01-hello.yaml`

### Create EX01/answers.md

```markdown
# Lab 13 Exercise 1 - Answers

**Student Name:** [Your name]
**Date:** [Date]

## Question 1

[Your answer]

## Question 2

[Your answer]

## Question 3

[Your answer]

## Question 4

[Your answer]

## Question 5

[Your answer]

## Question 6

[Your answer]

## Question 7

[Your answer]

## Question 8

[Your answer]

## Question 9

[Your answer]

## Question 10

[Your answer]

## Question 11

[Your answer]

## Question 12

[Your answer]

## Question 13

[Your answer]

## Question 14

[Your answer]

## Reflection

What was the most difficult part of this exercise? What did you learn?
```

### Create EX01/README.md

```markdown
# Exercise 1 - My First CI/CD Pipeline

This folder contains my first Gitea Actions workflow exercise.

## Files

- `main.py` - Simple Python application
- `test_main.py` - Unit tests using pytest
- `requirements.txt` - Python dependencies
- `answers.md` - My answers to the exercise questions

## Workflow

The workflow is located at `.gitea/workflows/ex01-hello.yaml` and runs:

1. Checkout code
2. Setup Python
3. Install dependencies
4. Run tests
5. Run application
```

---

## 🔧 Troubleshooting

### Workflow not triggering?

- Are Actions enabled in Settings → Repository → Actions?
- Is the file in `.gitea/workflows/` folder at the **root** of `LAB_13/`?
- Is the file extension `.yaml` or `.yml`?
- **Does the trigger branch match YOUR student ID?**
- Did you push to YOUR student ID branch?

### YAML syntax error?

- Check indentation (use 2 spaces, not tabs!)
- Use a YAML validator: https://www.yamllint.com/
- Compare with the course examples

### Step failing?

- Read the error message in the logs
- Check if all required files exist in `EX01/` folder
- **Did you forget `cd EX01` at the beginning of your commands?**
- Make sure your Python code has no syntax errors

### File not found error?

- Your Python files are in `EX01/` but the workflow runs from the root
- Add `cd EX01` at the **beginning** of your `run:` commands

### Workflow not triggering after push?

- Check your trigger: it should be your student ID, not `master`
- Make sure you pushed to the correct branch: `git push -u origin YOUR_STUDENT_ID`

### Action not found?

- Check the action name and version (e.g., `actions/checkout@v4`)
- Some actions may need to be available on your Gitea instance

### Workflow stuck in "Waiting" or "Pending"?

- **Check that act_runner is running** on your server (from Lab 12 Exercise 2)
- Verify the runner is registered: go to **Site Administration → Actions → Runners**
- Check that your runner has the `ubuntu-latest` label
- Restart the runner if needed: `./act_runner daemon --config config.yaml`

### Cannot download actions (actions/checkout, actions/setup-python)?

- Your runner needs **Internet access** to download actions from GitHub
- Check your server's network/firewall settings
- If behind a proxy, configure the runner accordingly

---

## ⚠️ Common Mistakes

| Mistake                        | Solution                                          |
| ------------------------------ | ------------------------------------------------- |
| Using `.github/workflows/`     | Use `.gitea/workflows/` instead                   |
| Using `.workflow/` (Gitee)     | Use `.gitea/workflows/` for Gitea Actions         |
| Using `script:` or `commands:` | Use `run:` for commands                           |
| Missing `actions/checkout@v4`  | Always checkout your code first                   |
| Using `master` as branch       | Use YOUR student ID (e.g., `20230000000`)         |
| Forgetting `cd EX01`           | Add `cd EX01` (files are in subfolder)            |
| `.gitea/` inside `EX01/`       | `.gitea/` must be at **root** of repository       |
| Not pushing to your branch     | Use `git push -u origin YOUR_STUDENT_ID`          |
| Wrong indentation              | Use 2 spaces for each level, never tabs           |
| Runner not running             | Start act_runner: `./act_runner daemon`           |
| Workflow stuck waiting         | Check runner is registered and has correct labels |
| Actions not downloading        | Runner needs Internet access to GitHub            |

---

## 📚 Reference

- Lab 13 Course Document
- Gitea Actions Quick Start: https://docs.gitea.com/usage/actions/quickstart
- Gitea Actions Overview: https://docs.gitea.com/usage/actions/overview
- GitHub Actions Syntax (compatible): https://docs.github.com/en/actions/reference/workflow-syntax-for-github-actions

---

## 🎯 Key Differences: Gitee Go vs Gitea Actions

If you've used Gitee Go before, here are the key differences:

| Feature        | Gitee Go             | Gitea Actions                   |
| -------------- | -------------------- | ------------------------------- |
| Folder         | `.workflow/`         | `.gitea/workflows/`             |
| Trigger syntax | `triggers:`          | `on:`                           |
| Jobs           | `stages:` → `stage:` | `jobs:` → `job-name:`           |
| Steps          | `step: build@python` | `uses: actions/setup-python@v5` |
| Commands       | `commands:`          | `run:`                          |
| Version        | `version: "1.0"`     | Not required                    |
| displayName    | Required             | Use `name:` instead             |

---

**Good luck! Remember: the goal is to understand, not to finish fast.**
