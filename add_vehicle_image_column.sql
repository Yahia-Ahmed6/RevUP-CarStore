-- Run this ONCE on your existing revup_jdbc database (pgAdmin / psql).
-- Adds the optional photo column to vehicles. Existing vehicles keep working (image_path = NULL).
ALTER TABLE vehicles ADD COLUMN IF NOT EXISTS image_path VARCHAR(255);
