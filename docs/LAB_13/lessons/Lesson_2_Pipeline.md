# Lab 13 - Session 2: Workflow Structure and Automated Testing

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

# Part 1: Recap from Session 1

## 1.1 What We Learned

| Concept             | Definition                                              |
| ------------------- | ------------------------------------------------------- |
| Workflow            | A list of commands that run automatically when you push |
| Job                 | A major phase (build, test, deploy)                     |
| Step                | One task inside a job                                   |
| Trigger             | Event that starts the workflow (push, PR)               |
| `.gitea/workflows/` | Folder where workflow YAML files are stored             |

**Session 1:** You created a basic workflow that runs Python code.

**Session 2:** You will create a workflow that runs **automated tests**.

---

## 1.2 Session 1 Workflow Structure

```yaml
name: My Workflow

on:
  push:
    branches:
      - 20230000000 # ⚠️ Your student ID branch!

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

      - name: Run application
        run: |
          cd EX01
          pip install -r requirements.txt
          python main.py
```

**⚠️ Important:** You work on your own branch named with your **student ID** (e.g., `20230000000`), not `master`!

---

# Part 2: Understanding Workflow Execution

## 2.1 What Happens When a Workflow Runs?

When you push code and trigger a workflow:

```
1. Gitea Actions starts a runner (act_runner)
     ↓
2. Runner prepares the environment
     ↓
3. actions/checkout clones your repository
     ↓
4. Runner executes your steps one by one
     ↓
5. If all steps succeed → Workflow SUCCESS ✅
   If any step fails → Workflow FAILED ❌
```

**Important:** Unlike Gitee Go, Gitea Actions does **NOT automatically clone** your repository. You must always include `actions/checkout@v4` as your first step!

---

## 2.2 Working Directory

When the workflow starts, after checkout, your code is in the runner's workspace:

```
Runner workspace after checkout:
/home/runner/work/<repo-name>/<repo-name>/
└── (repository root)        ← You start here
    ├── .gitea/
    │   └── workflows/
    ├── EX01/
    │   ├── main.py
    │   └── ...
    └── EX02/
        ├── src/
        └── tests/
```

> **Note:** The exact path depends on your act_runner configuration, but you always start at the repository root after checkout.

**That's why you need `cd EX01` or `cd EX02`** - your files are in subfolders!

---

## 2.3 Exit Codes: How Workflows Know Success or Failure

Every command returns an **exit code**:

| Exit Code     | Meaning | Workflow Result          |
| ------------- | ------- | ------------------------ |
| `0`           | Success | ✅ Continue to next step |
| `1` or higher | Failure | ❌ Stop workflow         |

**Example:**

```bash
python3 -m pytest    # Returns 0 if all tests pass
                     # Returns 1 if any test fails
```

If pytest returns `1` → Workflow stops → You get notified

---

# Part 3: Automated Testing with pytest

## 3.1 What is pytest?

pytest is Python's most popular testing framework:

- Automatically finds test files
- Runs all tests
- Reports which passed and which failed

---

## 3.2 How pytest Finds Tests

pytest looks for:

- Files named `test_*.py` or `*_test.py`
- Functions named `test_*`

**Example:**

```
tests/
└── test_calculator.py    ← pytest finds this file

# Inside test_calculator.py:
def test_add():           ← pytest finds this function
    assert add(2, 3) == 5
```

---

## 3.3 pytest Exit Codes

| Exit Code | Meaning           | What to do                 |
| --------- | ----------------- | -------------------------- |
| `0`       | All tests passed  | Nothing, you're good! ✅   |
| `1`       | Some tests failed | Fix your code or tests     |
| `2`       | Interrupted       | Check what happened        |
| `5`       | No tests found    | Check file/function naming |

---

## 3.4 Running pytest in a Workflow

```yaml
steps:
  - name: Checkout code
    uses: actions/checkout@v4

  - name: Set up Python
    uses: actions/setup-python@v5
    with:
      python-version: "3.9"

  - name: Install dependencies
    run: |
      cd EX02
      pip install -r requirements.txt

  - name: Run tests
    run: |
      cd EX02
      python -m pytest
```

**What happens:**

```
Step 1: Checkout code              → Success ✅
Step 2: Set up Python              → Success ✅
Step 3: Install dependencies       → Success ✅
Step 4: Run tests
        ├── test_add passed
        ├── test_subtract passed
        └── All tests passed       → Exit code 0 ✅

Workflow: SUCCESS ✅
```

**If a test fails:**

```
Step 4: Run tests
        ├── test_add passed
        ├── test_subtract FAILED   ← AssertionError
        └── 1 test failed          → Exit code 1 ❌

Workflow: FAILED ❌
```

---

# Part 4: Project Structure for Testing

## 4.1 Recommended Structure

For Exercise 2, your project should look like this:

```
LAB_13/
├── .gitea/
│   └── workflows/
│       ├── ex01-hello.yaml       # Exercise 1 workflow
│       └── ex02-python.yaml      # Exercise 2 workflow (NEW)
├── EX01/
│   └── ...                       # Exercise 1 files
└── EX02/
    ├── src/
    │   ├── __init__.py           # Required for imports
    │   └── calculator.py         # Your code
    ├── tests/
    │   ├── __init__.py           # Required for imports
    │   └── test_calculator.py
    ├── requirements.txt
    ├── answers.md
    └── README.md
```

---

## 4.2 Example Code: calculator.py

```python
# EX02/src/calculator.py

def add(a, b):
    """Add two numbers."""
    return a + b

def subtract(a, b):
    """Subtract b from a."""
    return a - b

def multiply(a, b):
    """Multiply two numbers."""
    return a * b

def divide(a, b):
    """Divide a by b."""
    return a / b
```

---

## 4.3 Example Test: test_calculator.py

```python
# EX02/tests/test_calculator.py

import sys
sys.path.insert(0, '.')  # Add current directory to path

from src.calculator import add, subtract, multiply, divide

def test_add():
    assert add(2, 3) == 5
    assert add(-1, 1) == 0

def test_subtract():
    assert subtract(5, 3) == 2
    assert subtract(0, 5) == -5

def test_multiply():
    assert multiply(3, 4) == 12
    assert multiply(0, 100) == 0

def test_divide():
    assert divide(10, 2) == 5
    assert divide(0, 5) == 0
```

**Important:** The line `sys.path.insert(0, '.')` tells Python where to find the `src` folder. Without it, the import will fail!

---

## 4.4 How `assert` Works

`assert` checks if something is `True`. If not, it raises an error:

```python
assert add(2, 3) == 5    # 2+3 is 5? True → Test PASSES ✅
assert add(2, 3) == 6    # 2+3 is 6? False → Test FAILS ❌
```

When a test fails, pytest shows you:

- Which test failed
- What value was expected
- What value was actually returned

---

## 4.5 Why `__init__.py` Files?

The `__init__.py` files (can be empty) tell Python that these folders are **packages**:

```bash
# Create empty __init__.py files
touch EX02/src/__init__.py
touch EX02/tests/__init__.py
```

---

## 4.6 The requirements.txt File

This file lists dependencies. For testing, you need at least:

```
pytest==7.4.0
```

In your workflow:

```yaml
- name: Install dependencies
  run: |
    cd EX02
    pip install -r requirements.txt
```

---

# Part 5: When Tests Fail

## 5.1 The Workflow Failure

```
Workflow execution:

Job: test
│
├── Step: Checkout code                        ✅
├── Step: Set up Python                        ✅
├── Step: Install dependencies                 ✅
├── Step: Run tests                            ❌ FAILED
│
└── Workflow stopped here!
```

---

## 5.2 Common Causes of Failure

| Error Message                                   | Cause                     | Solution                                   |
| ----------------------------------------------- | ------------------------- | ------------------------------------------ |
| `ModuleNotFoundError: No module named 'pytest'` | pytest not installed      | Add pytest to requirements.txt             |
| `ModuleNotFoundError: No module named 'src'`    | Missing `sys.path.insert` | Add `sys.path.insert(0, '.')` to test file |
| `AssertionError`                                | Test failed               | Fix your code or test                      |
| `FileNotFoundError`                             | Wrong path                | Check your `cd` command                    |
| `No tests found`                                | Wrong naming              | Use `test_*.py` for files                  |

---

## 5.3 The Debug Cycle

```
1. Push code
     ↓
2. Workflow fails ❌
     ↓
3. Click on workflow → Read the logs
     ↓
4. Find the error message
     ↓
5. Fix locally
     ↓
6. Push again
     ↓
7. Workflow passes ✅
```

**Reading logs is the most important skill!**

---

# Part 6: Workflow Structure for Testing

## 6.1 What Your Workflow Needs

Your Exercise 2 workflow should:

1. Checkout the code
2. Set up Python
3. Navigate to `EX02` folder and install dependencies
4. Run the tests

**Basic structure:**

```yaml
name: EX02-Python-Tests

on:
  push:
    branches:
      - 20230000000 # ⚠️ Replace with YOUR student ID!

jobs:
  test:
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
          cd EX02
          python -m pip install --upgrade pip
          pip install -r requirements.txt

      - name: Run tests
        run: |
          cd EX02
          python -m pytest -v
```

---

## 6.2 Useful Commands Reference

| What you want to do           | Command                               |
| ----------------------------- | ------------------------------------- |
| Move to EX02 folder           | `cd EX02`                             |
| Update pip                    | `python -m pip install --upgrade pip` |
| Install from requirements.txt | `pip install -r requirements.txt`     |
| Run pytest                    | `python -m pytest`                    |
| Run pytest with details       | `python -m pytest -v`                 |

**Note:** The `-v` flag means "verbose" - shows more details about each test.

---

## 6.3 Alternative: Using working-directory

Instead of `cd EX02` in every step, you can use `working-directory`:

```yaml
jobs:
  test:
    runs-on: ubuntu-latest
    defaults:
      run:
        working-directory: EX02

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
        run: python -m pytest -v
```

This sets the default working directory for all `run:` commands to `EX02`.

---

# Part 7: Summary

## Workflow Execution Flow

```
Push code
    ↓
Trigger matched (push to your branch)
    ↓
Runner starts (act_runner)
    ↓
Steps executed one by one
    ↓
Exit code 0 → Success ✅
Exit code 1+ → Failure ❌
```

## pytest in CI

| Step    | Command                           |
| ------- | --------------------------------- |
| Install | `pip install -r requirements.txt` |
| Run     | `python -m pytest`                |
| Result  | Exit code 0 = pass, 1 = fail      |

## Key Points

1. **Always include `actions/checkout@v4`** as your first step (Gitea Actions doesn't auto-clone!)
2. Use `cd EX02` or `working-directory` to navigate to your exercise folder
3. pytest returns exit code `0` if all tests pass
4. If any step fails, the workflow **stops**
5. When workflow fails → **Read the logs!**
6. **Use YOUR student ID as the branch name** (not `master`!)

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
| Working dir    | `cd EX02` in commands   | `cd` or `working-directory:`    |

---

## 📚 Documentation

- Gitea Actions Quick Start: https://docs.gitea.com/usage/actions/quickstart
- Gitea Actions Overview: https://docs.gitea.com/usage/actions/overview
- pytest documentation: https://docs.pytest.org/en/stable/getting-started.html

---

**Next:** Complete Exercise 2 to build your first testing workflow!
