# Spring Transaction Propagation POC (Java 21 + PostgreSQL)

A minimal Spring Boot application demonstrating all Spring @Transactional propagation behaviors using simple entities and repositories. Integration tests use Testcontainers PostgreSQL to validate commit/rollback interactions.

## Tech Stack
- Java 21
- Spring Boot 3.3.x (Data JPA, Web)
- PostgreSQL driver
- Testcontainers (PostgreSQL, JUnit 5)
- Lombok

## Project Layout
- src/main/java/com/example/tx
  - domain: Customer, Wallet, TxRecord (simple entities)
  - repo: Spring Data JPA repositories
  - service:
    - InnerService: methods annotated with all propagation types
    - OuterService: orchestrates scenarios calling InnerService
  - TxPropagationPocApplication: Spring Boot main class
- src/test/java/com/example/tx/TxPropagationTests: integration tests using PostgreSQL Testcontainers
- src/main/resources/application.yml: defaults for local run (tests override via Testcontainers)

## Prerequisites
- Java 21 installed (JAVA_HOME set)
- Maven 3.9+
- Docker running (required for Testcontainers-based tests)

## Quick Start

### Run all tests (recommended)
This will spin up a temporary PostgreSQL container and run the integration suite.

```
cd tx-propagation-poc
mvn -q -DskipTests=false test
```

You should see Testcontainers pulling postgres:16-alpine and tests passing. Logs include Spring transaction debug messages.

### Run a single test method
```
cd tx-propagation-poc
mvn -Dtest=TxPropagationTests#nested_innerThrows_onlyInnerRolledBack_outerCommits test
```

### Run the application locally (optional)
By default, application.yml points to jdbc:postgresql://localhost:5432/txdb with username/password postgres/postgres and `ddl-auto: create-drop`.

You can start a local PostgreSQL quickly:

```
docker run --rm -p 5432:5432 -e POSTGRES_PASSWORD=postgres -e POSTGRES_USER=postgres -e POSTGRES_DB=txdb --name pg-tx postgres:16-alpine
```

Then start the app:
```
cd tx-propagation-poc
mvn spring-boot:run
```

You can invoke scenarios via REST endpoints (see below).

## Use Cases Covered (Propagation Scenarios)
Below are the scenarios demonstrated by OuterService calling InnerService, with expected outcomes and corresponding test methods.

1. REQUIRED + REQUIRED (inner throws)
   - Description: Outer transaction is REQUIRED; inner also REQUIRED throws RuntimeException.
   - Expected: Single transaction; inner exception marks it rollback-only. All changes rolled back.
   - Test: `required_innerRequired_throws_rollsBackAll`

2. REQUIRED + REQUIRES_NEW (inner throws)
   - Description: Outer REQUIRED; inner starts REQUIRES_NEW and throws, caught by outer; outer continues and commits.
   - Expected: Inner transaction rolled back; outer commits its own data.
   - Persisted: Outer data only.
   - Test: `required_innerRequiresNew_throws_onlyInnerRolledBack_outerCommits`

3. REQUIRED + REQUIRES_NEW (outer throws after inner commits)
   - Description: Inner REQUIRES_NEW completes successfully; then outer throws.
   - Expected: Inner committed independently; outer transaction rolled back.
   - Persisted: Inner REQUIRES_NEW data only.
   - Test: `required_innerRequiresNew_commits_thenOuterThrows_innerStaysCommitted`

4. REQUIRED + NESTED (inner throws)
   - Description: Outer REQUIRED; inner NESTED throws and is caught, allowing outer to commit.
   - Expected: Only nested portion rolled back via savepoint; outer commits.
   - Persisted: Outer data and an explicit outer TxRecord.
   - Test: `nested_innerThrows_onlyInnerRolledBack_outerCommits`
   - Note: NESTED requires a JDBC driver/platform that supports savepoints (PostgreSQL does).

5. REQUIRED + SUPPORTS
   - Description: Inner SUPPORTS joins the existing transaction.
   - Expected: All changes participate in the outer transaction and commit.
   - Persisted: Outer Customer and SUPPORTS TxRecord.
   - Test: `supports_insideTx_worksAsPartOfOuter`

6. No Tx + MANDATORY
   - Description: Caller has no transaction; inner requires one (MANDATORY).
   - Expected: Throws IllegalTransactionStateException; nothing persisted.
   - Test: `mandatory_withoutTx_shouldThrow`

7. REQUIRED + NEVER
   - Description: Inner NEVER disallows a transaction but is invoked inside one.
   - Expected: Throws IllegalTransactionStateException; outer transaction rolls back.
   - Test: `never_insideTx_shouldThrow_andRollbackOuter`

8. REQUIRED + NOT_SUPPORTED (outer throws after inner)
   - Description: Inner NOT_SUPPORTED runs non-transactionally while outer is suspended; outer later throws.
   - Expected: Inner data is persisted immediately (outside tx); outer rollback does not affect it.
   - Persisted: Inner NOT_SUPPORTED TxRecord only.
   - Test: `notSupported_suspendsOuter_outerThrows_innerShouldPersist`

## Observing Behavior
- Enable transaction logs: application.yml already sets `org.springframework.transaction: debug`.
- Hibernate SQL is set to info; you can set `org.hibernate.SQL: debug` to see SQL statements.

## Troubleshooting
- Testcontainers needs Docker: ensure Docker Desktop is running.
- If ports are in use when running the app locally, adjust `spring.datasource.url` in `src/main/resources/application.yml`.
- Java version mismatch: Ensure `java -version` reports 21.

## Extending the POC
- Add REST endpoints in a controller to trigger OuterService methods from HTTP clients.
- Add more complex domain logic (e.g., Wallet balance transfers) to see real-world effects of propagation.


## HTTP Controller Endpoints and Swagger UI
Once the application is running (default port 8099), you can trigger scenarios via HTTP. Each endpoint returns a small JSON payload with status and counts after the call.

Base URL: http://localhost:8099/tx

Swagger UI:
- http://localhost:8099/swagger-ui/index.html
OpenAPI JSON:
- http://localhost:8099/v3/api-docs

POST endpoints (actions):
- POST /tx/required-required-inner-throws
- POST /tx/required-requires-new-inner-throws
- POST /tx/required-requires-new-outer-throws
- POST /tx/nested-inner-throws
- POST /tx/supports
- POST /tx/mandatory-no-tx
- POST /tx/never-inside-tx
- POST /tx/not-supported-outer-throws

GET endpoints (inspect state):
- GET /tx/customers
- GET /tx/records

DELETE endpoint (cleanup):
- DELETE /tx/clear

Example usage (PowerShell):
- Invoke-RestMethod -Method Delete http://localhost:8099/tx/clear | ConvertTo-Json
- Invoke-RestMethod -Method Post http://localhost:8099/tx/required-requires-new-inner-throws | ConvertTo-Json
- Invoke-RestMethod -Method Get http://localhost:8099/tx/customers | ConvertTo-Json
- Invoke-RestMethod -Method Get http://localhost:8099/tx/records | ConvertTo-Json

Note: Exceptions expected by certain scenarios are caught at the controller level so the response is always 200 OK with a status field indicating EXCEPTION when appropriate. This keeps the environment easy to test interactively.
