# Lab 13 - Exercise 3: Multi-Job Workflow with Linting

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

1. ✅ Create a multi-job workflow (lint → test)
2. ✅ Configure flake8 for code quality checks
3. ✅ Implement dependencies between jobs using `needs`
4. ✅ Experience a lint failure and fix it
5. ✅ Understand the "fail fast" principle in practice

---

## 📚 Required Reading

Before starting, make sure you have read:

- **Lab 13 Session 3 Course** (multi-job workflows and linting)
- flake8 Documentation: https://flake8.pycqa.org/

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
│       └── ex03-multijob.yaml    ← NEW
├── EX01/
├── EX02/
└── EX03/                         ← Your code here
```

### 3. Always Checkout in Each Job

Unlike Gitee Go, Gitea Actions does **NOT** automatically clone your code. You must add `actions/checkout@v4` in **every job**:

```yaml
jobs:
  lint:
    steps:
      - uses: actions/checkout@v4   # Required!
      ...
  test:
    needs: lint
    steps:
      - uses: actions/checkout@v4   # Required again!
      ...
```

---

## Part 1: Create the Project

### Prerequisites

You must have completed Exercises 1 and 2.

```bash
cd LAB_13
git checkout YOUR_STUDENT_ID      # Make sure you're on your branch
mkdir -p EX03/src EX03/tests
touch EX03/src/__init__.py EX03/tests/__init__.py
```

### Task 1.1: Project Structure

Create this structure:

```
LAB_13/
├── .gitea/
│   └── workflows/
│       ├── ex01-hello.yaml
│       ├── ex02-python.yaml
│       └── ex03-multijob.yaml    # NEW: Multi-job workflow
├── EX01/
├── EX02/
└── EX03/
    ├── src/
    │   ├── __init__.py
    │   └── validator.py          # Your code
    ├── tests/
    │   ├── __init__.py
    │   └── test_validator.py     # Tests
    ├── requirements.txt
    ├── .flake8                   # Linter configuration
    ├── answers.md
    └── README.md
```

### Task 1.2: Create the Validator Module

Create `EX03/src/validator.py`:

```python
"""Input validation functions."""


def is_valid_email(email):
    """Check if email contains @ and has text before and after."""
    if not email:
        return False
    if '@' not in email:
        return False
    parts = email.split('@')
    if len(parts) != 2:
        return False
    return len(parts[0]) > 0 and len(parts[1]) > 0


def is_valid_age(age):
    """Check if age is a positive integer between 0 and 150."""
    if not isinstance(age, int):
        return False
    return 0 <= age <= 150


def is_valid_username(username):
    """Check if username is 3-20 characters, alphanumeric."""
    if not username:
        return False
    if not username.isalnum():
        return False
    return 3 <= len(username) <= 20
```

**Note:** This code is already **lint-clean** (follows PEP 8 style).

### Task 1.3: Create the Tests

Create `EX03/tests/test_validator.py`:

```python
"""Tests for validator module."""

import sys
sys.path.insert(0, '.')

from src.validator import is_valid_email, is_valid_age, is_valid_username


def test_valid_email():
    assert is_valid_email("user@example.com") is True
    assert is_valid_email("test@test.org") is True


def test_invalid_email():
    assert is_valid_email("") is False
    assert is_valid_email("noatsign") is False
    assert is_valid_email("@nodomain") is False
    assert is_valid_email("noname@") is False


def test_valid_age():
    assert is_valid_age(25) is True
    assert is_valid_age(0) is True
    assert is_valid_age(150) is True


def test_invalid_age():
    assert is_valid_age(-1) is False
    assert is_valid_age(151) is False
    assert is_valid_age("25") is False


def test_valid_username():
    assert is_valid_username("john123") is True
    assert is_valid_username("ABC") is True


def test_invalid_username():
    assert is_valid_username("") is False
    assert is_valid_username("ab") is False  # Too short
    assert is_valid_username("a" * 21) is False  # Too long
    assert is_valid_username("user@name") is False  # Special char
```

### Task 1.4: Create requirements.txt

Create `EX03/requirements.txt`:

```
pytest==7.4.0
flake8==6.1.0
```

**Question 1:** Why do we need both pytest AND flake8 in requirements.txt?

### Task 1.5: Create README.md

Create `EX03/README.md` with the following content:

```
# Exercise 3: Multi-Job Workflow

A validation module with lint and test jobs.

## How to run locally

    cd EX03

    # Install dependencies
    pip install -r requirements.txt

    # Run linter
    flake8 src/ tests/

    # Run tests
    python -m pytest tests/ -v

## Author

[Your name] - [Your student ID]
```

---

## Part 2: Configure flake8

### Task 2.1: Create .flake8 Configuration

Create `EX03/.flake8`:

```ini
[flake8]
max-line-length = 100
exclude =
    __pycache__,
    .git,
    venv
ignore =
    E203,
    W503,
    E402
```

**Why ignore E402?** This error appears when imports are not at the top of the file. We need `sys.path.insert(0, '.')` before our imports, which triggers this error. It's safe to ignore in test files.

**Question 2:** What does `max-line-length = 100` do? Why not use the default (79)?

### Task 2.2: Test flake8 Locally

**Always test locally before pushing!**

```bash
cd EX03

# Install flake8
pip install flake8

# Run flake8
flake8 src/ tests/
```

**Question 3:** Does your code pass flake8? What output do you see when there are no errors? (Hint: no output = success!)

---

## Part 3: Create the Multi-Job Workflow

### Task 3.1: Understand `needs`

From the course, you learned that `needs` makes a job wait for another:

```yaml
jobs:
  first_job:
    runs-on: ubuntu-latest
    ...

  second_job:
    runs-on: ubuntu-latest
    needs: first_job    # ← Waits for first_job!
    ...
```

### Task 3.2: Create the Workflow

Create `.gitea/workflows/ex03-multijob.yaml` at the repository root.

**Fill in the blanks:**

```yaml
name: EX03-MultiJob

on:
  push:
    branches:
      - _____________ # ⚠️ Your student ID here!

jobs:
  # Job 1: Lint (runs first)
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
          flake8 src/ tests/

  # Job 2: Test (depends on lint)
  test:
    runs-on: ubuntu-latest
    needs: _____ # ⚠️ Fill this blank!
    steps:
      - name: Checkout code
        uses: _____________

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

**Question 4:** What value did you put for `needs`? Why?

**Question 5:** Why does Job 1 (lint) NOT have a `needs` field?

**Question 6:** Why do we need `actions/checkout@v4` in BOTH jobs?

---

## Part 4: Push and Observe

### Task 4.1: Commit and Push

```bash
cd LAB_13
git add .gitea/workflows/ex03-multijob.yaml EX03/
git commit -m "EX03: Add multi-job workflow with lint and test"
git push
```

### Task 4.2: Watch the Workflow

1. Go to your repository on Gitea
2. Click on **Actions** tab
3. Click on your `EX03-MultiJob` workflow execution

**Question 7:** Look at the workflow execution:

- Did Job lint run first?
- Did Job test wait for lint to finish?
- How long did each job take?

---

## Part 5: Experience a Lint Failure

### Task 5.1: Break the Linting

Modify `EX03/src/validator.py` to introduce lint errors:

```python
"""Input validation functions."""

import os    # ← ERROR F401: Unused import!

def is_valid_email(email):
    """Check if email contains @ and has text before and after."""
    if not email:
        return False
    if '@' not in email:
        return False
    parts = email.split('@')
    if len(parts) != 2:
        return False
    return len(parts[0]) > 0 and len(parts[1]) > 0
def is_valid_age(age):    # ← ERROR E302: Missing blank lines!
    """Check if age is a positive integer between 0 and 150."""
    if not isinstance(age, int):
        return False
    return 0 <= age <= 150


def is_valid_username(username):
    """Check if username is 3-20 characters, alphanumeric."""
    if not username:
        return False
    if not username.isalnum():
        return False
    return 3 <= len(username) <= 20
```

**We added two errors:**

1. `import os` - unused import (F401)
2. Missing blank lines before `is_valid_age` (E302)

### Task 5.2: Test Locally First

```bash
cd EX03
flake8 src/
```

**Question 8:** What errors does flake8 report? Write the exact error codes and messages.

### Task 5.3: Push and Observe

```bash
git add EX03/src/validator.py
git commit -m "EX03: Introduce lint errors"
git push
```

### Task 5.4: Analyze the Failure

Go to Actions and look at the execution.

**Question 9:** Answer these questions:

- Did the lint job fail? (Yes/No)
- Did the test job run? (Yes/No)
- What status does the test job show? (Failed/Skipped/Success)

**Question 10:** This is the "fail fast" principle in action. Explain why this saves time.

### Task 5.5: Fix and Verify

Fix the lint errors by restoring the original clean code:

```python
"""Input validation functions."""


def is_valid_email(email):
    """Check if email contains @ and has text before and after."""
    if not email:
        return False
    if '@' not in email:
        return False
    parts = email.split('@')
    if len(parts) != 2:
        return False
    return len(parts[0]) > 0 and len(parts[1]) > 0


def is_valid_age(age):
    """Check if age is a positive integer between 0 and 150."""
    if not isinstance(age, int):
        return False
    return 0 <= age <= 150


def is_valid_username(username):
    """Check if username is 3-20 characters, alphanumeric."""
    if not username:
        return False
    if not username.isalnum():
        return False
    return 3 <= len(username) <= 20
```

```bash
git add EX03/src/validator.py
git commit -m "EX03: Fix lint errors"
git push
```

**Question 11:** After fixing, do both jobs pass?

---

## Part 6: Verify Dependency Behavior

### Task 6.1: Break a Test (Not Lint)

Now let's verify that when lint passes but test fails, both jobs run.

Modify `EX03/tests/test_validator.py` to add a failing test:

```python
def test_intentional_failure():
    """This test will fail on purpose."""
    assert 1 == 2, "Intentional failure for testing"
```

Add this at the end of the file.

### Task 6.2: Push and Observe

```bash
git add EX03/tests/test_validator.py
git commit -m "EX03: Add failing test"
git push
```

**Question 12:** Look at the workflow:

- Did Job lint pass? (Yes/No)
- Did Job test run? (Yes/No)
- Did Job test fail? (Yes/No)

This proves that `needs` works: test waited for lint, and since lint passed, test ran (and then failed).

### Task 6.3: Fix and Complete

Remove the failing test and push the final working version.

```bash
git add EX03/tests/test_validator.py
git commit -m "EX03: Remove failing test, final version"
git push
```

---

## 📝 Deliverables

Your repository should have this structure:

```
LAB_13/
├── .gitea/
│   └── workflows/
│       ├── ex01-hello.yaml
│       ├── ex02-python.yaml
│       └── ex03-multijob.yaml
├── EX01/
├── EX02/
└── EX03/
    ├── src/
    │   ├── __init__.py
    │   └── validator.py         # Lint-clean code
    ├── tests/
    │   ├── __init__.py
    │   └── test_validator.py    # All tests pass
    ├── requirements.txt
    ├── .flake8
    ├── answers.md
    └── README.md
```

### Create EX03/answers.md

```markdown
# Lab 13 Exercise 3 - Answers

**Student Name:** [Your name]
**Student ID:** [Your ID]
**Date:** [Date]

## Question 1: Why pytest AND flake8?

[Your answer]

## Question 2: max-line-length = 100

[Your answer]

## Question 3: flake8 local test

[Your answer - what output when no errors?]

## Question 4: needs value

[Your answer]

## Question 5: Why no needs for Job 1?

[Your answer]

## Question 6: Why checkout in both jobs?

[Your answer]

## Question 7: Workflow execution observation

[Your answer - which job ran first? timing?]

## Question 8: flake8 error messages

[Your answer - exact error codes]

## Question 9: Lint failure analysis

- Lint job failed: [Yes/No]
- Test job ran: [Yes/No]
- Test job status: [Failed/Skipped/Success]

## Question 10: Fail fast explanation

[Your answer - why does this save time?]

## Question 11: After fixing lint

[Your answer]

## Question 12: Test failure with lint passing

- Lint passed: [Yes/No]
- Test ran: [Yes/No]
- Test failed: [Yes/No]

## Reflection

What did you learn about multi-job workflows? Why is "fail fast" important?
```

---

## 🔧 Troubleshooting

### flake8 errors you might see

| Error Code | Meaning                                | Fix                                |
| ---------- | -------------------------------------- | ---------------------------------- |
| E302       | Expected 2 blank lines before function | Add blank lines                    |
| E402       | Module import not at top of file       | Add to `.flake8` ignore list       |
| E501       | Line too long                          | Break line or use `.flake8` config |
| F401       | Module imported but unused             | Remove the import                  |
| W292       | No newline at end of file              | Add empty line at end              |

### Test job runs even when lint fails?

Check your `needs`:

- Did you write `needs: lint`?
- Does it match the job name `lint:` exactly?

### Workflow stuck in "Waiting" or "Pending"?

- Check that **act_runner** is running on your server (from Lab 12)
- Verify the runner is registered: go to **Site Administration → Actions → Runners**
- Check that your runner has the `ubuntu-latest` label
- Restart the runner if needed: `./act_runner daemon --config config.yaml`

### Module not found error

Make sure:

- `sys.path.insert(0, '.')` is at the top of test file
- `__init__.py` files exist in `src/` and `tests/`

### Code not found in test job?

Each job runs in a **fresh environment**. You must add `actions/checkout@v4` in **every job**, not just the first one!

---

## ⚠️ Common Mistakes

| Mistake                    | Solution                                   |
| -------------------------- | ------------------------------------------ |
| Using `.workflow/` (Gitee) | Use `.gitea/workflows/`                    |
| Using `master` branch      | Use YOUR student ID                        |
| Using `dependsOn:`         | Use `needs:` for Gitea Actions             |
| Using `commands:`          | Use `run:`                                 |
| Forgetting `needs: lint`   | Add it to the test job                     |
| Wrong `needs` name         | Must match job name exactly                |
| Forgetting `cd EX03`       | Add as first command in run                |
| Missing `.flake8` file     | Create it in EX03/ folder                  |
| Checkout only in first job | Add `actions/checkout@v4` in **every job** |
| Runner not running         | Start act_runner: `./act_runner daemon`    |

---

## 📚 Reference

- Lab 13 Session 3 Course
- flake8 error codes: https://flake8.pycqa.org/en/latest/user/error-codes.html
- PEP 8 Style Guide: https://pep8.org/
- Gitea Actions: https://docs.gitea.com/usage/actions/quickstart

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
| Version        | `version: "1.0"`        | Not required                    |

---

**Good luck! Remember: fail fast = faster feedback = happier developer!**
