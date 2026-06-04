package com.targetbonus.controller;

import com.targetbonus.model.NonLabourPayment;
import com.targetbonus.payload.request.NonLabourPaymentRequest;
import com.targetbonus.service.NonLabourPaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/nonlabour-payments")
public class NonLabourPaymentController {

    @Autowired
    private NonLabourPaymentService nonLabourPaymentService;

    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public List<NonLabourPayment> getAllNonLabourPayments() {
        return nonLabourPaymentService.getAllNonLabourPayments();
    }

    @GetMapping("/date-range")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public List<NonLabourPayment> getPaymentsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return nonLabourPaymentService.getPaymentsByDateRange(startDate, endDate);
    }

    @GetMapping("/{paymentId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<NonLabourPayment> getNonLabourPaymentById(@PathVariable Long paymentId) {
        return nonLabourPaymentService.getNonLabourPaymentById(paymentId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public List<NonLabourPayment> getPaymentsByLabourId(@PathVariable String employeeId) {
        return nonLabourPaymentService.getPaymentsByLabourId(employeeId);
    }

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<NonLabourPayment> createNonLabourPayment(
            @RequestBody NonLabourPaymentRequest request) {
        try {
            NonLabourPayment payment = nonLabourPaymentService.createNonLabourPayment(
                    request.getEmployeeId(),
                    request.getCargoCode(),
                    request.getPaymentDate()
            );
            return ResponseEntity.ok(payment);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{paymentId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<NonLabourPayment> updateNonLabourPayment(
            @PathVariable Long paymentId,
            @RequestBody NonLabourPaymentRequest request) {
        try {
            NonLabourPayment payment = nonLabourPaymentService.updateNonLabourPayment(
                    paymentId,
                    request.getEmployeeId(),
                    request.getCargoCode(),
                    request.getPaymentDate()
            );
            return ResponseEntity.ok(payment);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{paymentId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> deleteNonLabourPayment(@PathVariable Long paymentId) {
        try {
            nonLabourPaymentService.deleteNonLabourPayment(paymentId);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
