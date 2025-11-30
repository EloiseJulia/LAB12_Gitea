# LAB12_Gitea

Lab 12 demonstrates how to bootstrap a lightweight, self-hosted Git service with Gitea. You will bring up the stack with Docker Compose, harden the instance, create repositories, and practice pushing code over HTTP/SSH.

## Architecture

| Component | Image | Purpose |
| --- | --- | --- |
| `lab12-gitea` | `gitea/gitea:1.21.11-rootless` | Hosts the web UI + SSH Git remotes, persists under `docker/gitea` |
| `lab12-gitea-db` | `postgres:15-alpine` | Stores metadata for accounts, repos, pull requests; data lives in `docker/postgres` |
| `lab12-gitea-net` | Compose default network | Private network that connects the containers |

User-tunable settings live in `.env` and are injected directly into the containers, letting you adjust exposed ports, the canonical Root URL, registration policy, etc.

## Prerequisites

- Docker Desktop ≥ 4.x (any Docker Engine with Compose v2 works)
- `docker compose` CLI
- Optional: GNU `make` to reuse prepared commands

## Quick Start

1. Clone the repo and switch into the root folder.
2. Copy the sample config: `cp .env.example .env`, then tweak ports, `GITEA_ROOT_URL`, and admin info.
3. Launch the stack: `make up` or `docker compose up -d`.
4. Visit `http://localhost:3000` (default root URL) and finish the install wizard.
5. Create an administrator: `make admin` provisions the account defined in `.env` (existing users are ignored).
6. Wire an existing project: `git remote add gitea ssh://git@localhost:3022/<user>/<repo>.git` and push.

## Usage Notes

- **Suggested lab tasks**
  - Disable open registration after the first login (`.env` ships with registration disabled by default).
  - Create an organization (e.g., `lab12-demo`) plus at least one repository and push via SSH.
  - Configure a webhook under repository settings and point it to your own HTTP endpoint or a public catcher such as [Webhook.site](https://webhook.site).
- **Frequently used commands**

| Command | Description |
| --- | --- |
| `make up` | Start/upgrade all containers in the background |
| `make down` | Stop containers while keeping volumes intact |
| `make restart` | Apply config changes by restarting the stack |
| `make logs` | Tail the Gitea container logs |
| `make status` | Show container status + published ports |
| `make admin` | Create (or reuse) the administrator defined in `.env` |
| `make clean` | Stop containers and wipe `docker/` volumes (irreversible) |

- **Layout overview**

```
.
├── docker-compose.yml    # Compose spec for Gitea + PostgreSQL
├── .env.example          # Copy to .env to override defaults
├── docker/
│   ├── gitea/.gitkeep    # Persistent storage for the app
│   └── postgres/.gitkeep # Database volume
└── Makefile              # Helper targets for daily workflow
```

- **Troubleshooting**
  - Ports missing in `make status`: ensure 3000/3022 are free or remap them inside `.env` and run `make restart`.
  - `make admin` says "user already exists": the admin has been created earlier—safe to ignore.
  - Database boot fails immediately: review the password in `.env` and avoid unescaped special characters.

## Contributing

1. Fork the repo and create a feature branch (e.g., `feat/docs`).
2. Extend the Compose stack or improve the tutorial as needed.
3. Open a Pull Request describing how you validated the change locally.

## Stretch Goals

- Swap PostgreSQL for MySQL or SQLite to compare operational tradeoffs.
- Attach an external object store (MinIO, S3, etc.) for Git LFS.
- Experiment with the Gitea Actions runner to add basic CI checks on push.

> 中文指南请查看 `README.md`。
