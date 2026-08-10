-- Optional seed for the two admin-editable bonus slab multipliers.
-- Not required: BonusRateSettingsService already defaults to 0.50 / 0.75
-- when these rows are absent, so current bonus results are unaffected
-- either way. Run this only if you want the Rate File page to show the
-- rows immediately instead of relying on the in-code defaults.
INSERT INTO system_settings (setting_key, setting_value, updated_at, updated_by)
VALUES ('slab1_rate', '0.50', NOW(), 'system'),
       ('slab2_rate', '0.75', NOW(), 'system')
ON DUPLICATE KEY UPDATE setting_value = setting_value;
