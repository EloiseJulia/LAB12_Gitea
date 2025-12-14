# Final Exam: Movie Rating API — Production Ready

**Course:** System Administration & DevOps  
**Duration:** 1 week  
**Deadline:** Sunday 14 december  
**Repository:** https://gitee.com/professor_baptiste/lab12_-gitea

---

## 📦 Delivery Method

You will continue working on the **same repository** from Lab 12:

```
https://gitee.com/professor_baptiste/lab12_-gitea
```

Push your exam work on **your student ID branch** (e.g., `2023000000`).

Your branch must contain:

1. Your Movie API source code with JUnit tests
2. A `docker-compose.yml` to run your API + database
3. A Gitea Actions workflow file (`.gitea/workflows/`)

**How to develop and test:**

```
┌─────────────────────────────────────────────────────────────┐
│  Your Gitea server (from Lab 12 Exercise 2)                 │
│                                                             │
│  ┌──────────────┐       ┌────────────────────────────────┐  │
│  │ Your code    │ push  │  Gitea + Act Runner            │  │
│  │ (local)      │──────▶│  (your Lab 12 infrastructure)  │  │
│  └──────────────┘       └────────────────────────────────┘  │
│                                    │                        │
│                                    ▼                        │
│                         Pipeline runs automatically         │
│                            Tests pass ✓                     │
│                            Docker image builds ✓            │
└─────────────────────────────────────────────────────────────┘
```

**When your pipeline works**, push to Gitee on your branch for grading.

---

## 💼 Why This Matters

This exam simulates what you will do in your first job as a developer.

**Tech companies could expect you to:**

- Write tests for your code (not just "it works on my machine")
- Deploy applications using containers (Docker is industry standard)
- Use CI/CD pipelines (manual deployment is dead)

**These skills are language-agnostic.** Today you use Java + Maven. Tomorrow it could be Python + pip, Node.js + npm, or Go. The workflow remains the same:

```
Write Code → Write Tests → Containerize → Automate Pipeline
```

Recruiters don't just ask "do you know Java?" — they ask "can you deploy your code to production?" After this exam, you can answer **yes**.

---

## 🎯 Objective

Transform your **Movie Rating API from Lab 9** into a **production-ready application** with:

- Automated testing (JUnit)
- Containerized deployment (Docker Compose)
- Continuous Integration pipeline (Gitea Actions)

You will demonstrate that your code is **tested, containerized, and automatically validated** on every push.

---

## 📋 Starting Point

**Prerequisites:**

- Your Gitea server from **Lab 12 Exercise 2** (with Act Runner configured)
- Your **Movie Rating API** from Lab 9 (J09)

Your API should already have:

- Movie and Rating entities
- REST endpoints (GET/POST)
- Service layer with business logic
- Exception handling

⚠️ **If you did not complete Lab 12 Exercise 2**, you must set up your Gitea server first.

⚠️ **If you did not complete J09**, you must rebuild the Movie API first. No base project will be provided.

---

## 🔧 Requirements

### Part 1: Unit & Integration Tests (25%)

Add **JUnit 5** tests to your project.

**Minimum test coverage:**

| Component         | What to test                         |
| ----------------- | ------------------------------------ |
| `MovieService`    | At least 3 unit tests                |
| `RatingService`   | At least 3 unit tests                |
| `MovieController` | At least 2 integration tests         |
| Exception cases   | At least 2 tests for error scenarios |

**Technical requirements:**

- Use H2 in-memory database for tests
- Use `@SpringBootTest` for integration tests
- Use mocking (`@MockBean`) for unit tests where appropriate
- Tests must be independent (no order dependency)
- All tests must pass with `mvn test`

**Grading criteria:**

- Test quality matters more than quantity
- Tests must be meaningful (not `assertTrue(true)`)
- Test names must clearly describe what is being tested
- Edge cases and error scenarios must be covered

---

### Part 2: Docker Compose (35%)

Containerize your application with a **real database**.

**Required containers:**

| Container | Image                | Purpose             |
| --------- | -------------------- | ------------------- |
| `app`     | Your Spring Boot app | Java application    |
| `db`      | PostgreSQL or MySQL  | Production database |

**Technical requirements:**

- `Dockerfile` for the Java application
- Multi-stage build is **recommended** (cleaner, smaller image) but not mandatory
- `docker-compose.yml` with both services
- Application must connect to the database container
- Database data must persist via Docker volume
- Health checks are appreciated but not mandatory

⚠️ **H2 vs PostgreSQL warning:** Your tests run on H2 (in-memory), but production uses PostgreSQL. Some SQL syntax differs between databases. Test your application manually with `docker compose up` to catch issues that unit tests won't find.

**Environment configuration:**

- Use environment variables for database connection
- Separate `application-prod.properties` for production profile
- **No hardcoded credentials in code**

**Secrets management (required):**

You must use `.env` files properly:

```
movie-api/
├── .env              ← Your real secrets (NEVER commit)
├── .env.example      ← Template with placeholder values (commit this)
├── .gitignore        ← Must include .env
└── docker-compose.yml
```

Example `.env.example`:

```env
# Database configuration
DB_HOST=db
DB_PORT=5432
DB_NAME=moviedb
DB_USER=your_username_here
DB_PASSWORD=your_password_here
```

Example `.gitignore`:

```gitignore
.env
*.log
target/
```

**Deliverable:**

```bash
# From the movie-api/ folder:
cd movie-api
docker compose up --build

# API accessible at http://localhost:8080
```

---

### Part 3: CI/CD Pipeline (30%)

Set up a Gitea Actions pipeline that runs on every push.

**Pipeline stages:**

```
┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│    Build    │───▶│    Test     │───▶│   Package   │
│  (compile)  │    │ (mvn test)  │    │(docker build)│
└─────────────┘    └─────────────┘    └─────────────┘
```

> **Note:** The Package stage validates that your Docker image builds successfully. Pushing to a registry is not required for this exam.

**Technical requirements:**

- Workflow file must be in `.gitea/workflows/<your-student-id>.yaml` (e.g., `.gitea/workflows/2023000000.yaml`)
- Pipeline must trigger on push to your branch
- Your workflow must handle the `movie-api/` subdirectory correctly
- Build stage: compile the project
- Test stage: run all JUnit tests
- Package stage: build Docker image
- Pipeline must fail if tests fail

**Grading criteria:**

- Pipeline runs successfully
- Clear stage separation
- Proper error handling (pipeline stops on failure)

---

### Part 4: Code Quality (10%)

**Clean Code standards apply:**

- Meaningful names (classes, methods, variables)
- No commented-out code
- Consistent formatting
- README.md with clear instructions

**README.md must include:**

1. How to run tests locally (`mvn test`)
2. How to start the application with Docker (`docker compose up --build`)
3. Brief description of your CI/CD pipeline stages
4. Any assumptions or decisions you made

---

## 🎁 Bonus

You can earn extra points by implementing optional features:

| Bonus                | Description                                                                                                                                                                           |
| -------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| JWT Authentication   | Secure your API endpoints with JWT tokens. Implement login/register endpoints and protect movie/rating operations.                                                                    |
| Frontend Application | Build a simple frontend using **Vue.js** or **React** to interact with your API. Must be containerized (separate container in docker-compose). Display movies, add ratings, basic UI. |
| Test Coverage Report | Generate JaCoCo report in pipeline                                                                                                                                                    |
| Database Migration   | Use Flyway or Liquibase                                                                                                                                                               |
| API Documentation    | Swagger/OpenAPI integration                                                                                                                                                           |

**Bonus requirements:**

- **JWT:** Must include login endpoint, token generation, and at least one protected route
- **Frontend:**
  - Must run in its own Docker container
  - Must connect to your API container
  - Code quality matters: separate files for components, services, styles
  - Include setup instructions in your README
  - UI doesn't need to be beautiful, but must be functional and organized
  - **You don't need to fully understand every line of code** (frontend frameworks have a learning curve), **but the code must be clean and organized.** No 500-line single file. No copy-paste spaghetti. If you use AI or tutorials to help you, take time to organize the result properly.

**Note:** Bonus features are evaluated on implementation quality, not just presence. A well-structured simple frontend earns more points than a messy complex one.

---

## 📁 Expected Repository Structure

Your branch in `lab12_-gitea` should contain:

```
lab12_-gitea/
├── movie-api/                       ← Your exam project folder
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/movies/...
│   │   │   └── resources/
│   │   │       ├── application.properties      ← Dev config (H2)
│   │   │       └── application-prod.properties ← Prod config (uses env vars)
│   │   └── test/
│   │       └── java/com/movies/
│   │           ├── service/
│   │           │   ├── MovieServiceTest.java
│   │           │   └── RatingServiceTest.java
│   │           └── controller/
│   │               └── MovieControllerTest.java
│   ├── Dockerfile
│   ├── docker-compose.yml       ← App + PostgreSQL
│   ├── .env.example             ← Template (committed)
│   ├── .gitignore               ← Must exclude .env
│   ├── pom.xml
│   └── README.md
├── .gitea/
│   └── workflows/
│       └── 2023000000.yaml      ← CI/CD pipeline (use YOUR student ID)
│
└── (your Lab 12 files remain here: docker-compose.yml, PLAN.md, etc.)
```

⚠️ **Important:** Your Lab 12 files (Gitea server) stay at the root. Your exam work goes in `movie-api/`.

---

## 📊 Grading Summary

| Component      | Weight | Key Criteria                                             |
| -------------- | ------ | -------------------------------------------------------- |
| Docker Compose | 35%    | App + DB working, proper configuration, volumes          |
| CI/CD Pipeline | 30%    | Pipeline triggers on push, all stages pass               |
| JUnit Tests    | 25%    | Meaningful tests, proper assertions, error cases covered |
| Code Quality   | 10%    | Clean code, README documentation                         |

**Focus:** This is a **System Administration** exam. Your ability to deploy and automate is the priority.

### Detailed Breakdown

**Docker Compose (35%)**

- `docker compose up --build` works: 15%
- App connects to database correctly: 10%
- Volume persistence configured: 5%
- Environment variables used (no hardcoded secrets): 5%

**CI/CD Pipeline (30%)**

- Pipeline triggers when code is pushed: 10%
- All 3 stages present and working: 10%
- Pipeline fails when tests fail: 5%
- Clean stage separation: 5%

**JUnit Tests (25%)**

- Minimum required tests present: 10%
- Tests are meaningful (real assertions): 10%
- Clear test naming: 5%

**Code Quality (10%)**

- README.md complete: 5%
- Clean code principles: 3%
- `.env.example` + `.gitignore` correct: 2%

**Git History (evaluated across all components)**

Your commit history on Gitee will be reviewed. Professional commits are expected:

- **Clear commit messages:** Describe what was done, not "fix" or "update"
  - ✅ `Add JUnit tests for MovieService`
  - ✅ `Configure PostgreSQL connection in docker-compose`
  - ✅ `Fix rating validation to reject negative values`
  - ❌ `fix`
  - ❌ `update`
  - ❌ `asdfgh`
  - ❌ `it works`
- **Atomic commits:** One logical change per commit
- **Regular commits:** Show your progression, not one giant commit at the end
- **No secrets committed:** If you accidentally commit `.env`, your git history shows it forever

Poor commit hygiene will negatively impact your grade. This is how professional teams work.

---

## ⚠️ Important Rules

1. **Branch naming** — Work on a branch named with your student ID (e.g., `2023000000`)
2. **Individual work** — No code sharing between students
3. **Commit regularly** — Your Git history will be reviewed and graded
4. **Professional commits** — Clear messages, atomic changes (see grading criteria)
5. **Ask questions** — Use the class forum or email
6. **No last-minute pushes** — Pipeline must be green before deadline

### Git Workflow

```bash
# If you haven't cloned yet:
git clone https://gitee.com/professor_baptiste/lab12_-gitea.git
cd lab12_-gitea

# Switch to your branch (should already exist from Lab 12)
git checkout 2023000000  # ← Use YOUR student ID

# If your branch doesn't exist:
git checkout -b 2023000000

# Work, commit, push
git add .
git commit -m "Add JUnit tests for MovieService"
git push origin 2023000000
```

---

## 🚀 Getting Started

> **Why this order?** JUnit tests are needed for the CI/CD pipeline (test stage). Docker knowledge helps debug pipeline issues. Start with tests, even though deployment is worth more points.

### Step 1: JUnit Tests

1. Add JUnit 5 dependency to `pom.xml`
2. Write service unit tests first
3. Add controller integration tests
4. Verify all tests pass locally with `mvn test`

### Step 2: Docker

1. Create `Dockerfile` for your Spring Boot app
2. Create `docker-compose.yml` with App + PostgreSQL
3. Configure environment variables for database connection
4. Test locally with `docker compose up --build`
5. Verify API works at http://localhost:8080

### Step 3: CI/CD

1. Create `.gitea/workflows/2023000000.yaml` (use YOUR student ID as filename)
2. Define stages: Build → Test → Package
3. Push to your Gitea server (Lab 12) to test the pipeline
4. Fix any issues until pipeline passes
5. When working, push everything to Gitee for submission

### Step 4: Polish

1. Update README.md
2. Clean up code
3. Final testing
4. Submit before deadline

---

## 💡 Tips

**For Docker:**

- Test your Dockerfile alone before docker-compose
- Use `docker logs <container>` to debug issues

**For JUnit:**

- Start with the simplest test case
- Remember: arrange → act → assert

**For CI/CD:**

- Test your pipeline on your Gitea server from Lab 12
- Start with a minimal workflow, then add stages
- Check pipeline logs when it fails

---

**Good luck! 🍿**

_Remember: A well-tested, containerized application with automated pipelines is what professionals build every day. This exam prepares you for real-world DevOps._
