# Gitea Deployment with Docker Compose

**Student:** ELVIS  
**Student ID:** 2023905417  
**Course:** CHU 2025-2026 | DevOps & System Administration  
**Lab:** 12 - Multi-Container Application Deployment  
**Date:** $(date +%Y-%m-%d)

## Project Overview

This project implements a complete self-hosted Git server using Gitea with PostgreSQL database backend. The solution demonstrates container orchestration, service dependencies, and production-ready deployment practices.

## System Architecture

- **Gitea Application**: Git repository management with web interface
- **PostgreSQL Database**: Data persistence and metadata storage  
- **Docker Compose**: Multi-container orchestration and service management
- **Persistent Volumes**: Data preservation across container lifecycles

## Prerequisites

- Docker Engine 20.10 or newer
- Docker Compose 2.0 or newer
- Minimum 2GB available memory
- Git client for repository operations

## Quick Start Deployment

### Step 1: Environment Configuration

```bash
# Create environment configuration
cp .env.example .env

# Customize with secure values
nano .env