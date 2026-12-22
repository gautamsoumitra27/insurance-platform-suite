# Insurance Platform Suite

A portfolio-grade, modular insurance backend built with Java 17 and Spring Boot 3. The repository contains two independently runnable services:

- **ClaimFlow** — insurance claim intake, tracking, assessment, and decision workflow.
- **PolicyCore** — policyholder and insurance policy lifecycle management.

> These are original portfolio projects for demonstrating backend engineering practices. They are not proprietary Cognizant or The Hartford systems or source code.

## Architecture

```text
insurance-platform-suite/
├── claimflow/       # Claims service (Spring Boot, port 8081)
├── policycore/      # Policy service (Spring Boot, port 8082)
├── docker-compose.yml
└── .github/workflows/ci.yml
```

Each service is independently deployable and owns its own PostgreSQL database. Both expose REST APIs, validate incoming requests, use layered controller/service/repository architecture, and provide health endpoints.

## Technology

- Java 17, Spring Boot 3, Maven
- Spring Web, Spring Data JPA, Bean Validation
- PostgreSQL
- Spring Security resource-server JWT validation (configurable issuer)
- OpenAPI / Swagger UI
- JUnit 5 and Spring Boot Test
- Docker Compose and GitHub Actions

## Prerequisites

- JDK 17+
- Maven 3.9+ (or use the included Maven wrapper after generating one locally)
- Docker Desktop / Docker Engine with Compose

## Run with Docker Compose

From the repository root:

```bash
docker compose up --build
```

Services:
- ClaimFlow: http://localhost:8081
- PolicyCore: http://localhost:8082
- ClaimFlow Swagger UI: http://localhost:8081/swagger-ui/index.html
- PolicyCore Swagger UI: http://localhost:8082/swagger-ui/index.html

The compose file starts separate PostgreSQL instances and configures each service to connect to its own database.

## Run locally

Start PostgreSQL databases (or use the Compose database services), then in each service directory run:

```bash
mvn spring-boot:run
```

Set the environment variables documented in each service's `.env.example`. For local development, JWT validation can be disabled with `APP_SECURITY_ENABLED=false`; do not disable authentication in a deployed environment.

## ClaimFlow API

Base URL: `http://localhost:8081/api`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/claims` | Register a claim |
| GET | `/claims` | List claims (optional status filter) |
| GET | `/claims/{id}` | Get claim details |
| PATCH | `/claims/{id}/status` | Change claim status |
| GET | `/health` | Health check |

Example:

```bash
curl -X POST http://localhost:8081/api/claims \
  -H 'Content-Type: application/json' \
  -d '{"policyNumber":"POL-10001","claimantName":"Alex Morgan","incidentDate":"2026-01-12","incidentDescription":"Rear-end collision","claimAmount":1250.00}'
```

## PolicyCore API

Base URL: `http://localhost:8082/api`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/policies` | Create a policy |
| GET | `/policies` | List policies (optional status filter) |
| GET | `/policies/{id}` | Get policy details |
| PATCH | `/policies/{id}/status` | Change policy status |
| GET | `/health` | Health check |

Example:

```bash
curl -X POST http://localhost:8082/api/policies \
  -H 'Content-Type: application/json' \
  -d '{"policyNumber":"POL-10001","holderName":"Alex Morgan","holderEmail":"alex@example.com","policyType":"AUTO","premiumAmount":1200.00,"effectiveDate":"2026-01-01","expirationDate":"2027-01-01"}'
```

## Configuration

Each service reads database configuration from environment variables. See its `.env.example`. Schema generation defaults to `update` for a convenient demo; use versioned migrations (Flyway/Liquibase) and stricter schema settings for production.

JWT resource-server validation is enabled when `APP_SECURITY_ENABLED=true`. Configure `SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_ISSUER_URI` to point to your trusted identity provider. The local demo default disables the security filter chain for easy first-run exploration.

## Tests

Run the test suite in either service:

```bash
mvn test
```

The GitHub Actions workflow builds and tests both Maven applications on pushes and pull requests.

## Design notes

- DTOs isolate API contracts from persistence entities.
- Bean Validation rejects malformed requests at the API boundary.
- Centralized exception handling returns consistent error responses.
- Status transitions are explicit and validated in the service layer.
- Database access is encapsulated in Spring Data repositories.

## License

This project is provided for learning and portfolio demonstration. Add a license before redistributing it.
