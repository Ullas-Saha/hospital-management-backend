CREATE TYPE companyType AS ENUM ('INDIVIDUAL', 'GROUP');
CREATE TYPE userRole AS ENUM ('SUPER_ADMIN', 'COMPANY_ADMIN', 'COMPANY_USER', 'ASSOCIATE', 'COMPANY_MASTER', 'SUB_MASTER');
CREATE TYPE masterRole AS ENUM ('DOCTOR_MASTER');
CREATE TYPE deptType AS ENUM ('DEPARTMENT', 'SUB_DEPARTMENT');
CREATE TYPE testType AS ENUM ('SINGLE', 'PACKAGE');
CREATE TYPE ipType AS ENUM ('SELF', 'NON', 'GLOBAL', 'INTERNAL');
CREATE TYPE associateType AS ENUM ('ASSOCIATE', 'COLLECTION_CENTER', 'CORPORATE_COMPANY', 'FRANCHISE', 'INSURANCE_COMPANY', 'NGO', 'ORGANIZATION_PROVIDED', 'MISC_OTHER_CHARGES', 'SALES_EXECUTIVE', 'TPA_COMPANY', 'COLLECTOR');
CREATE TYPE referralModeType AS ENUM ('CASH', 'CHEQUE', 'OTHER_MODE', 'OTHER_PERSON');

CREATE TABLE IF NOT EXISTS user_pass
(
    id       INTEGER PRIMARY KEY,
    username VARCHAR UNIQUE NOT NULL,
    email    VARCHAR,
    password VARCHAR        NOT NULL,
    rights   VARCHAR        NOT NULL,
    modules  VARCHAR        NOT NULL
);

CREATE TABLE IF NOT EXISTS super_admin
(
    id           INTEGER PRIMARY KEY REFERENCES user_pass (id) ON DELETE CASCADE,
    fullName     VARCHAR   NOT NULL,
    registeredAt TIMESTAMP NOT NULL,
    otp          INTEGER
);

CREATE TABLE IF NOT EXISTS companies
(
    id                 INTEGER PRIMARY KEY,
    code               VARCHAR UNIQUE,
    name               VARCHAR UNIQUE NOT NULL,
    gst                VARCHAR        NOT NULL,
    licenseNo          VARCHAR        NOT NULL,
    modulesAllowed     VARCHAR        NOT NULL,
    companyType        companyType    NOT NULL,
    address            TEXT           NOT NULL,
    phone              VARCHAR(13)    NOT NULL,
    email              VARCHAR        NOT NULL,
    createdAt          TIMESTAMP      NOT NULL,
    active             BOOLEAN        NOT NULL,
    validFrom          TIMESTAMP      NOT NULL,
    validTo            TIMESTAMP      NOT NULL,
    projectAmount      DECIMAL        NOT NULL,
    subscriptionAmount DECIMAL        NOT NULL
);

CREATE TABLE IF NOT EXISTS company_admins
(
    id      INTEGER PRIMARY KEY REFERENCES user_pass (id) ON DELETE CASCADE,
    company VARCHAR REFERENCES companies (code),
    name    VARCHAR     NOT NULL,
    phone   VARCHAR(13) NOT NULL,
    gender  VARCHAR     NOT NULL,
    active  BOOLEAN     NOT NULL
);

CREATE TABLE IF NOT EXISTS company_users
(
    id          INTEGER PRIMARY KEY REFERENCES user_pass (id) ON DELETE CASCADE,
    company     VARCHAR REFERENCES companies (code),
    code        VARCHAR,
    name        VARCHAR     NOT NULL,
    companyRole VARCHAR     NOT NULL,
    gender      VARCHAR,
    address     TEXT        NOT NULL,
    phone       VARCHAR(13) NOT NULL,
    createdAt   TIMESTAMP   NOT NULL,
    updatedAt   TIMESTAMP   NOT NULL,
    active      BOOLEAN     NOT NULL
);

CREATE TABLE associates
(
    id                            SERIAL PRIMARY KEY,
    company                       INTEGER REFERENCES companies (id) NOT NULL,
    associate_provider_type       associateType                     NOT NULL,
    name                          VARCHAR(255)                      NOT NULL,
    alternative_name              VARCHAR(255),
    address                       TEXT,
    country                       VARCHAR(100),
    state                         VARCHAR(100),
    district                      VARCHAR(100),
    city_or_village               VARCHAR(100),
    pincode                       VARCHAR(20),
    mobile_no_1                   VARCHAR(15),
    mobile_no_2                   VARCHAR(15),
    email_id                      VARCHAR(255),
    contact_person_1_name         VARCHAR(255),
    contact_person_1_phone        VARCHAR(15),
    contact_person_1_position     VARCHAR(100),
    contact_person_1_sex          VARCHAR(10),
    contact_person_1_religion     VARCHAR(50),
    contact_person_2_name         VARCHAR(255),
    contact_person_2_phone        VARCHAR(15),
    contact_person_2_position     VARCHAR(100),
    contact_person_2_sex          VARCHAR(10),
    contact_person_2_religion     VARCHAR(50),
    appoint_date                  TIMESTAMP,
    default_report_delivery_place TEXT,
    name_in_bill                  BOOLEAN DEFAULT FALSE,
    sale_credit                   BOOLEAN DEFAULT FALSE,
    special_rate_provided         BOOLEAN DEFAULT FALSE,
    active                        BOOLEAN DEFAULT TRUE,
    credit_limit                  NUMERIC(15, 2),
    credit_limit_duration         INTERVAL
);

CREATE TABLE patients
(
    id              INTEGER PRIMARY KEY                 NOT NULL,
    company         VARCHAR REFERENCES companies (code) NOT NULL,
    code            VARCHAR UNIQUE,
    name            VARCHAR                             NOT NULL,
    gender          VARCHAR                             NOT NULL,
    address         TEXT                                NOT NULL,
    phone           VARCHAR                             NOT NULL,
    email           VARCHAR                             NOT NULL,
    dob             VARCHAR,
    age             INTEGER,
    month           INTEGER,
    day             INTEGER,
    mobileBelongsTo VARCHAR,
    createdAt       TIMESTAMP                           NOT NULL,
    updatedAt       TIMESTAMP                           NOT NULL
);

CREATE TABLE IF NOT EXISTS masters
(
    id      INTEGER PRIMARY KEY,
    company INTEGER NOT NULL REFERENCES companies (id),
    active  BOOLEAN NOT NULL
);

CREATE TABLE IF NOT EXISTS departments
(
    id       INTEGER PRIMARY KEY,
    name     VARCHAR NOT NULL,
    deptType deptType,
    parent   INTEGER REFERENCES departments (id),
    owner    INTEGER REFERENCES companies (id),
    active   BOOLEAN NOT NULL
);

CREATE TABLE IF NOT EXISTS tests
(
    id                          INTEGER PRIMARY KEY,
    serviceType                 VARCHAR                             NOT NULL,
    singlePageReport            BOOLEAN                             NOT NULL,
    headingFlag                 BOOLEAN                             NOT NULL,
    packageFlag                 BOOLEAN                             NOT NULL,
    formatBasedReport           BOOLEAN                             NOT NULL,
    outsource                   BOOLEAN                             NOT NULL,
    serviceHomeAvailable        BOOLEAN                             NOT NULL,
    gender                      VARCHAR                             NOT NULL,
    serviceName                 VARCHAR                             NOT NULL,
    diagnosticReportDisplayName VARCHAR                             NOT NULL,
    globalServiceName           VARCHAR                             NOT NULL,
    departmentType              VARCHAR                             NOT NULL,
    details                     VARCHAR                             NOT NULL,
    method                      VARCHAR                             NOT NULL,
    standardTurnAroundTime      VARCHAR                             NOT NULL,
    rangeSource                 VARCHAR                             NOT NULL,
    precaution                  VARCHAR                             NOT NULL,
    testSequence                INTEGER,
    daysForReporting            INTEGER,
    parent                      INTEGER REFERENCES tests (id),
    department                  INTEGER REFERENCES departments (id) NOT NULL,
    company                     INTEGER REFERENCES companies (id)   NOT NULL,
    active                      BOOLEAN                             NOT NULL
);

CREATE TABLE IF NOT EXISTS tests_ranges
(
    id                    INTEGER PRIMARY KEY,
    name                  VARCHAR NOT NULL,
    gender                VARCHAR NOT NULL,
    ageLowerYear          INTEGER,
    ageLowerMonth         INTEGER,
    ageLowerDays          INTEGER,
    ageUpperYear          INTEGER,
    ageUpperMonth         INTEGER,
    ageUpperDays          INTEGER,
    criticalLowerRange    VARCHAR,
    lowerRange            VARCHAR,
    criticalUpperRange    VARCHAR,
    upperRange            VARCHAR,
    operateSign           VARCHAR,
    operateValue          VARCHAR,
    unitName              VARCHAR,
    defaultValue          VARCHAR,
    rangeSource           VARCHAR,
    multipleRange         VARCHAR,
    remarks               VARCHAR,
    instructionForPatient VARCHAR,
    reportTemplate        VARCHAR,
    test                  INTEGER REFERENCES tests (id),
    active                BOOLEAN NOT NULL
);

CREATE TABLE IF NOT EXISTS signatures
(
    id        INTEGER PRIMARY KEY,
    signature VARCHAR NOT NULL,
    company   INTEGER REFERENCES companies (id),
    active    BOOLEAN NOT NULL
);

CREATE TABLE IF NOT EXISTS machines
(
    id      INTEGER PRIMARY KEY,
    name    VARCHAR NOT NULL,
    code    VARCHAR,
    company INTEGER REFERENCES companies (id),
    active  BOOLEAN NOT NULL
);


CREATE TABLE IF NOT EXISTS units
(
    id      INTEGER PRIMARY KEY,
    name    VARCHAR NOT NULL,
    company INTEGER REFERENCES companies (id),
    active  BOOLEAN NOT NULL
);

CREATE TABLE IF NOT EXISTS samples
(
    id         INTEGER PRIMARY KEY,
    name       VARCHAR NOT NULL,
    vileDetail VARCHAR,
    company    INTEGER REFERENCES companies (id),
    active     BOOLEAN NOT NULL
);

CREATE TABLE IF NOT EXISTS parameters
(
    id                INTEGER PRIMARY KEY,
    subDepartment     INTEGER REFERENCES departments (id),
    company           INTEGER REFERENCES companies (id),
    parameterName     VARCHAR,
    reportDisplayName VARCHAR,
    serviceType       VARCHAR NOT NULL,
    method            VARCHAR,
    details           VARCHAR,
    active            BOOLEAN NOT NULL
);

CREATE TABLE IF NOT EXISTS test_children
(
    id           INTEGER PRIMARY KEY,
    parent       INTEGER REFERENCES tests (id),
    child        INTEGER REFERENCES tests (id),
    parameter    INTEGER REFERENCES parameters (id),
    active       BOOLEAN NOT NULL,
    serialNumber INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS parameter_children
(
    id           INTEGER PRIMARY KEY,
    parent       INTEGER REFERENCES parameters (id),
    child        INTEGER REFERENCES parameters (id),
    serialNumber INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS test_patient_instructions
(
    id           INTEGER PRIMARY KEY,
    test         INTEGER REFERENCES tests (id),
    details      VARCHAR NOT NULL,
    instruction  VARCHAR NOT NULL,
    languageName VARCHAR NOT NULL,
    active       BOOLEAN DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS patient_explanatory_notes
(
    id     INTEGER PRIMARY KEY,
    test   INTEGER REFERENCES tests (id),
    note   VARCHAR NOT NULL,
    active BOOLEAN DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS test_sample_details
(
    id     INTEGER PRIMARY KEY,
    test   INTEGER REFERENCES tests (id),
    name   VARCHAR NOT NULL,
    active BOOLEAN DEFAULT TRUE,
    qty    INTEGER,
    unit   VARCHAR
);

CREATE TABLE IF NOT EXISTS test_machine_details
(
    id           INTEGER PRIMARY KEY,
    test         INTEGER REFERENCES tests (id),
    name         VARCHAR NOT NULL,
    active       BOOLEAN DEFAULT TRUE,
    requiredTime VARCHAR,
    unit         VARCHAR NOT NULL
);

CREATE TABLE IF NOT EXISTS test_charges
(
    id                    INTEGER PRIMARY KEY,
    service               INTEGER REFERENCES tests (id),
    associate             INTEGER REFERENCES associates (id),
    collectorName         VARCHAR NOT NULL,
    chargeType            VARCHAR NOT NULL,
    chargeBasedOn         VARCHAR NOT NULL,
    chargeAmount          DECIMAL NOT NULL,
    collectorChargeAmount DECIMAL NOT NULL,
    active                BOOLEAN NOT NULL,
    oldChargeAmount       DECIMAL NOT NULL,
    effectiveFrom         TIMESTAMP,
    newChargePct          VARCHAR,
    newChargeAmount       DECIMAL,
    feesNotApplicable     INTEGER,
    tax                   DECIMAL,
    gst                   DECIMAL,
    corporateCode         VARCHAR,
    displayName           VARCHAR
);

CREATE TABLE IF NOT EXISTS sample_collection_records
(
    id      INTEGER PRIMARY KEY,
    company VARCHAR REFERENCES companies (code) NOT NULL,
    patient VARCHAR REFERENCES patients (code)  NOT NULL
);

CREATE TABLE IF NOT EXISTS sample_record_tests
(
    id           INTEGER PRIMARY KEY,
    sampleRecord INTEGER REFERENCES sample_collection_records (id) NOT NULL,
    test         INTEGER REFERENCES tests (id)                     NOT NULL,
    sampleCode   VARCHAR                                           NOT NULL,
    note         TEXT
);

CREATE TABLE doctors
(
    id             INTEGER PRIMARY KEY REFERENCES company_users (id) ON DELETE CASCADE,
    alt_name       VARCHAR,
    alt_name_2     VARCHAR,
    reg_no         VARCHAR,
    religion       VARCHAR,
    gender         VARCHAR,
    identifier     VARCHAR,
    address        TEXT,
    pin_code       VARCHAR,
    dob            VARCHAR,
    appoint_date   VARCHAR,
    whatsapp_no    VARCHAR,
    degree         VARCHAR,
    married        BOOLEAN,
    anniversary    VARCHAR,
    spouse_doctor  VARCHAR,
    spouse_name    VARCHAR,
    no_of_children INTEGER,
    drinks         BOOLEAN,
    type_of_drink  VARCHAR,
    movies         BOOLEAN,
    movie_lang     VARCHAR,
    cricket        BOOLEAN,
    football       BOOLEAN,
    music          BOOLEAN,
    music_lang     VARCHAR,
    mkt_exec_name  VARCHAR,
    type           VARCHAR,
    takes_ref      BOOLEAN,
    ip_type        ipType NOT NULL,
    ref_base       VARCHAR,
    ref_percentage DECIMAL,
    ref_mode       VARCHAR,
    pan_no         VARCHAR,
    tds_deducted   BOOLEAN,
    signature_path VARCHAR
);

CREATE TABLE type_of_discount
(
    id      SERIAL PRIMARY KEY,
    company INTEGER REFERENCES companies (id),
    name    VARCHAR NOT NULL
);

CREATE TABLE test_bookings
(
    id                     SERIAL PRIMARY KEY,
    associate              INTEGER NOT NULL REFERENCES associates (id),
    company                INTEGER NOT NULL REFERENCES companies (id),
    patient                INTEGER NOT NULL REFERENCES patients (id),
    org_provided_service   BOOLEAN NOT NULL,
    referred_from          VARCHAR,
    referred_by_primary    INTEGER REFERENCES doctors (id),
    referred_by_secondary  INTEGER REFERENCES doctors (id),
    collector              INTEGER REFERENCES associates (id),
    in_house_remarks       TEXT,
    remarks                TEXT,
    phlebotomist_charge    DECIMAL,
    rate                   DECIMAL,
    disc_percentage        DECIMAL,
    disc                   DECIMAL,
    payable                DECIMAL,
    booked_for             TIMESTAMP,
    collected_by           VARCHAR,
    priority               VARCHAR,
    service_performed_by   INTEGER REFERENCES company_users (id),
    booked_by              INTEGER REFERENCES company_users (id),
    inform_report_verbally BOOLEAN,
    house_collection       BOOLEAN,
    outside_collection     BOOLEAN,
    report_deliver_at      VARCHAR,
    received_amount        DECIMAL,
    collector_phlebo       INTEGER REFERENCES associates (id),
    total_amount           DECIMAL NOT NULL,
    discount               DECIMAL NOT NULL,
    due_amount             DECIMAL NOT NULL,
    bill_total             DECIMAL NOT NULL,
    test_discount_amount   DECIMAL NOT NULL,
    gross_total            DECIMAL NOT NULL,
    discount_type_id       INTEGER REFERENCES type_of_discount (id),
    net_total              DECIMAL NOT NULL,
    payment_mode           VARCHAR NOT NULL,
    created_at             TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at             TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS bookings_record_tests
(
    id              INTEGER PRIMARY KEY,
    record          INTEGER REFERENCES test_bookings (id) NOT NULL,
    test            INTEGER REFERENCES tests (id)         NOT NULL,
    sampleCollected BOOLEAN                               NOT NULL,
    receivedByLab   BOOLEAN                               NOT NULL
);

CREATE TABLE IF NOT EXISTS report_entries
(
    id              INTEGER PRIMARY KEY,
    testRange       INTEGER REFERENCES tests_ranges (id)  NOT NULL,
    record          INTEGER REFERENCES test_bookings (id) NOT NULL,
    parent          INTEGER REFERENCES tests (id),
    topMostParent   INTEGER REFERENCES tests (id),
    enteredBy       INTEGER REFERENCES company_users (id),
    value           VARCHAR,
    active          BOOLEAN                               NOT NULL,
    impression      VARCHAR,

    hide            BOOLEAN,

    remarks         VARCHAR,

    reEntry         BOOLEAN,

    reCheckRemarks  VARCHAR,

    testDate        TIMESTAMP,

    lowerRange      VARCHAR,
    upperRange      VARCHAR,
    operateSign     VARCHAR,
    operateValue    VARCHAR,
    unitName        VARCHAR,
    testMethod      VARCHAR,
    lowerAlertRange VARCHAR,
    upperAlertRange VARCHAR,
    multipleRange   VARCHAR
);

CREATE TABLE IF NOT EXISTS report_parameter_entries
(
    id              INTEGER PRIMARY KEY,
    record          INTEGER REFERENCES test_bookings (id) NOT NULL,
    parent          INTEGER REFERENCES parameters (id),
    enteredBy       INTEGER REFERENCES company_users (id),
    parentTest      INTEGER REFERENCES tests (id),
    parameterRange  INTEGER REFERENCES parameter_ranges (id),
    value           VARCHAR,
    active          BOOLEAN                               NOT NULL,
    impression      VARCHAR,

    hide            BOOLEAN,

    remarks         VARCHAR,

    reEntry         BOOLEAN,

    reCheckRemarks  VARCHAR,

    testDate        TIMESTAMP,

    lowerRange      VARCHAR,
    upperRange      VARCHAR,
    operateSign     VARCHAR,
    operateValue    VARCHAR,
    unitName        VARCHAR,
    testMethod      VARCHAR,
    lowerAlertRange VARCHAR,
    upperAlertRange VARCHAR,
    multipleRange   VARCHAR
);

CREATE TABLE IF NOT EXISTS formula_components
(
    test        INTEGER REFERENCES tests (id) NOT NULL,
    alias       VARCHAR                       NOT NULL,
    parent_test INTEGER REFERENCES tests (id) NOT NULL,
    PRIMARY KEY (test, parent_test)
);

CREATE TABLE IF NOT EXISTS formulas
(
    id     INTEGER PRIMARY KEY,
    test   INTEGER REFERENCES tests (id) NOT NULL,
    name   VARCHAR                       NOT NULL,
    active BOOLEAN                       NOT NULL
);


CREATE TABLE IF NOT EXISTS schedules
(
    id                  INTEGER PRIMARY KEY,
    doctor              INTEGER REFERENCES doctors (id) ON DELETE CASCADE   NOT NULL,
    company             INTEGER REFERENCES companies (id) ON DELETE CASCADE NOT NULL,
    branch              VARCHAR,
    slots               VARCHAR,
    check_up_interval   INTEGER,
    fees                DECIMAL,
    lab_fees_percentage DECIMAL,
    lab_fees_amt        DECIMAL,
    lab_proc_percentage DECIMAL,
    lab_proc_amt        DECIMAL,
    doc_on_call         BOOLEAN,
    deactive_schedule   BOOLEAN,
    payment_mode        VARCHAR,
    payment_frequency   VARCHAR,
    appointment_mode    VARCHAR,
    web_activity        VARCHAR
);

CREATE TABLE IF NOT EXISTS schedule_entries
(
    id          INTEGER PRIMARY KEY,
    schedule    INTEGER REFERENCES schedules (id) ON DELETE CASCADE NOT NULL,
    day         VARCHAR                                             NOT NULL,
    startHH     INTEGER                                             NOT NULL,
    startMM     INTEGER                                             NOT NULL,
    startAMPM   VARCHAR                                             NOT NULL,
    endHH       INTEGER                                             NOT NULL,
    endMM       INTEGER                                             NOT NULL,
    endAMPM     VARCHAR                                             NOT NULL,
    maxPatients INTEGER                                             NOT NULL
);

CREATE TABLE parameter_ranges
(
    id                 INTEGER PRIMARY KEY,
    parameter          INTEGER REFERENCES parameters (id) NOT NULL,
    gender             VARCHAR,
    ageLowerYear       INTEGER                            NOT NULL,
    ageLowerMonth      INTEGER                            NOT NULL,
    ageLowerDays       INTEGER                            NOT NULL,
    ageUpperYear       INTEGER                            NOT NULL,
    ageUpperMonth      INTEGER                            NOT NULL,
    ageUpperDays       INTEGER                            NOT NULL,
    parameterMethod    VARCHAR                            NOT NULL,
    criticalLowerRange VARCHAR                            NOT NULL,
    lowerRange         VARCHAR                            NOT NULL,
    criticalUpperRange VARCHAR                            NOT NULL,
    upperRange         VARCHAR                            NOT NULL,
    multipleRange      VARCHAR                            NOT NULL,
    remarks            VARCHAR                            NOT NULL,
    active             BOOLEAN                            NOT NULL,
    unitName           VARCHAR                            NOT NULL,
    defaultValue       VARCHAR                            NOT NULL,
    rangeSource        VARCHAR                            NOT NULL,
    operateSign        VARCHAR                            NOT NULL,
    operateValue       VARCHAR                            NOT NULL
);

CREATE TABLE IF NOT EXISTS test_parameter_children
(
    id     INTEGER PRIMARY KEY,
    child  INTEGER REFERENCES parameters (id),
    active BOOLEAN NOT NULL
);

CREATE TABLE IF NOT EXISTS doctor_verifications
(
    id           INTEGER PRIMARY KEY,
    doctor       INTEGER REFERENCES doctors (id)       NOT NULL,
    initiatedBy  INTEGER REFERENCES company_users (id) NOT NULL,
    record       INTEGER REFERENCES test_bookings (id) NOT NULL,
    verified     BOOLEAN                               NOT NULL,
    verifiedDate TIMESTAMP
);

CREATE TABLE IF NOT EXISTS market_exec
(
    id      INTEGER PRIMARY KEY,
    name    VARCHAR                           NOT NULL,
    company INTEGER REFERENCES companies (id) NOT NULL
);

CREATE TABLE IF NOT EXISTS referrals
(
    id           INTEGER PRIMARY KEY,
    company      INTEGER REFERENCES companies (id),
    referral     BOOLEAN NOT NULL DEFAULT TRUE,
    referralType VARCHAR,
    refVale      DECIMAL,
    refMode      referralModeType,
    nameInCheque VARCHAR,
    panNo        VARCHAR,
    tds          BOOLEAN,
    marketExec   INTEGER REFERENCES market_exec (id),
    ipType       ipType
);

CREATE TABLE IF NOT EXISTS parameter_formula_components
(
    parameter        INTEGER REFERENCES parameters (id) NOT NULL,
    alias            VARCHAR                            NOT NULL,
    parent_parameter INTEGER REFERENCES parameters (id) NOT NULL,
    PRIMARY KEY (parameter, parent_parameter)
);

CREATE TABLE IF NOT EXISTS parameter_formulas
(
    id        INTEGER PRIMARY KEY,
    parameter INTEGER REFERENCES parameters (id) NOT NULL,
    name      VARCHAR                            NOT NULL,
    active    BOOLEAN                            NOT NULL
);

CREATE TABLE IF NOT EXISTS doctor_assign
(
    id                 INTEGER PRIMARY KEY,
    doctor             INTEGER REFERENCES doctors (id) NOT NULL,
    applicableOnReport BOOLEAN                         NOT NULL DEFAULT FALSE,
    applicableOnSign   BOOLEAN                         NOT NULL DEFAULT FALSE,
    bedSideTest        BOOLEAN                         NOT NULL DEFAULT FALSE,
    nonBedSideTest     BOOLEAN                         NOT NULL DEFAULT FALSE,
    applicationOnStamp BOOLEAN                         NOT NULL DEFAULT FALSE,
    doctorSpeciality   VARCHAR,
    dept               INTEGER REFERENCES departments (id)
);



CREATE TABLE discounts
(
    id            SERIAL PRIMARY KEY,
    company       INTEGER REFERENCES companies (id),
    discount_type INTEGER REFERENCES type_of_discount (id),
    name          VARCHAR,
    percentage    DECIMAL,
    active        BOOLEAN DEFAULT TRUE
);

CREATE TABLE test_bookings_tests
(
    id               SERIAL PRIMARY KEY,
    test_booking     INTEGER NOT NULL REFERENCES test_bookings (id),
    test             INTEGER NOT NULL REFERENCES tests (id),
    rate             DECIMAL,
    disc_percentage  DECIMAL,
    disc_amount      DECIMAL,
    payable          DECIMAL,
    associate_charge DECIMAL,
    created_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

