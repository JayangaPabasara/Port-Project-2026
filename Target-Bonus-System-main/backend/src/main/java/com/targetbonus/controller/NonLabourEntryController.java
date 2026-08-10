package com.targetbonus.controller;

import com.targetbonus.model.Employee;
import com.targetbonus.model.NonLabourEntry;
import com.targetbonus.payload.request.NonLabourEntryRequest;
import com.targetbonus.payload.response.NonLabourEntryResponse;
import com.targetbonus.repository.EmployeeRepository;
import com.targetbonus.service.NonLabourEntryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/non-labour-entries")
public class NonLabourEntryController {

    @Autowired
    private NonLabourEntryService nonLabourEntryService;

    @Autowired
    private EmployeeRepository employeeRepository;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','PAYMENT_OFFICER','DATA_ENTRY')")
    public ResponseEntity<?> create(@RequestBody NonLabourEntryRequest req) {
        try {
            String createdBy = SecurityContextHolder.getContext().getAuthentication().getName();
            NonLabourEntry saved = nonLabourEntryService.create(
                req.getEmpNo(), req.getWorkDate(), req.getShift(), req.getVesselNo(),
                req.getFirstSlab(), req.getSecondSlab(), createdBy);
            Employee emp = employeeRepository.findById(saved.getEmpNo()).orElse(null);
            return ResponseEntity.ok(NonLabourEntryResponse.fromEntry(saved, emp));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(409).body(Map.of("error", e.getMessage()));
        } catch (DataIntegrityViolationException e) {
            // App-layer validateShiftExclusivity passed, but the DB unique
            // constraint (emp_no, work_date, shift) still rejected the insert
            // (e.g. a concurrent duplicate save) — surface it as a clean 409
            // instead of letting it bubble up as an uncaught 500.
            return ResponseEntity.status(409).body(Map.of(
                "error", "A record for this employee, date and shift already exists."));
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PAYMENT_OFFICER','DATA_ENTRY')")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody NonLabourEntryRequest req) {
        try {
            NonLabourEntry saved = nonLabourEntryService.update(
                id, req.getEmpNo(), req.getWorkDate(), req.getShift(),
                req.getFirstSlab(), req.getSecondSlab());
            Employee emp = employeeRepository.findById(saved.getEmpNo()).orElse(null);
            return ResponseEntity.ok(NonLabourEntryResponse.fromEntry(saved, emp));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(400).body(Map.of(
                "error", "A record for this employee, date and shift already exists."));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PAYMENT_OFFICER','DATA_ENTRY')")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            nonLabourEntryService.delete(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));
        }
    }
}
