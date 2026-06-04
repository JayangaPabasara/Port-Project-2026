package com.targetbonus.service;

import com.targetbonus.model.Labour;
import com.targetbonus.model.ManpowerDetail;
import com.targetbonus.model.ManpowerPayment;
import com.targetbonus.model.LaborProcessingRecord;
import com.targetbonus.payload.request.LaborProcessingRequest;
import com.targetbonus.payload.response.LaborProcessingResponse;
import com.targetbonus.repository.LabourRepository;
import com.targetbonus.repository.ManpowerDetailRepository;
import com.targetbonus.repository.LaborProcessingRecordRepository;
import com.targetbonus.repository.ManpowerPaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for calculating labor incentive bonuses based on tiered slab system
 * Implements the SLPA Target Bonus System calculation logic
 */
@Service
@Transactional
public class LaborIncentiveService {

    @Autowired
    private LabourRepository labourRepository;

    @Autowired
    private ManpowerDetailRepository manpowerDetailRepository;

    @Autowired
    private LaborProcessingRecordRepository laborProcessingRecordRepository;

    @Autowired
    private ManpowerPaymentRepository manpowerPaymentRepository;

    // Constants for calculation precision
    private static final int SCALE = 2; // Currency scale (2 decimal places)
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;
    private static final BigDecimal EIGHT = new BigDecimal("8");
    private static final BigDecimal SIXTY = new BigDecimal("60");
    private static final BigDecimal ZERO = BigDecimal.ZERO;

    /**
     * Calculate incentive bonus for a single labor record
     * 
     * Algorithm:
     * 1. Convert 8-hour shift targets to "Target Per Minute": (Target / 8) / 60
     * 2. Calculate required minimum tonnage for each slab: TargetPerMin × ExcessWorkedMins
     * 3. Apply tiered logic:
     *    - Below Slab 1: Bonus = 0
     *    - Within Slab 1: Bonus = (ActualTonnage - RequiredMinS1) × BonusPerTonS1
     *    - Into Slab 2: 
     *        Bonus Slab 1 = (RequiredMinS2 - RequiredMinS1) × BonusPerTonS1
     *        Bonus Slab 2 = (ActualTonnage - RequiredMinS2) × BonusPerTonS2
     * 
     * @param request Labor processing request with targets, tonnage, and worked minutes
     * @return Calculated bonus response with slab breakdowns
     */
    public LaborProcessingResponse calculateIncentive(LaborProcessingRequest request) {
        // Step 1: Convert 8-hour targets to Target Per Minute
        // Formula: (Target / 8) / 60
        BigDecimal targetPerMinS1 = request.getTargetPer8HrsS1()
                .divide(EIGHT, 10, ROUNDING_MODE)
                .divide(SIXTY, 10, ROUNDING_MODE);
        
        BigDecimal targetPerMinS2 = request.getTargetPer8HrsS2()
                .divide(EIGHT, 10, ROUNDING_MODE)
                .divide(SIXTY, 10, ROUNDING_MODE);

        // Step 2: Calculate required minimum tonnage for each slab
        // Formula: TargetPerMin × ExcessWorkedMins
        BigDecimal requiredMinTonS1 = targetPerMinS1
                .multiply(request.getExcessWorkedMins())
                .setScale(3, ROUNDING_MODE);
        
        BigDecimal requiredMinTonS2 = targetPerMinS2
                .multiply(request.getExcessWorkedMins())
                .setScale(3, ROUNDING_MODE);

        BigDecimal actualTonnage = request.getTotalTonnage();
        BigDecimal slab1Bonus = ZERO;
        BigDecimal slab2Bonus = ZERO;
        String bonusTier;

        // Step 3: Apply tiered logic based on actual tonnage
        if (actualTonnage.compareTo(requiredMinTonS1) < 0) {
            // Below Slab 1: No bonus
            bonusTier = "NONE";
        } else if (actualTonnage.compareTo(requiredMinTonS2) < 0) {
            // Within Slab 1: Bonus = (ActualTonnage - RequiredMinS1) × BonusPerTonS1
            slab1Bonus = actualTonnage
                    .subtract(requiredMinTonS1)
                    .multiply(request.getBonusPerTonS1())
                    .setScale(SCALE, ROUNDING_MODE);
            bonusTier = "SLAB1_ONLY";
        } else {
            // Into Slab 2:
            // Slab 1 Bonus = (RequiredMinS2 - RequiredMinS1) × BonusPerTonS1
            slab1Bonus = requiredMinTonS2
                    .subtract(requiredMinTonS1)
                    .multiply(request.getBonusPerTonS1())
                    .setScale(SCALE, ROUNDING_MODE);
            
            // Slab 2 Bonus = (ActualTonnage - RequiredMinS2) × BonusPerTonS2
            slab2Bonus = actualTonnage
                    .subtract(requiredMinTonS2)
                    .multiply(request.getBonusPerTonS2())
                    .setScale(SCALE, ROUNDING_MODE);
            
            bonusTier = "SLAB2";
        }

        // Ensure no negative bonuses (safety check)
        if (slab1Bonus.compareTo(ZERO) < 0) {
            slab1Bonus = ZERO;
        }
        if (slab2Bonus.compareTo(ZERO) < 0) {
            slab2Bonus = ZERO;
        }

        BigDecimal totalBonus = slab1Bonus.add(slab2Bonus).setScale(SCALE, ROUNDING_MODE);

        // Resolve employee identity: manual entry has priority when provided
        String employeeId = request.getEmployeeId();
        String employeeName = request.getManualEmpName();

        if (employeeId != null && !employeeId.isBlank()) {
            Labour labour = labourRepository.findById(employeeId).orElse(null);
            if (labour != null) {
                employeeName = labour.getEmployeeName();
            }
        }

        // Fallback when manual name still empty
        if (employeeName == null || employeeName.isBlank()) {
            employeeName = "Unknown";
        }

        // Build response
        LaborProcessingResponse response = new LaborProcessingResponse();
        response.setEmployeeId(employeeId != null ? employeeId : request.getManualEmpId());
        response.setEmployeeName(employeeName);
        response.setManualEmpId(request.getManualEmpId());
        response.setManualEmpName(request.getManualEmpName());
        response.setVesselNumber(request.getVesselNumber());
        response.setHatchNumber(request.getHatchNumber());
        response.setDateWorked(request.getDateWorked() != null ? request.getDateWorked().toString() : null);
        response.setTotalTonnage(actualTonnage);
        response.setExcessWorkedMins(request.getExcessWorkedMins());
        response.setRequiredMinTonS1(requiredMinTonS1);
        response.setRequiredMinTonS2(requiredMinTonS2);
        response.setSlab1Bonus(slab1Bonus);
        response.setSlab2Bonus(slab2Bonus);
        response.setTotalBonus(totalBonus);
        response.setBonusTier(bonusTier);
        response.setProcessed(Boolean.FALSE);

        // Persist manual manpower detail when supplied
        if (request.getManualEmpId() != null && !request.getManualEmpId().isBlank()) {
            ManpowerDetail detail = new ManpowerDetail(
                    request.getManualEmpId(),
                    request.getManualEmpName() != null ? request.getManualEmpName() : employeeName,
                    slab1Bonus,
                    slab2Bonus,
                    totalBonus
            );
            manpowerDetailRepository.save(detail);
        }

        return response;
    }

    /**
     * Calculate incentive bonuses for multiple labor records
     * 
     * @param requests List of labor processing requests
     * @return List of calculated bonus responses
     */
    public List<LaborProcessingResponse> calculateIncentiveBatch(List<LaborProcessingRequest> requests) {
        return requests.stream()
                .map(this::calculateIncentive)
                .collect(Collectors.toList());
    }

    /**
     * Calculate incentives, persist them, and expose record ids / processed flags.
     */
    public List<LaborProcessingResponse> calculateAndPersistBatch(List<LaborProcessingRequest> requests, boolean processed) {
        return requests.stream().map(request -> {
            LaborProcessingResponse response = calculateIncentive(request);
            LaborProcessingRecord record = toRecord(request, response, processed);
            LaborProcessingRecord saved = laborProcessingRecordRepository.save(record);
            response.setRecordId(saved.getId());
            response.setProcessed(saved.isProcessed());
            return response;
        }).collect(Collectors.toList());
    }

    /**
     * Finalize processing: persist manual identifiers into manpower_payment and
     * mark processing records as processed.
     */
    public int finalizeProcessing(List<LaborProcessingResponse> responses) {
        List<ManpowerPayment> payments = responses.stream().map(resp -> {
            ManpowerPayment payment = new ManpowerPayment();
            String id = (resp.getManualEmpId() != null && !resp.getManualEmpId().isBlank())
                    ? resp.getManualEmpId()
                    : (resp.getEmployeeId() != null && !resp.getEmployeeId().isBlank() ? resp.getEmployeeId() : "UNKNOWN");
            String name = (resp.getManualEmpName() != null && !resp.getManualEmpName().isBlank())
                    ? resp.getManualEmpName()
                    : (resp.getEmployeeName() != null && !resp.getEmployeeName().isBlank() ? resp.getEmployeeName() : "Unknown");

            payment.setEmployeeId(id);
            payment.setEmployeeName(name);
            payment.setVesselNumber(resp.getVesselNumber());
            payment.setHatchNumber(resp.getHatchNumber());
            if (resp.getDateWorked() != null && !resp.getDateWorked().isBlank()) {
                try {
                    payment.setDateWorked(LocalDate.parse(resp.getDateWorked()));
                } catch (Exception ignored) {
                    payment.setDateWorked(null);
                }
            }
            payment.setSlab1Bonus(defaultZero(resp.getSlab1Bonus()));
            payment.setSlab2Bonus(defaultZero(resp.getSlab2Bonus()));
            payment.setTotalBonus(defaultZero(resp.getTotalBonus()));
            payment.setProcessed(true);
            return payment;
        }).collect(Collectors.toList());

        // Save payments
        manpowerPaymentRepository.saveAll(payments);

        // Mark records processed when record ids provided
        responses.stream()
                .map(LaborProcessingResponse::getRecordId)
                .filter(id -> id != null && id > 0)
                .forEach(id -> laborProcessingRecordRepository.findById(id).ifPresent(r -> {
                    r.setProcessed(true);
                    laborProcessingRecordRepository.save(r);
                }));

        return payments.size();
    }

    /**
     * Fetch persisted processing results for a date window.
     */
    public List<LaborProcessingResponse> findByDateRange(LocalDate startDate, LocalDate endDate) {
        return laborProcessingRecordRepository.findByDateWorkedBetween(startDate, endDate)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Mark processed flag true/false for records in the requested date window.
     */
    public int markProcessed(LocalDate startDate, LocalDate endDate, boolean processed) {
        return laborProcessingRecordRepository.updateProcessedBetween(startDate, endDate, processed);
    }

    private LaborProcessingRecord toRecord(LaborProcessingRequest request, LaborProcessingResponse response, boolean processed) {
        LaborProcessingRecord record = new LaborProcessingRecord();
        record.setEmployeeId(response.getEmployeeId());
        record.setEmployeeName(response.getEmployeeName());
        record.setManualEmpId(response.getManualEmpId());
        record.setManualEmpName(response.getManualEmpName());
        record.setVesselNumber(response.getVesselNumber());
        record.setHatchNumber(response.getHatchNumber());
        record.setDateWorked(request.getDateWorked());
        record.setTargetPer8HrsS1(request.getTargetPer8HrsS1());
        record.setBonusPerTonS1(request.getBonusPerTonS1());
        record.setTargetPer8HrsS2(request.getTargetPer8HrsS2());
        record.setBonusPerTonS2(request.getBonusPerTonS2());
        record.setTotalTonnage(response.getTotalTonnage());
        record.setExcessWorkedMins(response.getExcessWorkedMins());
        record.setRequiredMinTonS1(response.getRequiredMinTonS1());
        record.setRequiredMinTonS2(response.getRequiredMinTonS2());
        record.setSlab1Bonus(response.getSlab1Bonus());
        record.setSlab2Bonus(response.getSlab2Bonus());
        record.setTotalBonus(response.getTotalBonus());
        record.setBonusTier(response.getBonusTier());
        record.setProcessed(processed);
        return record;
    }

    private LaborProcessingResponse toResponse(LaborProcessingRecord record) {
        LaborProcessingResponse response = new LaborProcessingResponse();
        response.setRecordId(record.getId());
        response.setEmployeeId(record.getEmployeeId());
        response.setEmployeeName(record.getEmployeeName());
        response.setManualEmpId(record.getManualEmpId());
        response.setManualEmpName(record.getManualEmpName());
        response.setVesselNumber(record.getVesselNumber());
        response.setHatchNumber(record.getHatchNumber());
        response.setDateWorked(record.getDateWorked() != null ? record.getDateWorked().toString() : null);
        response.setTotalTonnage(record.getTotalTonnage());
        response.setExcessWorkedMins(record.getExcessWorkedMins());
        response.setRequiredMinTonS1(record.getRequiredMinTonS1());
        response.setRequiredMinTonS2(record.getRequiredMinTonS2());
        response.setSlab1Bonus(record.getSlab1Bonus());
        response.setSlab2Bonus(record.getSlab2Bonus());
        response.setTotalBonus(record.getTotalBonus());
        response.setBonusTier(record.getBonusTier());
        response.setProcessed(record.isProcessed());
        return response;
    }

    /**
     * Validate that all required fields are present and valid
     * 
     * @param request Labor processing request
     * @throws IllegalArgumentException if validation fails
     */
    public void validateRequest(LaborProcessingRequest request) {
        boolean hasEmployeeId = request.getEmployeeId() != null && !request.getEmployeeId().isBlank();
        boolean hasManual = request.getManualEmpId() != null && !request.getManualEmpId().isBlank()
                && request.getManualEmpName() != null && !request.getManualEmpName().isBlank();

        if (!hasEmployeeId && !hasManual) {
            throw new IllegalArgumentException("Either employeeId or manualEmpId/manualEmpName must be provided");
        }

        if (request.getTargetPer8HrsS1() == null || request.getTargetPer8HrsS1().compareTo(ZERO) <= 0) {
            throw new IllegalArgumentException("Target per 8 hours for Slab 1 must be positive");
        }
        if (request.getTargetPer8HrsS2() == null || request.getTargetPer8HrsS2().compareTo(ZERO) <= 0) {
            throw new IllegalArgumentException("Target per 8 hours for Slab 2 must be positive");
        }
        if (request.getBonusPerTonS1() == null || request.getBonusPerTonS1().compareTo(ZERO) <= 0) {
            throw new IllegalArgumentException("Bonus per ton for Slab 1 must be positive");
        }
        if (request.getBonusPerTonS2() == null || request.getBonusPerTonS2().compareTo(ZERO) <= 0) {
            throw new IllegalArgumentException("Bonus per ton for Slab 2 must be positive");
        }
        if (request.getTotalTonnage() == null || request.getTotalTonnage().compareTo(ZERO) < 0) {
            throw new IllegalArgumentException("Total tonnage cannot be negative");
        }
        if (request.getExcessWorkedMins() == null || request.getExcessWorkedMins().compareTo(ZERO) < 0) {
            throw new IllegalArgumentException("Excess worked minutes cannot be negative");
        }
        if (request.getTargetPer8HrsS2().compareTo(request.getTargetPer8HrsS1()) <= 0) {
            throw new IllegalArgumentException("Slab 2 target must be greater than Slab 1 target");
        }
    }

    private BigDecimal defaultZero(BigDecimal value) {
        return value != null ? value : ZERO;
    }
}
