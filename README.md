<h1 align="center">Expense Tracker</h1>

<p align="center">
  A personal finance app with a REST API, reporting engine and built-in dashboard.<br>
  <b>Java 17 &middot; Spring Boot 3 &middot; Hibernate/JPA &middot; MySQL / H2 &middot; Maven</b>
</p>

<p align="center">
  <img alt="Java 17" src="https://img.shields.io/badge/Java-17+-orange">
  <img alt="Spring Boot 3.3" src="https://img.shields.io/badge/Spring%20Boot-3.3-6db33f">
  <img alt="Database" src="https://img.shields.io/badge/DB-H2%20%7C%20MySQL-blue">
  <img alt="Build" src="https://img.shields.io/badge/build-Maven-c71a36">
  <!-- After pushing to GitHub, replace USER/REPO to show the CI badge:
  <img alt="CI" src="https://github.com/USER/REPO/actions/workflows/build.yml/badge.svg"> -->
</p>

<!-- Add a screenshot of the dashboard here:
<p align="center"><img src="docs/dashboard.png" alt="Dashboard" width="850"></p>
-->

---

## Table of contents
1. [Overview](#overview)
2. [Features](#features)
3. [Tech stack](#tech-stack)
4. [Architecture](#architecture)
5. [Getting started](#getting-started)
6. [API reference](#api-reference)
7. [Validation and business rules](#validation-and-business-rules)
8. [Testing](#testing)
9. [Design decisions](#design-decisions)
10. [Roadmap](#roadmap)

## Overview
Expense Tracker lets you record income and expenses, group them into categories, filter them by type, category and date range, and turn them into reports: totals, spending by category, a month-by-month view and a CSV export.

It runs with **zero setup** (embedded H2 database, demo data, web dashboard at `/`) and switches to **MySQL** with a single profile flag.

## Features
| Area | Details |
|------|---------|
| Transactions | Create, read, update, delete; income or expense; notes; date |
| Categories | Create, rename, delete; unique names (case-insensitive); default set seeded on first run |
| Filtering | Type, category and date range combined dynamically with JPA `Specification` |
| Reports | Income / expense / balance summary, spending by category with percentages, 12-month report, CSV export |
| Data integrity | `BigDecimal` money (2 decimals), Bean Validation, deletion of in-use categories blocked |
| Error handling | One global handler returning consistent JSON for 400 / 404 / 409 |
| UI | Single-page dashboard served from `static/` (no Node or build step) |
| Quality | MockMvc integration tests, GitHub Actions CI (`mvn verify`) |
| Security detail | CSV export neutralises spreadsheet formula injection (`=`, `+`, `-`, `@`) |

## Tech stack
- **Language / runtime:** Java 17+
- **Framework:** Spring Boot 3.3 (Spring Web, Spring Data JPA, Bean Validation)
- **ORM:** Hibernate (JPA), JPQL constructor projections, Criteria-based Specifications
- **Database:** H2 file database (default) or MySQL 8 (`mysql` profile)
- **Testing:** JUnit 5, Spring Boot Test, MockMvc
- **Build / CI:** Maven, GitHub Actions

## Architecture
```mermaid
flowchart LR
    UI[Dashboard<br/>static/index.html] -->|fetch JSON| C
    CLI[curl / Postman] --> C
    subgraph Spring Boot
      C[Controllers<br/>Category, Transaction, Report] --> S[Services<br/>business rules, mapping to DTOs]
      S --> R[Repositories<br/>Spring Data JPA]
      C -.errors.-> E[GlobalExceptionHandler]
    end
    R --> DB[(H2 / MySQL)]
```

**Data model**
```mermaid
erDiagram
    CATEGORIES ||--o{ TRANSACTIONS : "has"
    CATEGORIES {
        bigint id PK
        varchar name UK
    }
    TRANSACTIONS {
        bigint id PK
        varchar title
        decimal amount
        varchar transaction_type "INCOME or EXPENSE"
        date transaction_date
        varchar notes
        bigint category_id FK
        timestamp created_at
    }
```

**Package layout**
```
src/main/java/com/codec/expensetracker
  controller/   REST endpoints (thin, no business logic)
  service/      CategoryService, TransactionService, ReportService
  repository/   Spring Data repositories, Specifications, JPQL aggregates
  model/        Category, Transaction, TransactionType
  dto/          Immutable request / response records
  exception/    NotFoundException, ConflictException, GlobalExceptionHandler
  config/       DataSeeder (default categories + optional demo data)
src/main/resources/
  application.properties          default (H2)
  application-mysql.properties    MySQL profile
  static/index.html               dashboard
src/test/java/...                 MockMvc integration tests
```

## Getting started

### Prerequisites
- JDK 17 or newer (`java -version`)
- Maven 3.8+ (`mvn -version`), or an IDE with Maven support (IntelliJ IDEA, Eclipse, VS Code)

### Run with the embedded database (recommended)
```bash
git clone <your-repo-url>
cd expense-tracker
mvn spring-boot:run
```
Then open:
- Dashboard: http://localhost:8080
- H2 console (optional): http://localhost:8080/h2-console
  - JDBC URL `jdbc:h2:file:./data/expensetracker`, user `sa`, empty password

Data is stored in `./data` and survives restarts. Delete that folder to reset.

### Run with MySQL
1. Make sure MySQL is running (the `expensetracker` database is created automatically).
2. Start the app with the `mysql` profile:
```bash
# macOS / Linux
export DB_USERNAME=root
export DB_PASSWORD=your_password
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```
```powershell
# Windows PowerShell
$env:DB_USERNAME="root"; $env:DB_PASSWORD="your_password"
mvn spring-boot:run "-Dspring-boot.run.profiles=mysql"
```

### Build a runnable jar
```bash
mvn clean package
java -jar target/expense-tracker-1.0.0.jar
```

### Configuration
| Property | Default | Purpose |
|----------|---------|---------|
| `server.port` | `8080` | HTTP port |
| `app.seed-demo-data` | `true` | Insert three months of sample transactions on first start (default categories are always created) |
| `spring.datasource.*` | H2 file DB | Database connection (overridden by the `mysql` profile) |

## API reference
Base URL: `http://localhost:8080`. All dates use `yyyy-MM-dd`. Amounts are decimal numbers.

### Categories
| Method | Endpoint | Body | Success |
|--------|----------|------|---------|
| GET | `/api/categories` | - | `200` list, sorted by name |
| POST | `/api/categories` | `{"name":"Travel"}` | `201` |
| PUT | `/api/categories/{id}` | `{"name":"Trips"}` | `200` |
| DELETE | `/api/categories/{id}` | - | `204` (`409` if transactions use it) |

### Transactions
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/transactions` | Optional filters: `type` (`INCOME`/`EXPENSE`), `categoryId`, `from`, `to`. Newest first |
| GET | `/api/transactions/{id}` | One transaction |
| POST | `/api/transactions` | Create (`201`) |
| PUT | `/api/transactions/{id}` | Replace fields (`200`) |
| DELETE | `/api/transactions/{id}` | Delete (`204`) |

Request body:
```json
{
  "title": "Groceries",
  "amount": 54.20,
  "type": "EXPENSE",
  "date": "2026-01-15",
  "categoryId": 1,
  "notes": "Weekly shop"
}
```
Response:
```json
{
  "id": 12,
  "title": "Groceries",
  "amount": 54.20,
  "type": "EXPENSE",
  "date": "2026-01-15",
  "categoryId": 1,
  "categoryName": "Food",
  "notes": "Weekly shop"
}
```

### Reports
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/reports/summary?from=&to=` | Totals for a period (both dates optional) |
| GET | `/api/reports/by-category?type=EXPENSE&from=&to=` | Totals and share per category (`type` defaults to `EXPENSE`) |
| GET | `/api/reports/monthly?year=2026` | 12 rows, one per month (year defaults to current) |
| GET | `/api/reports/export?from=&to=` | CSV download (`transactions.csv`) |

Summary response:
```json
{
  "from": "2026-01-01",
  "to": "2026-01-31",
  "totalIncome": 4000.00,
  "totalExpense": 1531.80,
  "balance": 2468.20,
  "transactionCount": 6
}
```
By-category response:
```json
[
  { "category": "Rent", "total": 1200.00, "percentage": 78.3 },
  { "category": "Food", "total": 180.50,  "percentage": 11.8 }
]
```

### Error format
Every error returns the same shape:
```json
{
  "timestamp": "2026-01-15T10:15:30.123Z",
  "status": 400,
  "error": "Bad Request",
  "message": "amount: amount must be at least 0.01"
}
```
| Status | When |
|--------|------|
| 400 | Validation failure, malformed JSON, bad date / enum value, `from` after `to` |
| 404 | Transaction or category not found |
| 409 | Duplicate category name, deleting a category that is in use |

### Try it
```bash
curl http://localhost:8080/api/categories

curl -X POST http://localhost:8080/api/transactions \
  -H "Content-Type: application/json" \
  -d '{"title":"Coffee","amount":3.50,"type":"EXPENSE","date":"2026-01-15","categoryId":1}'

curl "http://localhost:8080/api/reports/summary?from=2026-01-01&to=2026-01-31"
curl -o transactions.csv http://localhost:8080/api/reports/export
```

## Validation and business rules
- `title`: required, max 120 characters
- `amount`: required, at least `0.01`, up to 10 integer digits and 2 decimals
- `type`: required, `INCOME` or `EXPENSE`
- `date`: required, `yyyy-MM-dd`
- `categoryId`: required and must exist
- `notes`: optional, max 500 characters
- Category names are unique ignoring case; a category with transactions cannot be deleted

## Testing
```bash
mvn test
```
The integration tests start the full Spring context on an in-memory H2 database and cover the summary, category and monthly reports, validation errors (400), duplicate categories (409), deleting a category in use (409), unknown ids (404) and the CSV header.

## Design decisions
- **DTO records instead of exposing entities**: stable API contract, no lazy-loading surprises.
- **Services own the transaction boundary and DTO mapping**, so `spring.jpa.open-in-view` is disabled.
- **JPA Specifications for filters**: optional filters combine without a combinatorial explosion of repository methods or fragile `:param is null` queries.
- **`BigDecimal` with scale 2** everywhere money is handled; sums are computed in the database with JPQL.
- **Seeding via `CommandLineRunner`**: first run is instantly usable, and demo data can be switched off with one property.
- **Same code on H2 and MySQL**: no vendor-specific SQL, so profiles differ only in connection settings.

## Roadmap
- Edit transactions from the dashboard UI
- Authentication (Spring Security + JWT) with per-user data
- Monthly budgets and over-budget alerts
- Pagination and sorting for the transactions endpoint
- Docker Compose with MySQL
- OpenAPI / Swagger documentation

## License
Released for learning and portfolio use. Add a license of your choice (for example MIT) before reusing commercially.

## Author
**Your Name** - [GitHub](https://github.com/your-username) - [LinkedIn](https://www.linkedin.com/in/your-profile)
#   E x p e n s e T r a c k e r  
 