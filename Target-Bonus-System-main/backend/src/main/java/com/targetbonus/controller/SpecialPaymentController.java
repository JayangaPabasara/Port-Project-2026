package com.targetbonus.controller;

import com.targetbonus.model.SpecialPayment;
import com.targetbonus.payload.request.SpecialPaymentRequest;
import com.targetbonus.service.SpecialPaymentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/special-payments")
public class SpecialPaymentController {

    @Autowired
    private SpecialPaymentService specialPaymentService;

    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public List<SpecialPayment> getAllSpecialPayments() {
        return specialPaymentService.getAllSpecialPayments();
    }

    @GetMapping("/{paymentId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<SpecialPayment> getSpecialPaymentById(@PathVariable Long paymentId) {
        return specialPaymentService.getSpecialPaymentById(paymentId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/recipient/{recipientId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public List<SpecialPayment> getPaymentsByRecipientId(@PathVariable String recipientId) {
        return specialPaymentService.getPaymentsByRecipientId(recipientId);
    }

    @GetMapping("/date-range")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public List<SpecialPayment> getPaymentsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return specialPaymentService.getPaymentsByDateRange(startDate, endDate);
    }

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<SpecialPayment> createSpecialPayment(
            @Valid @RequestBody SpecialPaymentRequest request) {
        try {
            SpecialPayment payment = specialPaymentService.createSpecialPayment(
                    request.getRecipientId(),
                    request.getReason(),
                    request.getAmount(),
                    request.getPaymentDate()
            );
            return ResponseEntity.ok(payment);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{paymentId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<SpecialPayment> updateSpecialPayment(
            @PathVariable Long paymentId,
            @Valid @RequestBody SpecialPaymentRequest request) {
        try {
            SpecialPayment payment = specialPaymentService.updateSpecialPayment(
                    paymentId,
                    request.getRecipientId(),
                    request.getReason(),
                    request.getAmount(),
                    request.getPaymentDate()
            );
            return ResponseEntity.ok(payment);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{paymentId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> deleteSpecialPayment(@PathVariable Long paymentId) {
        try {
            specialPaymentService.deleteSpecialPayment(paymentId);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
