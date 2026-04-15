CREATE TABLE hospitals
(
    hospital_id     UUID PRIMARY KEY,
    hospital_name   VARCHAR(255) NOT NULL,
    hospital_type   VARCHAR(128) NOT NULL,
    hospital_description TEXT,
    hospital_place  VARCHAR(255),
    hospital_address VARCHAR(512)
);

CREATE TABLE doctors
(
    doctor_id          UUID PRIMARY KEY,
    hospital_id        UUID         NOT NULL REFERENCES hospitals (hospital_id),
    iam_user_id        UUID UNIQUE,
    doctors_name       VARCHAR(255) NOT NULL,
    doctors_mobile     VARCHAR(64),
    doctors_email      VARCHAR(255),
    doctors_address    VARCHAR(512),
    doctors_username   VARCHAR(128),
    specialization     VARCHAR(255) NOT NULL,
    description        TEXT
);

CREATE INDEX idx_doctors_hospital ON doctors (hospital_id);
CREATE INDEX idx_doctors_iam ON doctors (iam_user_id);

CREATE TABLE procedures
(
    procedure_id          UUID PRIMARY KEY,
    procedure_name        VARCHAR(255) NOT NULL,
    procedure_type        VARCHAR(128),
    procedure_cost        VARCHAR(64),
    procedure_description TEXT
);

CREATE TABLE outbox_event
(
    id             UUID PRIMARY KEY,
    aggregate_type VARCHAR(100) NOT NULL,
    event_type     VARCHAR(100) NOT NULL,
    payload        TEXT         NOT NULL,
    created_at     TIMESTAMP    NOT NULL DEFAULT NOW(),
    published_at   TIMESTAMP
);

CREATE INDEX idx_clinical_outbox_unpublished ON outbox_event (published_at)
    WHERE published_at IS NULL;

-- Seed hospital + demo doctors (no IAM login until admin provisions accounts)
INSERT INTO hospitals (hospital_id, hospital_name, hospital_type, hospital_description, hospital_place,
                       hospital_address)
VALUES ('11111111-1111-1111-1111-111111111111',
        'Central General Hospital',
        'General',
        'Full-service acute care.',
        'Toronto',
        '100 Hospital Rd');

INSERT INTO doctors (doctor_id, hospital_id, iam_user_id, doctors_name, doctors_mobile, doctors_email,
                   doctors_address, doctors_username, specialization, description)
VALUES ('22222222-2222-2222-2222-222222222222', '11111111-1111-1111-1111-111111111111', NULL,
        'Dr. Avery Chen', '416-555-0101', 'avery.chen@example.com', '1 Clinic Ave', NULL,
        'Cardiology',
        'Interventional cardiologist; focuses on heart failure and imaging.'),
       ('33333333-3333-3333-3333-333333333333', '11111111-1111-1111-1111-111111111111', NULL,
        'Dr. Jordan Patel', '416-555-0102', 'jordan.patel@example.com', '1 Clinic Ave', NULL,
        'Orthopedic Surgery',
        'Sports injuries, joint replacement, and rehabilitation planning.'),
       ('44444444-4444-4444-4444-444444444444', '11111111-1111-1111-1111-111111111111', NULL,
        'Dr. Sam Rivera', '416-555-0103', 'sam.rivera@example.com', '1 Clinic Ave', NULL,
        'Pediatrics',
        'Preventive care and chronic condition management for children.');

INSERT INTO procedures (procedure_id, procedure_name, procedure_type, procedure_cost, procedure_description)
VALUES ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'Annual Physical', 'Check-up', '120',
        'Routine vitals and screening.'),
       ('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb', 'ECG', 'Diagnostics', '85', '12-lead electrocardiogram.'),
       ('cccccccc-cccc-cccc-cccc-cccccccccccc', 'X-Ray — Joint', 'Imaging', '150', 'Single region imaging.');
