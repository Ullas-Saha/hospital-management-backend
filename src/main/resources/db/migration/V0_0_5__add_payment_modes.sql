ALTER TABLE test_bookings DROP COLUMN paymentMode;

CREATE TABLE IF NOT EXISTS test_booking_payments
(
    id      INTEGER PRIMARY KEY,
    testBooking INTEGER REFERENCES test_bookings (id),
    paymentMode VARCHAR NOT NULL,
    amount  DECIMAL NOT NULL
);

