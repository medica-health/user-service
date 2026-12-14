ALTER TABLE users.patient_profiles
    ADD COLUMN patient_number VARCHAR(32);

CREATE UNIQUE INDEX patient_profiles_patient_number_unique
    ON users.patient_profiles (patient_number)
    WHERE patient_number IS NOT NULL;

CREATE SEQUENCE users.patient_number_seq
    START WITH 1
    INCREMENT BY 1
    NO CYCLE;
