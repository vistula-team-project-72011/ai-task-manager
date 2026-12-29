# System Architecture — AI Task Manager

This document describes the architecture of the current `main` branch skeleton. Pending feature branches (AI suggestions, stats query, and production deployment) will be documented here once merged.

## High-Level Overview

```mermaid
flowchart LR
    Client["Web Client / REST Consumer<br/>(static/index.html)"] --> Security["Spring Security + JWT<br/>(SecurityConfig, TokenService)"]
    Security --> Controllers["REST Controllers<br/>(Auth, Category, Info, Task)"]
    Controllers --> Services["Service Layer<br/>(AuthService, TaskService)"]
    Services --> Repos["Spring Data JPA Repositories<br/>(User, Category, Task, Subtask)"]
    Repos --> DB["Database<br/>H2 (local) / PostgreSQL (prod)"]
```

## Package Structure (`com.vistula.aitasks`)

| Package | Classes | Responsibility |
| --- | --- | --- |
| `controller` | `AuthController`, `CategoryController`, `InfoController`, `TaskController` | HTTP routing, request validation, and response mapping |
| `dto` | `AuthResponse`, `LoginRequest`, `RegisterRequest`, `UserResponse`, `CategoryResponse`, `TaskRequest`, `TaskResponse`, `StatusRequest`, `SubtaskRequest`, `SubtaskUpdateRequest`, `SubtaskResponse` | Request/response payloads decoupled from JPA entities |
| `service` | `AuthService`, `TaskService` | Business rules, authentication flow, ownership enforcement |
| `security` | `SecurityConfig`, `TokenService`, `CurrentUser` | Stateless JWT authentication and current-user resolution |
| `model` | `User`, `Role`, `Category`, `Task`, `Subtask`, `Priority`, `Status` | Domain entities and enums |
| `repository` | `UserRepository`, `CategoryRepository`, `TaskRepository`, `SubtaskRepository` | Data access via Spring Data JPA |
| `exception` | `ApiException`, `ErrorResponse`, `GlobalExceptionHandler` | Consistent JSON error responses |

## Authentication & Authorization Flow

1. A user registers or logs in via `AuthController`.
2. `AuthService` validates credentials and uses `TokenService` to issue a JWT.
3. Protected endpoints resolve the authenticated principal via `CurrentUser`.
4. `TaskService` enforces ownership checks so users can only access or modify their own tasks and subtasks.

## Database & Configuration

* **Local development:** In-memory H2 configured in `src/main/resources/application.properties`.
* **Production profile:** PostgreSQL configuration in `src/main/resources/application-prod.properties` (managed via environment variables).
* **Schema migrations:** Flyway script `src/main/resources/db/migration/V1__init.sql`.