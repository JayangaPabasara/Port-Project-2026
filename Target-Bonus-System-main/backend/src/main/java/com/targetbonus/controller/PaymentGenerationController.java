package com.targetbonus.controller;

import java.time.YearMonth;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.targetbonus.payload.request.MonthlyBonusRequest;
import com.targetbonus.payload.request.PaymentGenerationRequest;
import com.targetbonus.payload.response.MessageResponse;
import com.targetbonus.payload.response.MonthlyBonusResponse;
import com.targetbonus.payload.response.PaymentGenerationResponse;
import com.targetbonus.service.PaymentGenerationService;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/payments")
public class PaymentGenerationController {

    @Autowired
    private PaymentGenerationService paymentGenerationService;

    /**
     * Clerk (and SuperAdmin) enter vessel number + employee ID to auto-generate payment.
     */
    @PostMapping("/generate")
    // Allow clerks and admins (and super-admin) to generate payments
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CLERK', 'ADMIN')")
    public ResponseEntity<?> generatePayment(@RequestBody PaymentGenerationRequest request) {
        if (request.getVesselNumber() == null || request.getEmployeeId() == null) {
            return ResponseEntity.badRequest().body(new MessageResponse("Vessel number and employee ID are required."));
        }
        try {
            PaymentGenerationResponse response = paymentGenerationService.generatePayment(
                    request.getVesselNumber(),
                    request.getEmployeeId(),
                    request.getPaymentDate()
            );
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse(ex.getMessage()));
        }
    }

    @PostMapping("/monthly-bonuses")
    // Allow clerks and admins (and super-admin) to request monthly bonuses
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CLERK', 'ADMIN')")
    public ResponseEntity<?> generateMonthlyBonuses(@RequestBody MonthlyBonusRequest request) {
        if (request.getVesselNumber() == null || request.getYearMonth() == null) {
            return ResponseEntity.badRequest().body(new MessageResponse("Vessel number and year-month are required."));
        }
        try {
            List<MonthlyBonusResponse> bonuses = paymentGenerationService.generateMonthlyBonuses(
                    request.getVesselNumber(),
                    YearMonth.parse(request.getYearMonth())
            );
            return ResponseEntity.ok(bonuses);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse(ex.getMessage()));
        }
    }
}
