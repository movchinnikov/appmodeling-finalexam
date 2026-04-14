CREATE TABLE patients (
    patient_id SERIAL PRIMARY KEY,
    patient_mobile VARCHAR(255),
    patient_email VARCHAR(255),
    patient_name VARCHAR(255) NOT NULL,
    patient_password VARCHAR(255),
    patient_address VARCHAR(255),
    patient_username VARCHAR(255)
);

CREATE TABLE doctors (
    doctors_id SERIAL PRIMARY KEY,
    doctors_name VARCHAR(255) NOT NULL,
    doctors_mobile VARCHAR(255),
    doctors_email VARCHAR(255),
    doctors_address VARCHAR(255),
    doctors_password VARCHAR(255),
    doctors_username VARCHAR(255)
);

CREATE TABLE hospitals (
    hospital_id SERIAL PRIMARY KEY,
    hospital_name VARCHAR(255) NOT NULL,
    hospital_type VARCHAR(255),
    hospital_description VARCHAR(255),
    hospital_place VARCHAR(255),
    hospital_address VARCHAR(255),
    hospital_doctor_id INT
);

CREATE TABLE medicines (
    medicines_id SERIAL PRIMARY KEY,
    medicines_name VARCHAR(255) NOT NULL,
    medicines_company VARCHAR(255),
    medicines_cost VARCHAR(255),
    medicines_type VARCHAR(255),
    medicines_description VARCHAR(255)
);

CREATE TABLE outbox_messages (
    id BIGSERIAL PRIMARY KEY,
    aggregate_type VARCHAR(255) NOT NULL,
    aggregate_id VARCHAR(255) NOT NULL,
    type VARCHAR(255) NOT NULL,
    payload TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL
);
