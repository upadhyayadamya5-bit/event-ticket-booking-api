# Event Ticket Booking API

A REST API to manage events and book seats, built so that simultaneous requests cannot oversell an event.

**Stack:** Java 21, Spring Boot, Spring Security (JWT), Spring Data JPA, H2, Maven, JUnit

## Features
- Create, view, update and delete events, with input validation
- Book and cancel seats
- Search events by city, with pagination
- Register and log in with JWT; admin and customer roles
- Customers can cancel only their own bookings
- Clear JSON responses for validation, not-found and conflict errors

## Preventing double booking
Each event has a `@Version` field (optimistic locking). If two requests update the same event at once, one is rejected and retried with fresh data, up to 20 attempts.

A JUnit test sends 30 simultaneous requests for 10 seats and checks that exactly 10 succeed. Without the retry, only 6 succeeded in one run.

## Run it
```
.\mvnw spring-boot:run
.\mvnw test
```
The app runs on http://localhost:8080. Data is held in memory and resets on restart.

The default admin password and JWT secret are for local use only. Set `ADMIN_PASSWORD` and `JWT_SECRET` (at least 32 characters) before deploying.

## Endpoints
| Method | URL | Who |
|---|---|---|
| POST | /api/auth/register | Anyone |
| POST | /api/auth/login | Anyone |
| GET | /api/events?city=&page=0&size=10 | Anyone |
| GET | /api/events/{id} | Anyone |
| POST | /api/events | Admin |
| PUT | /api/events/{id} | Admin |
| DELETE | /api/events/{id} | Admin |
| POST | /api/events/{eventId}/bookings | Logged in |
| GET | /api/events/{eventId}/bookings | Admin |
| DELETE | /api/events/{eventId}/bookings/{bookingId} | Owner or admin |

Send the token as `Authorization: Bearer <token>`.