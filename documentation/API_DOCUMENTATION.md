# SmartBiz REST API Documentation

Base URL (Local Development): `http://localhost:8080/api`
Authentication: `Authorization: Bearer <JWT_ACCESS_TOKEN>`

## Authentication (`/api/auth`)
- `POST /api/auth/register` — Register a new user (`EMPLOYEE` role, BCrypt password hashing)
- `POST /api/auth/login` — Authenticate with email/password and receive JWT token
- `POST /api/auth/forgot-password` — Generate a time-limited reset token (SHA-256 stored)
- `POST /api/auth/reset-password` — Reset password using a valid reset token
- `GET /api/auth/me` — Fetch authenticated user profile
- `PUT /api/auth/profile` — Update full name and linked employee phone
- `PUT /api/auth/change-password` — Change current password

## Departments (`/api/departments`)
- `GET /api/departments` — List all departments
- `POST /api/departments` — Create department (`ADMIN`)
- `PUT /api/departments/{id}` — Update department (`ADMIN`)
- `DELETE /api/departments/{id}` — Delete department (`ADMIN`)

## Employees (`/api/employees`)
- `GET /api/employees?search=&departmentId=&designation=&status=&page=0&size=10` — Paginated search & filters
- `GET /api/employees/designations` — Distinct job designations
- `GET /api/employees/{id}` — Employee details + task completion count
- `GET /api/employees/{id}/tasks` — Tasks assigned to employee
- `POST /api/employees` — Create employee (`ADMIN`, `MANAGER`)
- `PUT /api/employees/{id}` — Update employee (`ADMIN`, `MANAGER`)
- `DELETE /api/employees/{id}` — Delete employee (`ADMIN`)

## Customers CRM (`/api/customers`)
- `GET /api/customers?search=&customerType=&status=&accountManagerId=&page=0&size=10`
- `GET /api/customers/{id}`
- `POST /api/customers` (`ADMIN`, `MANAGER`)
- `PUT /api/customers/{id}` (`ADMIN`, `MANAGER`)
- `DELETE /api/customers/{id}` (`ADMIN`)
- `GET /api/customers/{id}/interactions` / `POST /api/customers/{id}/interactions`
- `GET /api/customers/{id}/leads` / `GET /api/customers/{id}/deals`

## Leads & Scoring (`/api/leads`)
- `GET /api/leads?search=&status=&priority=&assignedToId=&page=0&size=10`
- `POST /api/leads` (`ADMIN`, `MANAGER`)
- `PUT /api/leads/{id}` (`ADMIN`, `MANAGER`)
- `DELETE /api/leads/{id}` (`ADMIN`)
- `PUT /api/leads/{id}/assign` (`ADMIN`, `MANAGER`)
- `PUT /api/leads/{id}/status`
- `POST /api/leads/{id}/convert` (`ADMIN`, `MANAGER`) — Converts lead to Customer (deduplicated by email) + optional Deal
- `GET /api/leads/{id}/activities` / `POST /api/leads/{id}/activities`

## Sales & Deals (`/api/deals`)
- `GET /api/deals?search=&stage=&salesRepId=&customerId=&page=0&size=10`
- `POST /api/deals` (`ADMIN`, `MANAGER`)
- `PUT /api/deals/{id}` (`ADMIN`, `MANAGER`)
- `DELETE /api/deals/{id}` (`ADMIN`)
- Note: Only `WON` deals are included in recognized revenue metrics.

## Projects (`/api/projects`)
- `GET /api/projects?search=&status=&managerId=&page=0&size=10`
- `POST /api/projects` (`ADMIN`, `MANAGER`)
- `PUT /api/projects/{id}` (`ADMIN`, `MANAGER`)
- `DELETE /api/projects/{id}` (`ADMIN`)
- `POST /api/projects/{id}/members` / `DELETE /api/projects/{id}/members/{employeeId}` (`ADMIN`, `MANAGER`)

## Tasks (`/api/tasks`)
- `GET /api/tasks?search=&status=&priority=&projectId=&assignedToId=&overdueOnly=false&page=0&size=10`
- `POST /api/tasks` (`ADMIN`, `MANAGER`)
- `PUT /api/tasks/{id}` (Employees can update status of their own assigned tasks; Admins/Managers can edit all fields)
- `DELETE /api/tasks/{id}` (`ADMIN`, `MANAGER`)
- `POST /api/tasks/check-deadlines` (`ADMIN`, `MANAGER`)

## Dashboard, Analytics & Reports
- `GET /api/dashboard/summary`, `/revenue`, `/sales`, `/leads`, `/employees`, `/upcoming-deadlines`, `/recent-activities`
- `GET /api/analytics/revenue`, `/sales`, `/customers`, `/projects`, `/tasks`, `/departments`, `/employees` (`ADMIN`, `MANAGER`)
- `GET /api/reports/revenue`, `/employees`, `/projects`, `/sales` (`ADMIN`, `MANAGER`)
- `GET /api/reports/export?module=revenue&format=pdf|excel&startDate=&endDate=&departmentId=` (`ADMIN`, `MANAGER`)

## Notifications & Audit Logs
- `GET /api/notifications` / `GET /api/notifications/unread-count`
- `PUT /api/notifications/{id}/read` / `PUT /api/notifications/read-all`
- `DELETE /api/notifications/{id}`
- `GET /api/audit-logs?moduleName=&actionType=&search=&page=0&size=20` (`ADMIN` only)
