# AI Task Manager

A Spring Boot (Java 21) task management web application with JWT authentication, task/subtask CRUD, category organization, filtering, task statistics, and AI-assisted task suggestions. Built as a Vistula University Team Project (Academic Year 2026–2027).

## Live Deployment

The application is deployed on Railway:

* **Live URL:** https://app-production-1d01f23b.up.railway.app
* **Health / Info endpoint:** https://app-production-1d01f23b.up.railway.app/api/info

## Screenshots

### Registration / Login

<img src="docs/screenshots/01-login-or-register.png" alt="Registration / Login" width="650" />

### Task Board & Statistics

<img src="docs/screenshots/02-tasks-board.png" alt="Task Board" width="650" />

### Subtasks & Filters

<img src="docs/screenshots/03-subtasks-and-filters.png" alt="Subtasks and Filters" width="650" />

## Tech Stack

* **Backend:** Java 21, Spring Boot 3.5.0 (MVC, Spring Security, Spring Data JPA)
* **Authentication:** Stateless JWT (`Authorization: Bearer <token>`)
* **Database:** H2 (local development & tests), PostgreSQL (production on Railway), Flyway migrations
* **Testing:** JUnit 5, Spring Boot Test, MockMvc

## Local Setup & Running

### Prerequisites

* Java 21 (JDK 21)
* Git

### Run the application locally

```bash
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

The app runs at `http://localhost:8080`.

### Run automated tests

```bash
./mvnw test
```

On Windows PowerShell:

```powershell
.\mvnw.cmd test
```

*(If `JAVA_HOME` is not set in PowerShell, point it to your JDK 21 installation root folder before running Maven, or run the `com.vistula.aitasks` test suite directly from IntelliJ IDEA.)*

## Documentation

* [Architecture Overview](docs/ARCHITECTURE.md)
* [REST API Reference](docs/API.md)


## Team Contributions

| Team Member | Student ID | Contributions |
| :--- | :---: | :--- |
| `vistula-team-project-73799` | 73799 | Core project skeleton & Railway deployment; **[PR #1](https://github.com/vistula-team-project-73799/ai-task-manager/pull/1):** AI suggestions (`POST /api/ai/suggest`, Claude tool use, `SuggestionValidator`, rule-based fallback, feedback logging), SQL statistics (`GET /api/stats` with `JdbcTemplate`), Flyway database migration, web UI and 39 unit/API tests. |
| `vistula-team-project-72011` | 72011 | **[PR #2](https://github.com/vistula-team-project-73799/ai-task-manager/pull/2):** Case-insensitive category lookup and applied-suggestion status banner with edit detection & Detach. **[PR #3](https://github.com/vistula-team-project-73799/ai-task-manager/pull/3):** Architecture and API documentation, updated README and 4 edge-case API tests. **Final docs:** Live Railway URL, UI screenshots and updated project documentation. |


## License

Academic team project for Vistula University.