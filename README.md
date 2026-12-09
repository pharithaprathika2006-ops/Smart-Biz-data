<<<<<<< HEAD
# SmartBiz – Business Management & Analytics Platform

SmartBiz is an enterprise full-stack business management and analytics platform built with **React + Vite**, **Java 21 + Spring Boot 3**, and **MySQL 8**. It centralizes employee management, CRM, lead scoring & conversion, deal revenue tracking, project & task execution, in-app notifications, business analytics, PDF/Excel reporting, and role-based audit logging.

---

## 1. Technology Stack

- **Frontend:** HTML5, CSS3, JavaScript, React 19, Vite, React Router DOM, Axios, Chart.js (`react-chartjs-2`), React Icons
- **Backend:** Java 21, Spring Boot 3.3.5, Spring Web, Spring Data JPA (Hibernate), Spring Security, JWT (`jjwt 0.12.6`), Bean Validation, OpenPDF, Apache POI, Maven
- **Database:** MySQL 8 (`smartbiz_db`)

---

## 2. Project Structure

```text
SmartBiz/
├── database/
│   ├── schema.sql                # Normalized 12-table MySQL 8 DDL
│   └── seed.sql                  # Sample organizational dataset
├── documentation/
│   └── API_DOCUMENTATION.md      # Full REST API reference
├── smartbiz-backend/             # Java 21 + Spring Boot 3 Maven project
│   ├── pom.xml
│   ├── .env.example
│   └── src/
│       ├── main/java/com/smartbiz/
│       │   ├── config/           # Security, CORS, Lead scoring config
│       │   ├── controller/       # REST controllers for all modules
│       │   ├── dto/              # Validated request & response records
│       │   ├── entity/           # 12 JPA entities + enums
│       │   ├── exception/        # Centralized RestControllerAdvice
│       │   ├── mapper/           # Entity-to-DTO mapper
│       │   ├── repository/       # Spring Data JPA + analytics queries
│       │   ├── security/         # JWT filter, token provider, UserDetails
│       │   ├── service/          # Service interfaces & implementations
│       │   └── util/             # Code generator & SecurityUtils
│       ├── main/resources/application.properties
│       └── test/                 # JUnit 5 + MockMvc integration tests
├── smartbiz-frontend/            # React + Vite frontend
│   ├── .env.example
│   ├── package.json
│   ├── vite.config.js
│   └── src/
│       ├── components/           # Sidebar, Navbar, DataTable, Modal, Charts
│       ├── context/              # AuthContext, ToastContext
│       ├── layouts/              # AppLayout
│       ├── pages/                # All 16 functional pages
│       ├── routes/               # ProtectedRoute (RBAC)
│       ├── services/             # Axios client, tokenStore, smartbizApi
│       └── utils/                # Formatters & error extractors
└── README.md
```

---

## 3. Prerequisites

- **Java Development Kit (JDK) 21**
- **Apache Maven 3.9+**
- **MySQL Server 8.0+** (and MySQL Workbench)
- **Node.js 20+** and **npm**
- **Visual Studio Code** (recommended extensions: *Extension Pack for Java*, *Spring Boot Extension Pack*, *ES7+ React/Redux/React-Native snippets*)

---

## 4. Database Setup (MySQL 8)

Run the following commands in MySQL CLI or MySQL Workbench:

```sql
CREATE USER IF NOT EXISTS 'smartbiz_user'@'localhost' IDENTIFIED BY 'YourStrongPassword123!';
GRANT ALL PRIVILEGES ON smartbiz_db.* TO 'smartbiz_user'@'localhost';
FLUSH PRIVILEGES;
```

Then initialize the schema and optional sample seed data from Windows PowerShell:

```powershell
cd SmartBiz
mysql -u root -p < database/schema.sql
mysql -u root -p < database/seed.sql
```

---

## 5. Running Locally in VS Code (Windows PowerShell)

### Step 1: Open in VS Code
```powershell
code SmartBiz
```

### Step 2: Configure & Start Spring Boot Backend (`http://localhost:8080`)
Open a PowerShell terminal in `SmartBiz/smartbiz-backend`:

```powershell
cd SmartBiz/smartbiz-backend

$env:DB_HOST="localhost"
$env:DB_PORT="3306"
$env:DB_NAME="smartbiz_db"
$env:DB_USERNAME="smartbiz_user"
$env:DB_PASSWORD="YourStrongPassword123!"
$env:SMARTBIZ_JWT_SECRET="replace-with-a-long-random-64-char-local-jwt-secret-key-string"
$env:CORS_ALLOWED_ORIGINS="http://localhost:5173"

mvn spring-boot:run
```

### Step 3: Configure & Start React Frontend (`http://localhost:5173`)
Open a second PowerShell terminal in `SmartBiz/smartbiz-frontend`:

```powershell
cd SmartBiz/smartbiz-frontend
Copy-Item .env.example .env
npm install
npm run dev
```

Access the application at: **http://localhost:5173**

---

## 6. Sample Seeded Demo Accounts (Local Testing Only)

If you loaded `database/seed.sql`, the sample demo password for all three accounts is `SmartBiz@123`. **Change or remove these accounts before any shared or production deployment.**

| Role | Email | Permissions |
|---|---|---|
| `ADMIN` | `admin@smartbiz.local` | Full access including Audit Logs & Departments |
| `MANAGER` | `manager@smartbiz.local` | Employees, CRM, Leads, Sales, Projects, Tasks, Analytics, Reports |
| `EMPLOYEE` | `employee@smartbiz.local` | Assigned tasks, projects, notifications, and profile |

---

## 7. Running Tests

### Backend Tests (JUnit 5 + Spring Boot Test + H2)
```powershell
cd SmartBiz/smartbiz-backend
mvn test
```

### Frontend Component & Validation Tests (Vitest)
```powershell
cd SmartBiz/smartbiz-frontend
npm test
```

---

## 8. Deployment Preparation

1. **MySQL Hosting:** Provision managed MySQL 8 (Amazon RDS, Azure Database for MySQL, or Cloud SQL), apply `database/schema.sql`, and enforce TLS (`DB_USE_SSL=true`). Consider Flyway/Liquibase for future schema migrations.
2. **Backend Deployment:** Build an executable JAR (`mvn clean package -DskipTests`) and deploy behind HTTPS. Provide `DB_*`, `SMARTBIZ_JWT_SECRET` (minimum 256-bit cryptographically random secret), and `CORS_ALLOWED_ORIGINS` (your exact frontend origin) via environment variables. Keep `smartbiz.auth.expose-reset-token-in-dev=false`.
3. **Frontend Deployment:** Set `VITE_API_BASE_URL=https://api.yourdomain.com/api`, run `npm run build`, and host `dist/` on a static CDN/Nginx with SPA fallback routing to `index.html`.

---

## 9. Troubleshooting

- **CORS error in browser:** Verify `CORS_ALLOWED_ORIGINS` matches your exact frontend URL (`http://localhost:5173` without a trailing slash).
- **Database connection refused:** Ensure MySQL 8 service is running on port `3306` and `DB_USERNAME`/`DB_PASSWORD` match your MySQL user.
- **401 Unauthorized after restart:** JWT tokens are held in memory; sign in again after restarting the backend or changing `SMARTBIZ_JWT_SECRET`.
=======
<div align="center">
<img width="1200" height="475" alt="GHBanner" src="https://ai.google.dev/static/site-assets/images/share-ais-513315318.png" />
</div>

# Run and deploy your AI Studio app

This contains everything you need to run your app locally.

View your app in AI Studio: https://ai.studio/apps/761800db-37ec-4d11-acb0-9c2e9c7de09c

## Run Locally

**Prerequisites:**  Node.js


1. Install dependencies:
   `npm install`
2. Set the `GEMINI_API_KEY` in [.env.local](.env.local) to your Gemini API key
3. Run the app:
   `npm run dev`
>>>>>>> 0d78453570c70ad7f66d55018ce4076faed1b2ba
