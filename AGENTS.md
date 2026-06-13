# AGENTS.md

Guidance for AI coding agents working on this repository.

## Project Mission

Build a Spring Boot backend for a movie ticket booking system. The product must support multiple cities, theaters, shows, seat layouts, seat-level booking, time-bound seat holds, pricing tiers, discount codes, payment, booking confirmation, cancellation refunds, and non-blocking notifications.

Prefer a complete, well-reasoned backend over a minimal demo.

## Target Stack

- Java 17
- Spring Boot 4.0.7
- Maven
- Spring Web MVC
- MyBatis
- H2 database for local persistence/testing unless changed deliberately
- WAR packaging

Do not add a frontend, deployment setup, containers, CI/CD, OAuth, SSO, MFA, or production observability.

## Core Requirements

Implement REST APIs for:

- Admin management of cities, theaters, halls/screens, seat layouts, movies, shows, pricing tiers, discount codes, and refund policies.
- Customer browsing by city, movie, theater, and show.
- Seat availability lookup for a show.
- Time-bound seat holds that expire automatically.
- Booking confirmation after payment.
- Booking cancellation with refund calculation.
- Customer booking history.

Core behavior must include:

- Persistence to a real database, even if local H2 is used.
- Basic role-based access control for `ADMIN` and `CUSTOMER`.
- Validation for request DTOs and business rules.
- Consistent error responses.
- Unit and integration tests for the main flows.

## Domain Model Guidance

Use clear domain boundaries and keep the model layer in `src/main/java/com/pranit/dmg_assignment/movie_ticket_booking_system/model`.

The intended model is:

- `User`: platform actor with `ADMIN` or `CUSTOMER` role.
- `City`: market/location where theaters operate.
- `Theater`: cinema venue within a city.
- `Screen`: auditorium inside a theater.
- `Seat`: physical seat on a screen, including row/number and type.
- `Movie`: movie metadata such as title, language, genre, duration, and rating.
- `Show`: scheduled movie screening on a screen.
- `ShowSeat`: per-show seat inventory and current status. This is the main model for seat availability and concurrency.
- `SeatHold`: temporary customer hold over one or more show seats with an expiry timestamp.
- `Booking`: confirmed or cancelled customer booking.
- `BookingSeat`: seat-level line item for a booking.
- `Payment`: payment record tied to a booking.
- `PricingTier`: configurable pricing rule by seat type/day/show.
- `DiscountCode`: coupon or promotion rule.
- `RefundPolicy`: cancellation/refund rule.
- `Notification`: non-blocking booking/reminder/cancellation notification record.

Use enums for finite states and categories:

- `UserRole`: `ADMIN`, `CUSTOMER`
- `TheaterStatus`: `ACTIVE`, `INACTIVE`
- `SeatType`: `REGULAR`, `PREMIUM`
- `SeatStatus`: `AVAILABLE`, `HELD`, `BOOKED`, `BLOCKED`
- `ShowStatus`: `SCHEDULED`, `CANCELLED`, `COMPLETED`
- `HoldStatus`: `ACTIVE`, `CONFIRMED`, `EXPIRED`, `RELEASED`
- `BookingStatus`: `PENDING_PAYMENT`, `CONFIRMED`, `CANCELLED`, `FAILED`
- `PaymentStatus`: `INITIATED`, `SUCCESS`, `FAILED`, `REFUNDED`
- `PaymentMethod`: `CARD`, `UPI`, `NET_BANKING`, `WALLET`, `CASH`
- `DiscountType`: `PERCENTAGE`, `FLAT`
- `RefundPolicyType`: `FULL`, `PARTIAL`, `NONE`
- `NotificationType`: `BOOKING_CONFIRMATION`, `BOOKING_CANCELLATION`, `SHOW_REMINDER`, `REFUND_PROCESSED`
- `NotificationStatus`: `PENDING`, `SENT`, `FAILED`

Keep money values as `BigDecimal`. Store date/time values using `LocalDateTime` consistently unless a later persistence decision requires `Instant` or `OffsetDateTime`. Avoid floating-point values for pricing, discounts, payments, and refunds.

Model relationships should be represented by IDs in the model objects for now, keeping them mapper-friendly for MyBatis. Rich joins can be handled through DTOs or query-specific response objects later.

## Booking and Concurrency Rules

Seat allocation is the most important correctness area.

- Never allow the same show seat to be confirmed in more than one active booking.
- A seat can be available, held, booked, or released/cancelled.
- Holds must have an expiry timestamp.
- Expired holds must not block future holds or bookings.
- Booking confirmation must verify that the customer owns a valid, unexpired hold.
- Use database transactions for hold, payment, booking confirmation, and cancellation flows.
- Prefer database constraints and transactional updates to enforce uniqueness.
- If using MyBatis/H2, design SQL updates so concurrent attempts serialize correctly. For example, update by expected state and check affected row counts.

Document any simplifying assumptions in `README.md`.

## Pricing, Discounts, and Refunds

Pricing should support at least:

- Regular seats
- Premium seats
- Weekend pricing
- Discount codes

Refund policies should be configurable enough to demonstrate behavior. A reasonable implementation may refund by cancellation time window, for example full refund before a threshold, partial refund close to showtime, and no refund after show start.

Keep pricing and refund calculations isolated in services so they are easy to test.

## Notifications

Confirmation and reminder notifications must not block the booking flow. A simple async service, event publication, in-memory queue, or persisted notification outbox is acceptable for the assignment.

Do not integrate external email/SMS providers unless explicitly requested. Logging or storing notification records is enough if the README explains the assumption.

## Security and Roles

The assignment asks for basic role-based access control, not advanced authentication.

Acceptable approaches include:

- Simple Spring Security configuration with in-memory users.
- Request-header based role simulation for the take-home, if clearly documented.
- Seeded database users with simple login if time allows.

Protect admin APIs so only `ADMIN` can mutate catalog, pricing, and policy data. Customer APIs should require `CUSTOMER` where appropriate.

## API and Code Style

Prefer this package shape unless the project already evolves differently:

- `controller` for REST controllers
- `dto` for request/response models
- `service` for business logic
- `repository` or `mapper` for MyBatis persistence
- `model` or `domain` for domain objects
- `config` for Spring configuration
- `exception` for API errors
- `security` for role/auth handling
- `notification` for async notification behavior

Keep controllers thin. Put business rules in services. Keep SQL and persistence mapping out of controllers.

Use explicit DTOs rather than exposing persistence objects directly from controllers.

## Validation and Errors

Use bean validation where possible for request shape:

- Required fields
- Positive IDs/counts/prices
- Date/time ordering
- Discount code format

Use business validation in services for:

- Seat availability
- Expired holds
- Invalid role/action
- Invalid cancellation state
- Refund eligibility
- Duplicate or conflicting resources

Expose consistent JSON error responses with useful messages and appropriate HTTP status codes.

## Testing Expectations

Add tests for the highest-risk flows:

- Admin can create required catalog data.
- Customer can browse shows and available seats.
- Customer can hold seats.
- Expired holds release seats.
- Booking confirmation succeeds for a valid hold.
- Booking confirmation fails for expired or conflicting seats.
- Concurrent attempts do not double-book seats.
- Cancellation calculates refunds based on policy.
- Admin endpoints reject customer access.

Use Spring integration tests for API and persistence behavior. Unit-test pricing, discount, refund, and booking-state logic.

Run before finalizing changes:

```bash
mvn test
```

## README Expectations

The final submission must include a `README.md` that documents:

- Problem interpretation and scope.
- Tech stack and reasoning.
- How to run the app.
- How to run tests.
- API overview with example requests.
- Data model overview.
- Assumptions and tradeoffs.
- Concurrency strategy for seat booking.
- AI workflow and tools/skills used during development.

## Repository Hygiene

- Keep generated build output such as `target/` out of commits.
- Make small, meaningful commits during development.
- Do not add raw secrets or credentials.
- Keep raw planning/problem files if they were used during development, as the assignment asks to include raw files.
- Preserve this `AGENTS.md` file and update it if major architectural decisions change.

## Out of Scope

Avoid spending time on:

- UI/frontend
- Deployment
- Docker/containerization
- CI/CD
- Distributed systems or microservices
- OAuth/SSO/MFA
- Production-grade monitoring, alerting, or observability
