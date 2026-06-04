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
import org.springframework.web.bind.annotation.RestController;

import com.targetbonus.model.Vessel;
import com.targetbonus.service.VesselService;

import jakarta.validation.Valid;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/vessels")
public class VesselController {

    @Autowired
    private VesselService vesselService;

    @GetMapping
    // Allow SUPER_ADMIN, ADMIN and CLERK to view vessels
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'CLERK')")
    public List<Vessel> getAllVessels() {
        return vesselService.getAllVessels();
    }

    @GetMapping("/{id}")
    // Allow SUPER_ADMIN, ADMIN and CLERK to view a vessel
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'CLERK')")
    public ResponseEntity<Vessel> getVesselById(@PathVariable Long id) {
        return vesselService.getVesselById(id)
                .map(vessel -> ResponseEntity.ok().body(vessel))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    // Allow SUPER_ADMIN and ADMIN to create vessels
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public Vessel createVessel(@Valid @RequestBody Vessel vessel) {
        return vesselService.createVessel(vessel);
    }

    @PutMapping("/{id}")
    // Allow SUPER_ADMIN and ADMIN to update vessels
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<Vessel> updateVessel(@PathVariable Long id, @Valid @RequestBody Vessel vesselDetails) {
        Vessel updatedVessel = vesselService.updateVessel(id, vesselDetails);
        if (updatedVessel != null) {
            return ResponseEntity.ok(updatedVessel);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    // Allow SUPER_ADMIN and ADMIN to delete vessels
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<Void> deleteVessel(@PathVariable Long id) {
        vesselService.deleteVessel(id);
        return ResponseEntity.noContent().build();
    }
}
