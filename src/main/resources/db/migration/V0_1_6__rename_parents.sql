alter table if exists report_entries drop column test_id;
alter table if exists report_entries rename column parent_id to test_id;