# Project Credentials

This file contains the default credentials for the services used in this project.

**Warning:** Do not commit a file like this with real production credentials to a public repository. This is for local development and educational purposes only.

---

## 1. PostgreSQL Database

These credentials are set in the `.env` file and are used by Docker Compose to initialize the PostgreSQL database container. The Spring Boot application also uses these credentials to connect to the database.

-   **Username:** `user`
-   **Password:** `password`
-   **Database Name:** `moviedb`

---

## 2. Application Test User

This user is created automatically when the Spring Boot application starts. You can use these credentials to log in to the frontend application or to get a JWT token from the `/api/auth/signin` endpoint.

-   **Username:** `user`
-   **Password:** `password`

---
