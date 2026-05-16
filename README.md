# Flight Ticket Booking API

A small REST API for a flight ticket booking system, built with Spring Boot 3 and Java 17.
All state is kept in memory (no database). The API is intentionally tiny: register a flight,
book seats on it, and cancel a booking. Bookings are protected against overbooking under
concurrent requests.

## Requirements

- Java 17 or newer
- The Maven Wrapper (`./mvnw`) is bundled. No global Maven installation is needed.

## How to run

```bash
./mvnw spring-boot:run
```

The service starts on `http://localhost:8080`.

To build a runnable jar:

```bash
./mvnw clean package
java -jar target/flight-booking-api-0.0.1-SNAPSHOT.jar
```

To run the tests:

```bash
./mvnw test
```

## API

| Method | Path                    | Purpose                            | Success status   |
| ------ | ----------------------- | ---------------------------------- | ---------------- |
| POST   | `/api/v1/flights`       | Register a flight                  | `201 Created`    |
| POST   | `/api/v1/bookings`      | Book seats on a flight             | `201 Created`    |
| DELETE | `/api/v1/bookings/{id}` | Cancel a booking and release seats | `204 No Content` |

Error responses share a common JSON shape:

```json
{
  "timestamp": "2026-05-15T10:00:00Z",
  "status": 409,
  "error": "Conflict",
  "message": "Not enough seats on flight AI101: requested 3, available 1",
  "path": "/api/v1/bookings"
}
```

| Situation                                        | HTTP status |
| ------------------------------------------------ | ----------- |
| Request body fails validation / malformed JSON   | `400`       |
| Flight or booking does not exist                 | `404`       |
| Overbooking, duplicate flight, already cancelled | `409`       |
| Unhandled server error                           | `500`       |

## Example requests

### 1. Register a flight

```bash
curl -i -X POST http://localhost:8080/api/v1/flights \
  -H "Content-Type: application/json" \
  -d '{
    "flightNumber": "AI101",
    "origin": "BLR",
    "destination": "DEL",
    "departureTime": "2026-12-01T08:30:00Z",
    "totalSeats": 3
  }'
```

### 2. Book two seats

```bash
curl -i -X POST http://localhost:8080/api/v1/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "flightNumber": "AI101",
    "passengerName": "Ada Lovelace",
    "passengerEmail": "ada@example.com",
    "seatCount": 2
  }'
```

The response includes a generated `id` (UUID). Keep it to cancel later.

### 3. Try to overbook (only 1 seat left)

```bash
curl -i -X POST http://localhost:8080/api/v1/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "flightNumber": "AI101",
    "passengerName": "Grace Hopper",
    "passengerEmail": "grace@example.com",
    "seatCount": 2
  }'
# -> 409 Conflict
```

### 4. Cancel a booking

```bash
curl -i -X DELETE http://localhost:8080/api/v1/bookings/<booking-id>
# -> 204 No Content
```

## Design notes

- **In-memory only.** `FlightRepository` and `BookingRepository` use
  `ConcurrentHashMap`. Restarting the service wipes all state.
- **Overbooking protection.** Seat availability lives in `SeatInventory`, a
  separate component holding an `AtomicInteger` per flight. Reservations use a
  `compareAndSet` loop, so the check-and-decrement is atomic and lock-free, and
  bookings on different flights never block each other. The covering test
  `BookingServiceTest#concurrent_bookings_never_overbook_the_flight` fires 200
  concurrent bookings at a 5-seat flight and asserts exactly 5 succeed.
- **Idempotent cancel-twice.** `Booking.status` is an `AtomicReference`. The
  cancel path uses `compareAndSet(CONFIRMED, CANCELLED)` so only the first
  cancellation can release seats; a second one returns `409 Conflict`.
- **Immutable `Flight`.** The domain entity has no mutable seat counter; all
  mutability is contained in `SeatInventory`. This keeps domain logic free of
  concurrency primitives and makes the model easier to reason about.
- **Layering.** `controller` -> `service` -> `repository`, with DTOs in `dto`
  and domain types in `model`. The `controller` layer never sees the in-memory
  map, and the `model` layer never sees HTTP.

## What I would improve with more time

- Replace the in-memory store with a real database. Use either DB-level row
  locking (`SELECT ... FOR UPDATE`) or optimistic locking on the flight row so
  overbooking is prevented across instances, not just within one JVM.
- Add idempotency support on `POST /api/v1/bookings` via an `Idempotency-Key`
  header so retried HTTP requests cannot create duplicate bookings.
- Emit domain events (e.g. `BookingConfirmed`, `BookingCancelled`) through an
  outbox so side effects like confirmation emails are reliable.
- Add Micrometer metrics (`bookings_created_total`,
  `bookings_rejected_overbooking_total`) and request tracing.
- Publish an OpenAPI / Swagger contract and add end-to-end MockMvc tests
  covering every error path.
- Add authentication and per-user authorization (intentionally out of scope here).
