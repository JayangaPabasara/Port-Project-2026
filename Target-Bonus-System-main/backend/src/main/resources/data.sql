-- This file ensures super admin is created on application startup
-- Note: This will only run if spring.jpa.hibernate.ddl-auto=create or create-drop
-- For update mode, use DataInitializer.java instead

-- Delete existing super admin if exists (to ensure fresh password)
DELETE FROM users WHERE username = 'superadmin';

-- Insert super admin with BCrypt encoded password for 'admin123'
-- Password hash: $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy
INSERT INTO users (username, password, role) 
VALUES ('superadmin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'SUPER_ADMIN');

