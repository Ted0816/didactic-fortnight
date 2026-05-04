-- Migration script: normalize locations and departments
-- Backup your database before running.

-- Trim location names
UPDATE locations SET name = TRIM(name) WHERE name IS NOT NULL;

-- Normalize department values to trimmed uppercase
UPDATE members SET department = TRIM(UPPER(department)) WHERE department IS NOT NULL;

-- Optional: set empty department strings to NULL
UPDATE members SET department = NULL WHERE department = '';

-- Optional: show affected counts (MySQL only supports SELECT ROW_COUNT() after each statement when run programmatically)
-- Run these in your MySQL client of choice.

-- End of script
