# Expense Tracker – Personal Finance Management System

A full-stack personal finance management application built using **Java 17, Spring Boot 3, Hibernate, Spring Data JPA, and MySQL/H2**.

Track income and expenses, manage categories, analyze spending patterns, and generate financial reports through a built-in web dashboard and REST API.

## Key Features

- **Transaction Management:** Create, view, update, and delete income and expense records.
- **Category Management:** Create, rename, and manage transaction categories with duplicate-name protection.
- **Advanced Filtering:** Filter transactions by type, category, and date range.
- **Financial Dashboard:** View total income, expenses, and available balance.
- **Spending Analytics:** Analyze expenses by category with percentage breakdowns.
- **Monthly Reports:** Generate a 12-month financial overview.
- **CSV Export:** Export transaction records for external analysis.
- **Data Validation:** Validate transaction amounts, dates, titles, and categories.
- **Global Exception Handling:** Consistent JSON error responses for invalid requests and conflicts.
- **Persistent Storage:** H2 file database by default, with MySQL support.
- **Automated Testing:** Integration testing using JUnit 5 and MockMvc.
- **Continuous Integration:** GitHub Actions workflow for automated build verification.

## Technology Stack

| Category | Technologies |
|---|---|
| Language | Java 17 |
| Backend | Spring Boot 3.3 |
| API | Spring Web, REST |
| ORM | Spring Data JPA, Hibernate |
| Database | H2, MySQL 8 |
| Querying | JPQL, JPA Specifications |
| Validation | Jakarta Bean Validation |
| Testing | JUnit 5, MockMvc |
| Build Tool | Maven |
| CI/CD | GitHub Actions |
| Frontend | HTML, CSS, JavaScript |

## Application Architecture

```text
                  Web Dashboard
                       |
                  REST API
                       |
                 Controllers
                       |
                   Services
                       |
                  Repositories
                       |
                  H2 / MySQL
```

The application follows a layered architecture, separating API handling, business logic, data access, and database operations.

## Project Structure

```text
src/
├── main/
│   ├── java/com/codec/expensetracker/
│   │   ├── controller/
│   │   ├── service/
│   │   ├── repository/
│   │   ├── model/
│   │   ├── dto/
│   │   ├── exception/
│   │   └── config/
│   └── resources/
│       ├── application.properties
│       ├── application-mysql.properties
│       └── static/
│           └── index.html
└── test/
    └── java/
        └── Integration Tests
```

## Getting Started

### Prerequisites

- JDK 17 or newer
- Maven 3.8+
- IntelliJ IDEA, Eclipse, or VS Code (optional)

### 1. Clone the repository

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
cd expense-tracker
```

### 2. Run the application

```bash
mvn spring-boot:run
```

Open the application:

`http://localhost:8080`

The application uses an embedded H2 database by default. No separate database installation is required.

### 3. H2 Database Console

`http://localhost:8080/h2-console`

- JDBC URL: `jdbc:h2:file:./data/expensetracker`
- Username: `sa`
- Password: Empty by default.

Transaction data persists across application restarts.

## MySQL Configuration

The application also supports MySQL 8.

**Windows PowerShell:**

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="YOUR_LOCAL_DB_PASSWORD"

mvn spring-boot:run "-Dspring-boot.run.profiles=mysql"
```

**Linux/macOS:**

```bash
export DB_USERNAME=root
export DB_PASSWORD=YOUR_LOCAL_DB_PASSWORD

mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

Keep database credentials in environment variables. Never commit real passwords to GitHub.

## REST API Reference

Base URL: `http://localhost:8080`

### Category Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/categories` | Retrieve all categories |
| POST | `/api/categories` | Create a category |
| PUT | `/api/categories/{id}` | Update a category |
| DELETE | `/api/categories/{id}` | Delete a category |

### Transaction Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/transactions` | Retrieve transactions |
| GET | `/api/transactions/{id}` | Retrieve a specific transaction |
| POST | `/api/transactions` | Create a transaction |
| PUT | `/api/transactions/{id}` | Update a transaction |
| DELETE | `/api/transactions/{id}` | Delete a transaction |

**Supported filters:**
- `type`: INCOME or EXPENSE
- `categoryId`: Filter by category
- `from`: Starting date
- `to`: Ending date

### Financial Reports

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/reports/summary?from=&to=` | Income, expenses, and balance |
| GET | `/api/reports/by-category?type=EXPENSE&from=&to=` | Category-wise spending |
| GET | `/api/reports/monthly?year=2026` | Monthly financial report |
| GET | `/api/reports/export?from=&to=` | Export transactions as CSV |

## Example API Request

Create an expense:

```http
POST /api/transactions
Content-Type: application/json
```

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

## Validation and Business Rules

- Transaction title is required and limited to 120 characters.
- Amount must be at least 0.01 and supports two decimal places.
- Transaction type must be INCOME or EXPENSE.
- Transaction date must follow `yyyy-MM-dd`.
- Every transaction must belong to an existing category.
- Category names are unique, ignoring case.
- Categories containing transactions cannot be deleted.

## Testing and Build

Run integration tests:

```bash
mvn test
```

Build the application:

```bash
mvn clean package
```

Run the generated JAR:

```bash
java -jar target/expense-tracker-1.0.0.jar
```

## Engineering Highlights

- Implemented dynamic filtering using JPA Specifications.
- Used `BigDecimal` for accurate financial calculations.
- Applied DTO records to maintain a clean API contract.
- Used JPQL aggregation for database-level financial reporting.
- Implemented centralized validation and exception handling.
- Added CSV formula-injection protection during exports.
- Configured automated integration testing through GitHub Actions.

## Future Enhancements

- User authentication and authorization using Spring Security and JWT.
- Personal monthly budgets and spending alerts.
- Pagination and sorting for transaction records.
- Docker Compose integration with MySQL.
- API documentation using Swagger/OpenAPI.

## Resume Highlights

- Developed a personal finance management system using Java 17 and Spring Boot, featuring income and expense tracking, category management, and RESTful APIs.
- Implemented financial reporting with JPQL aggregation, dynamic filtering using JPA Specifications, and CSV export functionality.
- Built a dashboard for financial summaries and spending analytics with persistent H2/MySQL database support.
- Added MockMvc integration tests and GitHub Actions CI for automated build verification.

## Author

**Abhijeet Yadav**

- GitHub: https://github.com/abhijeetyadav37

**Project:** Expense Tracker – Personal Finance Management System
