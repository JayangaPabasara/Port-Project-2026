package com.targetbonus.controller;

import com.targetbonus.service.SystemSettingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
public class PublicSystemSettingController {

    @Autowired
    private SystemSettingService systemSettingService;

    @GetMapping("/api/public/system-settings/data-entry-lock")
    public ResponseEntity<Map<String, Object>> getDataEntryLockStatus() {
        Map<String, Object> response = new HashMap<>();
        response.put("locked", systemSettingService.isDataEntryLocked());
        return ResponseEntity.ok(response);
    }
}
