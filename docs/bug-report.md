# Bug and Issue Report – Version 0

**Prepared by:** Miray Kübra Öz

**Date:** December 23, 2026

## ISSUE-001 – PostgreSQL Authentication Failure

- Category: Environment Configuration

- Severity: High

- Status: Resolved

### Description

The backend initially failed to start because the PostgreSQL password was not passed through the required environment variable.

### Root Cause

The DB_PASSWORD environment variable was missing.

### Resolution

The database password was securely assigned to the environment variable before starting the Spring Boot application.

### Verification

The backend started successfully, and Swagger UI and the services API became accessible.

## ISSUE-002 – Frontend Dependency Vulnerabilities

- Category: Dependency Security

- Severity: Critical

- Status: Open

### Description

The npm audit command reported 16 dependency vulnerabilities:

- 1 critical

- 9 high

- 5 moderate

- 1 low

Affected packages include Axios, React Router, esbuild, i18next and PostCSS.

### Recommended Action

Review the affected dependency versions and advisory applicability. Apply compatible security updates in a separate branch and repeat the build and functional regression tests.

Forced upgrades should be evaluated carefully because they may introduce breaking changes.

## ISSUE-003 – Outdated Browserslist Data

- Category: Maintenance

- Severity: Low

- Status: Open

### Description

The frontend build reported outdated browser compatibility data.

### Impact

The warning did not prevent the frontend from building or running.

### Recommended Action

Update the browser compatibility database in a controlled maintenance update and verify the production build.

## ISSUE-004 – Repeated API Requests

- Category: Performance Observation

- Severity: Not yet assessed

- Status: Investigation Required

### Description

Repeated vehicle and appointment list requests were observed in browser DevTools.

### Possible Cause

React development-mode behavior may contribute to repeated requests. The root cause has not been confirmed.

### Recommended Action

Inspect the relevant React components and compare development and production behavior before making code changes.

## Summary

No functional defects were observed in the 17 executed manual test scenarios. Configuration, dependency security and maintenance findings are documented separately.


---

# Version 1 – Bug and Issue Report

**Prepared by:** Miray Kübra Öz  
**Date:** January 1, 2027  
**Branch:** `integration-testing-version1`

## ISSUE-005 – Incorrect corporate price label

- Category: User Interface / Pricing communication
- Severity: Low (proposed)
- Status: Open

**Steps:** Set a corporate-specific exterior wash price of 90 TRY (standard price 120 TRY). Sign in as that corporate customer and open service selection.

**Expected:** The price is displayed as a corporate/special price (or otherwise clearly distinguished from the standard price).

**Observed:** The correct 90 TRY amount is applied, but the label reads “Standart fiyat” (standard price). The individual account continued to see the standard 120 TRY amount. Removing the override restored 120 TRY for the corporate account.

**Impact:** The displayed pricing amount works in the tested scenario, but the label can mislead corporate customers.

**Recommended action:** Derive the price label from the actual applied price type, rather than the global service price label; verify the UI in Turkish and English and repeat the corporate/individual price comparison.

Evidence: [Corporate customer price](screenshots/version1/corporate-price-customer-90.png); [database override](screenshots/version1/corporate-price-create-database.png).

## Existing issues rechecked during Version 1

| Issue | Status | Observation |
|---|---|---|
| ISSUE-001 – PostgreSQL authentication | Resolved | Backend successfully started against a separate local test database. |
| ISSUE-002 – Dependency vulnerabilities | Open | npm ci again reported 16 vulnerabilities (1 critical, 9 high, 5 moderate, 1 low). No forced upgrade was applied. Advisory applicability remains to be reviewed. |
| ISSUE-003 – Browserslist data | Open | Vite build reported outdated compatibility data; build still succeeded. |
| ISSUE-004 – Repeated API requests | Investigation Required | Repeated requests remained visible in development-mode DevTools; cause and production impact remain unconfirmed. |

## Additional observations (not confirmed defects)

- The admin completed a test appointment before its scheduled date. Whether this is valid business behavior requires clarification; do not classify it as a defect before confirming the requirement.
- A closed date displayed no available time slots, but the Next button appeared active. Its actual behavior without a selected time and direct API submission were not tested.
- Updating the corporate price to 80 TRY was confirmed in admin and PostgreSQL; customer-facing recheck was outside the executed scope.

## Follow-up

Prioritize dependency advisory review, correct the pricing label, and retest after changes. These test results do not establish complete production security.
