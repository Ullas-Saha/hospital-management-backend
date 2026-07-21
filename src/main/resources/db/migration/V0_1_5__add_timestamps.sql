ALTER TABLE IF EXISTS booking_record_tests ADD COLUMN sample_collected_at TIMESTAMP;
ALTER TABLE IF EXISTS booking_record_tests ADD COLUMN received_by_lab_at TIMESTAMP;
ALTER TABLE IF EXISTS booking_record_tests ADD COLUMN worksheet_generated_at TIMESTAMP;
ALTER TABLE IF EXISTS booking_record_tests ADD COLUMN entry_done_at TIMESTAMP;
ALTER TABLE IF EXISTS booking_record_tests ADD COLUMN approved_at TIMESTAMP;
ALTER TABLE IF EXISTS booking_record_tests ADD COLUMN verified_at TIMESTAMP;
