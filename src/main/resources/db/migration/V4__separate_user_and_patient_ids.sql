ALTER TABLE users.patient_profiles
    ADD COLUMN patient_id VARCHAR(13);

UPDATE users.patient_profiles
SET patient_id = user_id;

ALTER TABLE users.patient_profiles
    ADD COLUMN user_id_new UUID;

UPDATE users.patient_profiles
SET user_id_new = CASE
    WHEN user_id = '2026000000000' THEN '00000000-0000-0000-0000-000000000001'::UUID
    ELSE gen_random_uuid()
END;

ALTER TABLE users.patient_profiles
    DROP CONSTRAINT patient_profiles_user_id_format;

ALTER TABLE users.patient_profiles
    DROP CONSTRAINT patient_profiles_pkey;

ALTER TABLE users.patient_profiles
    DROP COLUMN user_id;

ALTER TABLE users.patient_profiles
    RENAME COLUMN user_id_new TO user_id;

ALTER TABLE users.patient_profiles
    ALTER COLUMN user_id SET NOT NULL;

ALTER TABLE users.patient_profiles
    ADD CONSTRAINT patient_profiles_pkey PRIMARY KEY (user_id);

ALTER TABLE users.patient_profiles
    ADD CONSTRAINT patient_profiles_patient_id_format
        CHECK (patient_id ~ '^[0-9]{13}$');

CREATE UNIQUE INDEX patient_profiles_patient_id_unique
    ON users.patient_profiles (patient_id);
