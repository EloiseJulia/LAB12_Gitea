# Gitea Deployment Architecture Plan

**Student:** ELVIS  
**Student ID:** 2023905417  
**Course:** CHU 2025-2026 | DevOps Lab 12

## 1. Service Components

**Database Service:**
- Container Image: `postgres:15-alpine`
- Service Identifier: `database`
- Selection Basis: Minimal footprint, security-focused, compatible with Gitea requirements

**Application Service:**
- Container Image: `gitea/gitea:1.21`
- Service Identifier: `gitea-server`
- Selection Basis: Stable version, official support, comprehensive feature set

## 2. Configuration Variables

**Database Environment:**
- `POSTGRES_USER`: Database account name
- `POSTGRES_PASSWORD`: Database access key
- `POSTGRES_DB`: Primary data storage name

**Application Environment:**
- `GITEA__database__DB_TYPE`: Database technology selection
- `GITEA__database__HOST`: Database network location
- `GITEA__database__NAME`: Application data container
- `GITEA__database__USER`: Database authentication identity
- `GITEA__database__PASSWD`: Database access credential
- `GITEA__server__ROOT_URL`: Web service endpoint
- `GITEA__server__SSH_PORT`: Secure shell access point
- `USER_UID`: Process security identifier
- `USER_GID`: Group security identifier

**Credential Management:**
- Unified configuration through environment file
- Cross-service consistency verification
- Security validation during deployment

## 3. Storage Strategy

**Database Persistence:**
- Volume Name: `postgres-storage-2023905417`
- Mount Path: `/var/lib/postgresql/data`
- Content: Structured data, user information, system metadata

**Application Persistence:**
- Volume Name: `gitea-storage-2023905417`
- Mount Path: `/data`
- Content: Code repositories, configuration files, user content

**Storage Importance:**
- Data preservation across container cycles
- Service state maintenance
- Disaster recovery capability

## 4. Network Design

**Service Communication:**
- Internal DNS: `database` (service discovery)
- Network Isolation: Custom bridge network
- Security: Limited external exposure

**Network Configuration:**
- Network Name: `gitea-net-2023905417`

## 5. Service Orchestration

**Startup Sequence:**
- Primary: Database service
- Secondary: Application service
- Rationale: Dependency chain requirements

**Health Verification:**
- Database readiness: Connection testing
- Application dependency: Conditional startup
- Monitoring: Continuous health checks

**Failure Handling:**
- Automatic retry mechanisms
- Graceful degradation
- Recovery procedures

## 6. Port Configuration

**Web Access:**
- Container: `3000`
- Host: `3000`

**Secure Shell:**
- Container: `22`
- Host: `2222`
- Rationale: Conflict avoidance with system services

**Database Access:**
- Container: `5432`
- Host: Internal only
- Security: Minimal exposure principle