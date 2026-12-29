# Architecture Overview

## 1. High-Level Overview

**AI Task Manager** is a monolithic full-stack web application built with **Java 21** and **Spring Boot 3.5.0**. It serves both a RESTful JSON API and a lightweight static web UI (`index.html`, `style.css`, `app.js`) from a single deployable artifact.

```text
Browser / Client (Static Web UI or curl)
        │
        ▼  HTTPS / JSON + Bearer JWT
Spring Security Filter Chain (Stateless JWT)
        │
        ▼
REST Controllers (Auth, Category, Info, Task, AI Suggest, Stats)
        │
        ▼
Service Layer (Business Logic, Ownership Checks, SuggestionService)
   ├──► Claude API (Tool-use JSON schema) + SuggestionValidator
   └──► Rule-Based Keyword Fallback (when AI unavailable/invalid)
        │
        ▼
Persistence Layer (Spring Data JPA + JdbcTemplate SQL)
        │
        ▼
Flyway Migrations ──► H2 (Local/Tests) | PostgreSQL (Railway Production)
```

---

## 2. Package & Layer Responsibilities

| Layer | Responsibility |
| :--- | :--- |
| **Controllers** (`controller/`) | Handle HTTP routing, request validation, and JSON responses (`AuthController`, `CategoryController`, `InfoController`, `TaskController`, plus AI suggestion and statistics endpoints). |
| **Security** | Stateless JWT authentication filter, password hashing, and route protection rules (public `/api/info`, `/api/auth/**`; authenticated `/api/**`). |
| **Services** (`service/`) | Core business logic, strict per-user ownership checks, task/subtask lifecycle, and `SuggestionService` (case-insensitive category lookup, Claude API orchestration, fallback handling). |
| **AI & Validation** | `ClaudeSuggester` (structured tool-use client), `RuleBasedSuggester` (deterministic keyword fallback), and `SuggestionValidator` (enforces allowed categories, priorities, and max 6 subtasks). |
| **Persistence** | Spring Data JPA repositories for standard CRUD, plus hand-written `JdbcTemplate` SQL queries (`GROUP BY`, `CASE`, `LEFT JOIN`, `AVG`) for `/api/stats`. |
| **Web UI** (`static/`) | Single-page HTML/CSS/JS dashboard featuring auth views, summary stat cards, task/subtask CRUD, filters, AI suggestion panel, and an applied-suggestion status banner with edit detection & Detach. |

---

## 3. Authentication & Security Flow

1. A user registers (`POST /api/auth/register`) or logs in (`POST /api/auth/login`).
2. The server verifies credentials and issues a signed **JWT**.
3. The client stores the token and sends `Authorization: Bearer <token>` on every protected API request.
4. No server-side HTTP session is maintained (stateless architecture).
5. Every task, subtask, suggestion feedback, and stats query is scoped to the authenticated user's ID to prevent cross-user data leaks or mutations.

---

## 4. AI Suggestion & Approval Flow

1. User enters a task title (and optional description) and clicks **Suggest with AI**.
2. `SuggestionService` invokes the Claude API with a fixed JSON schema via tool use.
3. `SuggestionValidator` verifies category, priority (`LOW`/`MEDIUM`/`HIGH`), and subtask count (≤ 6).
4. If the API key is missing, times out, errors, or returns invalid data, `RuleBasedSuggester` provides a fallback and returns `fallbackReason`.
5. The suggestion is logged in `ai_suggestions` (source, latency, accepted status) without creating a task automatically.
6. The user reviews the suggestion in the UI:
    * **Apply to form:** Populates fields and shows a green *unchanged* banner.
    * **Edit before saving:** Automatically flips the banner to an amber *modified before saving* state.
    * **Detach / Dismiss:** Unlinks or discards the suggestion cleanly and records feedback via `POST /api/ai/suggestions/{id}/feedback`.

---

## 5. Database & Environments

Schema changes are managed by **Flyway** (including `V2__ai_suggestions.sql` for suggestion logging and feedback).

* **Local Development & Automated Tests:** Uses an embedded **H2** database so the project runs out of the box with `./mvnw spring-boot:run` and `./mvnw test`.
* **Production (Railway):** Deployed on Railway with **PostgreSQL**. Environment variables (database connection URL, JWT signing secret, optional Claude API key) are injected via Railway configuration—never committed to source control.