package com.targetbonus.service;

import com.targetbonus.model.BonusPayment;
import com.targetbonus.model.Labour;
import com.targetbonus.repository.BonusPaymentRepository;
import com.targetbonus.repository.LabourRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
public class MassBonusService {
    private static final Logger logger = LoggerFactory.getLogger(MassBonusService.class);

    @Autowired
    private LabourRepository labourRepository;

    @Autowired
    private BonusPaymentRepository bonusPaymentRepository;

    /**
     * Processes mass bonus generation for a specific vessel and month.
     * Calculates bonuses using: (Actual Cargo / Target Cargo) * Base Rate * Hours Worked
     *
     * @param vesselId the vessel ID for bonus generation
     * @param targetMonth the target month in YYYY-MM format
     * @return true if processing was successful, false if already processed or error occurred
     */
    @Transactional
    public boolean processMassBonus(Long vesselId, String targetMonth) {
        try {
            logger.info("Starting mass bonus generation for vesselId: {} and targetMonth: {}", vesselId, targetMonth);

            // Check for existing bonus payments to prevent duplicates
            if (bonusPaymentRepository.existsByVesselIdAndTargetMonth(vesselId, targetMonth)) {
                logger.warn("Bonus already processed for vesselId: {} and targetMonth: {}", vesselId, targetMonth);
                return false;
            }

            // Retrieve all Labour records eligible for bonus calculation
            List<Labour> labours = labourRepository.findBonusEligibleRecords(vesselId, targetMonth);

            if (labours.isEmpty()) {
                logger.warn("No eligible labour records found for vesselId: {} and targetMonth: {}", vesselId, targetMonth);
                return false;
            }

            logger.info("Found {} eligible labour records for bonus calculation", labours.size());

            // Perform calculation and save BonusPayment records
            List<BonusPayment> bonusPayments = new ArrayList<>();
            for (Labour labour : labours) {
                try {
                    BigDecimal bonusAmount = calculateBonus(labour);
                    BonusPayment payment = new BonusPayment();
                    payment.setEmployeeId(labour.getEmployeeId());
                    payment.setVesselId(vesselId);
                    payment.setTargetMonth(targetMonth);
                    payment.setBonusAmount(bonusAmount);
                    bonusPayments.add(payment);

                    logger.debug("Calculated bonus for employeeId: {} amount: {}", labour.getEmployeeId(), bonusAmount);
                } catch (Exception e) {
                    logger.error("Error calculating bonus for employeeId: {}", labour.getEmployeeId(), e);
                    // Continue processing other records on error
                }
            }

            // Save all bonus payments
            bonusPaymentRepository.saveAll(bonusPayments);
            logger.info("Successfully generated {} bonus payments for vesselId: {} and targetMonth: {}",
                    bonusPayments.size(), vesselId, targetMonth);

            return true;
        } catch (Exception e) {
            logger.error("Error during mass bonus generation for vesselId: {} and targetMonth: {}", vesselId, targetMonth, e);
            return false;
        }
    }

    /**
     * Calculates individual employee bonus
     * Formula: (Actual Cargo Handled / Target Cargo) * Base Rate * Hours Worked
     *
     * @param labour the labour record with cargo and hours information
     * @return calculated bonus amount
     */
    private BigDecimal calculateBonus(Labour labour) {
        // Validate that required fields are not null
        if (labour.getActualCargoHandled() == null || labour.getTargetCargo() == null ||
            labour.getBaseRate() == null || labour.getHoursWorked() == null) {
            logger.warn("Missing required fields for employeeId: {}", labour.getEmployeeId());
            return BigDecimal.ZERO;
        }

        // Prevent division by zero
        if (labour.getTargetCargo().compareTo(BigDecimal.ZERO) <= 0) {
            logger.warn("Invalid target cargo for employeeId: {}", labour.getEmployeeId());
            return BigDecimal.ZERO;
        }

        // Performance Ratio = Actual / Target
        BigDecimal performanceRatio = labour.getActualCargoHandled()
                .divide(labour.getTargetCargo(), 4, RoundingMode.HALF_UP);

        // Bonus = Performance Ratio * Base Rate * Hours Worked
        BigDecimal bonus = performanceRatio
                .multiply(labour.getBaseRate())
                .multiply(labour.getHoursWorked())
                .setScale(2, RoundingMode.HALF_UP);

        return bonus;
    }

    /**
     * Retrieves bonus payment records for a specific vessel and month
     *
     * @param vesselId the vessel ID
     * @param targetMonth the target month in YYYY-MM format
     * @return list of bonus payments
     */
    public List<BonusPayment> getBonusPayments(Long vesselId, String targetMonth) {
        return bonusPaymentRepository.findByVesselIdAndTargetMonth(vesselId, targetMonth);
    }
}
