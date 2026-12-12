# Ledger API

A REST API for managing bank accounts and money transfers, built with **Java 21** and **Spring Boot 4**. It is designed to handle concurrent transfers safely, to be tested against a real database, and to run anywhere as a Docker container.

![CI](https://github.com/dcossua/ledger-api/actions/workflows/ci.yml/badge.svg)

---

## Features

- Create accounts and query balances
- Transfers between accounts with **idempotency keys**, so a retried request never moves money twice
- **Optimistic locking** to prevent double spending under concurrent requests
- Paginated transaction history
- Consistent error responses following **RFC 7807 (Problem Details)**
- Interactive API documentation with OpenAPI / Swagger UI
- Versioned database schema with Flyway migrations

## Architecture

The project follows a **hexagonal architecture** (ports and adapters). Business rules live in the domain and do not depend on Spring, the database or HTTP.

```mermaid
flowchart LR
    Client -->|HTTP / JSON| Web[REST adapter]
    Web --> App[Application layer<br/>use cases]
    App --> Domain[Domain model<br/>Account, Transfer, Money]
    App --> Port[Repository ports]
    Port --> JPA[JPA adapter]
    JPA --> DB[(PostgreSQL)]
```

## Tech stack

| Area | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4 (Web, Data JPA, Validation) |
| Database | PostgreSQL + Flyway |
| Testing | JUnit 5, Mockito, Testcontainers |
| API docs | springdoc-openapi (Swagger UI) |
| Build | Maven |
| Containers | Docker, Docker Compose |
| CI/CD | GitHub Actions |

## Getting started

**Prerequisites:** Docker (and Java 21 if you want to run it without containers).

```bash
git clone https://github.com/dcossua/ledger-api.git
cd ledger-api
docker compose --profile app up --build
```

- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html

### Running the tests

```bash
./mvnw verify
```

Integration tests use Testcontainers, so Docker must be running.

## API overview

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/v1/accounts` | Create an account |
| `GET` | `/api/v1/accounts/{id}` | Get an account and its balance |
| `POST` | `/api/v1/accounts/{id}/deposits` | Deposit money into an account |
| `POST` | `/api/v1/transfers` | Transfer money (requires `Idempotency-Key` header) |
| `GET` | `/api/v1/accounts/{id}/transactions?page=0&size=20` | Paginated transaction history |

Example transfer:

```bash
curl -X POST http://localhost:8080/api/v1/transfers \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: 3f1c9a2e-7b44-4d1e-9a51-2c8e0f6b1d77" \
  -d '{"fromAccountId": 1, "toAccountId": 2, "amount": "25.50", "currency": "EUR"}'
```

## Design decisions

- **Hexagonal architecture:** keeps business rules isolated and testable without starting Spring, and lets infrastructure (database, messaging) change without touching the domain.
- **Optimistic over pessimistic locking:** conflicts between transfers on the same account are rare, so a version column avoids holding database locks. Conflicting requests fail fast and can be retried safely.
- **Money as `BigDecimal` with fixed scale:** avoids floating-point rounding errors. Currency is stored with every amount.
- **Idempotency keys:** clients can retry after a timeout without risk of a duplicate transfer. Keys and their results are stored and replayed.
- **Problem Details (RFC 7807):** every error has the same structure, which makes the API predictable for clients.

## Project structure

```
src/main/java/com/dcossua/ledger/
├── domain/            # Entities and business rules (no Spring dependencies)
├── application/       # Use cases and ports (interfaces)
└── infrastructure/
    ├── web/           # REST controllers, DTOs, error handling
    ├── persistence/   # JPA entities and repository adapters
    └── config/        # Spring configuration
src/main/resources/db/migration/   # Flyway scripts
src/test/java/...                  # Unit and integration tests
Dockerfile
docker-compose.yml
.github/workflows/ci.yml
```

## Testing strategy

35 tests in total:

- **Unit tests** for domain rules and use cases (JUnit 5, AssertJ, Mockito)
- **Integration tests** against a real PostgreSQL instance (Testcontainers)
- **Concurrency tests** that fire simultaneous transfers and check that balances never go negative, that money is never created or lost, and that retried requests move money only once

## CI

On every push to `main` or `develop` and on every pull request to `main`, GitHub Actions:

1. Builds the project and runs all tests, including the integration and concurrency tests
2. Builds the Docker image

## Roadmap

- [ ] Publish transfer events to **Kafka** and add a notification service
- [ ] Authentication with Spring Security and JWT
- [ ] Observability with Micrometer and Prometheus
- [ ] Automatically retry transfers that fail because of optimistic locking conflicts

## Author

**Dona Costa Suárez** · Senior Backend Engineer
[LinkedIn](https://www.linkedin.com/in/dcossua)
