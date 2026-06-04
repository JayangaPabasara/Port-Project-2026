package com.targetbonus.controller;

import com.targetbonus.model.SlabConfiguration;
import com.targetbonus.payload.request.SlabConfigurationRequest;
import com.targetbonus.payload.response.SlabConfigurationResponse;
import com.targetbonus.service.SlabConfigurationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/admin/slabs")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class SlabConfigurationController {

    @Autowired
    private SlabConfigurationService slabConfigurationService;

    @GetMapping
    public ResponseEntity<List<SlabConfigurationResponse>> getAllSlabs() {
        List<SlabConfiguration> slabs = slabConfigurationService.getAllSlabs();
        List<SlabConfigurationResponse> responses = slabs.stream()
                .map(SlabConfigurationResponse::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/cargo-type/{cargoTypeId}")
    public ResponseEntity<List<SlabConfigurationResponse>> getSlabsByCargoType(@PathVariable Long cargoTypeId) {
        try {
            List<SlabConfiguration> slabs = slabConfigurationService.getSlabsByCargoType(cargoTypeId);
            List<SlabConfigurationResponse> responses = slabs.stream()
                    .map(SlabConfigurationResponse::new)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(responses);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<SlabConfigurationResponse> getSlabById(@PathVariable Long id) {
        return slabConfigurationService.getSlabById(id)
                .map(slab -> ResponseEntity.ok(new SlabConfigurationResponse(slab)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createSlab(@Valid @RequestBody SlabConfigurationRequest request) {
        try {
            SlabConfiguration slab = slabConfigurationService.createSlab(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(new SlabConfigurationResponse(slab));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new com.targetbonus.payload.response.MessageResponse(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateSlab(@PathVariable Long id, @Valid @RequestBody SlabConfigurationRequest request) {
        try {
            SlabConfiguration slab = slabConfigurationService.updateSlab(id, request);
            return ResponseEntity.ok(new SlabConfigurationResponse(slab));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new com.targetbonus.payload.response.MessageResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSlab(@PathVariable Long id) {
        try {
            slabConfigurationService.deleteSlab(id);
            return ResponseEntity.ok(new com.targetbonus.payload.response.MessageResponse("Slab deleted successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new com.targetbonus.payload.response.MessageResponse(e.getMessage()));
        }
    }

    @PatchMapping("/{id}/toggle-active")
    public ResponseEntity<SlabConfigurationResponse> toggleActiveStatus(@PathVariable Long id) {
        try {
            SlabConfiguration slab = slabConfigurationService.toggleActiveStatus(id);
            return ResponseEntity.ok(new SlabConfigurationResponse(slab));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}

