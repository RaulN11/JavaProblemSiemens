# Java Train Ticketing API

A REST API for managing train schedules, bookings, and delay notifications. Built with Spring Boot, Spring Security, Spring Data JPA, and H2. No frontend has been developed, everything was tested using Postman.

---

## Stack

- Java 17, Spring Boot 3.4.5
- Spring Security 
- Spring Data JPA + H2
- Spring Mail

---

## Running

```bash
mvn spring-boot:run
```

App runs on `http://localhost:8080`.

Configure mail in `application.properties`

---

## Auth

HTTP Basic Auth. Two roles: `ROLE_ADMIN` and `ROLE_CUSTOMER`.

Register a user first:
```
POST /api/auth/register
{
  "username": "admin",
  "email": "admin@test.com",
  "password": "admin123",
  "role": "ROLE_ADMIN"
}
```

---

## Endpoints

### Admin (`ROLE_ADMIN` required)

| Method | URL | Description |
|--------|-----|-------------|
| GET/POST | `/api/admin/stations` | List / create stations |
| GET/PUT/DELETE | `/api/admin/stations/{id}` | Get / update / delete station |
| GET/POST | `/api/admin/routes` | List / create routes |
| GET/PUT/DELETE | `/api/admin/routes/{id}` | Get / update / delete route |
| GET/POST | `/api/admin/trains` | List / create trains |
| GET/PUT/DELETE | `/api/admin/trains/{id}` | Get / update / delete train |
| GET | `/api/admin/bookings/train/{trainId}` | All bookings for a train |
| POST | `/api/admin/delays` | Report a delay (notifies passengers by email) |
| GET | `/api/admin/delays/train/{trainId}` | List delays for a train |

### Customer (`ROLE_CUSTOMER` or `ROLE_ADMIN`)

| Method | URL | Description |
|--------|-----|-------------|
| GET | `/api/schedules/connections?originId=&destinationId=` | Find connections between two stations |
| POST | `/api/bookings` | Book seats on a train |
| DELETE | `/api/bookings/{id}` | Cancel a booking |
| GET | `/api/bookings/my?email=` | List bookings by customer email |

---

## How to test (Postman)

1. Register an admin user via `POST /api/auth/register`
2. Create stations, create a route using their IDs, create a train on that route
3. Search connections using station IDs
4. Register a customer, book tickets using stop IDs from the route response
5. Report a delay as admin, passengers with confirmed bookings get an email

---

## Notes

- `originStopId` / `destinationStopId` in booking requests are **stop IDs** (from the route response), not station IDs
- Connections support both direct routes and one-changeover routes, sorted by arrival time
- Overbooking is prevented with pessimistic locking
- Email errors are logged but don't fail the transaction
- H2 is in-memory by default, data resets on restart.
