package com.targetbonus.controller;

import com.targetbonus.model.Labour;
import com.targetbonus.service.LabourService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/labours")
public class LabourController {

    @Autowired
    private LabourService labourService;

    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public List<Labour> getAllLabours() {
        return labourService.getAllLabours();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Labour> getLabourById(@PathVariable String id) {
        return labourService.getLabourById(id)
                .map(labour -> ResponseEntity.ok().body(labour))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public Labour createLabour(@Valid @RequestBody Labour labour) {
        return labourService.createLabour(labour);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Labour> updateLabour(@PathVariable String id, @Valid @RequestBody Labour labourDetails) {
        Labour updatedLabour = labourService.updateLabour(id, labourDetails);
        if (updatedLabour != null) {
            return ResponseEntity.ok(updatedLabour);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> deleteLabour(@PathVariable String id) {
        labourService.deleteLabour(id);
        return ResponseEntity.noContent().build();
    }

    // Allow clerks and super-admins to view labours for a specific vessel
    @GetMapping("/vessel/{vesselNumber}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CLERK')")
    public List<Labour> getLaboursByVessel(@PathVariable String vesselNumber) {
        return labourService.getLaboursByVessel(vesselNumber);
    }
}
