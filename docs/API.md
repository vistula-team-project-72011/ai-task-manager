# REST API Reference

Base URL:

* **Production (Railway):** `https://app-production-1d01f23b.up.railway.app`
* **Local Development:** `http://localhost:8080`

## Authentication

All endpoints except `/api/info`, `/api/auth/register`, and `/api/auth/login` require a stateless JWT Bearer token in the `Authorization` header:

```text
Authorization: Bearer <your_jwt_token>
```

---

## 1. Application Info (`InfoController`)

### Get API Info / Health Status

`GET /api/info` *(Public)*

**Response (`200 OK`):** Returns basic project metadata (name, team student IDs, status).

```bash
curl -X GET https://app-production-1d01f23b.up.railway.app/api/info
```

---

## 2. Authentication (`AuthController`)

### Register a New User

`POST /api/auth/register` *(Public)*

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Demo Student",
    "email": "student@example.com",
    "password": "ChangeMe123!"
  }'
```

*(Password must be at least 8 characters.)*

### Log In

`POST /api/auth/login` *(Public)*

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "student@example.com",
    "password": "ChangeMe123!"
  }'
```

**Response (`200 OK`):** Returns a JWT token and basic user profile information.

---

## 3. Categories (`CategoryController`)

### List Categories

`GET /api/categories` *(Protected)*

```bash
curl -X GET http://localhost:8080/api/categories \
  -H "Authorization: Bearer <TOKEN>"
```

---

## 4. Tasks & Subtasks (`TaskController`)

All task operations are scoped to the authenticated user. Accessing or modifying another user's task or subtask returns an error (ownership enforcement).

### List / Filter Tasks

`GET /api/tasks` *(Protected)*

Optional query parameters (as supported by the UI filters):

* `status` (`TODO`, `IN_PROGRESS`, `DONE`)
* `priority` (`LOW`, `MEDIUM`, `HIGH`)
* `categoryId`
* `search` (title search)

```bash
curl -X GET "http://localhost:8080/api/tasks?status=TODO&priority=HIGH" \
  -H "Authorization: Bearer <TOKEN>"
```

### Create a Task

`POST /api/tasks` *(Protected)*

```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <TOKEN>" \
  -d '{
    "title": "Prepare for Team Project final defense",
    "description": "Review REST API docs, architecture diagram, and live deployment.",
    "priority": "HIGH",
    "dueDate": "2027-01-02",
    "categoryId": 1,
    "subtasks": [
      "Verify live Railway URL",
      "Check automated tests pass"
    ]
  }'
```

### Update a Task / Status

`PUT /api/tasks/{id}` or `PATCH /api/tasks/{id}` *(Protected)*

```bash
curl -X PATCH http://localhost:8080/api/tasks/1 \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <TOKEN>" \
  -d '{
    "status": "DONE"
  }'
```

### Delete a Task

`DELETE /api/tasks/{id}` *(Protected)*

```bash
curl -X DELETE http://localhost:8080/api/tasks/1 \
  -H "Authorization: Bearer <TOKEN>"
```

### Add / Manage Subtasks

* `POST /api/tasks/{taskId}/subtasks` — Add a subtask to an owned task
* `PATCH /api/tasks/{taskId}/subtasks/{subtaskId}` — Toggle or update a subtask
* `DELETE /api/tasks/{taskId}/subtasks/{subtaskId}` — Delete a subtask

---

## 5. AI Task Suggestions

### Request an AI Suggestion

`POST /api/ai/suggest` *(Protected)*

Uses the Claude API with a structured tool-use JSON schema. Every field is validated (`SuggestionValidator`: valid category, priority `LOW`/`MEDIUM`/`HIGH`, max 6 subtasks). If no API key is configured, or on timeout/HTTP error/invalid output, it automatically falls back to a rule-based keyword suggester and includes `fallbackReason` in the response.

Nothing is saved automatically as a task—the user must review and apply or dismiss the suggestion in the UI. Every suggestion is logged in `ai_suggestions` (source, latency, accepted status).

```bash
curl -X POST http://localhost:8080/api/ai/suggest \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <TOKEN>" \
  -d '{
    "title": "Renew library books",
    "description": "Extend two algorithms textbooks before late fees apply."
  }'
```

### Submit Suggestion Feedback

`POST /api/ai/suggestions/{id}/feedback` *(Protected)*

Records whether the authenticated user accepted or dismissed a logged suggestion. Enforces ownership (`404` for another user's suggestion).

```bash
curl -X POST http://localhost:8080/api/ai/suggestions/42/feedback \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <TOKEN>" \
  -d '{
    "accepted": true
  }'
```

---

## 6. Statistics

### Get User Task & AI Statistics

`GET /api/stats` *(Protected)*

Computes per-user metrics using hand-written `JdbcTemplate` SQL queries (`GROUP BY`, `CASE`, `LEFT JOIN`, `AVG`):

* Total, To do, In progress, Done, Overdue counts
* Completion rate (`%`)
* Tasks grouped by category and priority
* AI vs. rules fallback acceptance rate

```bash
curl -X GET http://localhost:8080/api/stats \
  -H "Authorization: Bearer <TOKEN>"
```

---

## Error Handling Notes

* **Missing or malformed `Bearer` token:** Rejected by Spring Security (`401 Unauthorized` / `403 Forbidden`).
* **Malformed JSON payload:** Returns `400 Bad Request`.
* **Invalid task status or missing task/suggestion ID:** Returns `400 Bad Request` or `404 Not Found`.
* **Cross-user access/mutation:** Blocked via authenticated user ownership checks.