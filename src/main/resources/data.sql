MERGE INTO users (id, name, email, phone_number, password_hash, role, active, created_at, updated_at) KEY(id)
VALUES
    (1, 'Admin User', 'admin@example.com', '111-222-3333', 'admin-password-hash', 'ADMIN', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (2, 'Customer User', 'customer@example.com', '222-333-4444', 'customer-password-hash', 'CUSTOMER', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

MERGE INTO cities (id, name, state, country, active, created_at, updated_at) KEY(id)
VALUES (1, 'Metro City', 'State', 'Country', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

MERGE INTO theaters (id, city_id, name, address, status, created_at, updated_at) KEY(id)
VALUES (1, 1, 'Metro Cineplex', '123 Main Street', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

MERGE INTO screens (id, theater_id, name, total_rows, total_columns, total_seats, active, created_at, updated_at) KEY(id)
VALUES (1, 1, 'Screen 1', 1, 4, 4, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

MERGE INTO seats (id, screen_id, row_label, seat_number, seat_type, active, created_at, updated_at) KEY(id)
VALUES
    (1, 1, 'A', 1, 'REGULAR', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (2, 1, 'A', 2, 'REGULAR', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (3, 1, 'A', 3, 'PREMIUM', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (4, 1, 'A', 4, 'PREMIUM', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

MERGE INTO movies (id, title, description, language, genre, duration_minutes, certification, release_date, active, created_at, updated_at) KEY(id)
VALUES (1, 'Space Journey', 'A science fiction adventure.', 'English', 'Sci-Fi', 120, 'PG-13', DATE '2099-01-01', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

MERGE INTO shows (id, movie_id, screen_id, starts_at, ends_at, status, created_at, updated_at) KEY(id)
VALUES (1, 1, 1, TIMESTAMP '2099-12-01 18:00:00', TIMESTAMP '2099-12-01 20:00:00', 'SCHEDULED', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

MERGE INTO show_seats (id, show_id, seat_id, seat_type, status, price, current_hold_id, booking_id, hold_expires_at, created_at, updated_at) KEY(id)
VALUES
    (1, 1, 1, 'REGULAR', 'AVAILABLE', 200.00, NULL, NULL, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (2, 1, 2, 'REGULAR', 'AVAILABLE', 200.00, NULL, NULL, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (3, 1, 3, 'PREMIUM', 'AVAILABLE', 300.00, NULL, NULL, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (4, 1, 4, 'PREMIUM', 'AVAILABLE', 300.00, NULL, NULL, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

MERGE INTO pricing_tiers (id, theater_id, screen_id, seat_type, day_of_week, base_price, multiplier, active, valid_from, valid_until, created_at, updated_at) KEY(id)
VALUES
    (1, 1, 1, 'REGULAR', 'WEEKDAY', 200.00, 1.00, TRUE, NULL, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (2, 1, 1, 'PREMIUM', 'WEEKDAY', 300.00, 1.00, TRUE, NULL, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

MERGE INTO discount_codes (id, code, description, discount_type, discount_value, max_discount_amount, minimum_booking_amount, usage_limit, used_count, active, valid_from, valid_until, created_at, updated_at) KEY(id)
VALUES (1, 'NEWYEAR10', '10% off new year booking', 'PERCENTAGE', 10.00, 50.00, 0.00, 100, 0, TRUE, TIMESTAMP '2024-01-01 00:00:00', TIMESTAMP '2099-12-31 23:59:59', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

MERGE INTO refund_policies (id, name, policy_type, min_minutes_before_show, max_minutes_before_show, refund_percentage, flat_cancellation_fee, active, created_at, updated_at) KEY(id)
VALUES
    (1, 'Full refund early', 'FULL', 1440, NULL, 100.00, NULL, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (2, 'Partial refund late', 'PARTIAL', 120, 1439, 50.00, NULL, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (3, 'No refund after cutoff', 'NONE', NULL, 119, 0.00, NULL, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
