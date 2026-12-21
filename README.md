# Car Wash Appointment and Management System

## Group 14

This web application lets individual and corporate customers create and manage car-wash appointments. It also provides an administrator area for managing customers, services, appointments, working hours and closed dates.

## Screenshot

Add a current screenshot of the running application here before the final submission. Save it as `docs/screenshots/home.png` and replace the line below with `![Application home screen](docs/screenshots/home.png)`.

_Screenshot will be added after the final UI test._

## Features

- Registration, login and JWT-based authentication
- Individual and corporate customer accounts
- Vehicle and address management
- Appointment creation, cancellation and rescheduling
- Available-slot calculation and capacity checks
- Service catalogue and vehicle-based pricing
- Administrator dashboard, service management, appointment status management and closed dates
- Turkish and English user-interface support

## Technology

- Frontend: React, Vite, React Router, Axios and Tailwind CSS
- Backend: Java 17, Spring Boot, Spring Security, Spring Data JPA and Maven
- Database: PostgreSQL

## Prerequisites

Install Java 17, Node.js 18 or newer, and PostgreSQL 15 or newer.

## Installation and Running

### 1. Create the database

Create a PostgreSQL database named `carwash_db`.

### 2. Configure the backend

Copy `backend/src/main/resources/application.properties.example` to `backend/src/main/resources/application.properties`. Set the PostgreSQL username and password, then set a private Base64 JWT secret. Do not commit this file because it may contain credentials.

### 3. Start the backend

From the `backend` folder, run:

```bash
mvn spring-boot:run
```

The API runs at `http://localhost:8080/api/v1`. Swagger UI is available at `http://localhost:8080/api/v1/swagger-ui.html` when enabled in the configuration.

### 4. Start the frontend

Open another terminal in the `frontend` folder and run:

```bash
npm install
npm run dev
```

Vite displays the local address in the terminal (normally `http://localhost:5173`). The frontend uses `http://localhost:8080/api/v1` by default. To use another API address, set `VITE_API_URL` in a local `frontend/.env` file.

## Project Structure

```text
backend/       Spring Boot REST API
frontend/      React web application
presentations/ Presentation slides submitted after each presentation day
docs/          Screenshots and supporting project material
Report.md      Project report
```

## Documentation

The project report is in [Report.md](Report.md). Presentation slides will be stored in `presentations/`.
