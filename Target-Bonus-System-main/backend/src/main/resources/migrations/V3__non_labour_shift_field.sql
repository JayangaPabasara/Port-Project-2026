-- ============================================================================
-- Migration: Add Shift (D / N / DN) to non_labour_entries + fix uniqueness
-- ----------------------------------------------------------------------------
-- Run this ONCE against the live MySQL database (target_bonus_db).
--
-- BACKGROUND: non_labour_entries previously had no `shift` column mapped in
-- the application — every row implicitly behaved as a single "Day" record
-- and the unique key only covered (emp_no, work_date). This migration adds
-- the column (or widens it to VARCHAR(2) if a `shift` column already exists
-- on your database) and moves the uniqueness rule to (emp_no, work_date,
-- shift) so an employee can have a D row AND a separate N row on the same
-- date, while the app-layer mutual-exclusion rule (see
-- NonLabourEntryService.validateShiftExclusivity) prevents a DN row from
-- coexisting with either.
-- ============================================================================

-- 1) Add the column if it does not exist yet.
--    If your database already has a `shift VARCHAR(1)` column, run the
--    MODIFY statement below INSTEAD of this ADD statement.
ALTER TABLE non_labour_entries
    ADD COLUMN shift VARCHAR(2) NOT NULL DEFAULT 'D' AFTER work_date;

-- If the column already exists (VARCHAR(1)), widen it instead:
-- ALTER TABLE non_labour_entries MODIFY COLUMN shift VARCHAR(2) NOT NULL DEFAULT 'D';

-- 2) Drop the old unique key on (emp_no, work_date).
--    Its name depends on how the table was originally created (ddl-auto vs.
--    a manual script), so confirm the actual name first:
--      SHOW INDEX FROM non_labour_entries WHERE Non_unique = 0 AND Key_name <> 'PRIMARY';
--    Then drop whatever name that query returns, e.g.:
--      ALTER TABLE non_labour_entries DROP INDEX uq_non_labour_entry;
--    (If no such key exists — e.g. it was never enforced at the DB level —
--    skip this step.)

-- 3) Add the new composite unique key (matches the entity's
--    @UniqueConstraint(name = "uq_non_labour_entry", ...)).
ALTER TABLE non_labour_entries
    ADD CONSTRAINT uq_non_labour_entry UNIQUE (emp_no, work_date, shift);

-- ── Verification (optional) ──────────────────────────────────────────────
--   SELECT COLUMN_NAME, COLUMN_TYPE, COLUMN_DEFAULT
--   FROM INFORMATION_SCHEMA.COLUMNS
--   WHERE TABLE_SCHEMA = 'target_bonus_db'
--     AND TABLE_NAME = 'non_labour_entries' AND COLUMN_NAME = 'shift';
--
--   SHOW INDEX FROM non_labour_entries WHERE Key_name = 'uq_non_labour_entry';
