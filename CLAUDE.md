# CLAUDE.md

Instructions for AI coding agents (Claude Code, Cursor, Copilot) working in this repository.

## What this project is

A fault-tolerant payment gateway in Java / Spring Boot. It sits between FicMart (an e-commerce shop) and a deliberately unreliable mock bank (~5% random 500s, 100–2000 ms latency, single-use authorizations, 7-day expiry). The core promise: **a customer is never charged twice**, even when the bank fails, times out, or the gateway crashes mid-transaction.

See `README.md` for architecture and roadmap, and `docs/bank-notes.md` for the observed behaviour of the mock bank.

## Non-negotiable rules

These protect money. Do not relax them, even if a change "would be simpler".

- **Money is `long` cents.** Never use `double`, `float` or `BigDecimal` for amounts in the domain or the schema.
- **State changes go through the `Payment` entity's methods** (`authorize`, `capture`, `voidPayment`, `refund`, `decline`). Do not add setters for `status` or bank IDs. Transition rules live only in `PaymentStatus.canTransitionTo`.
- **A failed transition must leave the payment unchanged.** Validate first, then mutate.
- **Keep optimistic locking.** `Payment` has a `@Version` field; don't remove it or bypass it with native update queries.
- **Never store full card numbers.** Only the last 4 digits (`card_last4`).
- **Every bank call carries an idempotency key**, and every gateway write endpoint must be idempotent.
- **Retry only transient errors** (timeouts, 5xx). Never retry a decline or a 4xx business error.

## Database

- Flyway owns the schema. Hibernate runs with `ddl-auto: validate`.
- Every schema change is a **new** migration in `src/main/resources/db/migration` (`V<n>__description.sql`). Never edit a migration that is already on `main`.
- Prefer database-enforced invariants (`CHECK`, unique / partial unique indexes) alongside application checks.

## Code conventions

- Package by feature (`payment/`, `idempotency/`, ...), not by layer.
- Indentation uses tabs (match the existing files).
- No Lombok. Write constructors and getters explicitly; JPA entities keep a `protected` no-arg constructor.
- Constructor injection only. No field `@Autowired` in production code (tests are fine).
- Lint rules live in `config/checkstyle/checkstyle.xml` and run in the Maven `validate` phase. Fix violations rather than suppressing them.

## Testing

- Run everything with `./mvnw clean verify` (Docker must be running).
- Integration tests use **Testcontainers** with real PostgreSQL via `TestcontainersConfiguration`. Do not switch to H2 or mocks for repository tests.
- Every new state transition, constraint or failure mode needs a test. For concurrency behaviour, reproduce the race step by step like the optimistic-locking test in `PaymentRepositoryTests`.
- Test method names describe behaviour (`savesAndLoadsPayment`, `shouldReportUpIncludingDatabase`).

## CI and Docker

- `.github/workflows/ci.yml` runs Checkstyle, unit and integration tests on every push and pull request, then builds the Docker image.
- The `Dockerfile` is multi-stage (JDK build, JRE runtime, non-root user). It skips tests because CI already runs them.
- A change is not done until `./mvnw clean verify` passes locally.

## How to work here

- Make small, focused changes and keep `README.md` (roadmap, test table, project structure) in sync with what you change.
- If a requirement is ambiguous in a way that affects money movement, stop and ask instead of guessing.
