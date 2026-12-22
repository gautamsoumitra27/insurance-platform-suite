# Insurance Platform Suite

A small insurance backend split into two Spring Boot applications. ClaimFlow handles claims, while PolicyCore manages policy records. They run separately and use separate PostgreSQL databases.

This repository is an independent learning and portfolio project. It is not based on, or copied from, any employer or client codebase.

## Projects

### ClaimFlow
ClaimFlow provides endpoints to register a claim, view claims, filter them by status, and move a claim through its review process.

A claim moves through these states:

`SUBMITTED -> UNDER_REVIEW -> APPROVED -> PAID`

A claim can also be rejected from `SUBMITTED` or `UNDER_REVIEW`. Other transitions are rejected with a conflict response.

### PolicyCore
PolicyCore stores policyholder and policy details. It supports creating and looking up policies, filtering by status, and updating a policy's status.

Policy types currently supported: `AUTO`, `HOME`, `HEALTH`, `LIFE`, and `TRAVEL`.

## Stack

- Java 17 and Spring Boot 3
- Spring MVC, Spring Data JPA and Hibernate
- PostgreSQL
- Jakarta Bean Validation
- Spring Security OAuth2 Resource Server (JWT)
- springdoc OpenAPI
- JUnit 5, Spring Boot Test and H2 for tests
- Docker Compose and GitHub Actions

## Repository layout

```text
claimflow/       Claim management API (port 8081)
policycore/      Policy management API (port 8082)
docker-compose.yml
.github/workflows/ci.yml
```

## Start both applications

You need Docker with the Compose plugin. From the repository root:

```bash
docker compose up --build
```

The first start builds both applications and starts two PostgreSQL databases. The APIs will be available at:

| Application | Base URL | Swagger UI |
|---|---|---|
| ClaimFlow | http://localhost:8081 | http://localhost:8081/swagger-ui/index.html |
| PolicyCore | http://localhost:8082 | http://localhost:8082/swagger-ui/index.html |

Health checks:
- `GET http://localhost:8081/api/health`
- `GET http://localhost:8082/api/health`

To stop the applications:

```bash
docker compose down
```

To remove the local database volumes as well (this deletes the stored demo data):

```bash
docker compose down -v
```

## Run a service without Docker

Install JDK 17 and Maven 3.9 or later. Start a PostgreSQL database for the service, then set its connection variables. Example for ClaimFlow:

```bash
cd claimflow
export DB_URL=jdbc:postgresql://localhost:5432/claimflow
export DB_USERNAME=claimflow
export DB_PASSWORD=your-local-password
mvn spring-boot:run
```

For PolicyCore, use the equivalent values from `policycore/.env.example`. Each application's `.env.example` lists the supported environment variables; Maven does not load those files automatically, so export the values in your shell or configure them in your IDE.

## ClaimFlow endpoints

All endpoints use the `/api` prefix.

| Method | Path | Purpose |
|---|---|---|
| POST | `/claims` | Submit a claim |
| GET | `/claims` | List claims; optionally pass `?status=SUBMITTED` |
| GET | `/claims/{id}` | Get one claim |
| PATCH | `/claims/{id}/status` | Move a claim to another status |
| GET | `/health` | Service health |

Submit a claim:

```bash
curl -X POST http://localhost:8081/api/claims \
  -H 'Content-Type: application/json' \
  -d '{
    "policyNumber": "POL-10001",
    "claimantName": "Alex Morgan",
    "incidentDate": "2026-01-12",
    "incidentDescription": "Rear-end collision",
    "claimAmount": 1250.00
  }'
```

Update a claim's status (replace `1` with the returned claim ID):

```bash
curl -X PATCH http://localhost:8081/api/claims/1/status \
  -H 'Content-Type: application/json' \
  -d '{"status":"UNDER_REVIEW"}'
```

## PolicyCore endpoints

All endpoints use the `/api` prefix.

| Method | Path | Purpose |
|---|---|---|
| POST | `/policies` | Create a policy |
| GET | `/policies` | List policies; optionally pass `?status=ACTIVE` |
| GET | `/policies/{id}` | Get one policy |
| PATCH | `/policies/{id}/status` | Change a policy's status |
| GET | `/health` | Service health |

Create a policy:

```bash
curl -X POST http://localhost:8082/api/policies \
  -H 'Content-Type: application/json' \
  -d '{
    "policyNumber": "POL-10001",
    "holderName": "Alex Morgan",
    "holderEmail": "alex@example.com",
    "policyType": "AUTO",
    "premiumAmount": 1200.00,
    "effectiveDate": "2027-01-01",
    "expirationDate": "2028-01-01"
  }'
```

## Configuration and security

Both services read their database settings from environment variables. The Compose setup supplies the database hostnames and credentials used by the containers.

For local exploration, `APP_SECURITY_ENABLED` defaults to `false`, so the API endpoints are open. Do not expose that configuration on a public deployment. To enable JWT authentication, set `APP_SECURITY_ENABLED=true` and provide `JWT_ISSUER_URI` for an issuer that your application trusts. The application validates bearer tokens through Spring Security's OAuth2 resource-server support.

Hibernate schema generation is set to `update` to make the demo easier to start. For a production service, use controlled database migrations and keep credentials outside source control.

## Tests and CI

### Latest successful CI run

The latest verified run completed successfully on 22 December 2026 (run #8, commit `1428af5d5db57b3c05ad0be1e2022107364f3846`).

[View the successful GitHub Actions run](https://github.com/gautamsoumitra27/insurance-platform-suite/actions/runs/51170557510).

| Check | ClaimFlow | PolicyCore |
|---|---:|---:|
| Java 17 Maven build and tests | Passed | Passed |
| Application started successfully | Passed | Passed |
| PostgreSQL 16 connection | Passed | Passed |
| Health endpoint | Passed | Passed |
| Create, get by ID and list | Passed | Passed |
| Valid status transition | Passed | Passed |
| Invalid status transition returns HTTP 409 | Passed | Passed |
| Invalid request validation returns HTTP 400 | Passed | Passed |
| Duplicate policy number returns HTTP 409 | N/A | Passed |

### Live API smoke-test details

GitHub Actions starts both Spring Boot applications as separate processes and connects them to separate, fresh PostgreSQL 16 service databases. The workflow then sends real HTTP requests to the running applications; these are not mocked controller calls.

**ClaimFlow**
- `GET /api/health`
- `POST /api/claims`, `GET /api/claims/{id}`, and `GET /api/claims`
- Exercises the status path `SUBMITTED → UNDER_REVIEW → APPROVED → PAID`
- Confirms an invalid transition returns HTTP 409
- Confirms an invalid create request returns HTTP 400

**PolicyCore**
- `GET /api/health`
- `POST /api/policies`, `GET /api/policies/{id}`, and `GET /api/policies`
- Confirms a duplicate policy number returns HTTP 409
- Exercises the valid transition `ACTIVE → EXPIRED`
- Confirms an invalid transition returns HTTP 409
- Confirms an invalid create request returns HTTP 400

The API smoke tests run with application authentication disabled and against temporary CI databases. They verify the HTTP and persistence paths listed above, but do not test JWT authorization, production deployment, load/performance, or every possible business-rule edge case.


### Run the checks locally

Run the Maven verification for each service:

```bash
cd claimflow
mvn --batch-mode clean verify

cd ../policycore
mvn --batch-mode clean verify
```

To validate the container setup on a machine with Docker installed:

```bash
docker compose config
docker compose up --build
```

Then check both health endpoints:

```bash
curl -i http://localhost:8081/api/health
curl -i http://localhost:8082/api/health
```

### Current test coverage

The automated Maven test suite currently contains one Spring context-load test per application. The separate CI API smoke-test job additionally exercises the HTTP endpoints, PostgreSQL persistence, request validation, duplicate policy numbers and selected status transitions described above. Dedicated automated tests for all edge cases, missing-record behaviour and JWT authorization are still outstanding. These areas should be covered before treating the services as production-ready.

## Current scope

The services demonstrate basic create/read operations, validation, persistence and status changes. They do not currently include a shared identity service, a payment integration, document storage, external policy verification, or a production deployment configuration.
