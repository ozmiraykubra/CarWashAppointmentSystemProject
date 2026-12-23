# Mavira frontend — Version 0

The current frontend design, logo, customer screens and Version 1 source files are retained. The default build and development server use Version 0 (customer booking).

## Development (PowerShell, from frontend/)
```powershell
npm ci
npm run dev
```
API URL defaults to http://localhost:8080/api/v1. If needed, set VITE_API_BASE_URL before starting Vite.

## Version 0 scope
- Individual and corporate registration, login, profile and password change.
- Vehicles and addresses, services, available slots, booking, appointment list and cancellation.
- The password-reset UI, payment page and admin routes are not accessible.
- The Axios request interceptor rejects Version 1 API requests locally; the backend remains responsible for security.
- The public GET /admin/closed-dates remains allowed.
- After a successful booking, Version 0 sends the user to My Appointments, even if the backend returns paymentRequired=true. It does not mark payment as completed.

## Switch to Version 1 later
First enable APP_VERSION1_ENABLED=true on the backend and configure the required admin and mail settings. In a separate frontend PowerShell terminal:
```powershell
$env:VITE_APP_VERSION1_ENABLED="true"
npm run dev
```
Stop the server and run the following to return to Version 0:
```powershell
Remove-Item Env:VITE_APP_VERSION1_ENABLED -ErrorAction SilentlyContinue
npm run dev
```
The same environment flag works with npm run build. A server restart or rebuild is necessary when changing it.

## Demo smoke test
1. Confirm the forgot-password link is absent and direct /admin, /payment and /forgot-password paths do not open those screens in Version 0.
2. Register and sign in using a demo customer; add a vehicle.
3. Select a wash service, choose an available date and time, and book.
4. Confirm the booking appears in My Appointments and database, then cancel a test booking.
5. Repeat with a corporate customer and test saved addresses if needed.

Both frontend modes were built successfully. The Version 0 API scope helper passed 11 local checks. Browser end-to-end testing could not be completed in the preparation environment, so a running backend and PostgreSQL must still be tested on the group's computer.
