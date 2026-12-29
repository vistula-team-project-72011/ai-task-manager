# REST API Reference

**Base URL (Production):** `https://app-production-1d01f23b.up.railway.app`\
**Base URL (Local):** `http://localhost:8080`

All endpoints except `/api/info`, `/api/auth/register`, and `/api/auth/login` require a valid JWT passed in the `Authorization` header:

```http
Authorization: Bearer <your_jwt_token>
```

---

## 1. System Info

### `GET /api/info`

Returns basic application metadata and status.

* **Auth:** Public
* **Response:** `200 OK`

```bash
curl https://app-production-1d01f23b.up.railway.app/api/info
```

Sample response:

```json
{
  "app": "ai-task-manager",
  "status": "ok"
}
```

---

## 2. Authentication & User

### `POST /api/auth/register`

Registers a new user account and returns a JWT token.

* **Auth:** Public
* **Body:**

```json
{
  "displayName": "Demo Student",
  "email": "student@example.com",
  "password": "ChangeMe123!"
}
```

* **Response:** `201 Created` / `200 OK`

Sample response:

```json
{
  "token": "<jwt-token>",
  "user": {
    "id": 1,
    "displayName": "Demo Student",
    "email": "student@example.com"
  }
}
```

### `POST /api/auth/login`

Authenticates an existing user and returns a JWT token.

* **Auth:** Public
* **Body:**

```json
{
  "email": "student@example.com",
  "password": "ChangeMe123!"
}
```

* **Response:** `200 OK`

Sample response:

```json
{
  "token": "<jwt-token>",
  "user": {
    "id": 1,
    "displayName": "Demo Student",
    "email": "student@example.com"
  }
}
```

### `GET /api/me`

Returns the currently authenticated user's profile.

* **Auth:** Bearer JWT
* **Response:** `200 OK`

```bash
curl -H "Authorization: Bearer <TOKEN>" \
  https://app-production-1d01f23b.up.railway.app/api/me
```

Sample response:

```json
{
  "id": 1,
  "displayName": "Demo Student",
  "email": "student@example.com"
}
```

---

## 3. Categories

### `GET /api/categories`

Lists available task categories.

* **Auth:** Bearer JWT
* **Response:** `200 OK`

```bash
curl -H "Authorization: Bearer <TOKEN>" \
  https://app-production-1d01f23b.up.railway.app/api/categories
```

Sample response:

```json
[
  { "id": 1, "name": "Study" },
  { "id": 2, "name": "Work" },
  { "id": 3, "name": "Personal" }
]
```

---

## 4. Tasks & Subtasks

### `GET /api/tasks`

Returns the authenticated user's tasks. Supports optional query parameters for filtering:

* `q` — search by title (case-insensitive)

* `status` — filter by task status (`TODO`, `IN_PROGRESS`, `DONE`)

* `priority` — filter by priority (`LOW`, `MEDIUM`, `HIGH`)

* `categoryId` — filter by category ID

* **Auth:** Bearer JWT

* **Response:** `200 OK`

```bash
curl -H "Authorization: Bearer <TOKEN>" \
  "https://app-production-1d01f23b.up.railway.app/api/tasks?q=defense&status=TODO"
```

Sample response:

```json
[
  {
    "id": 10,
    "title": "Prepare for Team Project final defense",
    "description": "Review REST API docs and live Railway deployment.",
    "categoryId": 1,
    "priority": "HIGH",
    "status": "TODO",
    "dueDate": "2027-01-02",
    "subtasks": []
  }
]
```

### `GET /api/tasks/{id}`

Retrieves a specific task owned by the authenticated user.

* **Auth:** Bearer JWT
* **Response:** `200 OK` (`404 Not Found` if missing or owned by another user)

```bash
curl -H "Authorization: Bearer <TOKEN>" \
  https://app-production-1d01f23b.up.railway.app/api/tasks/10
```

Sample response:

```json
{
  "id": 10,
  "title": "Prepare for Team Project final defense",
  "description": "Review REST API docs and live Railway deployment.",
  "categoryId": 1,
  "priority": "HIGH",
  "status": "TODO",
  "dueDate": "2027-01-02",
  "subtasks": [
    {
      "id": 1,
      "title": "Verify live Railway URL",
      "done": false
    }
  ]
}
```

### `POST /api/tasks`

Creates a new task (with optional subtasks).

* **Auth:** Bearer JWT
* **Body:**

```json
{
  "title": "Prepare for Team Project final defense",
  "description": "Review REST API docs and live Railway deployment.",
  "categoryId": 1,
  "priority": "HIGH",
  "dueDate": "2027-01-02",
  "subtasks": [
    "Verify live Railway URL",
    "Update README with screenshots"
  ]
}
```

* **Response:** `201 Created`

Sample response:

```json
{
  "id": 10,
  "title": "Prepare for Team Project final defense",
  "status": "TODO",
  "priority": "HIGH",
  "dueDate": "2027-01-02"
}
```

### `PATCH /api/tasks/{id}/status`

Updates the status of an existing task (`TODO`, `IN_PROGRESS`, `DONE`).

* **Auth:** Bearer JWT
* **Body:**

```json
{
  "status": "DONE"
}
```

* **Response:** `200 OK`

Sample response:

```json
{
  "id": 10,
  "status": "DONE"
}
```

### `DELETE /api/tasks/{id}`

Deletes a task and its subtasks.

* **Auth:** Bearer JWT
* **Response:** `204 No Content` / `200 OK`

---

## 5. AI Task Suggestions

### `POST /api/ai/suggest`

Generates structured task suggestions (category, priority, subtasks, and rationale) based on a task title and optional description. Uses the Claude API with tool use and a strict JSON schema (`SuggestionValidator`), falling back to a rule-based keyword suggester if the API key is missing, times out, or returns invalid output.

* **Auth:** Bearer JWT
* **Body:**

```json
{
  "title": "Renew library books",
  "description": "Extend two algorithms textbooks before late fees apply."
}
```

* **Response:** `200 OK`

Sample response:

```json
{
  "id": 42,
  "source": "CLAUDE",
  "fallbackReason": null,
  "category": "Personal",
  "priority": "LOW",
  "reasoning": "Routine personal errand with no stated urgent deadline.",
  "subtasks": [
    "Check which books are due",
    "Log in to library account"
  ]
}
```

### `POST /api/ai/suggestions/{id}/feedback`

Records whether the user accepted or dismissed a logged suggestion.

* **Auth:** Bearer JWT
* **Body:**

```json
{
  "accepted": true
}
```

* **Response:** `200 OK` (`404 Not Found` if the suggestion does not exist or belongs to another user)

---

## 6. Statistics

### `GET /api/stats`

Returns aggregated task and AI-suggestion statistics scoped to the authenticated user, computed via hand-written SQL (`JdbcTemplate`).

* **Auth:** Bearer JWT
* **Response:** `200 OK`

```bash
curl -H "Authorization: Bearer <TOKEN>" \
  https://app-production-1d01f23b.up.railway.app/api/stats
```

Sample response:

```json
{
  "total": 3,
  "todo": 2,
  "inProgress": 0,
  "done": 1,
  "overdue": 1,
  "completionRate": 33.3,
  "aiAcceptanceRate": 100.0
}
```