\# System Architecture



\## Three-Tier Architecture



```mermaid

flowchart TD

&#x20;   U\["Individual / Corporate Customer"]



&#x20;   subgraph Frontend\["Presentation Layer - Port 3001"]

&#x20;       UI\["React + Vite + Tailwind CSS"]

&#x20;       AUTH\["Authentication"]

&#x20;       VEH\["Vehicles and Addresses"]

&#x20;       BOOK\["Appointment Booking"]

&#x20;   end



&#x20;   subgraph Backend\["Application Layer - Port 8080"]

&#x20;       SEC\["Spring Security and JWT"]

&#x20;       CTRL\["REST Controllers"]

&#x20;       SVC\["Business Services"]

&#x20;       REP\["JPA Repositories"]

&#x20;   end



&#x20;   subgraph Database\["Data Layer - Port 5432"]

&#x20;       DB\[("PostgreSQL - carwash\_db")]

&#x20;   end



&#x20;   U --> UI

&#x20;   UI --> AUTH

&#x20;   UI --> VEH

&#x20;   UI --> BOOK

&#x20;   UI <-->|REST API / JSON| SEC

&#x20;   SEC --> CTRL

&#x20;   CTRL --> SVC

&#x20;   SVC --> REP

&#x20;   REP <-->|Hibernate / JDBC| DB

```



\## Architecture Description



The Car Wash Appointment System follows a three-tier architecture.



\- \*\*Presentation Layer:\*\* React provides the customer interface, while Vite supports frontend development and production builds. Axios handles REST API communication.

\- \*\*Application Layer:\*\* Spring Boot implements REST endpoints, authentication, validation and business logic. Spring Security and JWT protect authenticated operations.

\- \*\*Data Layer:\*\* PostgreSQL stores customer, vehicle, address, service and appointment information. Spring Data JPA and Hibernate manage database interactions.



\## Integration



The frontend communicates with the backend through HTTP requests and JSON responses. The backend validates incoming requests, executes business logic and communicates with PostgreSQL.



Version 0 enables customer booking workflows. Advanced administrative and payment features remain disabled until Version 1 is explicitly enabled.

