-- user-service owns the `users` schema: patient profiles and receptionist-to-doctor assignments
-- (design document 8.0 and 9.4).
--
-- Users are referred to by the auth.users.id UUID only. There are NO foreign keys to auth.users
-- or any other service's schema (SRS 7): existence is checked through auth-service's internal API.

-- Extensions go in `public`, never in this schema: with Flyway's default-schema they would
-- otherwise be installed into `users`.
CREATE EXTENSION IF NOT EXISTS postgis SCHEMA public;

CREATE SCHEMA IF NOT EXISTS users;

-- ---------------------------------------------------------------- patient profile (FR-PAT-1, 2)
-- One row per patient, created on first read or update ("create on first use", design 9.4).
CREATE TABLE users.patient_profiles (
  user_id                 uuid PRIMARY KEY,               -- auth.users.id of the patient
  date_of_birth           date,
  gender                  varchar(10) CHECK (gender IN ('MALE', 'FEMALE', 'OTHER')),
  blood_group             varchar(3)  CHECK (blood_group IN ('A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-')),
  allergies               text,                            -- highlighted to the doctor
  chronic_conditions      text,
  address_line            varchar(255),
  city                    varchar(100),
  state                   varchar(100),
  pincode                 varchar(10),
  -- default centre for "near me" search; longitude first (ST_MakePoint(lng, lat))
  location                public.geography(Point, 4326),
  emergency_contact_name  varchar(150),
  emergency_contact_phone varchar(20),
  created_at              timestamptz NOT NULL DEFAULT now(),
  updated_at              timestamptz NOT NULL DEFAULT now(),
  CHECK (date_of_birth IS NULL OR date_of_birth <= CURRENT_DATE)
);

-- ---------------------------------------------------------------- assignments (FR-APT-10)
-- Which doctors a receptionist may manage (book, calendar, check-in, time off).
CREATE TABLE users.receptionist_assignments (
  receptionist_id uuid NOT NULL,                           -- auth.users.id, role RECEPTIONIST
  doctor_id       uuid NOT NULL,                           -- auth.users.id, role DOCTOR
  assigned_by     uuid,                                    -- admin who made the assignment
  created_at      timestamptz NOT NULL DEFAULT now(),
  PRIMARY KEY (receptionist_id, doctor_id)
);
CREATE INDEX receptionist_assignments_doctor_idx ON users.receptionist_assignments (doctor_id);
