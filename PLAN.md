# Architecture Plan
**Student ID:** 2023905329
## Services
- **DB:** postgres:15-alpine
- **App:** gitea/gitea:latest
## Networking
- Network: gitea-net
- Gitea connects to DB via hostname 'db'
## Ports
- Web: 3000:3000
- SSH: 2222:22
