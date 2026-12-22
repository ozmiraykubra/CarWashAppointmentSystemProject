# Mavira Backend — Version 0

Version 0 is the customer booking backend for the December 24, 2026 demonstration. The project also retains the Version 1 administration and advanced operations; those routes are off by default.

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

## Version 1 — preserved, disabled by default

Set `APP_VERSION1_ENABLED=true` only when deliberately preparing Version 1. Admin endpoints still require an ADMIN JWT. The app then requires `APP_ADMIN_PASSWORD` to seed an admin if one does not already exist. Configure SMTP before enabling email-backed features.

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

The local environment used for preparation has JDK 25, not a Java 17 runtime. Maven compiles with `--release 17`, but running the application on an actual JDK 17 has not been verified here. PostgreSQL was not running locally during preparation, so a live database-backed startup/demo still needs to be confirmed against the presentation database.
