DROP INDEX IF EXISTS users.patient_profiles_patient_number_unique;

ALTER TABLE users.patient_profiles
    ADD COLUMN user_id_new VARCHAR(13);

CREATE TEMPORARY TABLE patient_user_id_migration ON COMMIT DROP AS
WITH sequence_state AS (
    SELECT CASE WHEN is_called THEN last_value ELSE 0 END AS last_sequence
    FROM users.patient_number_seq
),
profile_data AS (
    SELECT user_id,
           patient_number,
           created_at,
           TO_CHAR(created_at AT TIME ZONE 'UTC', 'YYYY') AS registered_year,
           RIGHT(
               '0000' || REGEXP_REPLACE(COALESCE(phone_number, ''), '[^0-9]', '', 'g'),
               4
           ) AS phone_suffix,
           NULLIF(SUBSTRING(patient_number FROM 9), '')::BIGINT AS existing_sequence
    FROM users.patient_profiles
),
sequence_base AS (
    SELECT GREATEST(
               (SELECT last_sequence FROM sequence_state),
               COALESCE((SELECT MAX(existing_sequence) FROM profile_data), 0)
           ) AS last_sequence
),
numbered_profiles AS (
    SELECT profile_data.*,
           sequence_base.last_sequence,
           SUM((
               profile_data.existing_sequence IS NULL
               AND profile_data.user_id <> '00000000-0000-0000-0000-000000000001'::UUID
           )::INTEGER)
               OVER (ORDER BY profile_data.created_at, profile_data.user_id) AS unnumbered_count
    FROM profile_data
    CROSS JOIN sequence_base
)
SELECT user_id AS old_user_id,
       CASE
           WHEN user_id = '00000000-0000-0000-0000-000000000001'::UUID
               AND patient_number IS NULL THEN '2026000000000'
           WHEN existing_sequence IS NOT NULL THEN
               LEFT(patient_number, 8) || LPAD(existing_sequence::TEXT, 5, '0')
           ELSE
               registered_year || phone_suffix
                   || LPAD((last_sequence + unnumbered_count)::TEXT, 5, '0')
       END AS new_user_id
FROM numbered_profiles;

UPDATE users.patient_profiles AS profile
SET user_id_new = migration.new_user_id
FROM patient_user_id_migration AS migration
WHERE profile.user_id = migration.old_user_id;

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
    ADD CONSTRAINT patient_profiles_user_id_format
        CHECK (user_id ~ '^[0-9]{13}$');

ALTER TABLE users.patient_profiles
    DROP COLUMN patient_number;

ALTER SEQUENCE users.patient_number_seq RENAME TO patient_id_seq;

SELECT SETVAL(
    'users.patient_id_seq',
    GREATEST(
        (SELECT CASE WHEN is_called THEN last_value ELSE 0 END FROM users.patient_id_seq),
        COALESCE((SELECT MAX(RIGHT(user_id, 5)::BIGINT) FROM users.patient_profiles), 0)
    ) + 1,
    FALSE
);
