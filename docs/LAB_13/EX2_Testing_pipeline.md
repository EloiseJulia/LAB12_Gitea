# Lab 13 - Exercise 2: Python Testing Pipeline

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

1. ✅ Create a Python project with source code and tests
2. ✅ Write a `requirements.txt` file
3. ✅ Create a workflow that runs pytest automatically
4. ✅ Experience a test failure in CI
5. ✅ Debug using workflow logs

---

## 📚 Required Reading

Before starting, make sure you have read:

- **Lab 13 Session 2 Course** (the theory document)
- pytest Getting Started: https://docs.pytest.org/en/stable/getting-started.html

---

## ⚠️ Important Reminders

### 1. Use YOUR Student ID Branch

You work on your own branch, not `master`:

```yaml
on:
  push:
    branches:
      - 20230000000 # ⚠️ Replace with YOUR student ID!
```

### 2. Workflow Location

Gitea Actions only reads workflow files from the **root** of your repository:

```
LAB_13/
├── .gitea/
│   └── workflows/                ← Workflows are HERE (at root)
│       ├── ex01-hello.yaml
│       └── ex02-python.yaml      ← Your new workflow
├── EX01/
│   └── ...
└── EX02/
    └── (your Python code)        ← Your code is HERE
```

Your workflow must `cd EX02` before running commands (or use `working-directory`)!

### 3. Always Checkout First

Unlike Gitee Go, Gitea Actions does **NOT** automatically clone your code. Always include:

```yaml
steps:
  - name: Checkout code
    uses: actions/checkout@v4
```

---

## Part 1: Create the Python Project

### Prerequisites

You must have completed Exercise 1 with your `LAB_13` repository.

```bash
cd LAB_13
git checkout YOUR_STUDENT_ID      # Make sure you're on your branch
mkdir -p EX02/src EX02/tests
touch EX02/src/__init__.py EX02/tests/__init__.py
```

### Task 1.1: Project Structure

Create this structure:

```
LAB_13/
├── .gitea/
│   └── workflows/
│       ├── ex01-hello.yaml
│       └── ex02-python.yaml      # NEW: Your Ex2 workflow
├── EX01/
│   └── ...
└── EX02/
    ├── src/
    │   ├── __init__.py           # Empty file (required for imports)
    │   └── calculator.py         # Your code
    ├── tests/
    │   ├── __init__.py           # Empty file (required for imports)
    │   └── test_calculator.py    # Your tests
    ├── requirements.txt
    ├── answers.md
    └── README.md
```

### Task 1.2: Write the Calculator Module

Create `EX02/src/calculator.py` with **four functions**:

| Function   | Parameters | Returns |
| ---------- | ---------- | ------- |
| `add`      | a, b       | a + b   |
| `subtract` | a, b       | a - b   |
| `multiply` | a, b       | a \* b  |
| `divide`   | a, b       | a / b   |

**Write the code yourself.** This is basic Python.

**Hint:**

```python
# EX02/src/calculator.py

def add(a, b):
    """Add two numbers."""
    # Your code here
    pass
```

### Task 1.3: Write the Tests

Create `EX02/tests/test_calculator.py` that tests your functions.

**Requirements:**

- Import your functions from the calculator module
- Write at least **one test per function** (minimum 4 tests)
- Use `assert` statements
- Follow pytest naming: `def test_xxx():`

**Template:**

```python
# EX02/tests/test_calculator.py

import sys
sys.path.insert(0, '.')  # This allows importing from src/

from src.calculator import add, subtract, multiply, divide

def test_add():
    assert add(2, 3) == 5
    assert add(0, 0) == 0
    assert add(-1, 1) == 0

def test_subtract():
    assert subtract(5, 3) == 2
    assert subtract(0, 0) == 0
    # Add your own assertion here!

def test_multiply():
    assert multiply(3, 4) == 12
    assert multiply(0, 5) == 0
    # Add your own assertion here!

def test_divide():
    assert divide(10, 2) == 5
    assert divide(0, 5) == 0
    # Add your own assertion here!
```

**⚠️ Important:** Each test function must have at least one `assert` statement! A test with only `pass` will pass but tests nothing.

**Question 1:** Why do we need `sys.path.insert(0, '.')`? What happens without it?

### Task 1.4: Create requirements.txt

Create `EX02/requirements.txt`:

```
pytest==7.4.0
```

**Question 2:** What does this file do? Why is it needed?

### Task 1.5: Create README.md

Create `EX02/README.md` with the following content:

```
# Exercise 2: Python Calculator

A simple calculator module with unit tests.

## How to run tests

    cd EX02
    pip install -r requirements.txt
    python -m pytest tests/ -v

## Author

[Your name] - [Your student ID]
```

> **Note:** The commands above should be run in your terminal.

---

## Part 2: Test Locally First

### Task 2.1: Run Tests Locally

Before pushing to CI, verify your tests work locally.

```bash
cd EX02

# Install dependencies
pip install -r requirements.txt

# Run tests
python -m pytest tests/ -v
```

**Question 3:** Do all your tests pass locally? What output do you see?

**Question 4:** What is the exit code when all tests pass?

Hint: Run `echo $?` immediately after pytest to see the exit code.

---

## Part 3: Create the Testing Workflow

### Task 3.1: Understand the Challenge

Your workflow file is at: `LAB_13/.gitea/workflows/ex02-python.yaml`
Your code is at: `LAB_13/EX02/`

**Question 5:** What command do you need to run FIRST in your workflow to navigate to your code? (Or what alternative can you use?)

### Task 3.2: Create Your Workflow

Create `.gitea/workflows/ex02-python.yaml` at the **root** of your repository.

**Fill in the blanks:**

```yaml
name: _____________

on:
  push:
    branches:
      - _____________ # ⚠️ Your student ID here!

jobs:
  test:
    runs-on: _____________

    steps:
      - name: Checkout code
        uses: _____________

      - name: Set up Python
        uses: actions/setup-python@v5
        with:
          python-version: "_____"

      - name: Install dependencies
        run: |
          cd _____
          python -m pip install --upgrade pip
          pip install -r requirements.txt

      - name: Run tests
        run: |
          cd _____
          python -m pytest tests/ -v
```

**Question 6:** What values did you use for the blanks?

**Question 7:** What happens if you use `pytest` instead of `python -m pytest`? (Hint: try it locally first)

---

## Part 4: Push and Observe

### Task 4.1: Commit and Push

```bash
cd LAB_13  # Make sure you're at repo root
git add .gitea/workflows/ex02-python.yaml EX02/
git commit -m "EX02: Add Python calculator with tests and workflow"
git push
```

### Task 4.2: Watch the Workflow

1. Go to your repository on Gitea
2. Click on **Actions** tab
3. Click on your `EX02-Python-Tests` workflow execution
4. Read the logs for each step

**Question 8:** Did your workflow succeed or fail?

### Task 4.3: Debug If Needed

If your workflow failed, use this checklist:

| Error Message                                   | Possible Cause            | Solution                      |
| ----------------------------------------------- | ------------------------- | ----------------------------- |
| `No such file or directory`                     | Missing `cd EX02`         | Add `cd EX02` in run commands |
| `ModuleNotFoundError: No module named 'src'`    | Missing `sys.path.insert` | Add it to test file           |
| `ModuleNotFoundError: No module named 'pytest'` | pip install failed        | Check requirements.txt path   |
| `AssertionError`                                | Test failed               | Fix your code or test         |
| `Waiting for runner`                            | Runner not running        | Check act_runner is started   |

**Question 9:** If your workflow failed, what was the error? How did you fix it?

---

## Part 5: Experience a Test Failure

### Task 5.1: Break a Test Intentionally

Modify one of your tests to make it fail:

```python
def test_add():
    assert add(2, 3) == 999  # This will fail!
```

### Task 5.2: Push and Observe

```bash
git add EX02/tests/test_calculator.py
git commit -m "EX02: Introduce failing test"
git push
```

### Task 5.3: Analyze the Logs

Go to Actions and look at the failed execution.

**Question 10:** In the logs, can you see:

- Which test failed?
- What was expected vs what was actual?
- The exit code of pytest?

### Task 5.4: Fix and Verify

Fix your test and push again.

**Question 11:** After fixing, does the workflow pass?

---

## Part 6: Add a Second Test File (Bonus)

### Task 6.1: Create Another Test File

Create `EX02/tests/test_advanced.py`:

```python
import sys
sys.path.insert(0, '.')

import pytest
from src.calculator import add, subtract, multiply, divide

def test_add_negative():
    assert add(-1, -1) == -2
    assert add(-5, 3) == -2

def test_multiply_negative():
    assert multiply(-2, 3) == -6
    assert multiply(-2, -3) == 6

def test_divide_by_zero():
    """Test that dividing by zero raises an exception."""
    with pytest.raises(ZeroDivisionError):
        divide(10, 0)
```

**Note:** `pytest.raises(ZeroDivisionError)` checks that the code inside raises that specific exception. This is how you test error handling!

### Task 6.2: Push and Verify

Push your changes.

**Question 12:** Does pytest automatically find and run the new test file? How many tests run now?

---

## 📝 Deliverables

Your repository should have this structure:

```
LAB_13/
├── .gitea/
│   └── workflows/
│       ├── ex01-hello.yaml
│       └── ex02-python.yaml
├── EX01/
│   └── ...
└── EX02/
    ├── src/
    │   ├── __init__.py
    │   └── calculator.py
    ├── tests/
    │   ├── __init__.py
    │   ├── test_calculator.py
    │   └── test_advanced.py      # Bonus
    ├── requirements.txt
    ├── answers.md
    └── README.md
```

### Create EX02/answers.md

```markdown
# Lab 13 Exercise 2 - Answers

**Student Name:** [Your name]
**Student ID:** [Your ID]
**Date:** [Date]

## Question 1: Why sys.path.insert?

[Your answer]

## Question 2: What does requirements.txt do?

[Your answer]

## Question 3: Local test results

[Your answer - paste the pytest output]

## Question 4: Exit code

[Your answer]

## Question 5: Navigate to code folder

[Your answer]

## Question 6: Workflow blanks

[Your answer - what values did you use?]

## Question 7: pytest vs python -m pytest

[Your answer - what happened when you tried both?]

## Question 8: First workflow result

[Your answer]

## Question 9: Debugging (if applicable)

[Your answer]

## Question 10: Failed test analysis

[Your answer - what information did the logs show?]

## Question 11: Fixed workflow

[Your answer]

## Question 12: Second test file (Bonus)

[Your answer]

## Reflection

What was the most challenging part? What did you learn about CI/CD for Python?
```

---

## 🔧 Troubleshooting

### Workflow not triggering?

- Did you use YOUR student ID in the trigger, not `master`?
- Is the file in `.gitea/workflows/` at the **root**?
- Did you push to your student ID branch?
- Is Gitea Actions enabled for this repository?

### Workflow stuck in "Waiting" or "Pending"?

- Check that **act_runner** is running on your server (from Lab 12)
- Verify the runner is registered: go to **Site Administration → Actions → Runners**
- Check that your runner has the `ubuntu-latest` label
- Restart the runner if needed: `./act_runner daemon --config config.yaml`

### Import Error: No module named 'src'

Add this at the top of your test file:

```python
import sys
sys.path.insert(0, '.')
```

### pytest not found

- Check that `requirements.txt` exists in `EX02/`
- Use `python -m pytest` instead of just `pytest`
- Make sure you ran `pip install -r requirements.txt` first

### Tests pass locally but fail in CI

| Check             | Local             | CI                               |
| ----------------- | ----------------- | -------------------------------- |
| Working directory | `EX02/`           | Repository root (need `cd EX02`) |
| Python path       | May be configured | Need `sys.path.insert`           |
| Dependencies      | Already installed | Fresh install needed             |
| Code checked out  | Already there     | Need `actions/checkout@v4`       |

### Cannot download actions (actions/checkout, actions/setup-python)?

- Your runner needs **Internet access** to download actions from GitHub
- Check your server's network/firewall settings

---

## ⚠️ Common Mistakes

| Mistake                       | Solution                                          |
| ----------------------------- | ------------------------------------------------- |
| Using `.workflow/` (Gitee)    | Use `.gitea/workflows/` for Gitea Actions         |
| Using `master` branch         | Use YOUR student ID                               |
| Using `commands:`             | Use `run:` for commands                           |
| Using `triggers:`             | Use `on:` for triggers                            |
| Missing `actions/checkout@v4` | Always checkout first (Gitea doesn't auto-clone!) |
| Missing `cd EX02`             | Add in `run:` commands or use `working-directory` |
| Missing `__init__.py`         | Create empty files in `src/` and `tests/`         |
| Missing `sys.path.insert`     | Add to test files                                 |
| Runner not running            | Start act_runner: `./act_runner daemon`           |
| Workflow stuck waiting        | Check runner is registered and has correct labels |

---

## 📚 Reference

- Lab 13 Session 2 Course
- pytest documentation: https://docs.pytest.org/
- Gitea Actions Quick Start: https://docs.gitea.com/usage/actions/quickstart
- GitHub Actions Syntax (compatible): https://docs.github.com/en/actions/reference/workflow-syntax-for-github-actions

---

## 🎯 Key Differences: Gitee Go vs Gitea Actions

| Feature        | Gitee Go                | Gitea Actions                   |
| -------------- | ----------------------- | ------------------------------- |
| Folder         | `.workflow/`            | `.gitea/workflows/`             |
| Trigger syntax | `triggers:`             | `on:`                           |
| Jobs           | `stages:` → `stage:`    | `jobs:` → `job-name:`           |
| Steps          | `step: build@python`    | `uses: actions/setup-python@v5` |
| Commands       | `commands:`             | `run:`                          |
| Auto clone     | Yes (with build@python) | No (need actions/checkout)      |
| Version        | `version: "1.0"`        | Not required                    |
| displayName    | Required                | Use `name:` instead             |

---

**Good luck! Remember: reading logs is the key to debugging CI/CD!**
