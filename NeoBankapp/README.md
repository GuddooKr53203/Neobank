# NeoBank Backend (`NeoBankapp`)

Spring Boot backend for NeoBank Platform.

## What this backend provides

- JWT-based auth (`/api/auth/register`, `/api/auth/login`)
- User profile APIs (`/api/users/me`)
- Admin user listing (`/api/admin/users`)
- Account APIs (`/api/accounts`)
- Transaction APIs:
  - Legacy compatibility: `/api/transactions/deposit`, `/api/transactions/withdraw`, `/api/transactions/{accountId}`
  - SRS contract: `/api/accounts/{id}/transactions` (GET paginated, POST with `type=DEBIT|CREDIT`)
- Loan/Budget/Bills modules used in later sprint days

## Prerequisites

- JDK 17+
- Maven (or use `mvnw.cmd`)
- MySQL 8+

## Run locally

From this folder, run:

- `mvnw.cmd spring-boot:run`

Default app URL: `http://localhost:8080`

## API docs (Swagger/OpenAPI)

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Database notes

- Base schema script: workspace root `database.sql`
- Main entities for sprint foundation: `users`, `accounts`, `transactions`

## Security behavior (sprint baseline)

- `/api/auth/**` is public
- Other `/api/**` routes require Bearer token
- Role checks use `@PreAuthorize` on admin routes
- Passwords stored as BCrypt hashes only
