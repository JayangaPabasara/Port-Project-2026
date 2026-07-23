package com.targetbonus.controller;

import com.targetbonus.model.Inquiry;
import com.targetbonus.model.SystemSetting;
import com.targetbonus.service.DashboardService;
import com.targetbonus.service.InquiryService;
import com.targetbonus.service.SystemSettingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@PreAuthorize("hasAnyRole('ADMIN','PAYMENT_OFFICER')")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private InquiryService inquiryService;

    @Autowired
    private SystemSettingService systemSettingService;

    @GetMapping("/api/admin/dashboard/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        return ResponseEntity.ok(dashboardService.getStats());
    }

    @GetMapping("/api/admin/dashboard/monthly-vessels")
    public ResponseEntity<List<Map<String, Object>>> getMonthlyVesselCounts() {
        return ResponseEntity.ok(dashboardService.getMonthlyVesselCounts());
    }

    @GetMapping("/api/admin/dashboard/daily-vessels")
    public ResponseEntity<List<Map<String, Object>>> getDailyVesselCounts() {
        return ResponseEntity.ok(dashboardService.getDailyVesselCountsThisMonth());
    }

    @GetMapping("/api/admin/dashboard/inquiries")
    public ResponseEntity<List<Inquiry>> getInquiries() {
        return ResponseEntity.ok(inquiryService.getAll());
    }

    @GetMapping("/api/system-settings/data-entry-lock")
    public ResponseEntity<Map<String, Object>> getDataEntryLock() {
        return ResponseEntity.ok(Map.of("locked", systemSettingService.isDataEntryLocked()));
    }

    @PutMapping("/api/system-settings/data-entry-lock")
    public ResponseEntity<Map<String, Object>> setDataEntryLock(@RequestBody Map<String, Boolean> body) {
        boolean locked = Boolean.TRUE.equals(body.get("locked"));
        String updatedBy = SecurityContextHolder.getContext().getAuthentication().getName();
        SystemSetting setting = systemSettingService.setDataEntryLocked(locked, updatedBy);
        return ResponseEntity.ok(Map.of("locked", "true".equalsIgnoreCase(setting.getSettingValue())));
    }
}
