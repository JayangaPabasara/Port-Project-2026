package com.targetbonus.service;

import com.targetbonus.model.SystemSetting;
import com.targetbonus.repository.SystemSettingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Single source of truth for the two editable bonus multipliers:
 *   slab1_rate  (applied to the summed First slab, historically 0.50)
 *   slab2_rate  (applied to the summed Second slab, historically 0.75)
 *
 * Stored in the existing system_settings key/value table so an ADMIN can change
 * them from Master Files -> Rate File without a redeploy. Defaults preserve the
 * legacy behaviour exactly if the rows are absent.
 *
 * IMPORTANT: this does NOT change the labour calculation flow — it only replaces
 * the two hard-coded multiplier constants with values read from here.
 */
@Service
public class BonusRateSettingsService {

    public static final String KEY_SLAB1 = "slab1_rate";
    public static final String KEY_SLAB2 = "slab2_rate";

    public static final BigDecimal DEFAULT_SLAB1 = new BigDecimal("0.50");
    public static final BigDecimal DEFAULT_SLAB2 = new BigDecimal("0.75");

    @Autowired
    private SystemSettingRepository repo;

    public BigDecimal getSlab1Rate() {
        return read(KEY_SLAB1, DEFAULT_SLAB1);
    }

    public BigDecimal getSlab2Rate() {
        return read(KEY_SLAB2, DEFAULT_SLAB2);
    }

    private BigDecimal read(String key, BigDecimal fallback) {
        Optional<SystemSetting> s = repo.findById(key);
        if (s.isPresent() && s.get().getSettingValue() != null
                && !s.get().getSettingValue().isBlank()) {
            try {
                return new BigDecimal(s.get().getSettingValue().trim());
            } catch (NumberFormatException ex) {
                return fallback;
            }
        }
        return fallback;
    }

    /** Update both rates (called from the Rate File page). Validates non-negative. */
    public void updateRates(BigDecimal slab1, BigDecimal slab2, String updatedBy) {
        if (slab1 == null || slab2 == null
                || slab1.signum() < 0 || slab2.signum() < 0) {
            throw new IllegalArgumentException("Slab rates must be zero or positive numbers.");
        }
        save(KEY_SLAB1, slab1.toPlainString(), updatedBy);
        save(KEY_SLAB2, slab2.toPlainString(), updatedBy);
    }

    private void save(String key, String value, String updatedBy) {
        SystemSetting s = repo.findById(key).orElseGet(() -> {
            SystemSetting n = new SystemSetting();
            n.setSettingKey(key);
            return n;
        });
        s.setSettingValue(value);
        s.setUpdatedAt(LocalDateTime.now());
        s.setUpdatedBy(updatedBy);
        repo.save(s);
    }
}
