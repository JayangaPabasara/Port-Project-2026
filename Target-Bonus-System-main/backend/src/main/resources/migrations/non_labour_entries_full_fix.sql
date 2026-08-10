-- ============================================================================
-- Full corrective script: non_labour_entries shift column + unique key
-- ----------------------------------------------------------------------------
-- Combines V3 (add shift column + uq_non_labour_entry) and V4 (drop stale
-- leftover unique keys from ddl-auto=update) into a single IDEMPOTENT script
-- safe to run against ANY environment, regardless of its current state:
--   - shift column missing entirely            -> added
--   - shift column exists but is VARCHAR(1)     -> widened to VARCHAR(2)
--   - no unique key on the table yet            -> uq_non_labour_entry created
--   - stale 2-column (emp_no, work_date) key,
--     or duplicate auto-generated 3-column
--     keys left behind by ddl-auto=update       -> all dropped
--   - already fully correct                     -> no-op, safe to re-run
--
-- Constraint names are auto-generated per-database by Hibernate/MySQL (hash
-- based), so this script never hardcodes a key name — it discovers and drops
-- every unique key on the table except PRIMARY, then (re)creates exactly one:
-- uq_non_labour_entry (emp_no, work_date, shift).
--
-- USAGE — must run via the `mysql` CLI or MySQL Workbench (both understand
-- the DELIMITER directive used below). Take a backup of non_labour_entries
-- first if this is a production database.
--
--   mysql -u<user> -p -h <host> -P <port> <database> < non_labour_entries_full_fix.sql
-- ============================================================================

-- ── Step 1: Ensure the `shift` column exists and is wide enough ────────────
SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'non_labour_entries'
    AND COLUMN_NAME = 'shift'
);
SET @col_len := (
  SELECT CHARACTER_MAXIMUM_LENGTH FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'non_labour_entries'
    AND COLUMN_NAME = 'shift'
);

SET @sql := CASE
  WHEN @col_exists = 0 THEN
    'ALTER TABLE non_labour_entries ADD COLUMN shift VARCHAR(2) NOT NULL DEFAULT ''D'' AFTER work_date'
  WHEN @col_len < 2 THEN
    'ALTER TABLE non_labour_entries MODIFY COLUMN shift VARCHAR(2) NOT NULL DEFAULT ''D'''
  ELSE
    'SELECT ''shift column already OK'' AS info'
END;
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ── Step 2: Drop every unique key on the table except PRIMARY ──────────────
-- (recreated cleanly in Step 3 regardless of what existed before)
DROP PROCEDURE IF EXISTS _drop_stale_non_labour_keys;

DELIMITER //
CREATE PROCEDURE _drop_stale_non_labour_keys()
BEGIN
  DECLARE done INT DEFAULT 0;
  DECLARE key_name VARCHAR(128);
  DECLARE cur CURSOR FOR
    SELECT DISTINCT INDEX_NAME
    FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'non_labour_entries'
      AND NON_UNIQUE = 0
      AND INDEX_NAME <> 'PRIMARY';
  DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = 1;

  OPEN cur;
  read_loop: LOOP
    FETCH cur INTO key_name;
    IF done THEN
      LEAVE read_loop;
    END IF;
    SET @drop_sql = CONCAT('ALTER TABLE non_labour_entries DROP INDEX `', key_name, '`');
    PREPARE stmt FROM @drop_sql;
    EXECUTE stmt;
    DEALLOCATE PREPARE stmt;
  END LOOP;
  CLOSE cur;
END //
DELIMITER ;

CALL _drop_stale_non_labour_keys();
DROP PROCEDURE _drop_stale_non_labour_keys;

-- ── Step 3: (Re)create the single correct unique key ────────────────────────
ALTER TABLE non_labour_entries
  ADD CONSTRAINT uq_non_labour_entry UNIQUE (emp_no, work_date, shift);

-- ── Verification ─────────────────────────────────────────────────────────
SELECT COLUMN_NAME, COLUMN_TYPE, COLUMN_DEFAULT
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'non_labour_entries' AND COLUMN_NAME = 'shift';

SHOW INDEX FROM non_labour_entries WHERE Non_unique = 0;
-- Expected: exactly PRIMARY (id) and uq_non_labour_entry
-- (emp_no, work_date, shift). Nothing else.
