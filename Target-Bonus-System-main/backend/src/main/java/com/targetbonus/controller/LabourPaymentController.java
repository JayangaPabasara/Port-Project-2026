package com.targetbonus.controller;

import com.targetbonus.model.LabourPayment;
import com.targetbonus.payload.request.LabourPaymentRequest;
import com.targetbonus.service.LabourPaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/labour-payments")
public class LabourPaymentController {

    @Autowired
    private LabourPaymentService labourPaymentService;

    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public List<LabourPayment> getAllLabourPayments() {
        return labourPaymentService.getAllLabourPayments();
    }

    @GetMapping("/{paymentId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<LabourPayment> getLabourPaymentById(@PathVariable Long paymentId) {
        return labourPaymentService.getLabourPaymentById(paymentId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public List<LabourPayment> getPaymentsByEmployeeId(@PathVariable String employeeId) {
        return labourPaymentService.getPaymentsByEmployeeId(employeeId);
    }

    @GetMapping("/date-range")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public List<LabourPayment> getPaymentsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return labourPaymentService.getPaymentsByDateRange(startDate, endDate);
    }

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<LabourPayment> createLabourPayment(@RequestBody LabourPaymentRequest request) {
        try {
            LabourPayment payment = labourPaymentService.createLabourPayment(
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
    public ResponseEntity<LabourPayment> updateLabourPayment(
            @PathVariable Long paymentId,
            @RequestBody LabourPaymentRequest request) {
        try {
            LabourPayment payment = labourPaymentService.updateLabourPayment(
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
    public ResponseEntity<Void> deleteLabourPayment(@PathVariable Long paymentId) {
        try {
            labourPaymentService.deleteLabourPayment(paymentId);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
