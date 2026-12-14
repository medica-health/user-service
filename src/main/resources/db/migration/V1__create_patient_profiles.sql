CREATE SCHEMA IF NOT EXISTS users;

CREATE TABLE users.patient_profiles (
    user_id UUID PRIMARY KEY,
    date_of_birth DATE,
    phone_number VARCHAR(40),
    gender VARCHAR(40),
    address_line1 VARCHAR(200),
    address_line2 VARCHAR(200),
    city VARCHAR(100),
    state VARCHAR(100),
    postal_code VARCHAR(24),
    country VARCHAR(100),
    emergency_contact_name VARCHAR(160),
    emergency_contact_phone VARCHAR(40),
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT patient_profiles_coordinates_together
        CHECK ((latitude IS NULL AND longitude IS NULL)
            OR (latitude IS NOT NULL AND longitude IS NOT NULL
                AND latitude BETWEEN -90 AND 90 AND longitude BETWEEN -180 AND 180))
);
