# Hour 1 Design Document — Rwanda ERP Backend

## 1. Problem Understanding

The Government of Rwanda requires an ERP backend with two modules:

1. Employee Management (users, roles, employment records)
2. Payroll Management (deduction configs, monthly payroll, approval workflow, notifications)

Policy update: RSSB pension contribution increased from **3%** to **6%** from January 2025.

## 2. Application Architecture

Layered architecture (Spring Boot):

1. **Presentation Layer** — REST controllers + Swagger
2. **Security Layer** — JWT filter + RBAC (`@PreAuthorize`)
3. **Service Layer** — business rules and payroll computation
4. **Persistence Layer** — Spring Data JPA repositories
5. **Infrastructure Layer** — email, DB trigger installation

## 3. Core POJOs / Entities

| Entity | Purpose |
|---|---|
| `Employee` | System user and personal profile |
| `Employment` | Professional details and base salary |
| `DeductionConfig` | Configurable tax/deduction percentages |
| `Deduction` | Monthly payroll record (pay slip data) |
| `PayrollNotification` | Message generated after payroll approval |

## 4. Security Design

- Authentication: `POST /api/auth/login` returns JWT
- Authorization: role-based endpoint restrictions
- Password storage: BCrypt hashing
- Stateless sessions (`STATELESS` policy)

### Role Matrix

| Endpoint Group | MANAGER | ADMIN | EMPLOYEE |
|---|:---:|:---:|:---:|
| Employee CRUD (create/update/delete) | Yes | No | No |
| Payroll generation | Yes | No | No |
| Payroll approval | No | Yes | No |
| View pay slips / pending | No | Yes | Yes (own) |

## 5. Endpoint Outline

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/login` | Authenticate |
| POST | `/api/employees` | Create employee |
| GET | `/api/employees/{code}` | Get employee |
| POST | `/api/employments` | Create employment |
| GET | `/api/deduction-configs` | List deduction rates |
| POST | `/api/payroll/generate` | Generate payroll |
| PUT | `/api/payroll/approve` | Approve payroll + notify |
| GET | `/api/payroll/payslip/{code}` | Pay slip details |

## 6. Payroll Computation Design

Inputs:

- Active `Employment.baseSalary`
- Active `DeductionConfig` rates

Computation service (`PayrollCalculator`):

1. Calculate allowances (housing, transport)
2. Compute gross salary
3. Compute tax/pension/medical/other from base salary
4. Validate deductions <= gross
5. Compute net salary
6. Persist `Deduction` with unique `(employee, month, year)`

## 7. Notification Design (Task 5)

1. Admin approves payroll (`pending` -> `paid`)
2. DB trigger `trg_payroll_paid_notification` inserts message into `payroll_notifications`
3. Application dispatches email using Spring Mail
4. Fallback service creates notification if trigger is unavailable (portability)

Message template:

`Dear <FIRSTNAME>, Your salary of <MONTH/YEAR> from <INSTITUTION> amounting to <AMOUNT> has been credited to your <EMPLOYEE ID> account successfully.`

## 8. Technology Choices

| Concern | Choice | Reason |
|---|---|---|
| Framework | Spring Boot | Required by brief |
| ORM | Spring Data JPA | Required by brief |
| Security | JWT + Spring Security | Required by brief |
| API Docs | springdoc-openapi | Swagger UI requirement |
| Database | H2 (dev), PostgreSQL (prod) | Fast local setup + production ready |

## 9. Implementation Plan (Hours 2–5)

1. Bootstrap project and dependencies
2. Implement entities and repositories
3. Configure JWT security and RBAC
4. Implement employee/employment APIs
5. Implement deduction config + payroll engine
6. Implement approval + trigger + email notifications
7. Seed sample data and verify Mugabo/Iratire examples
8. Document APIs and architecture
