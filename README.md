# Library Management REST API

A Quarkus REST API for managing a small library — book CRUD, borrowing/returning, and business rules.

## Requirements

- JDK 25+
- Maven (or use the provided `./mvnw`)

## Quick Start

```bash
./mvnw quarkus:dev
```

The app starts on http://localhost:8080 with an in-memory H2 database pre-seeded with 3 members and 3 books.

## Running with PostgreSQL

```bash
docker-compose up -d
./mvnw quarkus:dev -Dquarkus.profile=postgres
```

## Running Tests

Unit tests run against H2 in-memory. Integration tests run the same tests against a real PostgreSQL container via Testcontainers.

```bash
# H2 unit tests only (fast, no Docker needed)
./mvnw test

# H2 unit tests + PostgreSQL integration tests (requires Docker)
./mvnw clean verify -Dpostgres-it
```

## API Endpoints

Example HTTP requests for all endpoints are available in `requests.http` (compatible with IntelliJ HTTP Client, VS Code REST Client, etc.).

### Books (`/api/books`)

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/api/books` | Create a book (201) |
| `GET` | `/api/books?page=0&size=20` | List books (paginated, max size 100) |
| `GET` | `/api/books/{id}` | Get book by ID |
| `PUT` | `/api/books/{id}` | Update book |
| `DELETE` | `/api/books/{id}` | Delete book (409 if active loans) |
| `GET` | `/api/books/search?author=&title=` | Search by author and/or title |

### Loans (`/api/loans`)

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/api/loans` | Borrow a book (201) |
| `POST` | `/api/loans/{id}/return` | Return a book |
| `GET` | `/api/loans?memberId=` | List active loans for member |

## Business Rules

- Max 3 active loans per member
- Cannot borrow if no copies available
- ISBN must be unique and valid (ISBN-10 or ISBN-13 with check digit)
- Cannot delete a book with active loans
- Loan period is 14 days (due date auto-calculated)
- Page size capped at 100

## Error Responses

All errors return a consistent JSON shape:

```json
{
  "error": "Book not found",
  "status": 404
}
```

| Status | When |
|--------|------|
| 400 | Validation error (missing/invalid fields) |
| 404 | Resource not found |
| 409 | Business rule violation (duplicate ISBN, no copies, max loans, etc.) |

## API Docs

- Swagger UI: http://localhost:8080/q/swagger-ui
- OpenAPI spec: http://localhost:8080/q/openapi
- Static spec is auto-generated at `src/main/resources/openapi/openapi.yaml` on every build

## Seed Data

**Members:**
| ID | Name | Email |
|----|------|-------|
| 1 | Ana Novak | ana.novak@email.si |
| 2 | Marko Kralj | marko.kralj@email.si |
| 3 | Maja Zupan | maja.zupan@email.si |

**Books:**
| ID | Title | Author | ISBN |
|----|-------|--------|------|
| 1 | Prestopna leta | Suzana Tratnik | 978-961-241-958-5 |
| 2 | Tožibabe | Suzana Tratnik | 978-961-6597-23-4 |
| 3 | Otroci brezdomskih staršev | Maja Novak | 978-961-00-1234-4 |
