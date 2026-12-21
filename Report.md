# Car Wash Appointment and Management System

## 1. Introduction

Car-wash businesses often manage appointments through phone calls or informal messages. This makes it harder to see available times, keep customer and vehicle information together, and avoid scheduling conflicts. Our project is a web-based appointment and management system for a car-wash business.

Customers can create an account, register vehicles and addresses, select a service, view available slots, and manage their appointments. Administrators can manage services, appointments, users, business settings and closed dates. The project aims to make booking clearer for customers and daily planning easier for staff.

## 2. Related Work

Existing online car-care platforms show that customers expect self-service appointment booking, vehicle details and service selection. For example, [Washos](https://www.washos.com/) and [Spiffy](https://my.getspiffy.com/) provide online booking for car-care services. Our system applies the same general idea to a local car-wash business, with a focus on time-slot capacity, delivery method, corporate customers and an administrative dashboard.

## 3. Requirements and Scope

### Functional requirements

- Customers can register and log in as individual or corporate users.
- Customers can add, update and remove vehicles and addresses.
- Customers can browse active wash services and book an available time slot.
- Customers can view, cancel and reschedule their appointments.
- The system calculates availability using operating hours, service duration, capacity and closed dates.
- Administrators can manage appointments, users, services, business settings and closed dates.
- The system supports role-based access for customers and administrators.

### Non-functional requirements

- The interface should work on desktop and mobile browsers.
- Passwords must not be stored as plain text, and protected API routes require authentication.
- The application should return clear validation and error messages.
- Secrets and local database credentials must remain outside version control.

### Scope

The first version includes appointment management, vehicle and address management, service management, administrator functions and PostgreSQL persistence. The payment route is currently a project workflow step rather than an external payment-provider integration. Future work may include a real payment gateway, production email delivery, more automated tests and deployment.

## 4. Design

### Architecture

```text
React + Vite frontend
        |
        | HTTP / JSON, JWT
        v
Spring Boot REST API
        |
        | JPA / Hibernate
        v
PostgreSQL database
```

The React frontend contains public/authentication pages, customer pages and administrator pages. Axios sends API requests and attaches the access token to protected requests. The Spring Boot backend exposes REST controllers, applies authentication and authorization rules, validates requests and implements appointment business rules. PostgreSQL stores users, vehicles, addresses, services, appointments, business settings and closed dates.

### Main entities

- **User:** customer or administrator profile and account role.
- **Vehicle:** a customer vehicle, including its type for price calculation.
- **Address:** a customer pickup address for valet appointments.
- **WashService:** service name, duration, price and active status.
- **Appointment:** selected customer, vehicle, service, date, slot, status and delivery method.
- **ClosedDate / BusinessSetting:** operational rules used by the availability calculation.

### Appointment flow

1. The customer signs in and selects a vehicle and service.
2. The frontend requests slots available for the selected date.
3. The backend checks working hours, closed dates, service duration and capacity.
4. The customer confirms the appointment.
5. The administrator can review and update the appointment status.

## 5. Team Contributions

To be completed with the actual work of each group member before the final submission. For every member, list the GitHub username, the features/files they worked on, report or presentation work, tests performed and the related commit links.

## 6. Testing

To be completed after testing the final version. Record the environment, test cases, expected and actual results, and at least one bug found and fixed.

## 7. AI Usage

To be completed honestly before final submission. List the tools used, the tasks they assisted with, representative prompts and how the output was reviewed or changed by the team.

## 8. Conclusion

To be completed for the final submission. Summarize the delivered system, its limitations and potential next steps.
