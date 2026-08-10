-- ============================================================================
-- Migration: Add users.enabled (deny/grant access toggle)
-- ----------------------------------------------------------------------------
-- Existing users default to enabled=TRUE so nobody already in the users
-- table is locked out by this migration.
-- ============================================================================
ALTER TABLE users ADD COLUMN enabled BOOLEAN NOT NULL DEFAULT TRUE;
