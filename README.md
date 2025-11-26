# Gitea Deployment — Exercise 2

Student: ChenZihan
Student ID: 2023900905

Date: 2025-11-26

Overview
--------
This repository deploys a self-hosted Git service (Gitea) backed by PostgreSQL using Docker Compose. The setup exposes:

- Web UI: http://localhost:3000
- Git over SSH: ssh://git@localhost:2222/<user>/<repo>.git

Files you must include at repository root (for automated tests):

- `docker-compose.yml`
- `.env.example`
- `PLAN.md`

Quick start (grader)
--------------------
Copy the template, set secure passwords (do NOT commit `.env`), then start the stack:

```bash

# Gitea Deployment — Exercise 2

Student: ChenZihan
Student ID: 2023900905

Date: 2025-11-26

Overview
--------
This repository deploys a self-hosted Git service (Gitea) backed by PostgreSQL using Docker Compose. The setup exposes:

- Web UI: http://localhost:3000
- Git over SSH: ssh://git@localhost:2222/<user>/<repo>.git

Files you must include at repository root (for automated tests):

- `docker-compose.yml`
- `.env.example`
- `PLAN.md`

Quick start (grader)
--------------------
Copy the template, set secure passwords (do NOT commit `.env`), then start the stack:

```bash
cp .env.example .env
# edit .env to set secure passwords
docker compose up -d
```

Automated checks (recommended grader commands)
--------------------------------------------
Run these checks; they match the automated script used for grading.

1) Web UI (HTTP):

```bash
curl -sS -o /dev/null -w "%{http_code}\n" http://localhost:3000
# expected: 200 or 302
```

2) SSH port (Git over SSH):

```bash
nc -z -w5 localhost 2222 && echo "SSH OK" || echo "SSH FAIL"
```

3) Database readiness (optional):

```bash
docker compose exec db pg_isready -U "$POSTGRES_USER" -d "$POSTGRES_DB"
# expected: accept / OK
```

How to test manually (student)
------------------------------
1. Visit http://localhost:3000 and complete initial setup (create admin user).
2. Add your SSH public key in Settings → SSH / GPG Keys.
3. Test SSH authentication:

```bash
ssh -T git@localhost -p 2222
```

4. Create a repository in the web UI and push a commit via SSH:

```bash
git clone ssh://git@localhost:2222/<your_user>/<repo>.git
cd <repo>
echo "# Demo" > README.md
git add README.md
git commit -m "Initial commit"
git push origin main
```

Persistence check
-----------------
After creating a repository and pushing commits, run:

```bash
docker compose down
docker compose up -d
# The repository and data should remain intact
```

Troubleshooting (real issues encountered & fixes)
------------------------------------------------
These are real problems you may encounter; include at least three when you submit.

1) Docker cannot pull images (network/proxy issue)

Cause: Host cannot reach Docker Hub or a proxy is misconfigured.
Fix: Either preload images with `scripts/export_images.sh` on an Internet-enabled machine and use `scripts/import_images.sh` on the grader host, or configure a reachable registry mirror in `/etc/docker/daemon.json` and restart Docker.

2) Gitea fails to connect to PostgreSQL during setup

Cause: Mismatched passwords or Gitea started before the DB was ready.
Fix: Ensure `POSTGRES_PASSWORD` in `.env` matches the Gitea DB password variables (GITEA__database__USER/PASSWD). Use a healthcheck on the DB (pg_isready) and `depends_on: condition: service_healthy` for Gitea.

3) SSH port collision with host SSHD

Cause: Host port 22 is occupied by system SSH; mapping container 22 → host 22 will conflict.
Fix: Map container port 22 to a non-privileged host port (2222). Use `ssh -p 2222` when testing from host.

4) Timezone mismatch in commits

Cause: Container and host timezones differ, causing confusing commit timestamps.
Fix: Bind-mount `/etc/timezone` and `/etc/localtime` read-only into the container so timestamps match the host.

Quick debugging commands
------------------------
Use these when a service misbehaves:

```bash
docker compose ps
docker compose logs gitea --tail=100
docker compose logs db --tail=100
docker compose exec gitea ping -c1 db
docker compose exec db pg_isready -U "$POSTGRES_USER" -d "$POSTGRES_DB"
```

Security notes
--------------
- Do NOT commit `.env`; include `.env.example` only.
- Run Gitea as non-root (USER_UID/USER_GID set to 1000 in compose).
- Do not expose PostgreSQL to the public network; keep it on the internal Docker network.
- Use SSH keys (no password-based Git pushes).

Offline / grader notes
----------------------
If the grader environment cannot access Docker Hub, the recommended flow is to export images on an Internet-connected machine and import them on the grader host. Scripts are provided:

- `scripts/export_images.sh` — pulls images and saves tar files.
- `scripts/import_images.sh` — loads tar files into Docker on the grader host.

Example:

```bash
# on a machine with Internet
./scripts/export_images.sh /tmp/gitea_images
scp /tmp/gitea_images/*.tar grader@testing-host:/tmp/gitea_images/

# on grader host
./scripts/import_images.sh /tmp/gitea_images
docker compose up -d
```

Submission checklist
--------------------
- Files at repo root: `docker-compose.yml`, `.env.example`, `README.md`, `PLAN.md`, `.gitignore`.
- README includes deployment steps, tests, troubleshooting and reflection.

How to submit (example commands)
--------------------------------
Replace `<your-branch>` with your student branch (use your student ID):

```bash
git checkout -b 2023900905
git add docker-compose.yml .env.example .gitignore README.md PLAN.md
git commit -m "Exercise 2 submission - ChenZihan 2023900905"
git push -u origin 2023900905
```

Reflection (short)
------------------
In this exercise I learned practical orchestration details: using healthchecks prevents race conditions, mapping ports avoids host conflicts, and keeping configuration in `.env` improves security. I also practiced debugging network and permission issues which are common in real deployments.

End of README.

License
-------
MIT License (replace if your course requires a different license).

References
----------
- https://docs.gitea.io/en-us/install-with-docker/
- https://hub.docker.com/_/postgres
- https://docs.docker.com/compose/
- https://ssh.com/academy/ssh
