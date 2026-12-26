# Mavira Auto Spa — Car Wash Appointment System

## Project Overview

Mavira Auto Spa is a full-stack web application that allows individual and corporate customers to register, manage their vehicles and addresses, view car wash services, check appointment availability, create bookings and cancel appointments.

**Backend Version 1 is ready for integration on the `version-1` branch.** Start with the [setup, API notes and test results](docs/backend-version-1.md). The default configuration still runs the Version 0 customer workflow.

## Development Team

| Team Member | Responsibility |
|---|---|
| Ümit Yaşar Süpürgeci | Backend and Database |
| Elif Nur Yaygın | Frontend and User Experience |
| Miray Kübra Öz | Integration, Testing and Documentation |

## Technology Stack

| Layer | Technologies |
|---|---|
| Frontend | React, Vite, Tailwind CSS, Axios |
| Backend | Java 17, Spring Boot 3.2.4 |
| Database | PostgreSQL 15 |
| Security | Spring Security, JWT |
| API Documentation | Swagger UI |
| Version Control | Git and GitHub |
| Testing | Maven, Browser DevTools, pgAdmin |

## System Architecture

The application follows a three-tier architecture consisting of presentation, application and data layers.

See [System Architecture](docs/architecture.md) for the architecture diagram and integration details.

## Technology

- Java 17 source and bytecode target
- Spring Boot 3.2.4, Spring Web, Spring Security, Spring Data JPA
- PostgreSQL
- JWT access and refresh tokens
- Jakarta Bean Validation
- Springdoc OpenAPI / Swagger UI
- Maven

## Project structure

```text
src/main/java/com/carwash/api/
  config/       Spring, CORS, JPA, security and startup configuration
  controller/   Version 0 customer/public and feature-gated Version 1 routes
  dto/          Request and response objects
  entity/       JPA database models
  repository/   Spring Data repositories
  security/     JWT authentication and rate limiting
  service/      Customer and Version 1 business logic
  exception/    API error handling
src/main/resources/application.properties
src/test/java/  API contract, security, auth and booking tests
```

## Requirements

- JDK 17 or later. The compiler uses `--release 17`; using a newer JDK does not change the Java target.
- Maven 3.8 or later.
- A local PostgreSQL database and login. Create the database and role yourself, then set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`.

## Configure and run

Copy `.env.example` as a reference and export the values in your shell. Spring Boot does not automatically load a `.env` file. Generate a fresh JWT key, for example with `openssl rand -base64 32`, and set it as `JWT_SECRET`. Keep real values out of Git.

The Version 0 app needs `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, and `JWT_SECRET`. `APP_VERSION1_ENABLED` defaults to `false`.

From this directory:

```sh
mvn clean test
mvn spring-boot:run
```

The API listens at `http://localhost:8080/api/v1`. Swagger UI is at `http://localhost:8080/api/v1/swagger-ui.html`.

The frontend currently uses `http://localhost:8080/api/v1` and sends requests from its local development origin. The default CORS list includes `http://localhost:3001` and `http://localhost:5173`; set `CORS_ALLOWED_ORIGINS` if your frontend runs elsewhere.

## Full-Stack Installation Guide (Windows PowerShell)

### 1. Prerequisites

Install the following software:

- JDK 17
- Maven 3.8 or later
- Node.js 22 and npm
- PostgreSQL 15
- Git

### 2. Clone the Repository

```powershell
git clone https://github.com/ozmiraykubra/CarWashAppointmentSystemProject.git
cd CarWashAppointmentSystemProject
```

### 3. Prepare PostgreSQL

Using pgAdmin or psql, create a database role and database. Execute the following commands as a PostgreSQL administrator, replacing the example password with your own local password.

```sql
CREATE USER carwash_app WITH PASSWORD 'your-local-password';
CREATE DATABASE carwash_db OWNER carwash_app;
```

If the role or database already exists, reuse it with the correct credentials.

Hibernate automatically creates or updates the required tables when the backend starts. Manual table creation is not required for this development configuration.

### 4. Configure the Backend

Open PowerShell in the project root directory.

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/carwash_db"
$env:DB_USERNAME = "carwash_app"

$credential = Get-Credential -UserName "carwash_app" -Message "Enter PostgreSQL password"
$env:DB_PASSWORD = $credential.GetNetworkCredential().Password

$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
$rng.Dispose()

$env:APP_VERSION1_ENABLED = "false"
$env:SERVER_PORT = "8080"
$env:SERVER_ADDRESS = "127.0.0.1"
$env:CORS_ALLOWED_ORIGINS = "http://localhost:3001,http://localhost:5173"
```

Never commit real database passwords or JWT secrets.

For **Version 1**, run these additional commands in the same PowerShell terminal before starting the server.

```powershell
$env:APP_VERSION1_ENABLED = "true"
$admin = Get-Credential -UserName "admin@mavira.test" -Message "Choose a private demo admin password"
$env:APP_ADMIN_EMAIL = $admin.UserName
$env:APP_ADMIN_PASSWORD = $admin.GetNetworkCredential().Password
```

For notifications and password reset links, start a local test SMTP inbox as described in the [mail setup](docs/backend-version-1.md#test-email).

### 5. Test and Start the Backend

```powershell
mvn clean test
mvn spring-boot:run
```

Keep this terminal open.

- Swagger UI: http://localhost:8080/api/v1/swagger-ui/index.html
- Services API: http://localhost:8080/api/v1/services

### 6. Install and Start the Frontend

Open a second PowerShell terminal in the project root directory. For Version 1, run `$env:VITE_APP_VERSION1_ENABLED = "true"` in that terminal before building or starting Vite.

```powershell
cd frontend
npm.cmd ci
npm.cmd run build
npm.cmd run dev
```

Keep this terminal open.

Open http://localhost:3001 in your browser, or use the local URL displayed by Vite.

### 7. Verify the Application

Register a customer, sign in, add a vehicle, select a wash service and create an appointment. Verify that the appointment appears in the appointment list.

PostgreSQL records can also be inspected using pgAdmin.

### Troubleshooting

- If PostgreSQL authentication fails, verify that DB_PASSWORD is defined in the backend terminal.
- If the frontend cannot reach the API, verify that the backend is running on port 8080.
- If a terminal is closed, restart its application. Backend environment variables must be configured again in a new terminal.
- If the frontend port changes, verify that its origin is included in the backend CORS configuration.

## Version 0 API

| Method | Path | Access | Purpose |
|---|---|---|---|
| POST | `/auth/register/individual` | Public | Register an individual customer |
| POST | `/auth/register/corporate` | Public | Register a corporate customer |
| POST | `/auth/login` | Public | Login and return access/refresh tokens |
| POST | `/auth/refresh-token` | Refresh bearer token | Rotate tokens |
| GET | `/services` | Public | List active wash services |
| GET | `/services/{id}` | Public | Get one service |
| GET / PUT | `/users/me` | JWT | Read/update the customer profile |
| PUT | `/users/me/password` | JWT | Change the customer password |
| GET / POST | `/users/me/vehicles` | JWT | List/add the customer’s vehicles |
| GET / PUT / DELETE | `/users/me/vehicles/{id}` | JWT | Read/update/delete an owned vehicle |
| PATCH | `/users/me/vehicles/{id}/default` | JWT | Set the default vehicle |
| GET / POST | `/users/me/addresses` | JWT | List/add customer addresses |
| PUT / DELETE | `/users/me/addresses/{id}` | JWT | Update/delete an owned address |
| PATCH | `/users/me/addresses/{id}/default` | JWT | Set the default address |
| GET | `/appointments/available-slots?date=YYYY-MM-DD` | Public | Check appointment slots |
| POST | `/appointments` | JWT | Book a service for an owned vehicle |
| GET | `/appointments/my` | JWT | List the customer’s appointments (paged) |
| GET | `/appointments/my/{id}` | JWT | Read an owned appointment |
| DELETE | `/appointments/my/{id}` | JWT | Cancel an owned pending/approved appointment |
| GET | `/settings`, `/settings/{key}` | Public | Read business settings used by the frontend |
| GET | `/admin/closed-dates` | Public | Read upcoming closed dates |

Example individual registration:

```json
{
  "firstName": "Ada",
  "lastName": "Example",
  "email": "ada@example.com",
  "password": "change-this-password",
  "phone": "5550000000",
  "address": {
    "label": "Home",
    "street": "Example Street 1",
    "district": "Center",
    "city": "Alanya",
    "country": "Türkiye"
  }
}
```

Example booking request (use IDs belonging to the signed-in customer):

```json
{
  "serviceId": 1,
  "vehicleId": 1,
  "appointmentDate": "2027-01-08",
  "appointmentTime": "10:00:00",
  "deliveryMethod": "SELF_DROP",
  "pickupAddressId": null
}
```

Authenticated requests use `Authorization: Bearer <accessToken>`. Registration and login return `accessToken`, `refreshToken`, `tokenType`, `email`, and `role`; appointment responses include service, vehicle, date/time, status, delivery method, and total price.

## Application Screenshots

### 1. Login Page

Customer authentication interface.

![Login Page](docs/screenshots/login.png)

### 2. Customer Dashboard

Customer dashboard displaying vehicles and upcoming appointments.

![Customer Dashboard](docs/screenshots/dashboard.png)

### 3. Vehicle Management

Interface for managing registered customer vehicles.

![Vehicle Management](docs/screenshots/vehicles.png)

### 4. Appointment Booking

Service selection and appointment booking workflow.

![Appointment Booking](docs/screenshots/booking.png)

### 5. My Appointments

Appointment history and cancellation status.

![My Appointments](docs/screenshots/appointments.png)

## Version 1 backend

See [Version 1 backend setup and verification](docs/backend-version-1.md) for the appointment workflow and test results. Set `APP_VERSION1_ENABLED=true` and supply `APP_ADMIN_PASSWORD` to start in Version 1 mode. Admin operations require an ADMIN JWT. Payment is simulated. Configure SMTP to deliver notifications and password reset links.

- Password reset: `POST /auth/forgot-password`, `POST /auth/reset-password`
- Customer advanced appointment actions: `POST /appointments/my/{id}/pay`, `PATCH /appointments/my/{id}/reschedule`
- Admin appointment list/filter/detail/status: `/admin/appointments`
- Admin users and profile: `/admin/users`, `/admin/profile`
- Admin service CRUD/status: `/admin/services`
- Admin settings writes: `POST /admin/settings`, `PUT /admin/settings/{key}`
- Closed-date management: `POST /admin/closed-dates`, `DELETE /admin/closed-dates/{date}`
- Dashboard: `GET /admin/dashboard/stats`
- Corporate custom prices: `/admin/users/{userId}/prices`
- Email notifications and password-reset mail integration

The existing IP-based rate-limit filter is active in Version 0 and applies to incoming requests; it is not hidden behind the Version 1 flag.

The route controllers are conditionally registered, and Spring Security denies the Version 1 routes when the flag is false. Tests cover both feature modes and confirm that admin routes still require authorization when enabled.

## Tests and current verification limits

Run `mvn clean test`. The current tests cover Version 0 route mappings, authentication response shape, appointment ownership, booking, cancellation, and Version 1 route/security modes.

## Version 0 Verification Results

Version 0 was successfully tested on December 23, 2026, using Java 17.0.14, PostgreSQL 15, Node.js 22 and Windows PowerShell.

| Verification | Result |
|---|---|
| Backend automated tests | 10/10 passed |
| Frontend production build | Successful |
| Backend and frontend startup | Successful |
| PostgreSQL integration | Successful |
| Manual functional tests | 17/17 passed |
| Functional test pass rate | 100% |

### Test Documentation

- [Test Cases](docs/test-cases.md)
- [Integration Test Results](docs/test-results.md)
- [Bug and Issue Report](docs/bug-report.md)

### Known Issues and Limitations

The frontend dependency audit reported 16 vulnerabilities, including one critical and nine high-severity findings. Dependency remediation is planned separately to avoid introducing breaking changes into the current working version.

The executed functional tests passed. Comprehensive security, performance and cross-browser testing remain future work.
