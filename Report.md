\# Car Wash Appointment System



\## Mavira Auto Spa



\*\*Course:\*\* Modern Approaches to Software Development



\*\*Team Members:\*\*



\- Ümit Yaşar Süpürgeci

\- Elif Nur Yaygın

\- Miray Kübra Öz



\*\*Version:\*\* Version 0



\*\*Date:\*\* December 23, 2026



\## 1. Introduction



Car wash businesses require an organized appointment management process to reduce scheduling conflicts, improve customer experience and manage service availability.



The Car Wash Appointment System, named Mavira Auto Spa, is a full-stack web application designed to digitalize customer registration, vehicle management and car wash appointment booking.



The main objective of the project is to provide individual and corporate customers with a convenient platform where they can view available services, select suitable appointment times, manage their vehicles and track their bookings.



The system is developed using React for the frontend, Spring Boot for the backend and PostgreSQL for database management. REST APIs connect the frontend and backend, while JWT-based authentication protects customer operations.



The project follows an incremental development approach. Version 0 focuses on essential customer workflows, while Version 1 is planned to provide advanced administration, payment and business management features.



\## 2. Related Work



Traditional car wash appointment management often relies on telephone calls, manual records or direct customer visits. These methods can require additional staff effort and may create scheduling difficulties.



Digital appointment scheduling systems provide an alternative by allowing customers to select services and available time slots through an online interface.



General-purpose scheduling platforms, such as Calendly and SimplyBook.me, demonstrate the use of online availability management, customer booking and appointment organization.



Unlike general-purpose scheduling platforms, Mavira Auto Spa focuses specifically on car wash operations. It combines appointment scheduling with vehicle information, car wash service selection, customer address management and individual or corporate customer accounts.



The project applies established web development practices, including REST API communication, layered architecture, relational database management and token-based authentication.



\## 3. Requirements and Scope



\### 3.1 Functional Requirements



| ID | Requirement |

|---|---|

| FR-01 | Users shall be able to register as individual or corporate customers. |

| FR-02 | Registered users shall be able to sign in and sign out. |

| FR-03 | Customers shall be able to manage their profile information. |

| FR-04 | Customers shall be able to manage their vehicles. |

| FR-05 | Customers shall be able to manage their addresses. |

| FR-06 | Users shall be able to view available car wash services. |

| FR-07 | Users shall be able to check available appointment time slots. |

| FR-08 | Authenticated customers shall be able to create appointments. |

| FR-09 | Customers shall be able to view their appointments. |

| FR-10 | Customers shall be able to cancel eligible appointments. |

| FR-11 | The interface shall support Turkish and English. |

| FR-12 | The interface shall support light and dark themes. |



\### 3.2 Non-Functional Requirements



| ID | Requirement |

|---|---|

| NFR-01 | The application shall provide a user-friendly and responsive interface. |

| NFR-02 | Protected customer operations shall require authentication. |

| NFR-03 | Customer and appointment data shall be stored persistently. |

| NFR-04 | Incoming requests shall be validated by the backend. |

| NFR-05 | The source code shall follow a modular and maintainable structure. |

| NFR-06 | The project shall provide documented installation and execution instructions. |

| NFR-07 | Sensitive configuration values shall not be committed to the public repository. |



\### 3.3 Version 0 Scope



Version 0 includes:



\- Individual and corporate customer registration

\- Authentication and customer profile management

\- Vehicle and address management

\- Car wash service listing

\- Appointment availability

\- Appointment creation, listing and cancellation

\- Turkish and English language support

\- Light and dark interface themes



\### 3.4 Future Scope



The following features are preserved or planned for Version 1 and are disabled in Version 0:



\- Administrative dashboard

\- Administrative appointment and customer management

\- Payment operations

\- Appointment rescheduling

\- Password reset

\- Business settings management

\- Corporate pricing management

\- Email notifications



\## 4. Design



\### 4.1 System Architecture



The application follows a three-tier architecture consisting of presentation, application and data layers.



The presentation layer is implemented using React and Vite. It provides the customer interface and communicates with the backend through REST API requests.



The application layer is implemented using Java and Spring Boot. It manages authentication, request validation, business rules and database operations.



The data layer uses PostgreSQL to store customer, vehicle, address, service and appointment information.



The architecture diagram is available in \[System Architecture](docs/architecture.md).



\### 4.2 Technology Stack



| Component | Technology |

|---|---|

| Frontend | React, Vite, Tailwind CSS |

| HTTP Client | Axios |

| Backend | Java 17, Spring Boot 3.2.4 |

| Database | PostgreSQL |

| Object-Relational Mapping | Spring Data JPA, Hibernate |

| Authentication | Spring Security, JWT |

| API Documentation | Swagger UI |

| Build Tools | Maven, npm |

| Version Control | Git, GitHub |



\### 4.3 Database Design



The relational database stores information related to customers and car wash operations.



The main entities include:



| Entity | Purpose |

|---|---|

| Users | Customer accounts and authentication information |

| Vehicles | Customer vehicle information |

| Addresses | Customer address information |

| Wash Services | Available car wash services |

| Wash Service Prices | Service pricing information |

| Appointments | Appointment and booking information |

| Business Settings | Configurable business information |

| Closed Dates | Business closure information |



The main relationships include customers owning vehicles and addresses, and appointments being associated with customers, vehicles and selected services.



\### 4.4 Backend Design



The backend is organized into separate packages for controllers, services, repositories, entities, DTOs, security, configuration and exception handling.



Controllers receive HTTP requests and return responses. Services implement business logic. Repositories provide access to persistent database records.



Spring Security and JWT-based authentication protect customer-specific operations. Version 1 routes are controlled through a configuration flag.



\### 4.5 Frontend Design



The frontend provides customer registration, login, dashboard, vehicle management, address management, service selection and appointment management screens.



Axios is used for communication with the backend REST API. The interface supports Turkish and English, as well as light and dark themes.



\### 4.6 Appointment Workflow



1\. The customer registers or signs in.

2\. The customer adds or selects a vehicle.

3\. The customer selects a car wash service.

4\. The customer selects a date and available appointment time.

5\. The frontend submits the booking request to the backend.

6\. The backend validates the request and applies booking rules.

7\. The appointment is stored in PostgreSQL.

8\. The customer views or cancels the appointment through the application.



\### 4.7 Integration Design



The frontend runs on port 3001, while the backend runs on port 8080. The frontend communicates with the backend through the `/api/v1` REST API.



The backend communicates with PostgreSQL on port 5432 using Spring Data JPA and Hibernate.



Cross-Origin Resource Sharing is configured to permit requests from the supported local frontend origins.



The initial integration cycle verified customer registration, authentication, vehicle and address management, appointment creation, listing, cancellation and database persistence.



\## References



\- Spring Boot Documentation: https://docs.spring.io/spring-boot/

\- React Documentation: https://react.dev/

\- PostgreSQL Documentation: https://www.postgresql.org/docs/

\- Calendly: https://calendly.com/

\- SimplyBook.me: https://simplybook.me/

