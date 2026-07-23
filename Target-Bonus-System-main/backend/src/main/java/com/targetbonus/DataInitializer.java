package com.targetbonus;

import com.targetbonus.model.PayOffice;
import com.targetbonus.model.SystemSetting;
import com.targetbonus.model.User;
import com.targetbonus.repository.PayOfficeRepository;
import com.targetbonus.repository.SystemSettingRepository;
import com.targetbonus.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired private UserRepository userRepository;
    @Autowired private PayOfficeRepository payOfficeRepository;
    @Autowired private SystemSettingRepository systemSettingRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) {

        // ── Step 1: Fix any legacy role names via raw SQL (no JPA enum mapping) ──
        // This must run BEFORE any userRepository call to avoid Hibernate enum errors.
        migrateLegacyRoles();

        // ── Step 2: Seed default pay office ──────────────────────────────────────
        if (payOfficeRepository.count() == 0) {
            payOfficeRepository.save(new PayOffice("BQ"));
        }

        // ── Step 3: Seed data entry lock setting ──────────────────────────────────
        if (systemSettingRepository.count() == 0) {
            SystemSetting lock = new SystemSetting();
            lock.setSettingKey("DATA_ENTRY_LOCKED");
            lock.setSettingValue("false");
            lock.setUpdatedAt(LocalDateTime.now());
            lock.setUpdatedBy("system");
            systemSettingRepository.save(lock);
        }

        // ── Step 4: Ensure the admin user exists ─────────────────────────────────
        Optional<User> existingAdmin = userRepository.findByUsername("admin");
        if (existingAdmin.isEmpty()) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(User.Role.ADMIN);
            admin.setFullName("System Administrator");
            admin.setCreatedAt(LocalDateTime.now());
            userRepository.save(admin);
            System.out.println("==============================================");
            System.out.println("Admin user created successfully");
            System.out.println("Username: admin  |  Password: admin123");
            System.out.println("==============================================");
        }

        // Nothing else. No test vessels, no cargo types,
        // no daily transactions, no slab configs, no legacy users.
    }

    /**
     * Widens the role column (in case it is a MySQL ENUM type from old deployments)
     * and renames old role values to the current names.
     * Runs via JdbcTemplate so it never pollutes a JPA transaction context.
     */
    private void migrateLegacyRoles() {
        try {
            jdbcTemplate.execute(
                "ALTER TABLE users MODIFY COLUMN role VARCHAR(30) NOT NULL");
        } catch (Exception e) {
            // Column already wide enough — ignore
        }
        try {
            jdbcTemplate.update(
                "UPDATE users SET role = 'DATA_ENTRY' WHERE role = 'CLERK'");
            jdbcTemplate.update(
                "UPDATE users SET role = 'PAYMENT_OFFICER' " +
                "WHERE role = 'ADMIN' " +
                "AND username != 'admin' AND username != 'superadmin'");
        } catch (Exception e) {
            System.out.println("Role migration note: " + e.getMessage());
        }
    }
}
