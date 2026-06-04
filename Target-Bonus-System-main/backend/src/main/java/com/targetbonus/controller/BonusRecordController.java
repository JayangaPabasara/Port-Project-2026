package com.targetbonus.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.targetbonus.model.BonusRecord;
import com.targetbonus.payload.request.BonusRecordRequest;
import com.targetbonus.payload.response.BonusRecordResponse;
import com.targetbonus.payload.response.MonthlyBonusReportResponse;
import com.targetbonus.service.BonusRecordService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/bonus-records")
public class BonusRecordController {

    @Autowired
    private BonusRecordService bonusRecordService;

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','CLERK','ROLE_SUPER_ADMIN','ROLE_ADMIN','ROLE_CLERK')")
    public ResponseEntity<List<BonusRecord>> list(
            @RequestParam(required = false) String employeeId,
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year) {

        if (month != null && (month < 1 || month > 12)) {
            return ResponseEntity.badRequest().build();
        }

        if (month != null && year != null) {
            if (employeeId != null && !employeeId.isEmpty()) {
                return ResponseEntity.ok(bonusRecordService.findByEmployeeAndMonth(employeeId, month, year));
            }
            return ResponseEntity.ok(bonusRecordService.findByMonth(month, year));
        }

        if (employeeId != null && !employeeId.isEmpty()) {
            return ResponseEntity.ok(bonusRecordService.findByEmployee(employeeId));
        }

        return ResponseEntity.ok(bonusRecordService.findAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','CLERK','ROLE_SUPER_ADMIN','ROLE_ADMIN','ROLE_CLERK')")
    public ResponseEntity<BonusRecordResponse> getById(@PathVariable Long id) {
        return bonusRecordService.findById(id)
                .map(this::toResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','CLERK','ROLE_SUPER_ADMIN','ROLE_ADMIN','ROLE_CLERK')")
    public ResponseEntity<?> create(@Valid @RequestBody BonusRecordRequest request) {
        try {
            BonusRecord saved = bonusRecordService.saveDailyRecord(request);
            return ResponseEntity.ok(toResponse(saved));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @PostMapping("/batch-save")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','CLERK','ROLE_SUPER_ADMIN','ROLE_ADMIN','ROLE_CLERK')")
    public ResponseEntity<?> createBatch(@Valid @RequestBody List<BonusRecordRequest> requests) {
        try {
            if (requests == null || requests.isEmpty()) {
                return ResponseEntity.badRequest().body("Request list cannot be empty");
            }
            List<BonusRecord> savedRecords = bonusRecordService.saveBatchRecords(requests);
            List<BonusRecordResponse> responses = savedRecords.stream()
                    .map(this::toResponse)
                    .toList();
            return ResponseEntity.ok(responses);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','CLERK','ROLE_SUPER_ADMIN','ROLE_ADMIN','ROLE_CLERK')")
    public ResponseEntity<?> update(@PathVariable Long id, @Valid @RequestBody BonusRecordRequest request) {
        try {
            BonusRecord updated = bonusRecordService.updateRecord(id, request);
            return ResponseEntity.ok(toResponse(updated));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','ROLE_SUPER_ADMIN','ROLE_ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            bonusRecordService.delete(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/report")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','CLERK','ROLE_SUPER_ADMIN','ROLE_ADMIN','ROLE_CLERK')")
    public ResponseEntity<?> monthlyReport(
            @RequestParam String employeeId,
            @RequestParam int month,
            @RequestParam int year) {
        if (month < 1 || month > 12) {
            return ResponseEntity.badRequest().body("Month must be between 1 and 12");
        }
        MonthlyBonusReportResponse response = bonusRecordService.getMonthlyReport(employeeId, month, year);
        return ResponseEntity.ok(response);
    }

    private BonusRecordResponse toResponse(BonusRecord record) {
        return new BonusRecordResponse(
                record.getId(),
                record.getEmployeeId(),
                record.getWorkDate(),
                record.getTarget8Hrs(),
                record.getActualTonnage(),
                record.getExcessMins(),
                record.getCalculatedBonus(),
                record.getCreatedAt(),
                record.getUpdatedAt());
    }
}
