package com.targetbonus.controller;

import com.targetbonus.model.Labour;
import com.targetbonus.model.Vessel;
import com.targetbonus.model.WorkLog;
import com.targetbonus.payload.request.CreateWorkLogRequest;
import com.targetbonus.repository.LabourRepository;
import com.targetbonus.repository.VesselRepository;
import com.targetbonus.service.WorkLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/worklogs")
public class WorkLogController {

    @Autowired
    private WorkLogService workLogService;

    @Autowired
    private LabourRepository labourRepository;

    @Autowired
    private VesselRepository vesselRepository;

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','CLERK')")
    public ResponseEntity<List<WorkLog>> listByVesselAndDate(
            @RequestParam String vesselNumber,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ResponseEntity.ok(workLogService.findByVesselAndDateBetween(vesselNumber, start, end));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','CLERK')")
    public ResponseEntity<WorkLog> getById(@PathVariable Long id) {
        return workLogService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ResponseEntity<?> create(@RequestBody CreateWorkLogRequest req) {
        if (req.getEmployeeId() == null || req.getVesselNumber() == null
                || req.getDate() == null || req.getWorkingHours() == null
                || req.getCargoTonnage() == null) {
            return ResponseEntity.badRequest().body("Missing required fields");
        }
        Labour labour = labourRepository.findById(req.getEmployeeId()).orElse(null);
        if (labour == null) {
            return ResponseEntity.badRequest().body("Labour not found: " + req.getEmployeeId());
        }
        Vessel vessel = vesselRepository.findByVesselNumber(req.getVesselNumber()).orElse(null);
        if (vessel == null) {
            return ResponseEntity.badRequest().body("Vessel not found: " + req.getVesselNumber());
        }
        WorkLog saved = workLogService.save(
                new WorkLog(labour, vessel, req.getDate(), req.getWorkingHours(), req.getCargoTonnage())
        );
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            workLogService.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.notFound().build();
        }
    }
}
