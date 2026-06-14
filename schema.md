## UML Schema Diagram for H2 Tables

```mermaid
erDiagram
    USERS {
        BIGINT id PK
        VARCHAR name
        VARCHAR email
        VARCHAR phone_number
        VARCHAR password_hash
        VARCHAR role
        BOOLEAN active
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }
    CITIES {
        BIGINT id PK
        VARCHAR name
        VARCHAR state
        VARCHAR country
        BOOLEAN active
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }
    THEATERS {
        BIGINT id PK
        BIGINT city_id FK
        VARCHAR name
        VARCHAR address
        VARCHAR status
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }
    SCREENS {
        BIGINT id PK
        BIGINT theater_id FK
        VARCHAR name
        INT total_rows
        INT total_columns
        INT total_seats
        BOOLEAN active
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }
    SEATS {
        BIGINT id PK
        BIGINT screen_id FK
        VARCHAR row_label
        INT seat_number
        VARCHAR seat_type
        BOOLEAN active
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }
    MOVIES {
        BIGINT id PK
        VARCHAR title
        VARCHAR description
        VARCHAR language
        VARCHAR genre
        INT duration_minutes
        VARCHAR certification
        DATE release_date
        BOOLEAN active
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }
    SHOWS {
        BIGINT id PK
        BIGINT movie_id FK
        BIGINT screen_id FK
        TIMESTAMP starts_at
        TIMESTAMP ends_at
        VARCHAR status
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }
    SHOW_SEATS {
        BIGINT id PK
        BIGINT show_id FK
        BIGINT seat_id FK
        VARCHAR seat_type
        VARCHAR status
        DECIMAL price
        BIGINT current_hold_id
        BIGINT booking_id
        TIMESTAMP hold_expires_at
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }
    SEAT_HOLDS {
        BIGINT id PK
        BIGINT customer_id FK
        BIGINT show_id FK
        VARCHAR status
        DECIMAL quoted_amount
        VARCHAR discount_code
        TIMESTAMP expires_at
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }
    SEAT_HOLD_SEATS {
        BIGINT id PK
        BIGINT hold_id FK
        BIGINT show_seat_id FK
    }
    BOOKINGS {
        BIGINT id PK
        VARCHAR booking_reference
        BIGINT customer_id FK
        BIGINT show_id FK
        BIGINT hold_id FK
        VARCHAR status
        DECIMAL subtotal_amount
        DECIMAL discount_amount
        DECIMAL total_amount
        DECIMAL refund_amount
        VARCHAR discount_code
        TIMESTAMP booked_at
        TIMESTAMP cancelled_at
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }
    BOOKING_SEATS {
        BIGINT id PK
        BIGINT booking_id FK
        BIGINT show_seat_id FK
        VARCHAR row_label
        INT seat_number
        VARCHAR seat_type
        DECIMAL price
        TIMESTAMP created_at
    }
    PAYMENTS {
        BIGINT id PK
        BIGINT booking_id FK
        DECIMAL amount
        DECIMAL refunded_amount
        VARCHAR payment_method
        VARCHAR status
        VARCHAR provider_reference
        VARCHAR failure_reason
        TIMESTAMP paid_at
        TIMESTAMP refunded_at
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }
    PRICING_TIERS {
        BIGINT id PK
        BIGINT theater_id FK
        BIGINT screen_id FK
        VARCHAR seat_type
        VARCHAR day_of_week
        DECIMAL base_price
        DECIMAL multiplier
        BOOLEAN active
        TIMESTAMP valid_from
        TIMESTAMP valid_until
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }
    DISCOUNT_CODES {
        BIGINT id PK
        VARCHAR code
        VARCHAR description
        VARCHAR discount_type
        DECIMAL discount_value
        DECIMAL max_discount_amount
        DECIMAL minimum_booking_amount
        INT usage_limit
        INT used_count
        BOOLEAN active
        TIMESTAMP valid_from
        TIMESTAMP valid_until
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }
    REFUND_POLICIES {
        BIGINT id PK
        VARCHAR name
        VARCHAR policy_type
        INT min_minutes_before_show
        INT max_minutes_before_show
        DECIMAL refund_percentage
        DECIMAL flat_cancellation_fee
        BOOLEAN active
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }
    NOTIFICATIONS {
        BIGINT id PK
        BIGINT user_id FK
        BIGINT booking_id FK
        VARCHAR type
        VARCHAR status
        VARCHAR recipient
        VARCHAR subject
        VARCHAR body
        VARCHAR failure_reason
        TIMESTAMP scheduled_at
        TIMESTAMP sent_at
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    CITIES ||--o{ THEATERS : contains
    THEATERS ||--o{ SCREENS : contains
    SCREENS ||--o{ SEATS : contains
    MOVIES ||--o{ SHOWS : contains
    SCREENS ||--o{ SHOWS : contains
    SHOWS ||--o{ SHOW_SEATS : contains
    SEATS ||--o{ SHOW_SEATS : maps
    USERS ||--o{ SEAT_HOLDS : owns
    SHOWS ||--o{ SEAT_HOLDS : contains
    SEAT_HOLDS ||--o{ SEAT_HOLD_SEATS : contains
    SHOW_SEATS ||--o{ SEAT_HOLD_SEATS : references
    USERS ||--o{ BOOKINGS : owns
    SHOWS ||--o{ BOOKINGS : contains
    SEAT_HOLDS ||--o{ BOOKINGS : may_use
    BOOKINGS ||--o{ BOOKING_SEATS : contains
    SHOW_SEATS ||--o{ BOOKING_SEATS : references
    BOOKINGS ||--o{ PAYMENTS : has
    THEATERS ||--o{ PRICING_TIERS : defines
    SCREENS ||--o{ PRICING_TIERS : defines
    USERS ||--o{ NOTIFICATIONS : owns
    BOOKINGS ||--o{ NOTIFICATIONS : related
```