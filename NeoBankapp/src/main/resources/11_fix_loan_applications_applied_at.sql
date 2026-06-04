-- One-time manual schema fix for environments missing loan_applications.applied_at
-- Safe for MySQL 8+; execute in the target database.

SET @db := DATABASE();

SELECT COUNT(*) INTO @has_applied_at
FROM information_schema.columns
WHERE table_schema = @db
  AND table_name = 'loan_applications'
  AND column_name = 'applied_at';

SELECT COUNT(*) INTO @has_created_at
FROM information_schema.columns
WHERE table_schema = @db
  AND table_name = 'loan_applications'
  AND column_name = 'created_at';

-- If applied_at is missing but created_at exists, rename created_at -> applied_at.
SET @sql := IF(
  @has_applied_at = 0 AND @has_created_at = 1,
  'ALTER TABLE loan_applications CHANGE COLUMN created_at applied_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP',
  'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Re-check after potential rename.
SELECT COUNT(*) INTO @has_applied_at
FROM information_schema.columns
WHERE table_schema = @db
  AND table_name = 'loan_applications'
  AND column_name = 'applied_at';

-- If still missing, add the column.
SET @sql := IF(
  @has_applied_at = 0,
  'ALTER TABLE loan_applications ADD COLUMN applied_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP',
  'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Backfill null values.
UPDATE loan_applications
SET applied_at = COALESCE(applied_at, CURRENT_TIMESTAMP)
WHERE applied_at IS NULL;

-- Enforce final shape expected by JPA mapping.
ALTER TABLE loan_applications
MODIFY COLUMN applied_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;
