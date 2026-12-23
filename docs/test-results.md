\# Version 0 – Integration Test Results



\## Test Execution Information



\- Tester: Miray Kübra Öz

\- Date: December 23, 2026

\- Branch: integration-testing-version0



\## 1. Backend Verification



The backend was tested using Maven.



Command:



`mvn clean test`



Results:



\- Tests executed: 10

\- Failures: 0

\- Errors: 0

\- Skipped: 0

\- Build result: SUCCESS



The Spring Boot application was successfully started and connected to PostgreSQL.



\## 2. Frontend Verification



The frontend dependencies were installed using npm ci.



\- Installed packages: 163

\- Build tool: Vite 5.4.21

\- Transformed modules: 1,694

\- Production build duration: 5.35 seconds

\- Development server startup: 528 milliseconds

\- Build result: SUCCESS



\## 3. API Verification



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



\## 4. Database Verification



PostgreSQL connectivity was verified using psql and pgAdmin.



User, vehicle, address and appointment records were checked during manual integration testing.



The address query returned two stored records.



Appointment creation and cancellation were tested through the customer interface and database verification.



\## 5. Functional Test Results



| Metric | Result |

|---|---|

| Total test cases | 17 |

| Passed | 17 |

| Failed | 0 |

| Pass rate | 100% |



\## 6. Security Audit



The npm audit command reported the following dependency vulnerabilities:



| Severity | Count |

|---|---:|

| Critical | 1 |

| High | 9 |

| Moderate | 5 |

| Low | 1 |

| Total | 16 |



Forced dependency upgrades were not applied because they could introduce breaking changes.



\## 7. Conclusion



All planned Version 0 functional test scenarios passed during manual execution.



The frontend, backend and PostgreSQL database successfully supported the tested customer workflows.



Dependency security remediation and additional non-functional testing remain future tasks.

