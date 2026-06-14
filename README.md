# Movie Ticket Booking System

A Spring Boot backend for a movie ticket booking system supporting admin catalog management, customer browsing, seat holds, bookings, payments, refunds, and non-blocking notifications.

## Tech Stack

- Java 17
- Spring Boot 4.0.7
- Maven
- MyBatis with XML mappers
- H2 embedded database
- JUnit Jupiter + Mockito for tests

## Project Scope

This repository implements a movie ticket booking backend with:

- Admin APIs for cities, theaters, screens, seats, movies, shows, pricing tiers, discount codes, and refund policies.
- Customer APIs for browsing cities, theaters, movies, shows, and show seat availability.
- Time-bound seat holds that expire automatically.
- Booking confirmation with payment simulation and seat-level lock.
- Booking cancellation with refund policy enforcement.
- Notification records for confirmations, cancellations, and refunds.
- Simple request-header based customer identity via `X-User-Id`.
- Basic data validation and consistent error handling.

## How to Run

1. Build the project:

   ```powershell
   mvn clean package
   ```

2. Run the app:

   ```powershell
   mvn spring-boot:run
   ```

3. The app starts on `http://localhost:8080`.

4. H2 console is accessible at `http://localhost:8080/h2-console`.
   - JDBC URL: `jdbc:h2:file:./data/movieticketdb`
   - User: `sa`
   - Password: empty

## How to Test

Run the complete suite:

```powershell
mvn test
```

## Data Model Overview

The application uses an H2 database with the following core tables:

- `users`: platform actors with roles `ADMIN` or `CUSTOMER`.
- `cities`: active markets.
- `theaters`: venues belonging to a city.
- `screens`: auditoriums inside theaters.
- `seats`: physical seat metadata per screen.
- `movies`: movie catalog.
- `shows`: scheduled movie screenings.
- `show_seats`: per-show seat inventory with status and pricing.
- `seat_holds`: temporary holds for a customer over show seats.
- `bookings`: confirmed booking records.
- `booking_seats`: seat-level booking line items.
- `payments`: payment records for bookings.
- `pricing_tiers`: pricing rules by seat type and schedule.
- `discount_codes`: coupon rules.
- `refund_policies`: cancellation refund rules.
- `notifications`: non-blocking notification records.

## Concurrency and Booking Rules

- Seats are held before booking to prevent duplicate booking.
- Holds expire after 10 minutes and release seats back to available.
- Booking confirmation verifies hold ownership, active status, quoted amount, and seat state.
- Seat state transitions:
  - `AVAILABLE` -> `HELD` while a hold is active
  - `HELD` -> `BOOKED` when booking is confirmed
  - `HELD` -> `AVAILABLE` when hold is released or expired
  - `BOOKED` -> `AVAILABLE` if a booking is cancelled
- Refunds are calculated from active refund policies and may be full, partial, or none.

## Authorization Model

- Admin endpoints are grouped under `/api/v1/admin` and intended for admin users.
- Customer actions require a `X-User-Id` request header.
- The app does not enforce full authentication; it uses header-based identity for demo/testing.

## Seed Data

Initial sample data is loaded from `src/main/resources/data.sql`:

- Admin user: `id=1`, `role=ADMIN`
- Customer user: `id=2`, `role=CUSTOMER`
- One city, one theater, one screen, four seats
- One movie and one scheduled show
- One discount code: `NEWYEAR10`
- Three refund policies for early, late, and no-refund windows

## API Endpoints

### Admin Catalog APIs

#### Create City
- `POST /api/v1/admin/cities`
- Body: `{ "name": "Metro City", "state": "State", "country": "Country" }`

#### List Cities
- `GET /api/v1/admin/cities`

#### Update City
- `PUT /api/v1/admin/cities/{cityId}`

#### Deactivate City
- `DELETE /api/v1/admin/cities/{cityId}`

#### Create Theater
- `POST /api/v1/admin/theaters`
- Body: `{ "cityId": 1, "name": "Cinema", "address": "123 Main" }`

#### List Theaters
- `GET /api/v1/admin/theaters`

#### Update Theater
- `PUT /api/v1/admin/theaters/{theaterId}`

#### Create Screen
- `POST /api/v1/admin/screens`
- Body: `{ "theaterId": 1, "name": "Screen 1", "totalRows": 5, "totalColumns": 10 }`

#### Create Seat
- `POST /api/v1/admin/screens/{screenId}/seats`
- Body: `{ "rowLabel": "A", "seatNumber": 1, "seatType": "REGULAR" }`

#### Create Movie
- `POST /api/v1/admin/movies`
- Body includes title, description, language, genre, durationMinutes, certification, releaseDate

#### Update Movie
- `PUT /api/v1/admin/movies/{movieId}`

#### Create Show
- `POST /api/v1/admin/shows`
- Body: `{ "movieId": 1, "screenId": 1, "startsAt": "2099-12-01T18:00:00", "endsAt": "2099-12-01T20:00:00" }`

#### Update Show
- `PUT /api/v1/admin/shows/{showId}`

#### Cancel Show
- `DELETE /api/v1/admin/shows/{showId}`

#### Create Pricing Tier
- `POST /api/v1/admin/pricing-tiers`
- Body includes theaterId, screenId, seatType, basePrice, multiplier, validFrom, validUntil

#### Create Discount Code
- `POST /api/v1/admin/discount-codes`
- Body includes code, description, discountType, discountValue, maxDiscountAmount, minimumBookingAmount, usageLimit, validFrom, validUntil

#### Create Refund Policy
- `POST /api/v1/admin/refund-policies`
- Body includes name, policyType, minMinutesBeforeShow, maxMinutesBeforeShow, refundPercentage, flatCancellationFee

### Customer Discovery APIs

#### List Active Cities
- `GET /api/v1/cities`

#### List Theaters by City
- `GET /api/v1/cities/{cityId}/theaters`

#### Search Movies
- `GET /api/v1/movies`
- Optional query params: `cityId`, `language`, `genre`

#### Get Movie Details
- `GET /api/v1/movies/{movieId}`

#### Search Shows
- `GET /api/v1/shows`
- Optional query params: `cityId`, `theaterId`, `movieId`, `date`

#### Get Show Details
- `GET /api/v1/shows/{showId}`

#### Show Seat Availability
- `GET /api/v1/shows/{showId}/seats`

### Seat Hold APIs

#### Create Seat Hold
- `POST /api/v1/seat-holds`
- Header: `X-User-Id: 2`
- Body: `{ "showId": 1, "showSeatIds": [1,2], "discountCode": "NEWYEAR10" }`

#### Get Seat Hold
- `GET /api/v1/seat-holds/{holdId}`
- Header: `X-User-Id: 2`

#### Release Seat Hold
- `DELETE /api/v1/seat-holds/{holdId}`
- Header: `X-User-Id: 2`

### Booking APIs

#### Confirm Booking
- `POST /api/v1/bookings`
- Header: `X-User-Id: 2`
- Body: `{ "holdId": 1, "paymentMethod": "CARD", "payableAmount": 360.00, "paymentReference": "PAY-123" }`

#### List Customer Bookings
- `GET /api/v1/bookings`
- Header: `X-User-Id: 2`

#### Get Booking
- `GET /api/v1/bookings/{bookingId}`
- Header: `X-User-Id: 2`

#### Cancel Booking
- `POST /api/v1/bookings/{bookingId}/cancellations`
- Header: `X-User-Id: 2`
- Body: `{ "reason": "Change of plans" }`

### Payment APIs

#### Get Payment by ID
- `GET /api/v1/payments/{paymentId}`
- Header: `X-User-Id: 2`

#### Get Payment by Booking
- `GET /api/v1/payments/bookings/{bookingId}`
- Header: `X-User-Id: 2`

### Notification APIs

#### List Notifications
- `GET /api/v1/notifications`
- Header: `X-User-Id: 2`

#### Get Notification
- `GET /api/v1/notifications/{notificationId}`
- Header: `X-User-Id: 2`

## API Behavior Notes

- `X-User-Id` is required for customer-facing endpoints.
- Booking and hold requests validate ownership and state.
- Seat holds expire automatically after 10 minutes.
- Discount code validation checks active status, validity window, minimum booking amount, and usage limits.
- Cancellation refund is computed using configured refund policies.

## Assumptions and Tradeoffs

- Identity is simulated via `X-User-Id`; no full login flow is implemented.
- Notifications are persisted to the database and not sent via an external provider.
- Payment is simulated as successful when booking confirms.
- Pricing and refund rules are managed via admin-created catalog data.
- The app uses H2 for local persistence and test isolation.

## Development Notes

- MyBatis XML mappers are loaded from `classpath:mapper/*.xml`.
- Schema and seed data are initialized from `schema.sql` and `data.sql`.
- Types are modeled with enums for roles, seat status, booking status, payment status, discount and refund behavior.

## AI Workflow

- Generated README from actual controller and service code.
- Verified endpoint names, request/response DTOs, and runtime persistence.
- Documented sample seed data and concurrency assumptions.
