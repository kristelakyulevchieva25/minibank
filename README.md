# Minibank

A simple banking REST API built with Java 17 and Spring Boot. It is a mentorship project (SAP Labs Bulgaria Mentorship
Program 2026).

## Tech stack

- Java 17, Spring Boot 4.1.2 (Maven)
- Spring Data JPA, PostgreSQL (Docker)
- Lombok
- JUnit 5, Mockito, MockMvc, H2 (tests only)
- JaCoCo for test coverage

## Run locally

1. Start the PostgreSQL container (port 5434):

   ```
   docker run --name minibank-db -e POSTGRES_USER=minibank -e POSTGRES_PASSWORD=minibank -e POSTGRES_DB=minibank -p 5434:5432 -d postgres:17
   ```

   The next time, start it with `docker start minibank-db`.

2. Start the application:

   ```
   ./mvnw spring-boot:run
   ```

   The password can be overridden with the `DB_PASSWORD` environment variable.

## Run tests

```
./mvnw clean test
```

Tests use an in-memory H2 database (`test` profile), so Docker is not needed. The coverage report is in
`target/site/jacoco/index.html`.

## Current API

| Method | Path             | Description                                     |
|--------|------------------|-------------------------------------------------|
| POST   | `/accounts`      | Create an account for a user (`userId`, `type`) |
| GET    | `/accounts/{id}` | Get an account by id                            |
| GET    | `/accounts`      | List all accounts                               |
| POST   | `/accounts/{id}/deposit`  | Add money to an account (`amount`)      |
| POST   | `/accounts/{id}/withdraw` | Take money from an account (`amount`)   |

## Data model

- `users`: email, password hash, full name, role (USER, ADMIN), locked, failed login attempts
- `accounts`: account number, balance, type, status, owner, freeze fields
- `transactions`: from account, to account, amount, type, status

## Planned

Authentication (register, login with JWT, logout, refresh), user management, account freeze and unfreeze, transfers,
transaction history, admin endpoints.C