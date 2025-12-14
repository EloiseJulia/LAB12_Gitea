# 🎬 Movie Rating API — Production Ready

- 2023905420 Viclant 吴彦澜
- A fully containerized, CI/CD-enabled Spring Boot application for  managing movies and user ratings.  
- Built for **System Administration & DevOps Final Exam**.


## ✅ Features

- 🎞️ RESTful API for movies and ratings
- 🔐 JWT-based authentication (login/register)
- 🧪 Full JUnit test coverage (unit + integration)
- 🐳 Dockerized with PostgreSQL database
- 🚀 Automated CI/CD pipeline with Gitea Actions
- 📚 Swagger/OpenAPI documentation
- 🎁 Bonus: Vue.js frontend (also containerized)


## 📦 Tech Stack

- | Layer        | Technology                        |
- |--------------|-----------------------------------|
- | Backend      | Spring Boot 3.2.3, Java 17        |
- | Security     | Spring Security + JWT             |
- | Database     | PostgreSQL (prod), H2 (test)      |
- | Migration    | Flyway                            |
- | Docs         | OpenAPI 3 (Swagger)               |
- | Frontend     | Vue 3 + Vite + Axios              |
- | Container    | Docker + Docker Compose           |
- | CI/CD        | Gitea Actions (self-hosted runner)|


## How download code
- git clone https://gitee.com/professor_baptiste/system_administration-2025.git
- git checkout 2023905420


## 🧪 How to Run Tests Locally
- cd movie-api
- mvn test


## 🐳 How to Run with Docker Compose
- cd movie-api
- cp .env.example .env
- mvn clean package
- docker compose down
- docker compose up --build


## 🔐 Sample Users (inserted by Flyway)
- Username	Password
- admin	    admin
- user	    user


## 🌐 API Endpoints
- Method	Endpoint	                Description	          Auth
- POST	    /api/auth/register	        Register new user	  ❌
- POST	    /api/auth/login	            Login (returns JWT)	  ❌
- GET	    /api/movies	List            all movies	          ✅
- GET	    /api/movies/{id}	        Movie details	      ✅
- GET	    /api/movies/{id}/average	Average rating	      ✅
- POST	    /api/ratings	            Add rating	          ✅
- GET	    /api/ratings/movie/{id}	    Ratings for movie	  ✅
- GET	    /health	                    Health check	      ❌


## 🧑‍💻 Frontend Usage
- Open http://localhost
- Register or login
- Click movie title → view details & ratings
- Add your own rating (1-5 stars + comment)


## 📁 Repository Structure
- lab12_-gitea/
- ├── movie-api/                    ← Exam project
- │   ├── src/
- │   │   ├── main/
- │   │   └── test/
- │   ├── Dockerfile
- │   ├── docker-compose.yml
- │   ├── .env.example
- │   ├── pom.xml
- │   └── README.md
- ├── movie-frontend/               ← Vue.js bonus
- │   ├── src/
- │   ├── Dockerfile
- │   ├── nginx.conf
- │   └── package.json
- ├── .gitea/
- │   └── workflows/
- │       └── 2023905420.yaml      ← CI/CD pipeline
- └── (Lab 12 infrastructure files)

- Uses H2 in-memory database
- Tests are isolated, no manual setup required
- JaCoCo report generated in target/site/jacoco/
- Backend: http://localhost:8080
- Frontend: http://localhost
- Swagger UI: http://localhost:8080/swagger-ui.html
- H2 Console (dev only): http://localhost:8080/h2-console


## 🚀 CI/CD Pipeline

- File: .gitea/workflows/2023905420.yaml
- Stages:
- Build – mvn compile
- Test – mvn test
- Package – mvn package + docker build
- Pipeline triggers on every push to branch 2023905420.
- Runs on self-hosted Act Runner (Lab 12).

- Run on windows, you should:
- 1. cd you folder which have act_runner.exe <example: cd C:\act_runner>
- 2. register your runner: .\act_runner.exe register --no-interactive --instance http://localhost:3000 --token <paste GITEA_RUNNER_TOKEN here> --labels self-hosted
- 3. .\act_runner.exe daemon
- than your runner work on gitea well, you can push files to test


## 🔧 Environment Variables
- See .env.example for template.
- Never commit .env file.


## 🧩 Assumptions & Decisions
- PostgreSQL used in production for ACID compliance
- H2 reserved for fast unit tests
- Flyway handles schema migration automatically
- Frontend and backend are decoupled and can be deployed independently
- All secrets externalized via .env for security


## 📚 Swagger/OpenAPI

- Once running, open:
- http://localhost:8080/swagger-ui.html


## 🎓 Author

- Student ID: 2023905420
- Branch: 2023905420
- Submitted for System Administration & DevOps Final Exam


## 🏁 Final Checklist

- Task	                    Status
- Unit & Integration Tests	✅
- Docker Compose	            ✅
- CI/CD Pipeline	            ✅
- JWT Authentication	        ✅
- Vue Frontend (Bonus)	    ✅
- Swagger Docs	            ✅
- Flyway Migration	        ✅
- JaCoCo Coverage	            ✅
- .env + .gitignore	        ✅
- README	                    ✅