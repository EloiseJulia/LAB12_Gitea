# Architecture Plan - Gitea Deployment

**Student:** [Your Name]  
**Student ID:** [Your ID]

## 1. Services Needed

**PostgreSQL Database:**

- Docker image: [Which image and version?]
- Service name: [What will you call it?]
- Why this image? [Your reasoning]

**Gitea Application:**

- Docker image: [Which image and version?]
- Service name: [What will you call it?]
- Why this image? [Your reasoning]

## 2. Environment Variables

**PostgreSQL requires:**

- [List each variable and what it does]
- [Example: POSTGRES_USER - database username]

**Gitea requires:**

- [List each variable and what it does]
- [How do you ensure passwords match?]

**Critical question:** What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD?

## 3. Volumes

**PostgreSQL volume:**

- Volume name: [Your choice]
- Container path: [Where does PostgreSQL store data?]
- What is stored here? [Explain]

**Gitea volume:**

- Volume name: [Your choice]
- Container path: [Where does Gitea store data?]
- What is stored here? [Explain]

**Question:** What happens to data if we don't use volumes?

## 4. Networking

**How Gitea reaches PostgreSQL:**

- Database hostname in Gitea config: [What will it be?]
- Why not use "localhost"? [Explain]
- Why not use IP address? [Explain]

**Network name:** [Your choice]

## 5. Startup Order

**Which service starts first?** [Explain why]

**How to ensure database is ready before Gitea starts?**

- [What mechanism will you use?]
- [What command checks if PostgreSQL is ready?]

**What happens if Gitea starts before PostgreSQL is ready?** [Explain]

## 6. Port Mappings

**Gitea Web UI:**

- Container port: [?]
- Host port: [?]

**Gitea SSH:**

- Container port: [?]
- Host port: [?]
- Why can't we use port 22 on host? [Explain]

**PostgreSQL:**

- Container port: [?]
- Host port: [Should it be exposed? Why/why not?]

---

**This plan shows you understand the architecture before writing code!**
