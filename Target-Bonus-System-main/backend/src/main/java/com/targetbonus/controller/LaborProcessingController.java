package com.targetbonus.controller;

import com.targetbonus.payload.request.LaborProcessingRequest;
import com.targetbonus.payload.request.MonthlyProcessingRequest;
import com.targetbonus.payload.response.LaborProcessingResponse;
import com.targetbonus.payload.response.MessageResponse;
import com.targetbonus.service.LaborIncentiveService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * REST Controller for Labor Processing and Bonus Calculation
 * Handles the SLPA Target Bonus System calculations
 */
@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/processing")
public class LaborProcessingController {

    @Autowired
    private LaborIncentiveService laborIncentiveService;

    /**
     * Process labor records and calculate bonus
     * Endpoint: POST /api/processing/process-labor
     * 
     * Accepts a list of labor records with:
     * - targetPer8HrsS1, bonusPerTonS1
     * - targetPer8HrsS2, bonusPerTonS2
     * - totalTonnage, excessWorkedMins
     * 
     * Returns calculated slab1Bonus, slab2Bonus, totalBonus for each record
     * 
     * @param requests List of labor processing requests
     * @return List of calculated bonus responses
     */
    @PostMapping("/process-labor")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'CLERK')")
    public ResponseEntity<?> processLaborBonuses(@Valid @RequestBody List<LaborProcessingRequest> requests) {
        try {
            // Validate each request
            for (LaborProcessingRequest request : requests) {
                laborIncentiveService.validateRequest(request);
            }

            // Calculate bonuses for all records
            List<LaborProcessingResponse> responses = laborIncentiveService.calculateAndPersistBatch(requests, false);

            return ResponseEntity.ok(responses);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Validation error: " + ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.internalServerError()
                    .body(new MessageResponse("Error processing labor bonuses: " + ex.getMessage()));
        }
    }

    /**
     * Process single labor record
     * Endpoint: POST /api/processing/calculate-single
     * 
     * @param request Single labor processing request
     * @return Calculated bonus response
     */
    @PostMapping("/calculate-single")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'CLERK')")
    public ResponseEntity<?> calculateSingleBonus(@Valid @RequestBody LaborProcessingRequest request) {
        try {
            laborIncentiveService.validateRequest(request);
            LaborProcessingResponse response = laborIncentiveService.calculateIncentive(request);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Validation error: " + ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.internalServerError()
                    .body(new MessageResponse("Error calculating bonus: " + ex.getMessage()));
        }
    }

    /**
     * Fetch persisted labor processing results for a date window (monthly dashboard).
     */
    @PostMapping("/monthly")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'CLERK')")
    public ResponseEntity<?> getMonthlyProcessing(@Valid @RequestBody MonthlyProcessingRequest request) {
        try {
            LocalDate start = LocalDate.parse(request.getStartDate());
            LocalDate end = LocalDate.parse(request.getEndDate());
            List<LaborProcessingResponse> responses = laborIncentiveService.findByDateRange(start, end);
            return ResponseEntity.ok(responses);
        } catch (DateTimeParseException ex) {
            return ResponseEntity.badRequest().body(new MessageResponse("Invalid date format. Use ISO yyyy-MM-dd."));
        } catch (Exception ex) {
            return ResponseEntity.internalServerError()
                    .body(new MessageResponse("Error fetching monthly processing: " + ex.getMessage()));
        }
    }

    /**
     * Mark records as finalized (eProcessed=true) once the clerk confirms.
     */
    @PostMapping("/monthly/confirm")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'CLERK')")
    public ResponseEntity<?> confirmMonthlyProcessing(@Valid @RequestBody MonthlyProcessingRequest request) {
        try {
            LocalDate start = LocalDate.parse(request.getStartDate());
            LocalDate end = LocalDate.parse(request.getEndDate());
            int updated = laborIncentiveService.markProcessed(start, end, true);
            return ResponseEntity.ok(new MessageResponse("Processing successfully completed for " + updated + " records."));
        } catch (DateTimeParseException ex) {
            return ResponseEntity.badRequest().body(new MessageResponse("Invalid date format. Use ISO yyyy-MM-dd."));
        } catch (Exception ex) {
            return ResponseEntity.internalServerError()
                    .body(new MessageResponse("Error confirming monthly processing: " + ex.getMessage()));
        }
    }

    /**
     * Finalize processing with manual identifiers and persist to manpower_payment table.
     */
    @PostMapping("/complete")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'CLERK')")
    public ResponseEntity<?> completeProcessing(@RequestBody List<LaborProcessingResponse> records) {
        if (records == null || records.isEmpty()) {
            return ResponseEntity.badRequest().body(new MessageResponse("No records supplied for completion."));
        }
        // Validate: every record must have an employee id (manual or regular)
        boolean missingId = records.stream().anyMatch(r ->
                (r.getEmployeeId() == null || r.getEmployeeId().isBlank()) &&
                (r.getManualEmpId() == null || r.getManualEmpId().isBlank()));
        if (missingId) {
            return ResponseEntity.badRequest().body(new MessageResponse("Employee ID is required for all rows."));
        }

        int saved = laborIncentiveService.finalizeProcessing(records);
        return ResponseEntity.ok(new MessageResponse("Completed processing for " + saved + " rows."));
    }
}
