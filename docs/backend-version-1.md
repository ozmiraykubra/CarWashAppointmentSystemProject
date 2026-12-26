# Version 1 backend

The Version 0 customer API and the Version 1 extensions share the same database and `/api/v1` base path. The original backend is available on the `version-0` branch at `945a28b`. The `version-1` branch starts from the integrated project at `625108d`.

## Run locally

1. Follow the [database and JWT setup](../README.md#configure-and-run). Use a local test database.
2. Set `APP_VERSION1_ENABLED=true`, `APP_ADMIN_EMAIL` and a private `APP_ADMIN_PASSWORD` in the backend environment. Use an email address separate from customer accounts. The password is required at startup and only seeds a new account. It does not change an existing password.
3. Run `mvn clean test` and `mvn spring-boot:run` in the repository root. Sign in through `POST /api/v1/auth/login` to obtain an admin access token.
4. For the UI, set `VITE_APP_VERSION1_ENABLED=true` in the frontend terminal before starting Vite. See the [frontend instructions](../frontend/VERSION0.md#switch-to-version-1-later).
5. To return to customer-only mode, unset both version flags and restart both processes. Existing records remain in the database.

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

All 31 automated tests passed on JDK 25 with Java 17 as the compilation target. The test JVM used the Byte Buddy agent at startup because this environment blocked dynamic attachment.

A local HTTP check used PostgreSQL 14 and the same packaged application in both modes. It covered registration, vehicle creation, booking persistence across restarts, access control, demo payment, approval, corporate rescheduling, completion, filtered listing and dashboard revenue. The temporary database was stopped after the check.

The check did not exercise the browser or deliver email. The default local SMTP endpoint refused connections. Booking operations still succeeded. Use a test SMTP server to verify notifications and password reset links before the demo.
