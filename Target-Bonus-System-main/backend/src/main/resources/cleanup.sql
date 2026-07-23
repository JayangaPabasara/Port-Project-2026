-- ============================================================
-- TARGET BONUS SYSTEM — LEGACY TABLE CLEANUP
-- Run this ONCE manually in MySQL Workbench.
-- This removes tables that belong to the old bonus system
-- and are no longer used by any Java entity.
-- Run BEFORE restarting the backend after the code cleanup.
-- ============================================================

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS bonus_payments;
DROP TABLE IF EXISTS bonus_records;
DROP TABLE IF EXISTS cargo_information;
DROP TABLE IF EXISTS cargo_types;
DROP TABLE IF EXISTS cargos;
DROP TABLE IF EXISTS daily_transactions;
DROP TABLE IF EXISTS labor_processing_records;
DROP TABLE IF EXISTS labour_information;
DROP TABLE IF EXISTS labour_payments;
DROP TABLE IF EXISTS manpower_details;
DROP TABLE IF EXISTS manpower_payment;
DROP TABLE IF EXISTS non_labour_info;
DROP TABLE IF EXISTS nonlabour_information;
DROP TABLE IF EXISTS nonlabour_payments;
DROP TABLE IF EXISTS slab_configurations;
DROP TABLE IF EXISTS special_payments;
DROP TABLE IF EXISTS specials;
DROP TABLE IF EXISTS test_labour_shifts;
DROP TABLE IF EXISTS vessels;
DROP TABLE IF EXISTS work_logs;

SET FOREIGN_KEY_CHECKS = 1;

-- Verify remaining tables (should be exactly these):
-- employee_categories, employees, inquiries, manpower_entries,
-- pay_offices, rate_files, system_settings, users, vessel_entries
SELECT table_name
FROM information_schema.tables
WHERE table_schema = 'target_bonus_db'
ORDER BY table_name;
