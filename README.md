# Self-Hosted Gitea Deployment

**Student:** ELVIS  
**Student ID:** 2023905417  
**Academic Program:** CHU 2025-2026  
**Laboratory:** 12 - Containerized Service Deployment  
**Submission Date:** $(date +%Y-%m-%d)

## Project Introduction

This implementation delivers a complete self-managed Git service using Gitea with PostgreSQL backend. The solution emphasizes production-ready deployment practices, security considerations, and operational reliability.

## Technical Architecture

- **Application Layer**: Gitea Git management platform
- **Data Layer**: PostgreSQL database engine
- **Orchestration**: Docker Compose service management
- **Storage**: Persistent volume management
- **Networking**: Isolated container communication

## System Requirements

- Docker Engine 20.10+
- Docker Compose 2.0+
- 2GB available memory
- Git client software

## Deployment Procedure

### Environment Preparation

```bash
# Initialize configuration
cp .env.example .env

# Customize environment variables
nano .env