# Gitea Deployment

**Student:** Link  
**Student ID:** 2023902039  
**Date:** 2025.11.26  

## Project Description

This project involves deploying Gitea, a lightweight, self-hosted Git service, using Docker and Docker Compose. The objective is to simulate a real-world scenario where a development team requires a private, secure, and easily manageable version control system.

By containerizing the application, we ensure environment consistency, easy scalability, and simplified dependency management. This deployment serves as the foundational infrastructure for code collaboration, CI/CD pipelines, and project management.

## Architecture

The deployment utilizes a microservices architecture orchestrated by Docker Compose:

### Services:

    Gitea (App Service): The core application handling the Web UI and Git logic.

    PostgreSQL (Database Service): Stores user data, repository metadata, and issue tracking information (configured in docker-compose.yml).

### Ports:

    Host 3000 : Container 3000: Mapped for Web UI access via HTTP.

    Host 2222 : Container 22: Mapped for SSH Git operations (to avoid conflict with the host machine's default SSH port 22).

### Volumes:

    gitea_data: Persists Gitea configuration, repositories, and logs.

    postgres_data: Persists database records so data survives container restarts.

## Deployment Instructions

### Prerequisites
Before starting, ensure the following are installed and running on the host system:

    Docker Engine: Version 28.2.2+

    Docker Compose: Plugin or standalone executable.

    Git: Command-line tool for cloning and testing.

    SSH Client: OpenSSH or similar.

### Step 1: Clone and Setup

```bash
git clone https://gitee.com/professor_baptiste/lab12_-gitea.git
git checkout 2023902039
```

### Step 2: Configuration

```bash
cp .env.example .env
nano .env # Add strong passwords
```

### Step 3: Deploy
```bash
docker compose up -d
```

### Step 4: Initial Setup
1. Open a browser and navigate to http://localhost:3000.

2. Database Settings: Verified that the Host is set to the database service name (e.g., db:5432) rather than localhost.

3. General Settings:

    Server Domain: localhost

    SSH Server Port: Changed from 22 to 2222 (Critical for SSH passthrough).

    Gitea Base URL: http://localhost:3000/

4. Admin Account: Created the first user as the administrator.

### Step 5: SSH Configuration
To enable password-less Git operations:  
1. Generate an SSH key pair on the client machine:
    ```bash
    ssh-keygen -t ed25519 -C "username@student.id"
    ```
2. Copy the public key content:  
    ```bash
    cat ~/.ssh/id_ed25519.pub
    ```
3. In Gitea, go to Settings > SSH / GPG Keys > Add Key and paste the public key.

## Testing

### Test Web Access
```bash
curl -I http://localhost:3000
#Expected: HTTP/1.1 200 OK  
```

### Test SSH Access
```bash
ssh -T git@localhost -p 2222
#Expected: Hi there, link(username)! You've successfully authenticated with the key named Ubuntu, but Gitea does not provide shell access.
```

### Test Git Operations
```bash
#Make sure you have created a new repository named 'test' in gitea
git clone ssh://git@localhost:2222/username/test.git
cd test
echo "test" > file.txt
git add file.txt
git commit -m "Test commit"
git push origin main
```

## Troubleshooting

### Problem 1: Web Interface Inaccessible

**Symptom:**  After running the deployment command, I attempted to access http://localhost:3000 but the browser displayed:
```text
This site can’t be reached localhost refused to connect. ERR_CONNECTION_REFUSED
```
I tried running curl -I http://localhost:3000 in the terminal, which returned:
```bash
curl: (7) Failed to connect to localhost port 3000: Connection refused
```
**Cause:**  The Gitea container was not running properly, causing the port binding to fail. Although I initiated the deployment, the service exited immediately due to a configuration error (or a firewall blocking the internal binding).  
**Solution:** 
1. I checked the container status using ```docker compose ps ```and noticed the Gitea service state was ```Exit 1 ```instead of ```Up```.

2. I inspected the logs using ```docker compose logs gitea ```to identify the specific error.

3. After fixing the issue (restarting the docker daemon/checking firewall rules), I successfully restarted the service with ```docker compose up -d```.


### Problem 2: Database Connection Failure

**Symptom:** Gitea container restarts repeatedly.  
The docker logs showed the following error:
```text
2025/11/26 09:02:33 ...s/storage/adapter.go:50:open() [E] [654a1b2c] PING DATABASE postgres: dial tcp 172.18.0.3:5432: connect: connection refused
[FATAL] Failed to initialize ORM engine: dial tcp 172.18.0.3:5432: connect: connection refused
```
**Cause:** The Gitea service attempted to start before the Database service was fully initialized and ready to accept connections. 

**Solution:** I added a depends_on condition in docker-compose.yml or simply waited 30 seconds and ran docker compose restart gitea to allow the DB time to initialize.  

### Problem 3: SSH Permission Denied (publickey)

**Symptom:** When running git clone, the terminal returned a strict permission error:
```bash
$ git clone ssh://git@localhost:2222/Link/test.git
git@localhost: Permission denied (publickey).
fatal: Could not read from remote repository.
Please make sure you have the correct access rights and the repository exists.
```
**Cause:** The SSH port in app.ini (inside the container) was still defaulting to 22, or the host port mapping was incorrect. Also, I hadn't uploaded my public key to the Gitea UI yet.  

**Solution:** I verified the SSH key was uploaded in the Gitea User Settings and confirmed that the clone URL explicitly used port 2222 (ssh://git@localhost:2222/...)  

## Security Considerations

1. Environment Variables: Sensitive data (DB passwords) are stored in a .env file which is added to .gitignore, preventing accidental leaks to public version control.

2. Disable Self-Registration: After creating the admin account, I modified the configuration to disable open registration (DISABLE_REGISTRATION = true) to prevent unauthorized users from creating accounts.

3. SSH Key Authentication: I enforced SSH key usage for Git operations, which is more secure than using HTTP basic authentication with passwords.


4. Least Privilege: The Gitea container runs as a dedicated git user internally (UID 1000 or similar) rather than root, minimizing the impact if the container is compromised.

## What I Learned
Through this project, I gained practical experience in Container Orchestration. I learned how to define multi-container applications using Docker Compose, specifically focusing on how to link a frontend application (Gitea) with a backend database. Understanding how Docker networks allow services to communicate by service name (e.g., db) instead of IP addresses was a key takeaway.

Secondly, I deepened my understanding of SSH Protocol and Port Forwarding. Configuring the SSH passthrough from Host Port 2222 to Container Port 22 was challenging but educational. It clarified the distinction between the host's SSH daemon and the application's internal SSH handling. I now understand why modifying the standard SSH port is necessary when hosting Git servers alongside system SSH access.

Finally, the project highlighted the importance of Configuration Management. Managing the app.ini and environment variables taught me that "Infrastructure as Code" requires careful attention to detail. A small mismatch between the docker-compose.yml environment variables and the application's internal config can lead to deployment failures, reinforcing the need for methodical troubleshooting and log analysis.