# AI Task Manager

Team Project IT semester project — students **73799** and **72011** (Vistula University, 2026–2027).

> **Note:** The `main` branch currently holds the core backend skeleton (JWT auth, tasks, subtasks, categories, ownership checks, and automated tests). Additional features on open pull requests (AI suggestions, statistics, and Railway deployment) will be merged and documented here.

## Documentation

* [System Architecture](docs/ARCHITECTURE.md)
* REST API reference & examples: `docs/API.md` *(to be added next)*
* Screenshots: `docs/screenshots/` *(placeholder for local and deployed UI captures)*

## Tech Stack

* **Backend:** Java 21, Spring Boot, Spring Security (JWT), Spring Data JPA, Flyway
* **Database:** H2 (in-memory for local dev/tests), PostgreSQL (production profile)
* **Frontend:** Static HTML/CSS/JavaScript (`src/main/resources/static/`)
* **Testing:** JUnit 5, Spring Boot Test

## Run Locally

```bash
# Start the application (http://localhost:8080, in-memory H2)
sh ./mvnw spring-boot:run

# Run automated tests
sh ./mvnw test
```

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
.\mvnw.cmd test
```

## Public Deployment

* **Live URL:** *Pending deployment (managed in partner's Railway environment).*

## Team Contributions

| Team Member | Student ID | Areas / Pull Requests |
| --- | --- | --- |
| `vistula-team-project-73799` | 73799 | Project skeleton (`main`), pending PR for AI suggestions, stats query, Flyway migration, and Railway deployment |
| `vistula-team-project-72011` | 72011 | Documentation (`README.md`, `docs/`), core skeleton tests, pending PR for case-insensitive category lookup and applied-suggestion edit state banner |