\# Bug and Issue Report – Version 0



\*\*Prepared by:\*\* Miray Kübra Öz



\*\*Date:\*\* December 23, 2026



\## ISSUE-001 – PostgreSQL Authentication Failure



\- Category: Environment Configuration

\- Severity: High

\- Status: Resolved



\### Description



The backend initially failed to start because the PostgreSQL password was not passed through the required environment variable.



\### Root Cause



The DB\_PASSWORD environment variable was missing.



\### Resolution



The database password was securely assigned to the environment variable before starting the Spring Boot application.



\### Verification



The backend started successfully, and Swagger UI and the services API became accessible.



\## ISSUE-002 – Frontend Dependency Vulnerabilities



\- Category: Dependency Security

\- Severity: Critical

\- Status: Open



\### Description



The npm audit command reported 16 dependency vulnerabilities:



\- 1 critical

\- 9 high

\- 5 moderate

\- 1 low



Affected packages include Axios, React Router, esbuild, i18next and PostCSS.



\### Recommended Action



Review the affected dependency versions and advisory applicability. Apply compatible security updates in a separate branch and repeat the build and functional regression tests.



Forced upgrades should be evaluated carefully because they may introduce breaking changes.



\## ISSUE-003 – Outdated Browserslist Data



\- Category: Maintenance

\- Severity: Low

\- Status: Open



\### Description



The frontend build reported outdated browser compatibility data.



\### Impact



The warning did not prevent the frontend from building or running.



\### Recommended Action



Update the browser compatibility database in a controlled maintenance update and verify the production build.



\## ISSUE-004 – Repeated API Requests



\- Category: Performance Observation

\- Severity: Not yet assessed

\- Status: Investigation Required



\### Description



Repeated vehicle and appointment list requests were observed in browser DevTools.



\### Possible Cause



React development-mode behavior may contribute to repeated requests. The root cause has not been confirmed.



\### Recommended Action



Inspect the relevant React components and compare development and production behavior before making code changes.



\## Summary



No functional defects were observed in the 17 executed manual test scenarios. Configuration, dependency security and maintenance findings are documented separately.

