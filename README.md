# LDAP + JWT Full-Stack Authentication Monorepo

This repository contains a production-oriented authentication reference application:

- `frontend/` — Angular 21 standalone app (login + protected welcome page)
- `backend/` — Spring Boot 3.x + Spring Security 6.x API (Java 21, Maven)
- `docker-compose.yml` — OpenLDAP + backend + frontend stack

## Architecture (text diagram)

```text
[Browser]
  -> [Angular frontend (Nginx)]
    -> POST /api/auth/login ------> [Spring LDAP auth filter] ---> [OpenLDAP]
    -> GET  /api/welcome (Bearer) -> [JWT authorization filter] -> [Protected controller]
    -> POST /api/auth/refresh ----> [Refresh endpoint]
    -> POST /api/auth/logout -----> [Refresh token invalidation]
```

## Backend security design

Two distinct filters are used in one `SecurityFilterChain`:

1. `LdapAuthenticationFilter`
   - Handles `POST /api/auth/login`
   - Validates JSON payload (`username`, `password`)
   - Authenticates via LDAP bind
   - Returns JWT access + refresh tokens

2. `JwtAuthorizationFilter`
   - Runs for protected endpoints
   - Reads the Authorization header and extracts the JWT access token
   - Validates JWT and sets `SecurityContext`

Additional security pieces:
- Stateless sessions (`SessionCreationPolicy.STATELESS`)
- CORS policy configurable via env vars
- JSON `AuthenticationEntryPoint` + `AccessDeniedHandler`
- Global exception handling with consistent JSON errors
- In-memory brute-force login attempt tracker hook
- Request ID correlation header (`X-Request-Id`)

## Prerequisites

- Docker + Docker Compose
- Java 21 (for local backend run)
- Maven 3.9+
- Node 22+ and npm 10+ (for local frontend run)

## Run full stack with Docker Compose

From repository root:

```bash
docker-compose up --build
```

Services:
- Frontend: `http://localhost`
- Backend API: `http://localhost:8080`
- LDAP: `ldap://localhost:389`

Seeded LDAP test credentials:
- Username: `testuser`
- Password: `password`
- Group: `developers` (maps to `ROLE_DEVELOPERS`)

## Run backend only (dev)

```bash
cd backend
mvn clean spring-boot:run
```

## Run frontend only (dev)

```bash
cd frontend
npm install
npm start
```

Frontend dev server runs on `http://localhost:4200` and calls `/api`.

## Tests and builds

Backend:

```bash
cd backend
mvn clean verify
```

Frontend:

```bash
cd frontend
npm install
npm test
npm run build
```

## Environment variables

| Variable | Default | Purpose |
|---|---|---|
| `LDAP_URL` | `ldap://localhost:389` | LDAP server URL |
| `LDAP_BASE_DN` | `dc=example,dc=org` | LDAP base DN |
| `LDAP_USER_DN_PATTERN` | `uid={0},ou=people` | User DN pattern |
| `LDAP_USER_SEARCH_BASE` | `ou=people` | User search base |
| `LDAP_USER_SEARCH_FILTER` | `(uid={0})` | User search filter |
| `LDAP_MANAGER_DN` | `cn=admin,dc=example,dc=org` | LDAP manager DN |
| `LDAP_MANAGER_PASSWORD` | `admin` | LDAP manager password |
| `LDAP_GROUP_SEARCH_BASE` | `ou=groups` | LDAP group base |
| `JWT_SECRET` | placeholder only | JWT signing secret (must be strong in prod) |
| `JWT_ACCESS_EXPIRATION_MS` | `900000` | Access token TTL |
| `JWT_REFRESH_EXPIRATION_MS` | `604800000` | Refresh token TTL |
| `JWT_ISSUER` | `ldap-auth-app` | JWT issuer |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:4200,http://localhost` | Allowed CORS origins |

## Security notes

- Access token is kept in-memory in Angular service (not `localStorage`) to reduce persistence and XSS blast radius.
- Refresh token is also returned in JSON currently; for hardened production, switch to HttpOnly secure cookie.
- Replace `JWT_SECRET` with secrets managed by vault/secret manager.
- Use TLS termination (reverse proxy/load balancer) in real deployments.
- Replace in-memory refresh token store and brute-force tracking with persistent distributed services.
- Point backend to enterprise LDAP and hardened network policies in production.

