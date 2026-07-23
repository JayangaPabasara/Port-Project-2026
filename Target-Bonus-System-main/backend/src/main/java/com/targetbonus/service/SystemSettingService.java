package com.targetbonus.service;

import com.targetbonus.model.SystemSetting;
import com.targetbonus.repository.SystemSettingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SystemSettingService {

    private static final String DATA_ENTRY_LOCKED_KEY = "DATA_ENTRY_LOCKED";

    @Autowired
    private SystemSettingRepository systemSettingRepository;

    public boolean isDataEntryLocked() {
        return systemSettingRepository.findById(DATA_ENTRY_LOCKED_KEY)
            .map(s -> "true".equalsIgnoreCase(s.getSettingValue()))
            .orElse(false);
    }

    public SystemSetting setDataEntryLocked(boolean locked, String updatedBy) {
        SystemSetting s = systemSettingRepository.findById(DATA_ENTRY_LOCKED_KEY)
            .orElseGet(() -> {
                SystemSetting ns = new SystemSetting();
                ns.setSettingKey(DATA_ENTRY_LOCKED_KEY);
                return ns;
            });
        s.setSettingValue(locked ? "true" : "false");
        s.setUpdatedAt(java.time.LocalDateTime.now());
        s.setUpdatedBy(updatedBy);
        return systemSettingRepository.save(s);
    }
}
