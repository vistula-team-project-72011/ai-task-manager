# REST API Reference — AI Task Manager (`main` Skeleton)

Base URL (local): `http://localhost:8080`

Protected endpoints require a Bearer JWT in the `Authorization` header:

```http
Authorization: Bearer <token>
```

## Health & Info

### `GET /api/info`

Public liveness/metadata endpoint.

```bash
curl -s http://localhost:8080/api/info
```

## Authentication

### `POST /api/auth/register`

Public. Creates a user account (`201 Created`) and returns an auth token payload.

```bash
curl -s -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"student@example.com","password":"ChangeMe123!","name":"Student"}'
```

### `POST /api/auth/login`

Public. Authenticates credentials and returns a JWT.

```bash
curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"student@example.com","password":"ChangeMe123!"}'
```

### `GET /api/me`

Authenticated. Returns the current user profile resolved from the JWT.

```bash
curl -s http://localhost:8080/api/me \
  -H "Authorization: Bearer $TOKEN"
```

## Categories

### `GET /api/categories`

Returns all categories ordered alphabetically by name.

```bash
curl -s http://localhost:8080/api/categories \
  -H "Authorization: Bearer $TOKEN"
```

## Tasks

### `GET /api/tasks`

Authenticated. Lists the current user's tasks. Optional query parameters:

* `status` (`Status` enum)
* `categoryId` (`Long`)
* `priority` (`Priority` enum)
* `q` (search query string)

```bash
curl -s "http://localhost:8080/api/tasks?status=TODO&q=exam" \
  -H "Authorization: Bearer $TOKEN"
```

### `GET /api/tasks/{id}`

Authenticated. Fetches a single owned task.

```bash
curl -s http://localhost:8080/api/tasks/1 \
  -H "Authorization: Bearer $TOKEN"
```

### `POST /api/tasks`

Authenticated. Creates a task (`201 Created` with `Location: /api/tasks/{id}`).

```bash
curl -s -X POST http://localhost:8080/api/tasks \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"title":"Prepare defence notes","priority":"HIGH"}'
```

### `PUT /api/tasks/{id}`

Authenticated. Replaces/updates an owned task.

```bash
curl -s -X PUT http://localhost:8080/api/tasks/1 \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"title":"Prepare defence notes (updated)","priority":"MEDIUM"}'
```

### `PATCH /api/tasks/{id}/status`

Authenticated. Updates task status.

```bash
curl -s -X PATCH http://localhost:8080/api/tasks/1/status \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"status":"DONE"}'
```

### `DELETE /api/tasks/{id}`

Authenticated. Deletes an owned task (`204 No Content`).

```bash
curl -s -X DELETE http://localhost:8080/api/tasks/1 \
  -H "Authorization: Bearer $TOKEN"
```

## Subtasks

### `POST /api/tasks/{id}/subtasks`

Authenticated. Adds a subtask (`201 Created`) and returns the updated `TaskResponse`.

```bash
curl -s -X POST http://localhost:8080/api/tasks/1/subtasks \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"title":"Review JWT filter"}'
```

### `PATCH /api/tasks/{id}/subtasks/{subtaskId}`

Authenticated. Toggles/sets `done` on a subtask and returns the updated `TaskResponse`.

```bash
curl -s -X PATCH http://localhost:8080/api/tasks/1/subtasks/10 \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"done":true}'
```

### `DELETE /api/tasks/{id}/subtasks/{subtaskId}`

Authenticated. Removes a subtask and returns the updated `TaskResponse`.

```bash
curl -s -X DELETE http://localhost:8080/api/tasks/1/subtasks/10 \
  -H "Authorization: Bearer $TOKEN"
```