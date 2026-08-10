-- ============================================================================
-- Migration: Add created_by to vessel_entries and manpower_entries
-- ----------------------------------------------------------------------------
-- non_labour_entries already captures who entered each row (created_by,
-- VARCHAR(100), set from the authenticated user's username). Vessel and
-- manpower entries never captured it even though their create endpoints are
-- authenticated. This adds the same column so reports can show who entered
-- the row, and VesselEntryController/ManpowerEntryController now stamp it
-- on CREATE only (never overwritten on UPDATE).
--
-- Run this ONCE against the live MySQL database (target_bonus_db).
--
-- NOTE: spring.jpa.hibernate.ddl-auto=update is set for the main profile, so
-- Hibernate will likely have already added this column automatically on
-- app startup after the entity change. This script is here for explicit
-- documentation and for any DB managed without ddl-auto=update.
-- ============================================================================

ALTER TABLE vessel_entries   ADD COLUMN created_by VARCHAR(100) NULL;
ALTER TABLE manpower_entries ADD COLUMN created_by VARCHAR(100) NULL;

-- ── Verification (optional) ──────────────────────────────────────────────
--   SELECT TABLE_NAME, COLUMN_NAME, COLUMN_TYPE
--   FROM INFORMATION_SCHEMA.COLUMNS
--   WHERE TABLE_SCHEMA = 'target_bonus_db'
--     AND COLUMN_NAME = 'created_by';
