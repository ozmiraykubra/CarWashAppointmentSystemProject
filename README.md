# Mavira Auto Spa — Car Wash Appointment System

Mavira Auto Spa is a full-stack web application for scheduling car wash appointments. Individual and corporate customers can manage their vehicles and addresses, choose a service and time, and track or cancel bookings. Version 1 adds administration, rescheduling, corporate pricing, closed dates, email notifications, password reset and simulated payment.

![Version 1 admin dashboard](docs/screenshots/version1/admin-dashboard.png)

## Group 14 — Development Team

| Team member | Responsibility |
|---|---|
| Ümit Yaşar Süpürgeci | Backend and database |
| Elif Nur Yaygın | Frontend and user experience |
| Miray Kübra Öz | Integration, testing and documentation |

## Technology Stack

React, Vite, Tailwind CSS and Axios; Java 17 compilation target, Spring Boot 3.2.4, Spring Security, JWT, Spring Data JPA/Hibernate and Maven; PostgreSQL 15; Swagger UI; Git/GitHub. Mailpit is used for local email testing.

The application follows a three-tier architecture. See [System Architecture](docs/architecture.md).

## Installation and Run Guide (Windows PowerShell)

The development setup below uses local services, not a production deployment. Version 1 must be enabled on **both** backend and frontend. Version 0 remains supported and is the default if the flags are not set.

### 1. Prerequisites

Install:

- JDK 17 or later (Java 17 target) and Maven 3.8 or later.
- Node.js 22 with npm, PostgreSQL 15, pgAdmin (or psql), Git.
- [Mailpit](https://github.com/axllent/mailpit/releases) for local email testing in Version 1.

Check the installations:

```powershell
java -version
mvn -version
node --version
npm.cmd --version
git --version
```

### 2. Clone

```powershell
git clone https://github.com/ozmiraykubra/CarWashAppointmentSystemProject.git
cd CarWashAppointmentSystemProject
```

Before the Version 1 integration branch is merged into main, select the published Version 1 integration branch if needed (`git switch --track origin/integration-testing-version1`). After merge, use the default main branch. The following instructions require the Version 1 source files.

### 3. Prepare PostgreSQL

Start PostgreSQL. In pgAdmin, open Query Tool on the administrative `postgres` database and execute the following commands separately as a PostgreSQL administrator. Replace the illustrative password with your own local password.

```sql
CREATE USER carwash_app WITH PASSWORD 'replace-with-your-local-password';
```

```sql
CREATE DATABASE carwash_db OWNER carwash_app;
```

If the role or database already exists, reuse it with its correct credentials. Do not drop a database containing existing data. Back up any Version 0 database before enabling Version 1 against it; a separate restored test database was used during integration. Hibernate creates or updates the development schema on startup.

### 4. Start Mailpit (Version 1, separate terminal)

Extract the Windows executable into a local folder, open PowerShell in that folder and run:

```powershell
.\mailpit.exe --smtp 127.0.0.1:1025 --listen 127.0.0.1:8025
```

Keep this terminal open. The inbox is at http://127.0.0.1:8025/. This captures local demo messages; it does not deliver to real external recipients.

### 5. Configure and start the backend

Open another PowerShell in the project root directory. Use the password for the PostgreSQL role from step 3. These commands keep secrets out of the shell transcript and source files; the environment variables are local to this terminal. Spring Boot does not automatically load a `.env` file.

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/carwash_db"
$env:DB_USERNAME = "carwash_app"
$dbPassword = Read-Host "PostgreSQL password" -AsSecureString
$env:DB_PASSWORD = (New-Object System.Net.NetworkCredential("", $dbPassword)).Password

$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
$rng.Dispose()

$env:SERVER_PORT = "8080"
$env:SERVER_ADDRESS = "127.0.0.1"
$env:CORS_ALLOWED_ORIGINS = "http://localhost:3001,http://localhost:5173"
$env:APP_VERSION1_ENABLED = "true"

$env:APP_ADMIN_EMAIL = "admin@mavira.test"
$adminPassword = Read-Host "Choose a private demo admin password" -AsSecureString
$env:APP_ADMIN_PASSWORD = (New-Object System.Net.NetworkCredential("", $adminPassword)).Password

$env:APP_FRONTEND_URL = "http://localhost:3001"
$env:SMTP_HOST = "127.0.0.1"
$env:SMTP_PORT = "1025"
$env:SMTP_USERNAME = "demo@example.invalid"
$env:SMTP_PASSWORD = ""
$env:SMTP_AUTH = "false"
$env:SMTP_STARTTLS = "false"
$env:APP_ADMIN_NOTIFICATION_EMAIL = "admin@mavira.test"

mvn clean test
mvn spring-boot:run
```

Use a strong, unique local admin password. On a fresh database, the configured credentials are used for initial admin creation; an existing admin account may retain its previous password. Do not commit real passwords, JWT keys, production settings or reset tokens. See [backend Version 1 configuration](docs/backend-version-1.md).

Keep the terminal open.

- Swagger UI: http://localhost:8080/api/v1/swagger-ui/index.html
- Public services API: http://localhost:8080/api/v1/services

### 6. Start the frontend (another terminal)

From the project root:

```powershell
cd frontend
npm.cmd ci
npm.cmd run build:v1
npm.cmd run dev:v1
```

Open http://localhost:3001/ (or the URL printed by Vite). The Version 1 scripts select the `version1` mode. The default API URL is http://localhost:8080/api/v1. If the frontend origin changes, update backend CORS and `APP_FRONTEND_URL` accordingly.

Keep the frontend, backend and Mailpit terminals open.

### 7. Verify a local demo

1. Register a demo individual or corporate customer, log in and add a vehicle.
2. Choose a service and available date/time and submit a booking.
3. For simulated individual payment, complete the demo flow; it does not transfer real money.
4. For a corporate booking, sign in to the admin account and approve a pending appointment.
5. Check the customer appointment list and local notifications in Mailpit.
6. Verify relevant records in pgAdmin if needed.

### Switch back to Version 0

Stop the backend and frontend servers (Ctrl+C in their respective terminals). In the backend terminal set `$env:APP_VERSION1_ENABLED = "false"` and start `mvn spring-boot:run` again. In the frontend terminal remove any manually exported flag and use the default scripts:

```powershell
Remove-Item Env:VITE_APP_VERSION1_ENABLED -ErrorAction SilentlyContinue
npm.cmd run build
npm.cmd run dev
```

Version 0 exposes the core customer booking workflow; advanced features are disabled. For distinct test data, point the backend at an appropriate separate database before starting.

### Troubleshooting

- PostgreSQL authentication error: verify the database name, role, password and backend terminal environment variables.
- Swagger or frontend API failures: confirm backend is running on port 8080, frontend on its reported port, and CORS permits the frontend origin.
- Email or reset link failure: check Mailpit port 1025, inbox port 8025 and configured frontend URL.
- If a terminal is closed, restart its application; recreate environment variables in a new backend terminal.
- npm audit warnings are documented below. Avoid forced upgrades without checking compatibility and repeating tests.

## Project Structure

```text
frontend/               React application
src/main/java/com/carwash/api/
  config/               Spring and application configuration
  controller/           REST controllers
  dto/                  Request and response objects
  entity/               JPA database models
  repository/           Spring Data repositories
  security/             JWT authentication and rate limiting
  service/              Business logic
  exception/            API error handling
src/main/resources/     Application properties
src/test/java/          Automated backend tests
docs/                  Architecture, testing and screenshots
presentations/         Presentation materials or links
Report.md              Project report
```

## Main API Groups

All routes are under `/api/v1`. Swagger UI documents concrete schemas and methods.

| Group | Routes and purpose |
|---|---|
| Authentication | `/auth/register/individual`, `/auth/register/corporate`, `/auth/login`, `/auth/refresh-token` |
| Customer profile | `/users/me`, password, vehicles and addresses |
| Services | `/services`, `/services/{id}` |
| Booking | `/appointments/available-slots`, `/appointments`, `/appointments/my` |
| Version 1 customer actions | `/auth/forgot-password`, `/auth/reset-password`, payment and rescheduling under `/appointments/my/{id}` |
| Version 1 administration | `/admin/appointments`, `/admin/users`, `/admin/services`, `/admin/settings`, `/admin/closed-dates`, `/admin/dashboard/stats` |
| Corporate prices | `/admin/users/{userId}/prices` |

Authenticated requests use `Authorization: Bearer <accessToken>`. Protected admin operations require an ADMIN role. The public closed-date read endpoint and other documented public endpoints are exceptions to admin authentication. For detailed Version 1 contracts see [backend notes](docs/backend-version-1.md).

## Verification

| Results | Version 0 (Dec 23, 2026) | Version 1 (Jan 1, 2027) |
|---|---|---|
| Automated backend tests | 10/10 passed | 46/46 passed |
| Frontend production build | Successful | Successful |
| Backend, frontend and PostgreSQL | Verified locally | Verified locally |
| Manual verification | 17/17 recorded cases passed | 26 verified scenario groups, 2 partly verified, 1 UI issue; automated suite documented separately |

Version 1 testing covered the prioritized customer/admin workflows, local Mailpit emails, closed-date slot visibility, corporate pricing, simulated payment, password reset and selected backend authorization checks.

- [Test cases](docs/test-cases.md)
- [Integration test results](docs/test-results.md)
- [Bug and issue report](docs/bug-report.md)
- [Project report](Report.md)

Known limitations: npm installation reported 16 dependency vulnerabilities (1 critical, 9 high, 5 moderate, 1 low); advisory applicability and compatible upgrades require review. The corporate discount label can incorrectly read “standard price”. Business settings, closed-date deletion and other scope exclusions are documented in test results. Real payment, external mail delivery, comprehensive security, performance and cross-browser testing are outside the verified scope.

## Presentations

Presentation materials and links are maintained in the [presentations folder](presentations/). 
