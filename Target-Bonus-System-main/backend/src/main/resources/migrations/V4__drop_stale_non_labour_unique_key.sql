-- ============================================================================
-- Migration: Drop stale (emp_no, work_date) unique key on non_labour_entries
-- ----------------------------------------------------------------------------
-- Run this ONCE against any MySQL database that ran V3 via `ddl-auto=update`
-- instead of the V3 script directly.
--
-- BACKGROUND: `ddl-auto=update` adds new constraints when the entity changes
-- but never drops old ones. When the `shift` column/uq_non_labour_entry
-- constraint was introduced (V3), the ORIGINAL two-column unique key from
-- before the shift feature (emp_no, work_date) was left in place alongside
-- it. That stale key silently blocks a second non-labour row for the same
-- employee+date (e.g. a Day AND a Night entry) even though the correct
-- three-column key (emp_no, work_date, shift) and the app-layer
-- NonLabourEntryService.validateShiftExclusivity both allow it — the insert
-- fails at the DB with a raw SQLIntegrityConstraintViolationException.
--
-- Symptom this caused: adding a second non-labour shift for the same
-- employee/date threw an uncaught 500 from the duplicate-key violation,
-- which (via Spring's /error re-entering the security filter chain
-- unauthenticated) surfaced to the user as a spurious 401 / forced logout,
-- even though the JWT itself was perfectly valid.
-- ============================================================================

-- 1) Find the auto-generated name(s) of the stale 2-column key(s) first —
--    Hibernate assigns a hash-based name (e.g. UKxxxxxxxxxxxxxxxxxxxxxxxxxxx)
--    since no explicit `name=` was set on the original @UniqueConstraint:
--      SHOW INDEX FROM non_labour_entries WHERE Non_unique = 0 AND Key_name <> 'PRIMARY' AND Key_name <> 'uq_non_labour_entry';

-- 2) Drop every unique key on non_labour_entries EXCEPT `uq_non_labour_entry`.
--    Replace the placeholder name(s) below with whatever step 1 returned —
--    on this project's dev DB they were:
ALTER TABLE non_labour_entries DROP INDEX UKfbc8oi2rc84rkjmm2291i90om;
ALTER TABLE non_labour_entries DROP INDEX UKksj1nhxfvvya4qyuke725t0eo;

-- ── Verification ────────────────────────────────────────────────────────
--   SHOW INDEX FROM non_labour_entries WHERE Non_unique = 0;
--   -- Expected: only PRIMARY and uq_non_labour_entry (emp_no, work_date, shift)
