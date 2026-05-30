# Rwanda Government ERP Backend

Enterprise Resource Planning backend for the **Government of Rwanda**, implementing:

- **Module A:** Employee Management System
- **Module B:** Payroll Management System (with **RSSB pension rate 6%** effective January 2025)

## Technology Stack

- Java 17
- Spring Boot 3.3
- Spring Data JPA
- Spring Security + JWT
- H2 (development) / PostgreSQL (production-ready)
- Swagger OpenAPI
- Spring Mail

## System Flow Diagram

```mermaid
flowchart TD
    A[Client / Postman / Swagger] --> B[REST Controllers]
    B --> C[Service Layer]
    C --> D[Spring Data JPA Repositories]
    D --> E[(Database)]

    A --> F[JWT Authentication Filter]
    F --> G[Security Context + RBAC]

    C --> H[Payroll Calculator]
    H --> I[Deduction Config Rates]

    J[Admin Approve Payroll] --> K[Update Deduction Status pending to paid]
    K --> L[(DB Trigger: trg_payroll_paid_notification)]
    L --> M[payroll_notifications table]
    M --> N[Email Service]
    N --> O[Employee Email]
```

## Database ERD (Core Tables)

```mermaid
erDiagram
    EMPLOYEES ||--o{ EMPLOYEE_ROLES : has
    EMPLOYEES ||--o{ EMPLOYMENTS : has
    EMPLOYEES ||--o{ DEDUCTIONS : receives
    EMPLOYMENTS ||--o{ DEDUCTIONS : generates
    DEDUCTIONS ||--o| PAYROLL_NOTIFICATIONS : triggers

    EMPLOYEES {
        bigint id PK
        string code UK
        string first_name
        string last_name
        string email UK
        string password
        string mobile
        date date_of_birth
        string status
    }

    EMPLOYMENTS {
        bigint id PK
        string code UK
        bigint employee_id FK
        string department
        string position
        decimal base_salary
        string status
        date joining_date
    }

    DEDUCTIONS {
        bigint id PK
        string code UK
        bigint employee_id FK
        bigint employment_id FK
        decimal gross_salary
        decimal net_salary
        int month
        int year
        string status
    }

    DEDUCTION_CONFIGS {
        bigint id PK
        string deduction_type UK
        decimal percentage
        boolean active
    }
```

## Payroll Formulas

**Gross Salary** = Base Salary + Housing + Transport

**Net Salary** = Gross Salary - (Employee Tax + Pension + Medical Insurance + Other Deductions)

Each percentage deduction is applied on **Base Salary**.

### Sample (Employee 123 - Mugabo)

| Field | Value |
|---|---:|
| Base Salary | 70,000 |
| Housing (14%) | 9,800 |
| Transport (14%) | 9,800 |
| Gross | 89,600 |
| Tax (30%) | 21,000 |
| Pension (6%) | 4,200 |
| Medical (5%) | 3,500 |
| Others/Cash Advance (5%) | 3,500 |
| Net | 57,400 |

## Role-Based Access Control

| Role | Permissions |
|---|---|
| `ROLE_MANAGER` | Process salary, add/manage employees and employments |
| `ROLE_ADMIN` | View records, approve payroll, view pending payments, pay slips |
| `ROLE_EMPLOYEE` | View own details, pending payments, pay slips |

## API Endpoints

### Authentication
- `POST /api/auth/login` - Login and receive JWT

### Employees
- `POST /api/employees/register` - Public registration
- `POST /api/employees` - Create employee (Manager)
- `GET /api/employees` - List employees (Manager/Admin)
- `GET /api/employees/{code}` - Get employee
- `PUT /api/employees/{code}` - Update employee (Manager)
- `DELETE /api/employees/{code}` - Delete employee (Manager)

### Employments
- `POST /api/employments` - Create employment (Manager)
- `GET /api/employments` - List employments
- `GET /api/employments/{code}` - Get employment
- `PUT /api/employments/{code}` - Update employment
- `DELETE /api/employments/{code}` - Delete employment

### Deduction Configuration
- `POST /api/deduction-configs` - Create rate config (Manager)
- `GET /api/deduction-configs` - List configs
- `PUT /api/deduction-configs/{id}` - Update config

### Payroll
- `POST /api/payroll/generate` - Generate monthly payroll (Manager)
- `PUT /api/payroll/approve` - Approve payroll pending to paid (Admin)
- `GET /api/payroll?month=6&year=2025` - View payroll by period
- `GET /api/payroll/pending` - Pending salary payments
- `GET /api/payroll/payslip/{code}` - Pay slip details
- `GET /api/payroll/employee/{employeeCode}` - Employee pay slips

## Swagger UI

After startup:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/api-docs`

Use **Authorize** with: `Bearer <JWT_TOKEN>`

## PostgreSQL Setup

Create the database first:

```sql
CREATE DATABASE erpdb;
```

Configured credentials in `application.properties`:

- username: `postgres`
- password: `mami`
- url: `jdbc:postgresql://localhost:5432/erpdb`

## Run the Application

```bash
mvn spring-boot:run
```

Run tests:

```bash
mvn test
```

## Seeded Demo Accounts

| Role | Email | Password |
|---|---|---|
| Manager | manager@gov.rw | Password@123 |
| Admin | admin@gov.rw | Password@123 |
| Employee (123 Mugabo) | mugabo@gov.rw | Password@123 |
| Employee (224 Iratire) | iratire@gov.rw | Password@123 |

## Quick Demo Flow (Postman)

1. Login as manager (`POST /api/auth/login`)
2. Generate payroll:
   ```json
   POST /api/payroll/generate
   { "month": 6, "year": 2025 }
   ```
3. Login as admin
4. Approve payroll:
   ```json
   PUT /api/payroll/approve
   { "month": 6, "year": 2025 }
   ```
5. Verify notifications in `payroll_notifications` table from PostgreSQL:
   ```sql
   SELECT * FROM payroll_notifications ORDER BY id DESC;
   ```

## Business Rules Implemented

- Pension updated to **6%** (RSSB policy, January 2025)
- Only **active** employees with **active** employment included in payroll
- Duplicate payroll blocked for same employee/month/year
- Total deductions cannot exceed gross salary
- Payroll approval changes status from `pending` to `paid`
- Database trigger creates notification records; email service dispatches messages

## Project Structure

```
src/main/java/com/rwanda/erp/
├── auth/           # Login + JWT response
├── config/         # Security, OpenAPI, seed data, DB trigger
├── deduction/      # Deduction rate configuration
├── employee/       # Employee CRUD
├── employment/     # Employment CRUD
├── payroll/        # Payroll generation and pay slips
├── notification/   # Payroll notification + email
└── security/       # JWT filter and user details
```
