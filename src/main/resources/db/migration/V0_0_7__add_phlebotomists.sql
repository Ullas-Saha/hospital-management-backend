CREATE TABLE IF NOT EXISTS phlebotomists(
    id INTEGER PRIMARY KEY ,
    companyUser INTEGER REFERENCES company_users(id) NOT NULL
);