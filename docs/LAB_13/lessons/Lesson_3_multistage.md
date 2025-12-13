# Lab 13 - Session 3: Multi-Job Workflows and Code Quality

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

# Part 1: Recap from Sessions 1 and 2

## 1.1 What We Learned

| Session | What you learned                                                   |
| ------- | ------------------------------------------------------------------ |
| 1       | Workflow basics, `.gitea/workflows/` folder, triggers, `on:`, jobs |
| 2       | pytest, exit codes, debugging logs, `sys.path.insert`              |

**Session 3:** You will learn to create professional workflows with multiple jobs and code quality checks (linting).

## 1.2 Current Workflow Structure

Your workflows from Exercise 1 and 2 have **one job**:

```yaml
name: EX02-Python-Tests

on:
  push:
    branches:
      - 20230000000 # ⚠️ Your student ID branch!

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

      - name: Install and test
        run: |
          cd EX02
          pip install -r requirements.txt
          python -m pytest tests/ -v
```

This works, but professional workflows have **multiple jobs**.

---

# Part 2: Why Multiple Jobs?

## 2.1 Single Job vs Multi-Job

**Single Job (what you did before):**

```
JOB: test
│
├── pip install
├── pytest
└── (everything mixed together)
```

**Multi-Job (professional approach):**

```
JOB 1: lint
│
├── Check code style
└── flake8
     │
     ↓ (only if lint passes)

JOB 2: test
│
├── pip install
└── pytest
```

## 2.2 Benefits of Multiple Jobs

| Benefit              | Explanation                                   |
| -------------------- | --------------------------------------------- |
| **Clear separation** | Each job has one purpose                      |
| **Easy debugging**   | You know exactly which job failed             |
| **Fail fast**        | Quick checks run first, slow checks run later |
| **Professional**     | Industry standard practice                    |

---

# Part 3: The "Fail Fast" Principle

## 3.1 What is Fail Fast?

**Fail Fast** = Run the quickest checks first. If they fail, stop immediately.

**Bad order (slow feedback):**

```
1. Install dependencies   (30 seconds)
2. Run tests              (2 minutes)
3. Build application      (5 minutes)
4. Check code style       (5 seconds) ← FAILS!

Total time wasted: 7+ minutes 😠
```

**Good order (fast feedback):**

```
1. Check code style       (5 seconds) ← FAILS!

Total time wasted: 5 seconds 😊
```

## 3.2 Recommended Order

Put the fastest checks first:

```
1. Lint (5-10 seconds)     ← Fastest
     ↓
2. Unit Tests (30 seconds)
     ↓
3. Build (1-2 minutes)
     ↓
4. Deploy (slowest)        ← Only if everything passes
```

---

# Part 4: Job Dependencies

## 4.1 The Problem: Jobs Run in Parallel

By default, if you define two jobs, they run at the same time:

```
Without dependencies:

JOB: lint  ──────▶ ✅ Pass (finishes at 10s)
JOB: test  ──────▶ ❌ Fail (started at 0s, before lint finished!)

Both started together. Test didn't wait for Lint!
```

## 4.2 The Solution: `needs`

You can tell a job to **wait** for another job to finish:

```
With dependencies:

JOB: lint  ──────▶ ✅ Pass
                     │
                     ▼ (Test waits for Lint)
                JOB: test  ──────▶ Run
```

## 4.3 Gitea Actions Syntax for Dependencies

In Gitea Actions (like GitHub Actions), you use `needs` to make a job wait for another:

```yaml
name: EX03-MultiJob

on:
  push:
    branches:
      - 20230000000 # ⚠️ Your student ID branch!

jobs:
  # Job 1: Lint (runs first, no dependencies)
  lint:
    runs-on: ubuntu-latest
    steps:
      - name: Checkout code
        uses: actions/checkout@v4

      - name: Set up Python
        uses: actions/setup-python@v5
        with:
          python-version: "3.9"

      - name: Install and run flake8
        run: |
          cd EX03
          pip install flake8
          flake8 src/

  # Job 2: Test (waits for lint to pass)
  test:
    runs-on: ubuntu-latest
    needs: lint # ← This makes Test wait for Lint!
    steps:
      - name: Checkout code
        uses: actions/checkout@v4

      - name: Set up Python
        uses: actions/setup-python@v5
        with:
          python-version: "3.9"

      - name: Install and run tests
        run: |
          cd EX03
          pip install -r requirements.txt
          python -m pytest tests/ -v
```

**Key point:** `needs: lint` means "wait for the job named `lint` to finish successfully before starting".

## 4.4 What Happens When Lint Fails?

```
If Lint fails:

JOB: lint  ──────▶ ❌ FAIL
                     │
                     ▼
                JOB: test  ──────▶ SKIPPED ⭕

Test never runs because Lint failed!
```

This is exactly what we want: no point running tests if the code has style errors.

---

# Part 5: Introduction to Linting

## 5.1 What is Linting?

**Linting** = Automatic code analysis to find:

- Syntax errors
- Style violations
- Potential bugs
- Unused imports

```
Your code  →  Linter  →  List of problems (or nothing if clean)
```

## 5.2 What is PEP 8?

**PEP 8** is Python's official style guide. It defines rules like:

- Use 4 spaces for indentation (not tabs)
- Maximum line length of 79 characters
- 2 blank lines between functions
- Spaces around operators (`x = 1`, not `x=1`)

Following PEP 8 makes code consistent and readable.

## 5.3 Why Lint in CI?

| Without linting                  | With linting                 |
| -------------------------------- | ---------------------------- |
| "Works on my machine"            | Same rules for everyone      |
| Inconsistent style               | Consistent style             |
| Code review wastes time on style | Code review focuses on logic |

## 5.4 Popular Python Linters

| Tool       | What it does                        |
| ---------- | ----------------------------------- |
| **flake8** | Checks style (PEP 8) + basic errors |
| **black**  | Auto-formats code                   |
| **pylint** | Deep analysis (slower)              |

**We use flake8** because it's fast, simple, and industry standard.

---

# Part 6: flake8 Basics

## 6.1 What flake8 Checks

```python
# ERROR E302: Expected 2 blank lines, found 1
def foo():
    pass
def bar():    # ← Missing blank line!
    pass

# ERROR E501: Line too long (> 79 characters)
x = some_very_long_function_name(argument1, argument2, argument3, argument4)

# ERROR F401: Module imported but unused
import os     # ← Never used!

# ERROR E111: Indentation is not a multiple of 4
def example():
  return True  # ← 2 spaces instead of 4!
```

## 6.2 flake8 Error Codes

| Code | Category                                      |
| ---- | --------------------------------------------- |
| E... | Style errors (PEP 8)                          |
| W... | Style warnings                                |
| F... | Real errors (undefined names, unused imports) |

## 6.3 Running flake8 Locally

**Always test locally before pushing!**

```bash
# Install flake8
pip install flake8

# Check all Python files in src/
flake8 src/

# Check with specific line length
flake8 --max-line-length=100 src/

# Ignore specific errors
flake8 --ignore=E501 src/
```

## 6.4 flake8 Exit Codes

| Exit Code | Meaning      | Workflow Result |
| --------- | ------------ | --------------- |
| `0`       | No errors    | ✅ Job passes   |
| `1`       | Errors found | ❌ Job fails    |

---

# Part 7: Configuring flake8

## 7.1 Why Configure?

The default rules can be too strict:

- Line length 79 is very short for modern screens
- Some rules conflict with other tools (like black)

## 7.2 Configuration File

Create a `.flake8` file in your project folder (e.g., `EX03/.flake8`):

```ini
[flake8]
max-line-length = 100
exclude =
    __pycache__,
    .git,
    venv
ignore =
    E203,
    W503
```

## 7.3 Configuration Explained

| Setting                 | Meaning                                          |
| ----------------------- | ------------------------------------------------ |
| `max-line-length = 100` | Allow lines up to 100 characters (default is 79) |
| `exclude`               | Don't check these folders                        |
| `ignore`                | Ignore these error codes                         |

**Why ignore E203 and W503?**

- `E203`: Whitespace before `:` - conflicts with black formatter
- `W503`: Line break before binary operator - outdated rule, PEP 8 now prefers this style

These are commonly ignored in modern Python projects.

---

# Part 8: Complete Multi-Job Workflow Example

## 8.1 Workflow Structure

```yaml
name: EX03-MultiJob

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
          cd EX03
          flake8 src/

  # Job 2: Test (depends on Lint)
  test:
    runs-on: ubuntu-latest
    needs: lint # ← Key syntax!
    steps:
      - name: Checkout code
        uses: actions/checkout@v4

      - name: Set up Python
        uses: actions/setup-python@v5
        with:
          python-version: "3.9"

      - name: Install dependencies
        run: |
          cd EX03
          pip install -r requirements.txt

      - name: Run tests
        run: |
          cd EX03
          python -m pytest tests/ -v
```

## 8.2 Execution Flow

```
Push to your branch
     ↓
JOB: lint
├── Checkout code
├── Set up Python
├── pip install flake8
├── flake8 src/
│
├── If flake8 finds errors → Exit code 1 → ❌ FAIL
│   └── Job test is SKIPPED
│
└── If flake8 passes → Exit code 0 → ✅ PASS
    └── Continue to Job test
         ↓
    JOB: test
    ├── Checkout code
    ├── Set up Python
    ├── pip install -r requirements.txt
    ├── python -m pytest
    │
    ├── If tests fail → ❌ FAIL
    └── If tests pass → ✅ SUCCESS
```

## 8.3 Alternative: Using working-directory

To avoid repeating `cd EX03`, you can use `defaults`:

```yaml
jobs:
  lint:
    runs-on: ubuntu-latest
    defaults:
      run:
        working-directory: EX03
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-python@v5
        with:
          python-version: "3.9"
      - run: pip install flake8
      - run: flake8 src/

  test:
    runs-on: ubuntu-latest
    needs: lint
    defaults:
      run:
        working-directory: EX03
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-python@v5
        with:
          python-version: "3.9"
      - run: pip install -r requirements.txt
      - run: python -m pytest tests/ -v
```

---

# Part 9: Common Mistakes

## 9.1 Forgetting `needs`

```yaml
# ❌ BAD: No dependency
jobs:
  lint:
    ...
  test:    # Might run before lint finishes!
    ...

# ✅ GOOD: With dependency
jobs:
  lint:
    ...
  test:
    needs: lint    # Waits for lint
    ...
```

## 9.2 Wrong Job Name in `needs`

```yaml
# ❌ BAD: Wrong name
jobs:
  lint-job:    # Name is "lint-job"
    ...
  test:
    needs: lint     # But needs says "lint" - doesn't match!
    ...

# ✅ GOOD: Matching names
jobs:
  lint:
    ...
  test:
    needs: lint     # Matches exactly
    ...
```

## 9.3 flake8 Too Strict

If flake8 fails on every small issue, developers get frustrated.

**Solution:** Configure `.flake8` to be reasonable:

- `max-line-length = 100` (not 79)
- Ignore minor warnings if needed

## 9.4 Forgetting `actions/checkout@v4`

Each job runs in a fresh environment. You must checkout the code in **every job**:

```yaml
# ❌ BAD: Only checkout in first job
jobs:
  lint:
    steps:
      - uses: actions/checkout@v4
      - run: flake8 src/
  test:
    needs: lint
    steps:
      - run: pytest tests/  # Error: no code!

# ✅ GOOD: Checkout in every job
jobs:
  lint:
    steps:
      - uses: actions/checkout@v4
      - run: flake8 src/
  test:
    needs: lint
    steps:
      - uses: actions/checkout@v4    # Checkout again!
      - run: pytest tests/
```

---

# Part 10: Summary

## Multi-Job Workflow

```
Job 1 (lint)
     │
     ↓ needs
Job 2 (test)
     │
     ↓ needs
Job 3 (build)
```

## Fail Fast

| Check      | Speed       | Run Order |
| ---------- | ----------- | --------- |
| Lint       | ~5 seconds  | First     |
| Unit Tests | ~30 seconds | Second    |
| Build      | ~2 minutes  | Third     |

## Key Syntax

```yaml
jobs:
  first_job:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      ...

  second_job:
    runs-on: ubuntu-latest
    needs: first_job    # ← Key syntax!
    steps:
      - uses: actions/checkout@v4
      ...
```

## flake8

| Command       | Result                         |
| ------------- | ------------------------------ |
| `flake8 src/` | Check all Python files in src/ |
| Exit code 0   | No errors ✅                   |
| Exit code 1   | Errors found ❌                |

---

## 🎯 Key Differences: Gitee Go vs Gitea Actions

| Feature        | Gitee Go                | Gitea Actions                   |
| -------------- | ----------------------- | ------------------------------- |
| Folder         | `.workflow/`            | `.gitea/workflows/`             |
| Trigger syntax | `triggers:`             | `on:`                           |
| Jobs           | `stages:` → `stage:`    | `jobs:` → `job-name:`           |
| Dependencies   | `dependsOn: stage_name` | `needs: job_name`               |
| Steps          | `step: build@python`    | `uses: actions/setup-python@v5` |
| Commands       | `commands:`             | `run:`                          |
| Auto clone     | Yes (with build@python) | No (need actions/checkout)      |

---

## ⚠️ Remember: Use YOUR Student ID Branch!

All workflow examples use `20230000000` as placeholder. Replace with YOUR student ID:

```yaml
on:
  push:
    branches:
      - YOUR_STUDENT_ID # e.g., 20230000000
```

---

## 📚 Documentation

- Gitea Actions Quick Start: https://docs.gitea.com/usage/actions/quickstart
- flake8 Documentation: https://flake8.pycqa.org/
- PEP 8 Style Guide: https://pep8.org/

---

**Next:** Complete Exercise 3 to build a multi-job workflow with linting!
