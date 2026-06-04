package com.targetbonus.service;

import com.targetbonus.model.Labour;
import com.targetbonus.model.LabourPayment;
import com.targetbonus.model.NonLabour;
import com.targetbonus.model.NonLabourPayment;
import com.targetbonus.model.Vessel;
import com.targetbonus.payload.response.MonthlyBonusResponse;
import com.targetbonus.payload.response.PaymentGenerationResponse;
import com.targetbonus.repository.LabourPaymentRepository;
import com.targetbonus.repository.LabourRepository;
import com.targetbonus.repository.NonLabourPaymentRepository;
import com.targetbonus.repository.NonLabourRepository;
import com.targetbonus.repository.VesselRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Generates payment records for labour and non-labour employees.
 * Cargo-based legacy calculation has been removed in Phase 1 cleanup.
 * Payment amounts are sourced from ManpowerPayment records computed
 * by LaborIncentiveService (labour) and NonLabourPaymentService (non-labour).
 *
 * TODO Phase 3: wire generatePayment() to LaborIncentiveService output.
 */
@Service
public class PaymentGenerationService {

    @Autowired
    private VesselRepository vesselRepository;

    @Autowired
    private LabourRepository labourRepository;

    @Autowired
    private NonLabourRepository nonLabourRepository;

    @Autowired
    private LabourPaymentRepository labourPaymentRepository;

    @Autowired
    private NonLabourPaymentRepository nonLabourPaymentRepository;

    public PaymentGenerationResponse generatePayment(String vesselNumber,
                                                     String employeeId,
                                                     LocalDate paymentDate) {
        Vessel vessel = vesselRepository.findByVesselNumber(vesselNumber)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Vessel not found: " + vesselNumber));

        LocalDate effectiveDate = paymentDate != null ? paymentDate : LocalDate.now();

        Labour labour = labourRepository.findById(employeeId).orElse(null);
        if (labour != null) {
            LabourPayment payment = new LabourPayment(labour, null, BigDecimal.ZERO, effectiveDate);
            LabourPayment saved = labourPaymentRepository.save(payment);
            return new PaymentGenerationResponse(
                    "LABOUR", saved.getPaymentId(), employeeId,
                    vesselNumber, null, BigDecimal.ZERO, effectiveDate);
        }

        NonLabour nonLabour = nonLabourRepository.findByEmployeeId(employeeId).orElse(null);
        if (nonLabour != null) {
            NonLabourPayment payment = new NonLabourPayment(nonLabour, 1, BigDecimal.ZERO, effectiveDate);
            NonLabourPayment saved = nonLabourPaymentRepository.save(payment);
            return new PaymentGenerationResponse(
                    "NON_LABOUR", saved.getPaymentId(), employeeId,
                    vesselNumber, null, BigDecimal.ZERO, effectiveDate);
        }

        throw new IllegalArgumentException(
                "Employee not found as labour or non-labour: " + employeeId);
    }

    /**
     * Generates monthly bonus records for all labour and non-labour employees
     * for a specific vessel and month.
     *
     * @param vesselNumber the vessel number
     * @param yearMonth    the month for which to generate bonuses
     * @return list of monthly bonus responses
     */
    public List<MonthlyBonusResponse> generateMonthlyBonuses(String vesselNumber, YearMonth yearMonth) {
        // Verify vessel exists
        Vessel vessel = vesselRepository.findByVesselNumber(vesselNumber)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Vessel not found: " + vesselNumber));

        List<MonthlyBonusResponse> responses = new java.util.ArrayList<>();

        // Process Labour payments for the month
        List<LabourPayment> labourPayments = labourPaymentRepository.findAll().stream()
                .filter(p -> p.getPaymentDate() != null &&
                        YearMonth.from(p.getPaymentDate()).equals(yearMonth))
                .collect(Collectors.toList());

        for (LabourPayment payment : labourPayments) {
            Labour labour = payment.getLabour();
            if (labour != null) {
                responses.add(new MonthlyBonusResponse(
                        labour.getId(),
                        labour.getEmployeeName() != null ? labour.getEmployeeName() : labour.getId(),
                        "LABOUR",
                        payment.getAmount() != null ? payment.getAmount() : BigDecimal.ZERO
                ));
            }
        }

        // Process NonLabour payments for the month
        List<NonLabourPayment> nonLabourPayments = nonLabourPaymentRepository.findAll().stream()
                .filter(p -> p.getPaymentDate() != null &&
                        YearMonth.from(p.getPaymentDate()).equals(yearMonth))
                .collect(Collectors.toList());

        for (NonLabourPayment payment : nonLabourPayments) {
            NonLabour nonLabour = payment.getNonLabour();
            if (nonLabour != null) {
                responses.add(new MonthlyBonusResponse(
                        nonLabour.getEmployeeId(),
                        nonLabour.getEmployeeName() != null ? nonLabour.getEmployeeName() : nonLabour.getEmployeeId(),
                        "NON_LABOUR",
                        payment.getAmount() != null ? payment.getAmount() : BigDecimal.ZERO
                ));
            }
        }

        return responses;
    }
}
