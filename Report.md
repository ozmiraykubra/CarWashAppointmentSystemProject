# Car Wash Appointment System — Mavira Auto Spa

**Course:** Modern Approaches to Software Development  
**Group:** 14  
**Team:** Ümit Yaşar Süpürgeci, Elif Nur Yaygın, Miray Kübra Öz  
**Version:** Version 1 integration report (working draft)  
**Last updated:** January 1, 2027

## 1. Introduction

Car wash businesses need an organized appointment process to reduce scheduling difficulties and improve customer experience. Mavira Auto Spa is a full-stack web application that digitalizes service selection, customer and vehicle management, and appointment scheduling for individual and corporate customers.

The project follows incremental development. Version 0 delivered core customer workflows for the December demonstration. Version 1 extends these workflows with administrative operations, simulated payment, rescheduling, corporate prices, closed dates and email-based notifications and password reset.

## 2. Related Work

Traditional booking methods such as phone calls, manual records and walk-in visits can make availability management difficult. General-purpose scheduling products such as Calendly and SimplyBook.me demonstrate online scheduling and visibility into available time slots.

Mavira Auto Spa is specialized for car wash businesses: scheduling is combined with vehicle records, service selection, addresses, individual and corporate accounts, and administrative management. The project uses standard REST API, relational database, layered architecture and token-based authentication practices.

## 3. Requirements and Scope

### Functional requirements

| ID | Requirement | Version |
|---|---|---|
| FR-01 | Register individual or corporate customers | 0 |
| FR-02 | Sign in and sign out | 0 |
| FR-03 | Manage customer profile information | 0 |
| FR-04 | Manage vehicles | 0 |
| FR-05 | Manage addresses | 0 |
| FR-06 | View available wash services | 0 |
| FR-07 | Check available appointment time slots | 0 |
| FR-08 | Create appointments as an authenticated customer | 0 |
| FR-09 | View customer appointments | 0 |
| FR-10 | Cancel eligible appointments | 0 |
| FR-11 | Support Turkish and English | 0 |
| FR-12 | Support light and dark themes | 0 |
| FR-13 | View admin dashboard, customers and appointments; approve, reject and complete eligible bookings | 1 |
| FR-14 | Support simulated individual payment and appointment rescheduling | 1 |
| FR-15 | Create, modify, activate/deactivate and delete services | 1 |
| FR-16 | Manage corporate-specific service prices | 1 |
| FR-17 | Manage closed dates and business settings | 1 |
| FR-18 | Send appointment notifications and provide email-based password reset | 1 |

### Non-functional requirements

The interface should be clear and responsive. The backend should validate incoming requests, protect customer and administrator operations, and persist data in PostgreSQL. The code should be modular, readable and documented. Sensitive credentials must not be committed to the public repository.

### Scope

Version 1 is intended for a local demonstration. Payments are simulated and email is captured in Mailpit, not delivered to external mailboxes. Production deployment, real payment integration, and comprehensive performance, penetration and cross-browser testing are outside the verified scope. See Section 6 and the test results for feature-level verification limits.

## 4. Design

### Architecture and technology

The system follows a three-tier architecture: React/Vite frontend (presentation), Spring Boot REST API (application), and PostgreSQL (data). Axios sends HTTP requests; Spring Security and JWT control access; Spring Data JPA and Hibernate provide database persistence. Version 1 features are enabled using separate backend and frontend configuration flags.

```mermaid
flowchart LR
    C[Individual or corporate customer] --> F[React frontend]
    A[Administrator] --> F
    F <-->|REST API and JWT| B[Spring Boot backend]
    B <-->|JPA and SQL| D[(PostgreSQL)]
    B -->|Local SMTP| M[Mailpit]
```

Detailed architecture: [System Architecture](docs/architecture.md).

### Backend and data design

Controllers receive requests, services implement business rules, repositories access the database, and entities represent persistent records. DTOs define request and response structures; security, configuration and exception handling are organized separately.

Main domain data includes users, vehicles, addresses, wash services, appointments, corporate-specific service prices, business settings, closed dates and password reset tokens. Customers own vehicles and addresses, and each appointment associates a customer, vehicle, service, and scheduled time.

### Frontend and booking design

The customer interface provides authentication, dashboard, vehicle/address management, booking, and appointment history. The administrator interface provides dashboard statistics, appointment management, service management, customer pricing, closed dates and business settings.

A booking begins with customer authentication, service and vehicle selection, and available date/time selection. The backend validates the request before storing an appointment. Individual demo payments may approve a booking automatically; the tested corporate workflow begins as PENDING and requires manual approval by the admin. Rescheduling the tested approved corporate booking retained the existing record and returned it to PENDING.

## 5. Team Contributions

The following division is based on the team roles, observed Version 1 branch changes and verified integration work. Each member should review and confirm the exact individual implementation and report/presentation contributions before final submission.

### Ümit Yaşar Süpürgeci — Backend and Database

Backend and database work is assigned to Ümit. The backend branches contain REST controllers, DTOs, entities, repositories, business services, Spring Security/JWT configuration and database integration. Version 1 backend changes include appointment scheduling/status and payment rules, admin operations, closed dates, corporate pricing, password reset, email integration, and additional automated tests. Representative paths are `src/main/java/com/carwash/api/`, `src/main/resources/application.properties` and `src/test/java/`. Individual file-level authorship and specific report/presentation sections are to be confirmed by Ümit.

### Elif Nur Yaygın — Frontend and User Experience

Frontend and UX work is assigned to Elif. The frontend branches contain the React/Vite interface, customer booking and account pages, admin screens, API integration, Turkish/English translations and Version 1 mode activation. Version 1 changes include appointment rescheduling, payment, profile, admin dashboard/settings and translation updates. Representative paths are `frontend/src/pages/`, `frontend/src/api.js`, `frontend/src/i18n/` and `frontend/package.json`. Individual file-level authorship and specific report/presentation sections are to be confirmed by Elif.

### Miray Kübra Öz — Integration, Testing and Documentation

Miray integrated and verified the backend and frontend branches in a local Windows environment. Version 0 work included PostgreSQL configuration, backend/frontend startup, 17 manual customer workflow tests, database verification, architecture and installation documentation, and screenshots in the README.

For Version 1, Miray:

- Checked that the frontend branch included the Version 1 backend, created the integration testing branch, backed up Version 0 PostgreSQL data, restored a separate test database, and verified data preservation.
- Ran Maven regression tests (46/46 successful), installed frontend dependencies, built and ran Version 1, and configured local Mailpit SMTP.
- Executed and documented customer/admin workflows, appointment rejection and approval, simulated payment, completion, service CRUD and activation, corporate pricing, rescheduling, closed-date slot visibility, password reset and selected role-based API access tests.
- Used browser DevTools, pgAdmin, Swagger UI, PowerShell and Mailpit to compare interface behavior, HTTP status codes, persisted data and email notifications.
- Organized evidence screenshots, recorded issues and limitations, and updated `docs/test-cases.md`, `docs/test-results.md` and `docs/bug-report.md`. Prepared the integration/testing portions of the README and report with AI assistance and planned the corresponding presentation section.

Observed Miray commits include `55ba35d` (Version 0 testing/findings), `3ca256c` (architecture, installation guide and initial report), `781f1c9` (Version 0 screenshots), and `910f6e5` (Version 1 testing/security findings).

## 6. Testing

### Method

Manual end-to-end and integration testing was combined with automated backend regression testing. Integration checks used the actual local React frontend, Spring Boot backend, PostgreSQL database and Mailpit. Version 1 testing used a separate database restored from the Version 0 backup. HTTP responses, UI state, database records and local emails were compared where applicable.

### Results

| Metric | Version 0 (Dec 23) | Version 1 (Jan 1) |
|---|---|---|
| Maven tests | 10/10 passed | 46/46 passed |
| Frontend build | Successful | Successful |
| Manual test cases/scenario groups | 17 recorded cases passed | 26 Verified, 2 Partially Verified, 1 Issue Identified |
| Automated suite scenario | Reported separately | 1 Verified by Automated Tests |

Version 1 includes 30 documented scenario groups, with the automated suite counted as one group and its 46 executions reported separately. The prioritised workflows were evaluated using actual observed results; repetitive and lower-priority scenarios were excluded from the manual scope.

Selected examples:
- Corporate booking returned HTTP 201, was PENDING, required no online payment, and became APPROVED after the admin action (HTTP 200).
- The tested rescheduling action preserved appointment ID 5, changed Jan 5 at 10:00 to Jan 6 at 14:00, preserved the 120 TRY price and returned the booking to PENDING.
- Password reset generated a local email; the old password was rejected, the new password worked and token reuse was rejected.
- Anonymous requests to the tested protected endpoints returned HTTP 403; a CUSTOMER token received 200 for the customer API and 403 for the admin statistics endpoint; an ADMIN token received 200 for that endpoint.

### Issues and limitations

The special corporate price of 90 TRY was applied, but the frontend label incorrectly indicated a standard price. The override update to 80 TRY was verified in admin and PostgreSQL but not rechecked on the customer screen. The frontend admin redirect was not independently confirmed by its screenshot, although backend role protection was tested. The dependency installation reported 16 vulnerabilities (1 critical, 9 high, 5 moderate and 1 low); compatible remediation and retesting remain necessary. Closed-date deletion and direct booking rejection, business settings changes, and password token expiry were outside the executed manual scope.

See [Test Cases](docs/test-cases.md), [Integration Test Results](docs/test-results.md), and [Bug Report](docs/bug-report.md) for procedures, evidence and limitations.

## 7. AI Usage

Miray used ChatGPT to support integration and testing: interpreting terminal errors, preparing PowerShell and SQL verification commands, organizing screenshot evidence, drafting English project documentation and planning presentation material. Example prompts or requests included asking how to open the PostgreSQL Query Tool on the correct database, requesting help after Swagger stopped working, asking for a short system flowchart, and requesting the Version 1 test screenshots in a ZIP archive.

The tool assisted with test planning and documentation; the observed application tests, terminal commands, database queries, and browser actions were executed and checked by Miray in the local environment. AI-generated suggestions were compared against actual outputs and adjusted when needed. The report distinguishes observed results, partial verification, open issues and excluded scenarios rather than claiming unexecuted tests passed. Secrets and identifiable customer information should not be included in shared artifacts.

Other members should add their own AI usage (or state that they did not use AI, if applicable) after verifying this section before final submission.

## 8. Conclusion

The incremental approach delivered the core booking system in Version 0 and integrated the prioritized Version 1 workflows in the local test environment. The successful builds, automated regressions and manual integration evidence support the January 7 presentation and subsequent project demo. Remaining work includes reviewing and addressing documented issues, confirming individual contributions and AI usage, checking the final repository, and repeating essential setup and demo tests before the January 12 submission. The reported results are evidence of the tested workflows, not a claim that the application is free of defects or production-ready.

## References

- Spring Boot Documentation: https://docs.spring.io/spring-boot/
- React Documentation: https://react.dev/
- PostgreSQL Documentation: https://www.postgresql.org/docs/
- Calendly: https://calendly.com/
- SimplyBook.me: https://simplybook.me/
