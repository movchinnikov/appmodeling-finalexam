CREATE TABLE patients
(
    patient_id       UUID PRIMARY KEY,
    iam_user_id      UUID         NOT NULL UNIQUE,
    patient_name     VARCHAR(255),
    patient_mobile   VARCHAR(64),
    patient_email    VARCHAR(255),
    patient_address  VARCHAR(512),
    patient_username VARCHAR(128)
);

CREATE INDEX idx_patients_email ON patients (patient_email);

CREATE TABLE appointments
(
    appointment_id          UUID PRIMARY KEY,
    appointment_number      VARCHAR(64)  NOT NULL UNIQUE,
    appointment_type        VARCHAR(128) NOT NULL,
    appointment_date          TIMESTAMP    NOT NULL,
    appointment_description TEXT,
    patient_id              UUID         NOT NULL REFERENCES patients (patient_id) ON DELETE CASCADE,
    doctor_id               UUID         NOT NULL,
    procedure_id            UUID
);

CREATE INDEX idx_appointments_patient ON appointments (patient_id);
CREATE INDEX idx_appointments_doctor ON appointments (doctor_id);
CREATE INDEX idx_appointments_date ON appointments (appointment_date);

CREATE TABLE outbox_event
(
    id             UUID PRIMARY KEY,
    aggregate_type VARCHAR(100) NOT NULL,
    event_type     VARCHAR(100) NOT NULL,
    payload        TEXT         NOT NULL,
    created_at     TIMESTAMP    NOT NULL DEFAULT NOW(),
    published_at   TIMESTAMP
);

CREATE INDEX idx_scheduling_outbox_unpublished ON outbox_event (published_at)
    WHERE published_at IS NULL;
