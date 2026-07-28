package com.targetbonus.controller;

import com.targetbonus.model.NonLabourBonusPayment;
import com.targetbonus.service.NonLabourEntryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/non-labour-bonus")
public class NonLabourBonusPaymentController {

    @Autowired
    private NonLabourEntryService nonLabourEntryService;

    // Get saved results for a month (read — ADMIN + PAYMENT_OFFICER)
    @GetMapping("/results")
    @PreAuthorize("hasAnyRole('ADMIN','PAYMENT_OFFICER')")
    public ResponseEntity<List<NonLabourBonusPayment>> getSavedResults(
            @RequestParam int month, @RequestParam int year) {
        return ResponseEntity.ok(
            nonLabourEntryService.getSavedBonusResults(month, year));
    }

    // Calculate AND save for a month (write — ADMIN + PAYMENT_OFFICER)
    @PostMapping("/calculate-and-save")
    @PreAuthorize("hasAnyRole('ADMIN','PAYMENT_OFFICER')")
    public ResponseEntity<?> calculateAndSave(
            @RequestParam int month,
            @RequestParam int year) {
        try {
            String username = SecurityContextHolder.getContext()
                .getAuthentication().getName();
            List<NonLabourBonusPayment> results =
                nonLabourEntryService.calculateAndSaveForMonth(month, year, username);
            return ResponseEntity.ok(results);
        } catch (IllegalStateException e) {
            // Duplicate month or no data — return 409 Conflict with message
            return ResponseEntity.status(409)
                .body(Map.of("error", e.getMessage()));
        }
    }

    // Reset a month's calculation (ADMIN only)
    @DeleteMapping("/reset")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> reset(
            @RequestParam int month, @RequestParam int year) {
        try {
            nonLabourEntryService.resetMonthlyCalculation(month, year);
            return ResponseEntity.ok(
                Map.of("message",
                    "Reset complete. " + month + "/" + year +
                    " can now be recalculated."));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }
}
