-- Show a readable label in UIs when patient_name was never set (older rows).
UPDATE patients
SET patient_name = trim(split_part(patient_email, '@', 1))
WHERE (patient_name IS NULL OR trim(patient_name) = '')
  AND patient_email IS NOT NULL
  AND position('@' IN patient_email) > 1;
