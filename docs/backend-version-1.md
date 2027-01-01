# Version 1 backend

The Version 0 customer API and the Version 1 extensions share the same database and `/api/v1` base path. The original backend is available on the `version-0` branch at `945a28b`. The `version-1` branch starts from the integrated project at `625108d`.

## Run locally

1. Check out `version-1` or branch from it. Follow the [database and JWT setup](../README.md#configure-and-run). Use a local test database.
2. Set `APP_VERSION1_ENABLED=true`, `APP_ADMIN_EMAIL` and a private `APP_ADMIN_PASSWORD` in the backend environment. Use an email address separate from customer accounts. The password is required at startup and only seeds a new account. It does not change an existing password.
3. Run `mvn clean test` and `mvn spring-boot:run` in the repository root. Sign in through `POST /api/v1/auth/login` to obtain an admin access token.
4. For the UI, set `VITE_APP_VERSION1_ENABLED=true` in the frontend terminal before starting Vite. See the [frontend instructions](../frontend/VERSION0.md#switch-to-version-1-later).
5. To return to customer-only mode, unset both version flags and restart both processes. Existing records remain in the database.

Sign in again after upgrading from the original Version 0 build. Existing customers and bookings stay in PostgreSQL. Pre-upgrade JWTs do not contain the new session and token type fields.

## Test email

Start a local SMTP inbox such as Mailpit on `127.0.0.1:1025` before requesting a password reset. Use its web interface to open messages. Configure `SMTP_HOST`, `SMTP_PORT`, `SMTP_USERNAME`, `SMTP_PASSWORD`, `SMTP_AUTH` and `SMTP_STARTTLS` in the backend shell if needed. The sender defaults to `demo@example.invalid`. Set `APP_ADMIN_NOTIFICATION_EMAIL` to override the recipient for corporate booking alerts.

Set `APP_FRONTEND_URL` to the frontend origin without a trailing slash (default `http://localhost:3001`). Reset links expire in one hour and can be used once. The API gives the same forgot-password response for all valid email addresses. Without an SMTP inbox no reset message will arrive. SMTP failures do not roll back confirmed bookings.

## Frontend integration

All paths below are relative to `/api/v1`. Use the access token for customer and admin requests. Send the refresh token only to `POST /auth/refresh-token` as a bearer token. A 401 indicates an invalid session or token. On password or account changes, prompt the user to sign in again.

| Feature | Contract |
|---|---|
| Availability | Pass `date=YYYY-MM-DD` and the selected `serviceId` to `GET /appointments/available-slots` to check the whole wash. Omitting `serviceId` only checks the start time. The current frontend sends the date alone. |
| Schedule | Use `PUT /admin/settings/{key}` with matching `settingKey` and `settingValue`. Hours accept `HH:mm` or `HH:mm:00`. Capacity is a positive integer. Slots follow 30-minute intervals from opening. |
| Closed dates | Public `GET /admin/closed-dates` lists closures. Admins add dates with `POST` and remove them with `DELETE /admin/closed-dates/{date}`. Closing a day prevents new bookings without cancelling existing ones. |
| Service management | `/admin/services` accepts `available` and optional `vehiclePrices`. Inactive services are hidden from the customer catalog. |
| Corporate rates | `PUT /admin/users/{userId}/prices/{serviceId}` accepts `{"customPrice":75}`. Use `DELETE` on the same path to restore standard pricing. A negotiated rate overrides all vehicle prices. Existing bookings retain their total. |
| Rescheduling | `PATCH /appointments/my/{id}/reschedule` takes `newDate` and `newTime`. The server checks ownership, closure dates, duration, capacity and same-day vehicle conflicts. |
| User administration | `PATCH /admin/users/{id}/status` toggles an account and invalidates its sessions. Admins cannot deactivate their own accounts. |

## Appointment checks

| Action | Expected result |
|---|---|
| Book as an individual in Version 0, then enable Version 1 | The same customer can still open the booking. |
| Record a demo payment through `POST /appointments/my/{id}/pay` | Both `paid` and `isPaid` are true. A repeat request returns 400. No money moves. |
| Book as a corporate customer | The booking starts as `PENDING`. |
| Send `PATCH /admin/appointments/{id}/status` with a customer token | The API returns 403. |
| Approve or reject a pending booking as an admin | Send `{"status":"APPROVED"}` or `{"status":"REJECTED"}`. Only approved bookings may move to `COMPLETED`. |
| Reschedule an approved corporate booking | The booking returns to `PENDING` for a new review. |
| Complete a booking | Corporate bookings count toward revenue on completion. Individual bookings retain their payment status. |
| Reopen a cancelled, rejected or completed booking | The API returns 400 and leaves the booking unchanged. |
| Read `GET /admin/dashboard/stats` | Pending and approved appointments are counted separately. |

## Verification on 26 December 2026

All 46 Maven tests passed on JDK 25 with Java 17 as the compilation target. The HTTP checks passed on PostgreSQL 14 with a local SMTP inbox. Two customers requested the last available place simultaneously. One received 201 and the other received 400. The reset link worked once and the previous session was rejected. A separate upgrade check started the original `945a28b` backend, created a customer and booking, then accessed the same booking after signing in on Version 1.

To repeat the API checks on macOS or Linux, use Python 3.9 or later and put `java`, `initdb` and `pg_ctl` on PATH. Run as a regular user from the repository root.

```sh
mvn clean package
python3 tools/verify_backend.py
```

The script starts the packaged application in both modes with a disposable PostgreSQL cluster and an in-memory SMTP inbox. It stops the processes and removes the temporary data when finished. Browser behavior, real email delivery and payment processing are outside these tests. The payment endpoint only records a demo flag.
