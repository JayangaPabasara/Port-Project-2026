package com.targetbonus.controller;

import com.targetbonus.model.NonLabourInfo;
import com.targetbonus.payload.dto.EmployeeLookupDTO;
import com.targetbonus.service.NonLabourInfoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/nonlabour-info")
public class NonLabourInfoController {

    @Autowired
    private NonLabourInfoService nonLabourInfoService;

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'CLERK')")
    public List<NonLabourInfo> getAllNonLabourInfo() {
        return nonLabourInfoService.getAllNonLabourInfo();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'CLERK')")
    public ResponseEntity<NonLabourInfo> getNonLabourInfoById(@PathVariable Long id) {
        return nonLabourInfoService.getNonLabourInfoById(id)
                .map(info -> ResponseEntity.ok().body(info))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/vessel/{vesselId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'CLERK')")
    public List<NonLabourInfo> getNonLabourInfoByVesselId(@PathVariable Long vesselId) {
        return nonLabourInfoService.getNonLabourInfoByVesselId(vesselId);
    }

    @GetMapping("/computer-no/{computerNo}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'CLERK')")
    public ResponseEntity<NonLabourInfo> getNonLabourInfoByComputerNo(@PathVariable String computerNo) {
        return nonLabourInfoService.getNonLabourInfoByComputerNo(computerNo)
                .map(info -> ResponseEntity.ok().body(info))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/employees")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'CLERK')")
    public List<EmployeeLookupDTO> getAllEmployees() {
        return nonLabourInfoService.getAllEmployeesForLookup();
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<?> createNonLabourInfo(@Valid @RequestBody NonLabourInfo nonLabourInfo) {
        try {
            NonLabourInfo created = nonLabourInfoService.createNonLabourInfo(nonLabourInfo);
            return ResponseEntity.ok(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<?> updateNonLabourInfo(@PathVariable Long id, @Valid @RequestBody NonLabourInfo nonLabourInfoDetails) {
        try {
            NonLabourInfo updated = nonLabourInfoService.updateNonLabourInfo(id, nonLabourInfoDetails);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<?> deleteNonLabourInfo(@PathVariable Long id) {
        try {
            nonLabourInfoService.deleteNonLabourInfo(id);
            return ResponseEntity.ok().body("Non-Labour Info deleted successfully");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
