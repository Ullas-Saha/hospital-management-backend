DROP TYPE IF EXISTS report_template_type;

CREATE TYPE report_template_type AS ENUM ('PATHOLOGY', 'RADIOLOGY', 'DOCTOR',
    'INVOICE');

CREATE TABLE IF NOT EXISTS report_templates
(
    id INTEGER PRIMARY KEY,
    company INTEGER REFERENCES companies (id),
    footerPath VARCHAR,
    footerHeight DECIMAL,
    footerWidth DECIMAL,
    headerPath VARCHAR,
    headerHeight DECIMAL,
    headerWidth DECIMAL,
    watermarkPath VARCHAR,
    watermarkHeight DECIMAL,
    watermarkWidth DECIMAL,
    templateType report_template_type NOT NULL
);