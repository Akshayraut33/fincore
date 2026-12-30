# FinCore Identity Service

The Identity Service owns authentication, user accounts, roles and token management for FinCore.
It does not own customer profile data, bank accounts or financial transactions.

## Technology stack

- Java 25
- Spring Boot 4.2.1
- Spring Web MVC
- Spring Data JPA and Hibernate
- Spring Security and OAuth2 Resource Server JWT support
- PostgreSQL 17
- BCrypt password hashing
- Maven

Flyway is present as a dependency but is temporarily disabled for local development. Hibernate
uses `ddl-auto=update` while the core model is being learned. Before production work, restore
Flyway migrations and change Hibernate to `ddl-auto=validate`.

## Package structure

```text
com.fincore.identity_service
├── controller       REST endpoints
├── dto              API request and response records
├── entity           JPA persistence entities
├── exception        domain exceptions and global REST error handling
├── repository       Spring Data JPA repositories
├── security         JWT, Spring Security and authentication handlers
├── service          authentication, refresh-token and administration logic
└── user             User entity, roles and account status
```

## Database design

### `users`

The `User` entity uses a UUID primary key, normalized unique email, BCrypt password hash, one
role, account status and UTC `Instant` audit timestamps. The current simple model stores one role
per user. Public registration always creates an `ACTIVE` `CUSTOMER`.

### `refresh_tokens`

Refresh tokens are never stored in plaintext. The database stores a SHA-256 hash, expiration,
revocation flag, creation timestamp and a foreign key to `users`. Refresh requests rotate the
old token: the old record is revoked and a new token is issued.

The single-role model is intentionally simple for this learning phase. A future many-role design
would add `roles` and `user_roles` tables and allow one user to have several roles. That is useful
for more complex permission combinations, but it adds joins, uniqueness rules and authorization
mapping complexity. The current model still prevents privilege escalation because role changes
are controlled in the admin service.

## Roles and permissions

| Role | Permissions |
|---|---|
| CUSTOMER | Public registration, login and own profile/password operations |
| BANK_EMPLOYEE | Customer operations plus authorized administrative provisioning |
| ADMIN | Provision customers and bank employees; update account status |
| SUPER_ADMIN | All administrative provisioning and status operations |

Only `SUPER_ADMIN` may provision an `ADMIN`. `ADMIN` and `SUPER_ADMIN` may provision
`BANK_EMPLOYEE`. No public endpoint can select a privileged role.

## API

Base URL: `http://localhost:8081`

### Register

`POST /api/v1/auth/register`

```json
{
  "email": "alice@example.com",
  "password": "ChangeMe123!"
}
```

Returns `201 Created` with an authentication response. The response contains access and refresh
tokens, never the password or password hash.

### Login

`POST /api/v1/auth/login` with the same email/password fields. Returns `200 OK` and tokens.

### Refresh

`POST /api/v1/auth/refresh`

```json
{ "refreshToken": "<refresh-token>" }
```

Returns `200 OK` with a new access token and refresh token. The submitted refresh token is
revoked after successful rotation.

### Logout

`POST /api/v1/auth/logout`

```json
{ "refreshToken": "<refresh-token>" }
```

Returns `204 No Content`. Logout revokes the stored refresh token.

### Current profile

`GET /api/v1/users/me` with `Authorization: Bearer <access-token>`.

Example response:

```json
{
  "id": "<uuid>",
  "email": "alice@example.com",
  "role": "CUSTOMER",
  "status": "ACTIVE",
  "createdAt": "2026-12-30T07:45:00Z",
  "updatedAt": "2026-12-30T07:45:00Z"
}
```

### Change password

`PUT /api/v1/users/me/password` with a bearer token:

```json
{
  "currentPassword": "ChangeMe123!",
  "newPassword": "NewPassword123!"
}
```

Returns `204 No Content` after verifying the current password and hashing the new password.

### Administrative provisioning

`POST /api/v1/admin/users` with a bearer token and body:

```json
{
  "email": "employee@example.com",
  "password": "Temporary123!",
  "role": "BANK_EMPLOYEE"
}
```

`PATCH /api/v1/admin/users/{id}/status` accepts:

```json
{ "status": "DISABLED" }
```

Both endpoints require an administrator role. Validation and authorization failures return a
consistent error object:

```json
{
  "timestamp": "2026-12-30T07:45:00Z",
  "status": 403,
  "error": "Forbidden",
  "message": "Access is denied",
  "path": "/api/v1/admin/users"
}
```

## Authentication flow

1. Registration normalizes the email, checks uniqueness and hashes the password with BCrypt.
2. Login delegates credential verification to Spring Security's `AuthenticationManager`.
3. The service creates a short-lived signed JWT access token containing the email and role.
4. The service creates a random refresh token and stores only its SHA-256 hash.
5. Each protected request is stateless: the resource-server JWT filter validates the signature and
   expiration, then creates an authenticated principal.
6. Refresh token rotation revokes the old database record before returning a replacement.
7. Disabled or locked users cannot log in or refresh tokens.

Access-token logout has an important limitation: already-issued access tokens remain valid until
their expiration because the service is stateless. Refresh-token revocation prevents obtaining
new access tokens. The short access-token lifetime reduces this window; a production system may
add a deny-list or token version strategy when immediate revocation is required.

## Environment variables

The application reads sensitive values from the environment:

| Variable | Purpose |
|---|---|
| `POSTGRES_USER` | PostgreSQL username; defaults locally to `fincore_user` |
| `POSTGRES_PASSWORD` | PostgreSQL password; required |
| `JWT_SECRET` | Base64 secret with at least 32 decoded bytes; required |
| `IDENTITY_BOOTSTRAP_SUPER_ADMIN_ENABLED` | Defaults to `false` |
| `IDENTITY_BOOTSTRAP_SUPER_ADMIN_EMAIL` | Required only when bootstrap is enabled |
| `IDENTITY_BOOTSTRAP_SUPER_ADMIN_PASSWORD` | Required only when bootstrap is enabled |

For a controlled initial bootstrap, set the three bootstrap variables temporarily, start the
service, then disable the flag and remove the bootstrap password from the environment. Never put
these values in source control.

## Local setup

1. Start the repository PostgreSQL container and verify host port `5433` is available.
2. Set `POSTGRES_PASSWORD` and a Base64 `JWT_SECRET` in the local environment.
3. From `identity-service`, run:

   ```powershell
   mvn spring-boot:run
   ```

4. Check `GET http://localhost:8081/actuator/health`.
5. Call register and login, then use the returned bearer token for `/api/v1/users/me`.

## Testing

Run the tests from `identity-service` with Java 25 selected:

```powershell
mvn test
```

The test suite verifies application context/JPA mappings, registration normalization, BCrypt
hashing behavior and duplicate-email rejection. A local smoke test has also verified registration,
login and authenticated profile retrieval against PostgreSQL.

## Important concepts

- Spring Data JPA creates repository implementations from interfaces and derived query method names.
- Constructor injection makes required dependencies explicit and easy to test.
- BCrypt is a slow, salted password hash designed to resist brute-force attacks; passwords are
  never reversible and never returned by an API.
- JWT provides signed claims for stateless request authentication; it is not encryption.
- `SecurityFilterChain` defines request authorization, stateless sessions and JWT conversion.
- DTOs keep API contracts separate from persistence entities and prevent password-hash exposure.
- `@RestControllerAdvice` centralizes safe, consistent REST error responses.

## Remaining production hardening

- Add Flyway migrations and use `ddl-auto=validate`.
- Add stronger integration and security tests, rate limiting, MFA and email verification.
- Define operational audit logging without logging secrets or tokens.
- Consider multi-role `user_roles` modeling if the domain requires role combinations.
- Add secret rotation and a production secret manager.
