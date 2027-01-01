# Version 0 – Integration Test Results

## Test Execution Information

- Tester: Miray Kübra Öz

- Date: December 23, 2026

- Branch: integration-testing-version0

## 1. Backend Verification

The backend was tested using Maven.

Command:

`mvn clean test`

Results:

- Tests executed: 10

- Failures: 0

- Errors: 0

- Skipped: 0

- Build result: SUCCESS

The Spring Boot application was successfully started and connected to PostgreSQL.

## 2. Frontend Verification

The frontend dependencies were installed using npm ci.

- Installed packages: 163

- Build tool: Vite 5.4.21

- Transformed modules: 1,694

- Production build duration: 5.35 seconds

- Development server startup: 528 milliseconds

- Build result: SUCCESS

## 3. API Verification

| API Operation | Observed Result | Status |

|---|---|---|

| Individual registration | HTTP 201 Created | PASS |

| Duplicate registration | HTTP 400 Bad Request | PASS |

| Valid login | HTTP 200 OK | PASS |

| Invalid login | HTTP 401 Unauthorized | PASS |

| User profile retrieval | HTTP 200 OK | PASS |

| Vehicle list retrieval | HTTP 200 OK | PASS |

| Appointment list retrieval | HTTP 200 OK | PASS |

| Wash service retrieval | Seven active services returned | PASS |

Expected HTTP 400 and HTTP 401 responses were treated as successful negative test results.

## 4. Database Verification

PostgreSQL connectivity was verified using psql and pgAdmin.

User, vehicle, address and appointment records were checked during manual integration testing.

The address query returned two stored records.

Appointment creation and cancellation were tested through the customer interface and database verification.

## 5. Functional Test Results

| Metric | Result |

|---|---|

| Total test cases | 17 |

| Passed | 17 |

| Failed | 0 |

| Pass rate | 100% |

## 6. Security Audit

The npm audit command reported the following dependency vulnerabilities:

| Severity | Count |

|---|---:|

| Critical | 1 |

| High | 9 |

| Moderate | 5 |

| Low | 1 |

| Total | 16 |

Forced dependency upgrades were not applied because they could introduce breaking changes.

## 7. Conclusion

All planned Version 0 functional test scenarios passed during manual execution.

The frontend, backend and PostgreSQL database successfully supported the tested customer workflows.

Dependency security remediation and additional non-functional testing remain future tasks.


---

# Version 1 – Integration and Regression Testing

- **Tester:** Miray Kübra Öz (Integration and Testing)
- **Execution date:** January 1, 2027
- **Branch:** `integration-testing-version1` (based on the Version 1 frontend branch, including Version 1 backend)
- **Environment:** Windows PowerShell 5.1, Spring Boot 3.2.4, Java 17 compilation target, PostgreSQL 15 (`carwash_db_v1_test`), React/Vite 5.4.21, browser DevTools, pgAdmin, Swagger UI, Maven, npm and Mailpit (local SMTP 1025 / HTTP 8025).
- **Version 1 activation:** backend `APP_VERSION1_ENABLED=true`; frontend `npm.cmd run dev:v1` / `npm.cmd run build:v1`.

Manual integration testing focused on critical application workflows. Repetitive and lower-priority scenarios were excluded from the manual testing scope. Automated backend testing complemented manual verification, with all 46 automated tests passing. All tests were performed in the local test environment; email delivery refers to Mailpit capture, not external SMTP delivery.

## Automated test and build results

| Metric | Result |
|---|---|
| Automated backend tests | 46 |
| Failures / errors / skipped | 0 / 0 / 0 |
| Maven result | BUILD SUCCESS |
| Maven execution time | 35.434 seconds |
| Frontend dependencies installed | 163 packages |
| Vite transformed modules | 1,695 |
| Version 1 build time | 5.54 seconds |
| Development server startup | 620 ms |
| Frontend build result | SUCCESS |
| npm audit findings | 16 (1 critical, 9 high, 5 moderate, 1 low) |

## Selected test execution results

Evidence links point to selected screenshots. Raw screenshots exposing credentials, reset tokens or personal information should not be published. Terminal security outcomes are documented below without passwords or JWTs.

| ID | Scenario | Observed Result | Status | Screenshot evidence |
|---|---|---|---|---|
| V1-01 | Automated backend regression | 46 tests; 0 failures, errors or skipped. | Verified by Automated Tests | [1](screenshots/version1/backend-automated-tests.png) |
| V1-02 | Frontend Version 1 build and startup | Build succeeded; 1,695 modules, 5.54 s; dev server started in 620 ms. | Verified (PASS) | [1](screenshots/version1/frontend-build.png) |
| V1-03 | Database upgrade and connectivity | Version 0 backup and separate PostgreSQL test database used; existing records checked and live application connected. | Verified (PASS) | [1](screenshots/version1/database-tables.png), [2](screenshots/version1/backend-swagger.png) |
| V1-04 | Customer regression | Existing customer login and saved data were observed. Screenshots containing personal details are not linked. | Verified (PASS) | See observed result |
| V1-05 | Admin login and dashboard | Admin dashboard displayed and API access was successful. | Verified (PASS) | [1](screenshots/version1/admin-dashboard.png) |
| V1-06 | Admin appointment filters | Pending, rejected, cancelled, approved and empty states were observed across the session. | Verified (PASS) | [1](screenshots/version1/admin-filter-pending.png), [2](screenshots/version1/admin-filter-rejected.png), [3](screenshots/version1/admin-filter-approved.png), [4](screenshots/version1/admin-filter-empty.png) |
| V1-07 | Appointment rejection and email | REJECTED persisted; notification captured by local Mailpit. | Verified (PASS) | [1](screenshots/version1/admin-rejection-db-verification.png), [2](screenshots/version1/admin-rejection-email-details.png) |
| V1-08 | Simulated customer payment | Database showed is_paid=true and APPROVED. No real payment gateway was tested. | Verified (PASS) | [1](screenshots/version1/appointment-demo-payment-db-verification.png) |
| V1-09 | Appointment completion and email | COMPLETED persisted and completion notification was observed in Mailpit. | Verified (PASS) | [1](screenshots/version1/appointment-completion-db-verification.png), [2](screenshots/version1/appointment-completed-admin-view.png) |
| V1-10 | Create wash service | Temporary service was created and saved in PostgreSQL. | Verified (PASS) | [1](screenshots/version1/service-create-success.png), [2](screenshots/version1/service-create-database-name-price.png) |
| V1-11 | Update wash service | Updated name, price, duration and description were checked; database validation returned true. | Verified (PASS) | [1](screenshots/version1/service-update-success.png), [2](screenshots/version1/service-update-database-validation.png) |
| V1-12 | Deactivate wash service | Inactive record and absence in customer selection were observed. | Verified (PASS) | [1](screenshots/version1/service-deactivate-admin.png), [2](screenshots/version1/service-deactivate-database.png) |
| V1-13 | Reactivate wash service | Active record and customer visibility were observed. | Verified (PASS) | [1](screenshots/version1/service-reactivate-admin.png), [2](screenshots/version1/service-reactivate-database.png) |
| V1-14 | Delete wash service | Temporary service removed; seven original services remained. | Verified (PASS) | [1](screenshots/version1/service-delete-admin.png), [2](screenshots/version1/service-delete-database.png), [3](screenshots/version1/service-list-database-restored.png) |
| V1-15 | Customer list | Five accounts were observed, including the admin account. Raw customer records are not linked to protect personal information. | Verified (PASS) | [1](screenshots/version1/users-database-schema.png) |
| V1-16 | Corporate special price creation | Amount behavior verified; incorrect corporate price label tracked separately in V1-30. | Verified (PASS) | [1](screenshots/version1/corporate-price-create-admin.png), [2](screenshots/version1/corporate-price-create-database.png), [3](screenshots/version1/corporate-price-customer-90.png) |
| V1-17 | Corporate special price update | Admin and database showed 80 TRY; customer-facing 80 TRY was not rechecked. | Partially Verified | [1](screenshots/version1/corporate-price-update-admin.png), [2](screenshots/version1/corporate-price-update-database.png) |
| V1-18 | Corporate special price deletion | DELETE returned 204; no price row remained; customer price returned to 120 TRY. | Verified (PASS) | [1](screenshots/version1/corporate-price-delete-database.png), [2](screenshots/version1/corporate-price-standard-restored.png) |
| V1-19 | Corporate appointment creation | HTTP 201; PENDING at 120 TRY; customer booking and admin request emails observed. | Verified (PASS) | [1](screenshots/version1/corporate-appointment-created.png) |
| V1-20 | Manual corporate approval | HTTP 200; appointment 5 APPROVED, payment_required=false, is_paid=false, price 120 TRY; email captured by Mailpit. | Verified (PASS) | [1](screenshots/version1/corporate-appointment-approval-dialog.png), [2](screenshots/version1/corporate-appointment-approved-list.png), [3](screenshots/version1/corporate-appointment-approved-database.png) |
| V1-21 | Appointment rescheduling | HTTP 200; appointment 5 moved to Jan 6, 14:00; PENDING restored; price 120 TRY; update email observed. | Verified (PASS) | [1](screenshots/version1/appointment-reschedule-success.png), [2](screenshots/version1/appointment-reschedule-database.png) |
| V1-22 | Closed-date creation and slot visibility | HTTP 201; database row created; customer showed no suitable times for the date. Booking submission enforcement was not independently attempted. | Verified (PASS) | [1](screenshots/version1/closed-date-create-success.png), [2](screenshots/version1/closed-date-create-database.png), [3](screenshots/version1/closed-date-customer-blocked.png) |
| V1-23 | Open-date comparison | Slots were displayed at 30-minute intervals. | Verified (PASS) | [1](screenshots/version1/closed-date-normal-day-available.png) |
| V1-24 | Password reset and login | Mailpit captured the reset; old password was rejected; new password allowed login with existing account data. | Verified (PASS) | [1](screenshots/version1/password-reset-request-success.png), [2](screenshots/version1/password-reset-form.png), [3](screenshots/version1/password-reset-old-password-rejected.png), [4](screenshots/version1/password-reset-new-password-login.png) |
| V1-25 | Used reset token rejection | UI displayed that the link had already been used. Expiry duration was stated in email, not independently tested. | Verified (PASS) | [1](screenshots/version1/password-reset-token-reuse-rejected.png) |
| V1-26 | Unauthenticated API access | Both endpoints returned HTTP 403 with empty bodies. | Verified (PASS) | See observed result |
| V1-27 | Customer role access | Customer token issued; role CUSTOMER; /users/me returned 200 and /admin/dashboard/stats returned 403. | Verified (PASS) | See observed result |
| V1-28 | Admin role access | Admin token issued; role ADMIN; /admin/dashboard/stats returned 200. | Verified (PASS) | See observed result |
| V1-29 | Frontend admin route protection | Customer dashboard screenshot supplied after requested navigation; URL and redirect were not independently visible. Backend role restrictions verified in V1-27 and V1-28. | Partially Verified | [1](screenshots/version1/security-customer-panel-after-admin-attempt.png) |
| V1-30 | Corporate price label accuracy | 90 TRY applied correctly, but the label reported standard price. See ISSUE-005. | Issue Identified | [1](screenshots/version1/corporate-price-customer-90.png) |

## Security evidence (sanitized terminal output)

API base URL: `http://localhost:8080/api/v1`.

```text
GET /users/me                  (no token)    HTTP 403
GET /admin/dashboard/stats     (no token)    HTTP 403
Customer JWT issued: True
Customer role: CUSTOMER
GET /users/me                  (customer)    HTTP 200
GET /admin/dashboard/stats     (customer)    HTTP 403
Admin JWT issued: True
Admin role: ADMIN
GET /admin/dashboard/stats     (admin)       HTTP 200
```

Unauthenticated responses also contained X-Frame-Options: DENY and X-Content-Type-Options: nosniff. This validates the tested endpoints only, not the absence of all security vulnerabilities.

## Version 1 scenario summary

| Status | Count |
|---|---:|
| Issue Identified | 1 |
| Partially Verified | 2 |
| Verified (PASS) | 26 |
| Verified by Automated Tests | 1 |
| Total documented scenarios | 30 |

The 46 automated test executions are counted separately from the scenario table; V1-01 represents the suite as one verification scenario. No blanket manual pass rate is reported because some scenarios are partially verified and a user-interface issue was identified.

## Remaining work and limitations

- Review dependency security advisories and retest after updates.
- Verify the corporate 80 TRY display, frontend admin route redirection and corporate price label fix.
- Closed-date deletion/reopening, direct booking enforcement on closed dates, system settings changes and reset-token expiry are outside the executed manual scope.
- Real payment gateway, external mail delivery, comprehensive security/performance and cross-browser testing were not covered.
- Test evidence is local to the January 1, 2027 integration build; rerun critical smoke tests after merging.

## Conclusion

The tested Version 1 frontend, backend and PostgreSQL workflows operated together, including corporate booking, manual approval, demo payment, service management, rescheduling, password reset, selected role-based API access and local email notifications. The functional results and known limitations provide a basis for the January 7 presentation.
