CREATE TABLE IF NOT EXISTS initials
(
    id      INTEGER PRIMARY KEY,
    company INTEGER REFERENCES companies (id),
    initial VARCHAR NOT NULL,
    gender  VARCHAR NOT NULL,
    active  BOOLEAN NOT NULL
);