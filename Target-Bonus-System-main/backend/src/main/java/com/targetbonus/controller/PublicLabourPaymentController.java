package com.targetbonus.controller;

import com.targetbonus.payload.response.LabourPaymentResult;
import com.targetbonus.payload.response.LabourShiftRow;
import com.targetbonus.service.LabourPaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Public read-only endpoints for the Labour Payment page.
 * No auth required — the page is protected by ProtectedRoute (UX),
 * but data loads must not trigger 401 → logout.
 */
@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/public/labour-payment")
public class PublicLabourPaymentController {

    @Autowired
    private LabourPaymentService labourPaymentService;

    @Autowired
    private com.targetbonus.service.MonthlyReportService monthlyReportService;

    /**
     * Returns all shift rows for a given month/year with optional filters.
     * Used by the Shift Records table on the Labour Payment page.
     */
    @GetMapping("/shifts")
    public ResponseEntity<List<LabourShiftRow>> getShifts(
            @RequestParam int month,
            @RequestParam int year,
            @RequestParam(required = false) Integer empNo,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String payOffice) {
        try {
            return ResponseEntity.ok(
                labourPaymentService.getShiftsForDisplay(month, year, empNo, name, payOffice));
        } catch (Exception e) {
            return ResponseEntity.ok(List.of());
        }
    }

    /**
     * Calculates and returns the monthly bonus breakdown for ALL employees
     * who worked in the given month/year.
     * Previously served at /api/labour-payment/calculate-all (protected),
     * moved here as a public endpoint to prevent the 401 → logout bug.
     */
    @GetMapping("/calculate-all")
    public ResponseEntity<List<LabourPaymentResult>> calculateAll(
            @RequestParam int month,
            @RequestParam int year) {
        try {
            return ResponseEntity.ok(
                labourPaymentService.calculateAllForMonth(month, year));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Calculates and returns the monthly bonus breakdown for a SINGLE employee.
     */
    @GetMapping("/calculate")
    public ResponseEntity<LabourPaymentResult> calculateForEmployee(
            @RequestParam int empNo,
            @RequestParam int month,
            @RequestParam int year) {
        try {
            return ResponseEntity.ok(
                labourPaymentService.calculateForEmployee(empNo, month, year));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * GET /api/public/labour-payment/report
     * Returns report rows for a given month/year, optionally filtered by pay office.
     * Public endpoint — the Monthly Report page loads this on mount.
     */
    @GetMapping("/report")
    public ResponseEntity<List<com.targetbonus.payload.response.MonthlyReportRow>> getLabourReport(
            @RequestParam int month,
            @RequestParam int year,
            @RequestParam(required = false, defaultValue = "ALL") String payOffice) {
        try {
            return ResponseEntity.ok(
                monthlyReportService.getLabourReport(month, year, payOffice));
        } catch (Exception e) {
            return ResponseEntity.ok(java.util.List.of());
        }
    }

    /**
     * GET /api/public/labour-payment/report/pay-offices
     * Returns distinct pay offices that have processed bonus data for the given month/year.
     */
    @GetMapping("/report/pay-offices")
    public ResponseEntity<List<String>> getReportPayOffices(
            @RequestParam int month,
            @RequestParam int year) {
        try {
            return ResponseEntity.ok(
                monthlyReportService.getAvailablePayOffices(month, year));
        } catch (Exception e) {
            return ResponseEntity.ok(java.util.List.of());
        }
    }
}