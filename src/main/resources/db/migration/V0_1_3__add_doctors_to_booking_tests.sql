
ALTER TABLE IF EXISTS bookings_record_tests ADD COLUMN verifiedBy INTEGER REFERENCES doctors(id);

CREATE TABLE doctor_approvals(
    id SERIAL PRIMARY KEY,
    doctor INTEGER REFERENCES doctors(id),
    test_booking INTEGER REFERENCES test_booking(id)
);