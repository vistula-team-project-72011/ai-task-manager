# Architecture Overview

## 1. High-Level Summary

**AI Task Manager** is a full-stack web application built with **Java 17 or newer** and **Spring Boot 3.5.0**. It serves both a REST API and a static single-page web UI (`index.html`, `style.css`, `app.js`).

```text
Browser (Web UI)
   │  HTTPS / REST + JWT
   ▼
Spring Boot Application (Railway)
   ├── Security Filter Chain (Stateless JWT)
   ├── Controllers (Auth, Category, Info, Task, AI, Stats)
   ├── Services (Task, SuggestionService, Claude/Rule-Based Suggesters, Validator)
   ├── Repositories / Data Access (Spring Data JPA + JdbcTemplate SQL)
   └── Database (H2 locally / PostgreSQL on Supabase in production via Flyway)
```

---

## 2. Core Packages & Controllers

* **`AuthController`** — Registration (`displayName`, `email`, `password`), login, and current user profile (`GET /api/me`).
* **`TaskController`** — Task CRUD, filtering (`q`, `status`, `priority`, `categoryId`), single-task lookup (`GET /api/tasks/{id}`), and status updates (`PATCH /api/tasks/{id}/status`).
* **`CategoryController`** — Category lookup (case-insensitive matching in `SuggestionService`).
* **`InfoController`** — Public health and metadata endpoint (`GET /api/info`).
* **`AiController`** — AI suggestions (`POST /api/ai/suggest`) and feedback (`POST /api/ai/suggestions/{id}/feedback`).
* **`StatsController`** — Per-user statistics (`GET /api/stats`).

---

## 3. Authentication & Security Flow

1. Users register or log in via `/api/auth/register` or `/api/auth/login`.
2. The backend validates credentials and issues a stateless **JWT**.
3. The client attaches `Authorization: Bearer <token>` on subsequent requests.
4. Ownership checks enforce strict tenant isolation: users can only read, update, delete, or submit feedback for their own tasks, subtasks, and AI suggestions (cross-user requests are rejected with `404`).

---

## 4. AI Suggestion, Approval Flow & Feedback

1. **Trigger:** User clicks **Suggest with AI** in the task form, calling `POST /api/ai/suggest`.
2. **Primary Engine:** Calls the Claude API using structured tool use so the response conforms to a fixed JSON schema.
3. **Validation:** `SuggestionValidator` checks that the category is valid, priority is `LOW`/`MEDIUM`/`HIGH`, and subtasks stay within the maximum limit (6).
4. **Resilient Fallback:** If no API key is configured, or on timeout/HTTP error/invalid output, the app falls back to the rule-based keyword suggester and includes a `fallbackReason`.
5. **Audit & Feedback:** Every suggestion is logged in `ai_suggestions` (source, latency, acceptance status).
6. **Human-in-the-Loop UI:** Nothing is saved automatically. The UI displays a green banner when a suggestion is applied unchanged and switches to an amber warning banner if the user modifies category, priority, or subtasks before saving.
7. **Feedback Rules:** Clicking **Detach** only unlinks the suggestion from the form locally and **does not** send feedback. Feedback (`POST /api/ai/suggestions/{id}/feedback`) is sent only on **Dismiss** or when **saving a task after Apply**.

---

## 5. Database & Migrations

* **Local Development & Tests:** In-memory **H2** database.
* **Production:** **PostgreSQL** hosted on **Supabase**.
* **Schema Management:** **Flyway** migrations (including `V2__ai_suggestions.sql` for storing AI suggestion logs and feedback).
* **Statistics Queries:** Hand-written SQL via `JdbcTemplate` (`GROUP BY`, `CASE`, `LEFT JOIN`, `AVG`) for efficient per-user aggregations.

---

## 6. Deployment

* **Application Hosting:** Deployed on **Railway** at `https://app-production-1d01f23b.up.railway.app`.
* **Database Hosting:** Managed **PostgreSQL** on **Supabase**.
* **Secrets:** Database URL, JWT signing key, and optional Claude API key are injected via Railway environment variables and are never committed to the repository.
