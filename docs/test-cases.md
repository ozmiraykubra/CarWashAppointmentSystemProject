\# Car Wash Appointment System – Test Cases



\## 1. Test Information



\- Project: Car Wash Appointment System (Mavira Auto Spa)

\- Version: Version 0

\- Tester: Miray Kübra Öz

\- Responsibility: Integration and Testing

\- Test Date: December 23, 2026

\- Testing Type: Manual Functional and End-to-End Testing



\## 2. Test Environment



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



\## 3. Test Cases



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



\## 4. Test Summary



\- Total functional test cases: 17

\- Passed: 17

\- Failed: 0

\- Functional test pass rate: 100%



\## 5. Additional Verification



\- Backend automated tests: 10 passed, 0 failed.

\- Frontend production build: Successful.

\- Backend startup: Successful.

\- Frontend startup: Successful.

\- PostgreSQL connection: Successful.

\- Swagger UI accessibility: Successful.



\## 6. Limitations



The results represent the executed Version 0 test scenarios. They do not guarantee the absence of all software defects or security vulnerabilities.



Dependency vulnerabilities identified by npm audit require further investigation and remediation.



Comprehensive performance, penetration, cross-browser and automated end-to-end testing are outside the scope of this initial test cycle.

