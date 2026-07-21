CREATE TABLE IF NOT EXISTS test_booking_remarks (
    id INTEGER PRIMARY KEY,
    booking INTEGER REFERENCES test_bookings (id),
    test INTEGER REFERENCES tests (id),
    remarks TEXT
);