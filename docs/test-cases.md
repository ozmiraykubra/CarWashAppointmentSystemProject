# Car Wash Appointment System – Test Cases

## 1. Test Information

- Project: Car Wash Appointment System (Mavira Auto Spa)

- Version: Version 0

- Tester: Miray Kübra Öz

- Responsibility: Integration and Testing

- Test Date: December 23, 2026

- Testing Type: Manual Functional and End-to-End Testing

## 2. Test Environment

| Component | Technology |

|---|---|

| Operating System | Windows |

| Frontend | React and Vite |

| Backend | Java 17 and Spring Boot 3.2.4 |

| Database | PostgreSQL 15 |

| Frontend URL | http://localhost:3001 |

| Backend URL | http://localhost:8080/api/v1 |

| API Documentation | Swagger UI |

| Testing Tools | Browser DevTools, pgAdmin, Maven, npm |

## 3. Test Cases

| ID | Test Case | Test Procedure | Expected Result | Status |

|---|---|---|---|---|

| TC-01 | Individual Registration | Register a new individual customer. | Account is created and the customer can access the dashboard. | PASS |

| TC-02 | Duplicate Email Registration | Register again using an existing email address. | Duplicate registration is rejected. | PASS |

| TC-03 | Valid Login | Enter valid email and password. | User is authenticated and redirected to the dashboard. | PASS |

| TC-04 | Invalid Login | Enter a valid email and an incorrect password. | Login is rejected and an error message is displayed. | PASS |

| TC-05 | Add Vehicle | Enter vehicle information and save. | Vehicle is saved and displayed in the vehicle list. | PASS |

| TC-06 | Add Address | Enter address information and save. | Address is saved and displayed in the address list. | PASS |

| TC-07 | List Wash Services | Request the available wash services. | Active services are returned with their information. | PASS |

| TC-08 | Available Time Slots | Select a service and an appointment date. | Available appointment times are displayed. | PASS |

| TC-09 | Create Appointment | Select a vehicle, service, date and available time. | Appointment is successfully created. | PASS |

| TC-10 | My Appointments | Open the appointment list. | Created appointment is displayed correctly. | PASS |

| TC-11 | Database Persistence | Query the appointments table using pgAdmin. | Appointment data is stored in PostgreSQL. | PASS |

| TC-12 | Cancel Appointment | Cancel an existing test appointment. | Cancellation is processed and reflected in the application. | PASS |

| TC-13 | Corporate Registration | Register a new corporate customer. | Corporate account is successfully created. | PASS |

| TC-14 | Version 1 Route Restrictions | Attempt to access admin, payment and password-reset pages. | Version 1 screens remain inaccessible. | PASS |

| TC-15 | Logout | Log out and attempt to access a protected page. | User is redirected to the login page. | PASS |

| TC-16 | Language Switching | Switch between Turkish and English. | Interface language changes correctly. | PASS |

| TC-17 | Dark/Light Mode | Switch between dark and light themes. | Interface theme changes without visible layout problems. | PASS |

## 4. Test Summary

- Total functional test cases: 17

- Passed: 17

- Failed: 0

- Functional test pass rate: 100%

## 5. Additional Verification

- Backend automated tests: 10 passed, 0 failed.

- Frontend production build: Successful.

- Backend startup: Successful.

- Frontend startup: Successful.

- PostgreSQL connection: Successful.

- Swagger UI accessibility: Successful.

## 6. Limitations

The results represent the executed Version 0 test scenarios. They do not guarantee the absence of all software defects or security vulnerabilities.

Dependency vulnerabilities identified by npm audit require further investigation and remediation.

Comprehensive performance, penetration, cross-browser and automated end-to-end testing are outside the scope of this initial test cycle.


---

# Version 1 – Integration and Regression Testing

- **Tester:** Miray Kübra Öz (Integration and Testing)
- **Execution date:** January 1, 2027
- **Branch:** `integration-testing-version1` (based on the Version 1 frontend branch, including Version 1 backend)
- **Environment:** Windows PowerShell 5.1, Spring Boot 3.2.4, Java 17 compilation target, PostgreSQL 15 (`carwash_db_v1_test`), React/Vite 5.4.21, browser DevTools, pgAdmin, Swagger UI, Maven, npm and Mailpit (local SMTP 1025 / HTTP 8025).
- **Version 1 activation:** backend `APP_VERSION1_ENABLED=true`; frontend `npm.cmd run dev:v1` / `npm.cmd run build:v1`.

Manual integration testing focused on critical application workflows. Repetitive and lower-priority scenarios were excluded from the manual testing scope. Automated backend testing complemented manual verification, with all 46 automated tests passing. All tests were performed in the local test environment; email delivery refers to Mailpit capture, not external SMTP delivery.

## Version 1 test cases

| ID | Test Case | Procedure | Expected Result | Status |
|---|---|---|---|---|
| V1-01 | Automated backend regression | Run `mvn clean test`. | All automated tests pass. | Verified by Automated Tests |
| V1-02 | Frontend Version 1 build and startup | Run `npm.cmd ci`, `npm.cmd run build:v1` and `npm.cmd run dev:v1`. | Build succeeds; frontend starts. | Verified (PASS) |
| V1-03 | Database upgrade and connectivity | Back up Version 0, restore a separate test database, start Version 1 and inspect records. | Existing records remain accessible and application connects. | Verified (PASS) |
| V1-04 | Customer regression | Sign in as an existing customer and view vehicles, addresses and appointments. | Existing data is accessible. | Verified (PASS) |
| V1-05 | Admin login and dashboard | Sign in as admin and open the dashboard. | Admin dashboard and summary are accessible. | Verified (PASS) |
| V1-06 | Admin appointment filters | Filter appointments by status and month, including an empty result. | Matching appointments or empty-state message appear. | Verified (PASS) |
| V1-07 | Appointment rejection and email | Reject a pending appointment, query PostgreSQL and inspect Mailpit. | Status becomes REJECTED; rejection email is generated. | Verified (PASS) |
| V1-08 | Simulated customer payment | Complete the demo payment for an individual booking; query PostgreSQL. | Booking is marked paid and approved in demo workflow. | Verified (PASS) |
| V1-09 | Appointment completion and email | Mark an approved test booking complete; check database and Mailpit. | COMPLETED persists and completion email is generated. | Verified (PASS) |
| V1-10 | Create wash service | Create a temporary service through admin UI and query database. | New service appears with entered details. | Verified (PASS) |
| V1-11 | Update wash service | Edit temporary service details and examine saved record. | Updated details persist. | Verified (PASS) |
| V1-12 | Deactivate wash service | Deactivate temporary service; check admin, database and customer selection. | Service is inactive and absent from customer selection. | Verified (PASS) |
| V1-13 | Reactivate wash service | Reactivate service and check admin, database and customer selection. | Service becomes active and appears for customers. | Verified (PASS) |
| V1-14 | Delete wash service | Delete temporary service and inspect database and customer selection. | Test service no longer exists and original services remain. | Verified (PASS) |
| V1-15 | Customer list | Open admin customer list and compare with database. | Existing customer accounts and roles are displayed. | Verified (PASS) |
| V1-16 | Corporate special price creation | Set exterior-wash price to 90 TRY for a corporate account; compare corporate and individual selection. | Corporate sees 90 TRY; individual retains standard 120 TRY. | Verified (PASS) |
| V1-17 | Corporate special price update | Change corporate price to 80 TRY; compare admin, database and customer display. | Updated amount persists and customer sees 80 TRY. | Partially Verified |
| V1-18 | Corporate special price deletion | Remove override; check database and corporate customer selection. | Override disappears; standard 120 TRY returns. | Verified (PASS) |
| V1-19 | Corporate appointment creation | Book exterior wash for Jan 5, 2027 at 10:00 as corporate customer. | Booking created with PENDING and no required online payment. | Verified (PASS) |
| V1-20 | Manual corporate approval | Approve booking in admin panel; query record and inspect Mailpit. | Status changes to APPROVED; confirmation email is generated. | Verified (PASS) |
| V1-21 | Appointment rescheduling | Move approved booking from Jan 5 at 10:00 to Jan 6 at 14:00. | Same ID updated; time changes, service and price remain. | Verified (PASS) |
| V1-22 | Closed-date creation and slot visibility | Add Jan 10, 2027 as a closed date; inspect database and customer available times. | Date is saved and no selectable slots are displayed for it. | Verified (PASS) |
| V1-23 | Open-date comparison | Select Jan 11, 2027 in the appointment wizard. | Available time slots are displayed. | Verified (PASS) |
| V1-24 | Password reset and login | Request a reset email, reset demo account password, log in with old and new password. | Reset email captured, old password rejected, new password accepted. | Verified (PASS) |
| V1-25 | Used reset token rejection | Attempt to reuse the previously used reset link. | Second reset attempt is rejected. | Verified (PASS) |
| V1-26 | Unauthenticated API access | Call GET /users/me and GET /admin/dashboard/stats without a token. | Protected data is denied. | Verified (PASS) |
| V1-27 | Customer role access | Log in via API as CUSTOMER; use JWT on customer and admin endpoints. | Customer endpoint succeeds; admin endpoint denies access. | Verified (PASS) |
| V1-28 | Admin role access | Log in as ADMIN and request admin dashboard statistics with JWT. | Admin endpoint succeeds. | Verified (PASS) |
| V1-29 | Frontend admin route protection | Attempt /admin while signed in as a customer. | Admin panel is not accessible. | Partially Verified |
| V1-30 | Corporate price label accuracy | Set a special price and inspect its label on corporate customer service card. | Special rather than standard price is correctly identified. | Issue Identified |

## Scope and verification labels

- **Verified (PASS):** observed expected result for the described scenario.
- **Verified by Automated Tests:** automated suite passed; not a claim of exhaustive manual coverage.
- **Partially Verified:** only the observed substeps were verified.
- **Issue Identified:** observed discrepancy requiring follow-up.

Outside manual testing scope: closed-date deletion and reopening; direct booking submission on a closed date (including the Next button without a selected slot); business settings changes; password-reset expiry; exhaustive validation, authorization across all endpoints, real payment processing, external email delivery, performance, penetration and cross-browser testing. These are not counted as verified.
