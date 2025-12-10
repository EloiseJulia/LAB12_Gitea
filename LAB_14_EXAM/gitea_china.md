# Gitea Actions Guide

**For System Administration Students**  
_Solving network issues and building CI/CD pipelines_1

---

## 🚨 The Problem: GitHub Dependencies Don't Work

When you try to use standard GitHub Actions syntax like this:

```yaml
- name: Checkout code
  uses: actions/checkout@v4
```

**It fails.** The runner tries to download the action from GitHub, but the connection times out or is blocked.

**Error example:**

```
Error: unable to download action from https://github.com/actions/checkout
```

---

## ✅ The Solution: Use Gitea-Native Commands

Instead of relying on external GitHub actions, we clone directly from our Gitea server.

### Before (GitHub-dependent — doesn't work)

```yaml
steps:
  - name: Checkout code
    uses: actions/checkout@v4
```

### After (Gitea-native — works)

```yaml
steps:
  - name: Checkout code
    run: |
      git clone --depth 1 --branch ${{ gitea.ref_name }} \
        ${{ gitea.server_url }}/${{ gitea.repository }}.git .
```

**Why this works:**

- `--depth 1` = shallow clone (faster, less bandwidth)
- All URLs point to your local Gitea server
- No external network requests needed

---

## 📚 Gitea Context Variables Reference

Replace all `github.*` variables with `gitea.*` equivalents:

| Variable           | Description           | Example                 |
| ------------------ | --------------------- | ----------------------- |
| `gitea.server_url` | Your Gitea server URL | `http://10.0.0.1:3000`  |
| `gitea.repository` | Full repository path  | `student/movie-api`     |
| `gitea.ref_name`   | Branch or tag name    | `2023000000`            |
| `gitea.sha`        | Full commit SHA       | `4800da7a1b2c3d...`     |
| `gitea.ref`        | Full ref path         | `refs/heads/2023000000` |
| `gitea.event_name` | Trigger event type    | `push`                  |

### Usage Examples

**Docker image tagging with commit SHA:**

```yaml
- name: Build Docker image
  run: docker build -t movie-api:${{ gitea.sha }} .
```

**Conditional execution based on branch:**

```yaml
- name: Deploy
  if: gitea.ref == 'refs/heads/main'
  run: ./deploy.sh
```

---

## 🎬 Complete Workflow Example: Movie API

Create this file at `.gitea/workflows/<your-student-id>.yaml`

```yaml
name: Movie API CI/CD

on:
  push:
    branches: ["*"]

jobs:
  build:
    name: Build
    runs-on: self-hosted
    steps:
      - name: Checkout code
        run: |
          git clone --depth 1 --branch ${{ gitea.ref_name }} \
            ${{ gitea.server_url }}/${{ gitea.repository }}.git .

      - name: Build with Maven
        run: mvn compile -DskipTests

  test:
    name: Test
    runs-on: self-hosted
    needs: build
    steps:
      - name: Checkout code
        run: |
          git clone --depth 1 --branch ${{ gitea.ref_name }} \
            ${{ gitea.server_url }}/${{ gitea.repository }}.git .

      - name: Run tests
        run: mvn test

  package:
    name: Package
    runs-on: self-hosted
    needs: test
    steps:
      - name: Checkout code
        run: |
          git clone --depth 1 --branch ${{ gitea.ref_name }} \
            ${{ gitea.server_url }}/${{ gitea.repository }}.git .

      - name: Build JAR
        run: mvn package -DskipTests

      - name: Build Docker image
        run: |
          docker build -t movie-api:latest .
          docker build -t movie-api:${{ gitea.sha }} .
          echo "Docker image built successfully"
```

---

## 🔐 Configuring Secrets in Gitea

If you need to store sensitive data (like Docker Hub credentials):

1. Go to your repository in Gitea
2. Click **Settings** → **Actions** → **Secrets**
3. Click **Add Secret**
4. Enter the name (e.g., `DOCKER_USERNAME`) and value
5. Use in workflow: `${{ secrets.DOCKER_USERNAME }}`

**Example with Docker Hub push:**

```yaml
- name: Login to Docker Hub
  run: echo "${{ secrets.DOCKER_PASSWORD }}" | docker login -u "${{ secrets.DOCKER_USERNAME }}" --password-stdin

- name: Push image
  run: docker push ${{ secrets.DOCKER_USERNAME }}/movie-api:${{ gitea.sha }}
```

---

## ⚠️ Common Mistakes

### ❌ Wrong: Using GitHub actions

```yaml
uses: actions/checkout@v4      # Tries to reach GitHub
uses: actions/setup-java@v3    # Tries to reach GitHub
```

### ✅ Right: Use shell commands

```yaml
run: git clone ...             # Uses local Gitea
run: mvn compile               # Uses local tools
run: docker build              # Uses local Docker
```

### ❌ Wrong: Using github context

```yaml
${{ github.sha }}              # Wrong context
${{ github.repository }}       # Wrong context
```

### ✅ Right: Using gitea context

```yaml
${{ gitea.sha }}               # Correct
${{ gitea.repository }}        # Correct
```

---

## 🔧 Troubleshooting

**Pipeline doesn't trigger?**

- Check the workflow file is in `.gitea/workflows/`
- Check the `on:` section matches your branch name
- Verify the file extension is `.yaml` or `.yml`

**Clone fails?**

- Verify `gitea.server_url` is accessible from the runner
- Check if the branch name in `gitea.ref_name` exists

**Maven not found?**

- The runner must have Maven installed
- Try adding: `which mvn` to debug

**Docker build fails?**

- Ensure Docker is running on the runner
- Check your `Dockerfile` exists in the repository root

---

## 📋 Quick Reference Card

```yaml
# Minimal working workflow
name: CI

on:
  push:
    branches: ["*"]

jobs:
  build-and-test:
    runs-on: self-hosted
    steps:
      - name: Checkout
        run: |
          git clone --depth 1 --branch ${{ gitea.ref_name }} \
            ${{ gitea.server_url }}/${{ gitea.repository }}.git .

      - name: Build
        run: mvn compile

      - name: Test
        run: mvn test

      - name: Package Docker
        run: docker build -t myapp:${{ gitea.sha }} .
```

---

## 📖 Further Reading

- Gitea Actions Documentation: https://docs.gitea.com/usage/actions
- Gitea vs GitHub Actions differences: https://docs.gitea.com/usage/actions/comparison

---

_Thanks to 张沈宁, who created the first version of this document._
