ALTER TABLE IF EXISTS test_bookings ADD COLUMN refundAmount DECIMAL;

CREATE TABLE IF NOT EXISTS cancelled_test_booking_tests (
    id SERIAL PRIMARY KEY,
    test_booking INTEGER REFERENCES test_bookings (id) NOT NULL ,
    test INTEGER REFERENCES tests (id) NOT NULL ,
    testCharge DECIMAL,
    discount DECIMAL,
    discountType VARCHAR,
    cancelled_at TIMESTAMP
)