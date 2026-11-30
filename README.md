# ClearPath

ClearPath is a university no-dues clearance system. Students submit a request, departmental officers review it in sequence, and administrators manage accounts and departments. The project runs on Java 17 with Spring Boot 3.5, Spring Web, Spring Security, Spring Data JPA, PostgreSQL, Thymeleaf, Bean Validation, Lombok, and Actuator.

## Roles and access

| Role | Access |
| --- | --- |
| Student | Register, submit one active request, see personal request history and remarks, and edit or cancel a submitted request. |
| Officer | See the queue for the assigned department and approve or reject its next actionable step. An officer can view requests routed through that department. |
| Administrator | Manage departments and user accounts, assign roles, view statistics, and inspect requests by ID. |

Registration always creates a student. Passwords are stored as BCrypt hashes. Form login uses an HTTP session and the JSON endpoints share that session. Use the CSRF token from the `csrf-token` page meta tag as the header named in `csrf-header` for authenticated API writes. The public registration endpoint accepts JSON without a CSRF token. Log out through the navigation form.

## Run locally

### Docker Compose

1. Copy `.env.example` to `.env` and fill in `DB_USER`, `DB_PASS`, `ADMIN_EMAIL`, and `ADMIN_PASSWORD`. Keep the Compose hostname `db` in `DB_URL` and match its database name to `DB_NAME`.
2. Run `docker compose up --build`.
3. Open the application at `http://localhost:8080/login` or use the port set in `.env`. The database health check runs before the app starts. Check the app at `/actuator/health`.
4. Log in with the seeded admin credentials and create an officer for each required department. Register a student through the registration page, submit a request, then sign in as each officer in order to review it.

Use `docker compose down` to stop the stack. The named volume keeps the PostgreSQL data.

### Java and Maven

Use JDK 17, Maven 3.9, and a running PostgreSQL server. Create a database and give its application user schema creation permissions. Export the variables below in your shell. Use your PostgreSQL host in `DB_URL`, for example `jdbc:postgresql://localhost:5432/clearpath`. Maven does not load `.env` automatically.

```bash
mvn clean verify
mvn spring-boot:run
```

`mvn clean verify` is self-contained. The suite has Mockito service tests and SpringBootTest/MockMvc integration tests. The `test` profile uses in-memory H2 with PostgreSQL compatibility mode. The runtime application requires PostgreSQL.

| Variable | Meaning |
| --- | --- |
| `DB_URL` | JDBC connection URL. |
| `DB_USER` | PostgreSQL user. |
| `DB_PASS` | PostgreSQL password. |
| `DB_NAME` | Database created by the Compose PostgreSQL service. |
| `ADMIN_EMAIL` | Email used to create the first administrator. |
| `ADMIN_PASSWORD` | Password used to create the first administrator, up to 72 UTF-8 bytes. Updating this variable leaves existing accounts in place. |
| `PORT` | Application port, defaults to `8080`. |

Startup seeds the three roles, the four workflow departments, and an administrator if the database has no administrator. Administrators can edit workflow department names, display order, and active flags. The four reserved codes are fixed. Deactivating a workflow department blocks new submissions that require it, while existing requests remain actionable.

## Architecture

```mermaid
flowchart LR
    Client["Browser / JSON client"] --> Security["Spring Security"]
    Security --> Controller["Five controllers"]
    Security --> Errors["Global JSON error handler"]
    Controller --> View["Thymeleaf views"]
    Controller --> Service["Transactional services"]
    Controller --> Errors
    Service --> State["Request states"]
    Service --> Factory["Factory and approval chain"]
    Service --> Repository["Spring Data JPA repositories"]
    Factory --> Repository
    Repository --> Database[("PostgreSQL")]
    Service --> Subject["Request subject after commit"]
    Subject --> Observer["Status notifier"]
    Observer --> Adapter["Email adapter"]
    Adapter --> Console["Console mailer"]
```

```mermaid
erDiagram
    USERS ||--o{ USER_ROLES : has
    ROLES ||--o{ USER_ROLES : grants
    DEPARTMENTS o|--o{ USERS : assigns
    USERS ||--o{ CLEARANCE_REQUESTS : submits
    CLEARANCE_REQUESTS ||--|{ APPROVAL_STEPS : contains
    DEPARTMENTS ||--o{ APPROVAL_STEPS : reviews
    USERS o|--o{ APPROVAL_STEPS : decides
    APPROVAL_STEPS ||--o{ REMARKS : records
    USERS ||--o{ REMARKS : authors
    USERS {
        bigint id PK
        varchar full_name
        varchar email UK
        varchar roll_no
        varchar password_hash
        boolean enabled
        varchar student_type
        bigint department_id FK
    }
    ROLES {
        bigint id PK
        varchar name UK
    }
    USER_ROLES {
        bigint user_id PK, FK
        bigint role_id PK, FK
    }
    DEPARTMENTS {
        bigint id PK
        varchar name
        varchar code UK
        int step_order
        boolean active
    }
    CLEARANCE_REQUESTS {
        bigint id PK
        bigint student_id FK
        varchar status
        varchar reason
        timestamp submitted_at
        timestamp completed_at
    }
    APPROVAL_STEPS {
        bigint id PK
        bigint request_id FK
        bigint department_id FK
        int step_order
        varchar status
        bigint officer_id FK
        timestamp acted_at
    }
    REMARKS {
        bigint id PK
        bigint approval_step_id FK
        bigint author_id FK
        varchar message
        timestamp created_at
    }
```

## Clearance workflow and design patterns

A resident follows **DEPT → LIB → ACC → HALL**. A non-resident follows **DEPT → LIB → ACC**. The first approval moves the request from `SUBMITTED` to `IN_REVIEW`. The final approval closes it as `APPROVED`. A rejection requires a remark and closes the request as `REJECTED`. Students can edit or cancel only in `SUBMITTED`. On cancellation, the request closes as `CANCELLED`. The step order is stored on the request when it is submitted. The department display order is used for the administrative list.

- **State.** `RequestState` selects behavior by persisted status. The submitted state allows editing and cancellation. The two active states permit officer decisions. The three terminal states reject further transitions with HTTP 409.
- **Chain of Responsibility.** Each `ApprovalHandler` resolves its own department, appends one numbered step, and delegates to the next handler.
- **Factory.** `ApprovalChainFactory.create(StudentType)` assembles the handler sequence and includes the hall handler only for residents.
- **Observer.** `RequestSubject` publishes a status change within the transaction and calls registered `RequestObserver` implementations after commit. `StatusNotifier` builds the student-facing message.
- **Adapter.** The notifier calls `NotificationSender.send(recipient, message)`. `EmailNotificationAdapter` converts that call to the `ConsoleMailer.deliver(Mail)` signature. The mailer logs a simulated email.

The service locks the student row for the active-request check and locks the request row when editing, cancelling, or deciding a step. Each approval must belong to the officer's department, be pending, and have all earlier approvals recorded.

## JSON API

| Method | Path | Access | Success |
| --- | --- | --- | --- |
| POST | `/api/auth/register` | Public | 201 |
| POST | `/api/requests` | Student | 201 |
| GET | `/api/requests/my` | Student | 200 |
| GET | `/api/requests/{id}` | Owner, assigned-department officer, admin | 200 |
| PUT | `/api/requests/{id}` | Student owner, submitted | 200 |
| DELETE | `/api/requests/{id}` | Student owner, submitted | 204 |
| GET | `/api/approvals/pending` | Officer | 200 |
| POST | `/api/approvals/{stepId}/approve` | Assigned-department officer, in order | 200 |
| POST | `/api/approvals/{stepId}/reject` | Assigned-department officer, in order | 200 |
| GET | `/api/departments` | Authenticated | 200 |
| GET | `/api/departments/{id}` | Authenticated | 200 |
| POST | `/api/departments` | Admin | 201 |
| PUT | `/api/departments/{id}` | Admin | 200 |
| DELETE | `/api/departments/{id}` | Admin | 204 |
| GET | `/api/admin/users` | Admin | 200 |
| GET | `/api/admin/users/{id}` | Admin | 200 |
| POST | `/api/admin/users` | Admin | 201 |
| PUT | `/api/admin/users/{id}` | Admin | 200 |
| PATCH | `/api/admin/users/{id}/role` | Admin | 200 |
| DELETE | `/api/admin/users/{id}` | Admin | 204 |
| GET | `/api/admin/stats` | Admin | 200 |

The API uses validated DTOs. Request writes take a `reason`. Rejection takes a `remark`, which is optional for approval. User creation takes a `role`, and the role change endpoint accepts the new `role` and its profile fields. Students require `rollNo` and `studentType`, and officers require `departmentId`. The API returns errors as `{timestamp,status,message,path}`. Status codes are 400 for invalid input, 401 for missing authentication, 403 for denied access, 404 for missing records, and 409 for conflicts.

## CI/CD

The GitHub Actions workflow runs `mvn -B clean verify` on pushes and pull requests targeting `develop` and `main`. After tests pass on a push to `main`, the deploy job sends a POST to the GitHub secret `RENDER_DEPLOY_HOOK`. Configure the Render service to use the Dockerfile and set `DB_URL`, `DB_USER`, `DB_PASS`, `ADMIN_EMAIL`, and `ADMIN_PASSWORD` on that service. Consult [SPLIT_GUIDE.md](SPLIT_GUIDE.md) for file ownership and merge order.
