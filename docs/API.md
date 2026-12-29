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

Returns the application name, version and student IDs. Can also be used to check that the application is running.

* **Auth:** Public
* **Response:** `200 OK`

```bash
curl https://app-production-1d01f23b.up.railway.app/api/info
```

Sample response:

```json
{
  "application": "AI Task Manager",
  "version": "1.0.0",
  "studentIds": ["73799", "72011"]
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

* **Response:** `201 Created` (`409 Conflict` if the email is already registered)

Sample response:

```json
{
  "token": "<jwt-token>",
  "user": {
    "id": 1,
    "email": "student@example.com",
    "displayName": "Demo Student",
    "role": "USER"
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

* **Response:** `200 OK` (`401 Unauthorized` if the email or password is wrong)

Sample response:

```json
{
  "token": "<jwt-token>",
  "user": {
    "id": 1,
    "email": "student@example.com",
    "displayName": "Demo Student",
    "role": "USER"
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
  "email": "student@example.com",
  "displayName": "Demo Student",
  "role": "USER"
}
```

---

## 3. Categories

### `GET /api/categories`

Lists all task categories in alphabetical order.

* **Auth:** Bearer JWT
* **Response:** `200 OK`

```bash
curl -H "Authorization: Bearer <TOKEN>" \
  https://app-production-1d01f23b.up.railway.app/api/categories
```

Sample response:

```json
[
  { "id": 6, "name": "Finance" },
  { "id": 4, "name": "Health" },
  { "id": 3, "name": "Personal" },
  { "id": 5, "name": "Shopping" },
  { "id": 1, "name": "Study" },
  { "id": 2, "name": "Work" }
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

**Auth:** Bearer JWT

**Response:** `200 OK`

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
    "categoryName": "Study",
    "priority": "HIGH",
    "status": "TODO",
    "dueDate": "2027-01-02",
    "overdue": false,
    "subtasks": [
      { "id": 1, "title": "Verify live Railway URL", "done": false },
      { "id": 2, "title": "Update README with screenshots", "done": false }
    ],
    "createdAt": "2026-12-29T18:22:26.882469",
    "updatedAt": "2026-12-29T18:22:26.882469"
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
  "categoryName": "Study",
  "priority": "HIGH",
  "status": "TODO",
  "dueDate": "2027-01-02",
  "overdue": false,
  "subtasks": [
    { "id": 1, "title": "Verify live Railway URL", "done": false },
    { "id": 2, "title": "Update README with screenshots", "done": false }
  ],
  "createdAt": "2026-12-29T18:22:26.882469",
  "updatedAt": "2026-12-29T18:22:26.882469"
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

* **Response:** `201 Created` with a `Location: /api/tasks/{id}` header (`400 Bad Request` if the data is invalid)

Sample response:

```json
{
  "id": 10,
  "title": "Prepare for Team Project final defense",
  "description": "Review REST API docs and live Railway deployment.",
  "categoryId": 1,
  "categoryName": "Study",
  "priority": "HIGH",
  "status": "TODO",
  "dueDate": "2027-01-02",
  "overdue": false,
  "subtasks": [
    { "id": 1, "title": "Verify live Railway URL", "done": false },
    { "id": 2, "title": "Update README with screenshots", "done": false }
  ],
  "createdAt": "2026-12-29T18:22:26.882469",
  "updatedAt": "2026-12-29T18:22:26.882469"
}
```

### `PUT /api/tasks/{id}`

Replaces the title, description, category, priority and due date of a task. Optional fields that are missing are cleared (a missing priority becomes `MEDIUM`), so send all values that should stay. The status and the subtasks do not change here; they have their own endpoints.

* **Auth:** Bearer JWT
* **Body:**

```json
{
  "title": "Prepare for Team Project final defense",
  "description": "Review REST API docs and live Railway deployment.",
  "categoryId": 1,
  "priority": "MEDIUM",
  "dueDate": "2027-01-02"
}
```

* **Response:** `200 OK` with the updated task (same format as `GET /api/tasks/{id}`)

### `PATCH /api/tasks/{id}/status`

Updates the status of an existing task (`TODO`, `IN_PROGRESS`, `DONE`).

* **Auth:** Bearer JWT
* **Body:**

```json
{
  "status": "DONE"
}
```

* **Response:** `200 OK` with the updated task (same format as `GET /api/tasks/{id}`)

### `DELETE /api/tasks/{id}`

Deletes a task and its subtasks.

* **Auth:** Bearer JWT
* **Response:** `204 No Content`

### Subtasks

All three endpoints return the whole updated task (same format as `GET /api/tasks/{id}`).

| Method | Path | Body | Response |
| --- | --- | --- | --- |
| `POST` | `/api/tasks/{id}/subtasks` | `{ "title": "Practise the demo" }` | `201 Created` |
| `PATCH` | `/api/tasks/{id}/subtasks/{subtaskId}` | `{ "done": true }` | `200 OK` |
| `DELETE` | `/api/tasks/{id}/subtasks/{subtaskId}` | none | `200 OK` |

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
  "suggestionId": 42,
  "source": "AI",
  "fallbackReason": null,
  "categoryId": 3,
  "categoryName": "Personal",
  "priority": "LOW",
  "subtasks": [
    "Check which books are due",
    "Log in to library account",
    "Renew each due book online",
    "Confirm new due dates"
  ],
  "reason": "Routine personal errand with no stated deadline.",
  "latencyMs": 1805
}
```

When Claude cannot be used, the format is the same, but `source` is `"RULES"` and `fallbackReason` says why, for example `"AI disabled (no API key)"`.

### `POST /api/ai/suggestions/{id}/feedback`

Records whether the user accepted or dismissed a logged suggestion.

* **Auth:** Bearer JWT
* **Body:** use the `suggestionId` from the response above as `{id}`

```json
{
  "accepted": true
}
```

* **Response:** `204 No Content` (`404 Not Found` if the suggestion does not exist or belongs to another user)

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
  "summary": {
    "total": 3,
    "todo": 2,
    "inProgress": 0,
    "done": 1,
    "overdue": 1,
    "completionRate": 33.3
  },
  "byCategory": [
    { "category": "Personal", "total": 1, "done": 0 },
    { "category": "Study", "total": 1, "done": 0 },
    { "category": "Work", "total": 1, "done": 1 }
  ],
  "byPriority": [
    { "priority": "HIGH", "total": 1, "open": 1 },
    { "priority": "MEDIUM", "total": 1, "open": 0 },
    { "priority": "LOW", "total": 1, "open": 1 }
  ],
  "aiSuggestions": [
    { "source": "AI", "total": 3, "accepted": 1, "rejected": 1, "acceptanceRate": 50.0, "avgLatencyMs": 1805.0 }
  ]
}
```

`acceptanceRate` is accepted / (accepted + rejected), in percent. It is `null` while there is no feedback.

---

## 7. Errors

Errors returned by the application use one JSON format. `fieldErrors` is filled in only for validation errors:

```json
{
  "timestamp": "2026-12-29T17:22:27.336814Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/tasks",
  "fieldErrors": { "title": "title is required" }
}
```

| Status | When |
| --- | --- |
| `400` | Validation error, malformed JSON or an unknown status/priority |
| `401` | Missing or invalid token (empty body), or wrong email/password |
| `404` | The task, subtask or suggestion does not exist or belongs to another user |
| `409` | The email is already registered |
