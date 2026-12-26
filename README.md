# Event Ticket Booking API

A REST API to manage events and book seats, built so that simultaneous requests cannot oversell an event.

**Website:** https://event-ticket-booking-api-8101.onrender.com

**Try it live (Swagger):** https://event-ticket-booking-api-8101.onrender.com/swagger-ui.html

**Stack:** Java 21, Spring Boot, Spring Security (JWT), Spring Data JPA, PostgreSQL, H2, Maven, JUnit, Docker

## Features
- Create, view, update and delete events, with input validation
- Book and cancel seats
- Search events by city, with pagination
- Register and log in with JWT; admin and customer roles
- Customers can cancel only their own bookings
- Clear JSON responses for validation, not-found and conflict errors

## Preventing double booking
Each event has a `@Version` field (optimistic locking). If two requests update the same event at once, one is rejected and retried with fresh data, up to 20 attempts.

A JUnit test (on H2) sends 30 simultaneous requests for 10 seats and checks that exactly 10 succeed. Without the retry, only 6 succeeded in one run.

## Run it locally
```
.\mvnw spring-boot:run
.\mvnw test
```
Runs on http://localhost:8080 with an in-memory H2 database. The deployed app uses PostgreSQL, set through `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `ADMIN_PASSWORD` and `JWT_SECRET`.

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