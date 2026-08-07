-- ============================================================================
-- Migration: Add "Day & Night" (DN) combined shift support
-- ----------------------------------------------------------------------------
-- Widens the `shift` column from VARCHAR(1) to VARCHAR(2) on every table that
-- stores or matches on shift, so 'DN' can be persisted and joined against.
--
-- Run this ONCE against the live MySQL database (target_bonus_db).
--
-- SAFETY NOTES:
--   - This only WIDENS existing VARCHAR(1) columns to VARCHAR(2). Widening a
--     VARCHAR column's length in MySQL/InnoDB does not require dropping and
--     recreating any index — MODIFY COLUMN rebuilds affected indexes
--     automatically (ALGORITHM=INPLACE in MySQL 5.7+/8.0 for this class of
--     change), so `uq_vessel_entry` and `uq_manpower_entry` remain intact
--     and valid with no extra statements needed.
--   - No existing data is affected: every current value ('D' or 'N') already
--     fits within VARCHAR(2).
--   - Take a backup/snapshot before running in production, as a matter of
--     routine — not because this specific change is expected to be risky.
-- ============================================================================

ALTER TABLE vessel_entries
    MODIFY COLUMN shift VARCHAR(2) NOT NULL;

ALTER TABLE manpower_entries
    MODIFY COLUMN shift VARCHAR(2) NOT NULL;

ALTER TABLE labour_bonus_payment_details
    MODIFY COLUMN shift VARCHAR(2) NULL;

-- ── Verification (optional) ──────────────────────────────────────────────
-- Confirm the column lengths took effect:
--   SELECT TABLE_NAME, COLUMN_NAME, COLUMN_TYPE
--   FROM INFORMATION_SCHEMA.COLUMNS
--   WHERE TABLE_SCHEMA = 'target_bonus_db'
--     AND COLUMN_NAME = 'shift';
--
-- Confirm the unique indexes are still present and unchanged:
--   SHOW INDEX FROM vessel_entries WHERE Key_name = 'uq_vessel_entry';
--   SHOW INDEX FROM manpower_entries WHERE Key_name = 'uq_manpower_entry';
