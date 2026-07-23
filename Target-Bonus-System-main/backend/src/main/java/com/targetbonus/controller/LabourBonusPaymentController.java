package com.targetbonus.controller;

import com.targetbonus.model.LabourBonusPayment;
import com.targetbonus.model.LabourBonusPaymentDetail;
import com.targetbonus.service.LabourPaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/labour-bonus")
public class LabourBonusPaymentController {

    @Autowired
    private LabourPaymentService labourPaymentService;

    // Get saved results for a month (read — ADMIN + PAYMENT_OFFICER)
    @GetMapping("/results")
    @PreAuthorize("hasAnyRole('ADMIN','PAYMENT_OFFICER')")
    public ResponseEntity<List<LabourBonusPayment>> getSavedResults(
            @RequestParam int month, @RequestParam int year) {
        return ResponseEntity.ok(
            labourPaymentService.getSavedBonusResults(month, year));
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
            List<LabourBonusPayment> results =
                labourPaymentService.calculateAndSaveForMonth(month, year, username);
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
            labourPaymentService.resetMonthlyCalculation(month, year);
            return ResponseEntity.ok(
                Map.of("message",
                    "Reset complete. " + month + "/" + year +
                    " can now be recalculated."));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }

    // Get details of a specific payment (for reports)
    @GetMapping("/details/{paymentId}")
    @PreAuthorize("hasAnyRole('ADMIN','PAYMENT_OFFICER')")
    public ResponseEntity<List<LabourBonusPaymentDetail>> getDetails(
            @PathVariable Long paymentId) {
        return ResponseEntity.ok(
            labourPaymentService.getPaymentDetails(paymentId));
    }
}
