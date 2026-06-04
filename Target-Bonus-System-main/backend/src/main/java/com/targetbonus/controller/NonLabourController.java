package com.targetbonus.controller;

import com.targetbonus.model.NonLabour;
import com.targetbonus.payload.request.NonLabourRequest;
import com.targetbonus.service.NonLabourService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/nonlabours")
public class NonLabourController {

    @Autowired
    private NonLabourService nonLabourService;

    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public List<NonLabour> getAllNonLabours() {
        return nonLabourService.getAllNonLabours();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<NonLabour> getNonLabourById(@PathVariable Long id) {
        return nonLabourService.getNonLabourById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<NonLabour> createNonLabour(@Valid @RequestBody NonLabourRequest request) {
        NonLabour saved = nonLabourService.createNonLabour(
                request.getEmployeeId(),
                request.getEmployeeName(),
                request.getRole(),
                request.getChosenCargo(),
                request.getVesselId(),
                request.getHoursWorked(),
                request.getFullTons(),
                request.getSlabRate1(),
                request.getSlabRate2(),
                request.getB1(),
                request.getB2(),
                request.getDate()
        );
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<NonLabour> updateNonLabour(@PathVariable Long id,
                                                     @Valid @RequestBody NonLabourRequest request) {
        try {
            NonLabour updatedNonLabour = nonLabourService.updateNonLabour(
                    id,
                    request.getEmployeeId(),
                    request.getEmployeeName(),
                    request.getRole(),
                    request.getChosenCargo(),
                    request.getVesselId(),
                    request.getHoursWorked(),
                    request.getFullTons(),
                    request.getSlabRate1(),
                    request.getSlabRate2(),
                    request.getB1(),
                    request.getB2(),
                    request.getDate()
            );
            return ResponseEntity.ok(updatedNonLabour);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> deleteNonLabour(@PathVariable Long id) {
        try {
            nonLabourService.deleteNonLabour(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Allow clerks and super-admins to view non-labours assigned to a vessel
    @GetMapping("/vessel/{vesselId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CLERK', 'ADMIN')")
    public java.util.List<com.targetbonus.model.NonLabour> getNonLaboursByVessel(@PathVariable Long vesselId) {
        return nonLabourService.getNonLaboursByVessel(vesselId);
    }

    // Allow retrieving by employeeId (string) - helpful when frontend uses employeeId as identifier
    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CLERK', 'ADMIN')")
    public ResponseEntity<NonLabour> getByEmployeeId(@PathVariable String employeeId) {
        return nonLabourService.getByEmployeeId(employeeId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Update by employeeId
    @PutMapping("/employee/{employeeId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<NonLabour> updateByEmployeeId(@PathVariable String employeeId,
                                                        @Valid @RequestBody NonLabourRequest request) {
        java.util.Optional<NonLabour> existingOpt = nonLabourService.getByEmployeeId(employeeId);
        if (existingOpt.isPresent()) {
            NonLabour existing = existingOpt.get();
            try {
                NonLabour updated = nonLabourService.updateNonLabour(
                        existing.getId(),
                        request.getEmployeeId(),
                        request.getEmployeeName(),
                        request.getRole(),
                        request.getChosenCargo(),
                        request.getVesselId(),
                        request.getHoursWorked(),
                        request.getFullTons(),
                        request.getSlabRate1(),
                        request.getSlabRate2(),
                        request.getB1(),
                        request.getB2(),
                        request.getDate()
                );
                return ResponseEntity.ok(updated);
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().build();
            }
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Delete by employeeId
    @DeleteMapping("/employee/{employeeId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> deleteByEmployeeId(@PathVariable String employeeId) {
        java.util.Optional<NonLabour> existingOpt = nonLabourService.getByEmployeeId(employeeId);
        if (existingOpt.isPresent()) {
            try {
                nonLabourService.deleteNonLabour(existingOpt.get().getId());
                return ResponseEntity.noContent().build();
            } catch (IllegalArgumentException e) {
                return ResponseEntity.notFound().build();
            }
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
