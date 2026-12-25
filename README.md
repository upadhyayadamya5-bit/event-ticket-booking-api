# Event Ticket Booking API

A REST API to manage events and book seats, built so that simultaneous requests cannot oversell an event.

**Stack:** Java 21, Spring Boot, Spring Data JPA, H2, Maven, JUnit

## Features
- Create, view, update and delete events, with input validation
- Book and cancel seats
- Search events by city, with pagination
- Clear JSON error responses (400, 404, 409)

## Preventing double booking
Each event has a `@Version` field (optimistic locking). If two requests update the same event at once, one is rejected and retried with fresh data, up to 20 attempts.

A JUnit test sends 30 simultaneous requests for 10 seats and checks that exactly 10 succeed. Without the retry, only 6 succeeded in one run.

## Run it
```
.\mvnw spring-boot:run
.\mvnw test
```
The app runs on http://localhost:8080. Data is held in memory and resets on restart.

## Endpoints
| Method | URL | Purpose |
|---|---|---|
| GET | /api/events?city=&page=0&size=10 | List or search events |
| GET | /api/events/{id} | View one event |
| POST | /api/events | Create an event |
| PUT | /api/events/{id} | Update an event |
| DELETE | /api/events/{id} | Delete an event |
| POST | /api/events/{eventId}/bookings | Book seats |
| GET | /api/events/{eventId}/bookings | List bookings |
| DELETE | /api/events/{eventId}/bookings/{bookingId} | Cancel a booking |