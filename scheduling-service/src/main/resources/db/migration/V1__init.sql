CREATE TABLE appointments (
    appointment_id SERIAL PRIMARY KEY,
    appointment_number VARCHAR(255) NOT NULL,
    appointment_type VARCHAR(255),
    appointment_date DATE,
    appointment_description VARCHAR(255),
    appointment_doctor_id INT NOT NULL,
    appointment_patient_id INT
);
