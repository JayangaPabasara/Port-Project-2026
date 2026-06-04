package com.targetbonus.service;

import com.targetbonus.payload.request.BonusRequestDTO;
import com.targetbonus.payload.response.BonusResponseDTO;
import com.targetbonus.model.CargoType;
import com.targetbonus.model.SlabConfiguration;
import com.targetbonus.repository.CargoTypeRepository;
import com.targetbonus.repository.SlabConfigurationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class BonusCalculationService {

    @Autowired
    private SlabConfigurationRepository slabConfigurationRepository;

    @Autowired
    private CargoTypeRepository cargoTypeRepository;

    public BonusResponseDTO calculateBonus(BonusRequestDTO request) {
        // 1. Calculate Target Per Minute
        // Formula: (targetPer8Hrs / 8) / 60 -> targetPer8Hrs / 480
        BigDecimal targetPer8Hrs = request.getTargetPer8Hrs();
        if (targetPer8Hrs == null || targetPer8Hrs.compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalArgumentException("Target per 8 hours must be provided and greater than zero.");
        }

        BigDecimal targetPerMin = targetPer8Hrs.divide(new BigDecimal("480"), 10, RoundingMode.HALF_UP);

        // 2. Calculate Required Minimum Tonnage
        // Formula: targetPerMin * excessMinutes
        BigDecimal excessMinutes = new BigDecimal(request.getExcessMinutes() != null ? request.getExcessMinutes() : 0);
        BigDecimal requiredMinTon = targetPerMin.multiply(excessMinutes);

        // 3. Determine Bonus Tonnage
        // Formula: actualTonnage - requiredMinTon
        BigDecimal actualTonnage = request.getActualTonnage();
        if (actualTonnage == null) {
            actualTonnage = BigDecimal.ZERO;
        }
        BigDecimal bonusTonnage = actualTonnage.subtract(requiredMinTon);

        // Initialize result variables
        BigDecimal totalBonus = BigDecimal.ZERO;
        BigDecimal slab1Qty = BigDecimal.ZERO;
        BigDecimal slab2Qty = BigDecimal.ZERO;

        // 4. Calculate Financial Bonus (Slab Logic)
        if (bonusTonnage.compareTo(BigDecimal.ZERO) > 0) {
            // Fetch CargoType
            Long cargoId = request.getCargoId();
            if (cargoId == null) {
                // Return 0 bonus or throw error? For now, if no cargo, can't calculate rates.
                // Assuming cargo is required for rates.
                throw new IllegalArgumentException("Cargo ID is required to fetch bonus rates.");
            }

            CargoType cargoType = cargoTypeRepository.findById(cargoId)
                    .orElseThrow(() -> new IllegalArgumentException("Cargo Type not found with ID: " + cargoId));

            // Fetch Slab Configurations
            List<SlabConfiguration> slabs = slabConfigurationRepository
                    .findByCargoTypeAndIsActiveTrueOrderBySlabOrderAsc(cargoType);

            if (slabs.size() < 1) {
                throw new IllegalStateException(
                        "No active slab configurations found for cargo: " + cargoType.getCargoCode());
            }

            // Assign rates and targets
            // Assuming Slab 1 is index 0
            SlabConfiguration slab1 = slabs.get(0);
            BigDecimal rateS1 = slab1.getRatePerKg();

            // Slab 2 handling
            BigDecimal rateS2 = BigDecimal.ZERO;
            BigDecimal targetS2 = null;

            if (slabs.size() >= 2) {
                SlabConfiguration slab2 = slabs.get(1);
                rateS2 = slab2.getRatePerKg();
                // Requirement says: "Slab 2 Target (targetS2) should be fetched".
                // And "If bonusTonnage > (targetS2 - targetPer8Hrs)".
                // Usually the 'limitTons' of Slab 1 defines the threshold where Slab 2 starts.
                // Or 'limitTons' of Slab 2 defines the end of Slab 2?
                // Given the instructions: "If bonusTonnage > (targetS2 - targetPer8Hrs)"
                // This implies targetS2 is an absolute tonnage value.
                // We will use Slab 1's limitTons as the 'targetS2' boundary if it represents
                // the upper limit of Slab 1.
                // However, strictly speaking, Slab 1 Limit = Target S2.
                // Alternatively, maybe targetS2 is explicitly a field? No.
                // We will wrap around Slab 1's limit.
                targetS2 = slab1.getLimitTons();

                // If targetS2 is missing (null), we might fallback
                if (targetS2 == null) {
                    // Fallback check: maybe Slab 2 has the 'start'?
                    // But typically Slab 1 limit is the break point.
                    // If Slab 1 limit is null (unbounded), then Slab 2 never hits?
                    targetS2 = new BigDecimal("999999"); // Effectively infinite
                }
            } else {
                // Only 1 slab exists. Treat as single rate.
                targetS2 = new BigDecimal("999999");
            }

            // Calculate the tonnage range covered by Slab 1
            // Formula from requirements: Slab 1 covers up to (targetS2 - targetPer8Hrs) in
            // terms of BONUS tonnage?
            // Wait. Requirement: "If bonusTonnage > (targetS2 - targetPer8Hrs)"
            // This implies the 'Slab 1 Limit in Bonus Terms' is (targetS2 - targetPer8Hrs).
            // This makes sense if targetS2 is the absolute Daily Target for Slab 2 (e.g.
            // 1500 tons)
            // and targetPer8Hrs (e.g. 1000 tons) is the base.
            // So Bonus Tonnage starts after 1000.
            // Slab 2 starts after 1500.
            // So Slab 1 interval is 1500 - 1000 = 500.
            // If Bonus Tonnage > 500, we hit Slab 2.

            BigDecimal slab1BonusLimit = targetS2.subtract(targetPer8Hrs);
            // Ensure non-negative limit
            if (slab1BonusLimit.compareTo(BigDecimal.ZERO) < 0) {
                slab1BonusLimit = BigDecimal.ZERO;
            }

            if (bonusTonnage.compareTo(slab1BonusLimit) > 0 && slabs.size() >= 2) {
                // Case A: Slab 2 Hit
                // Fill Slab 1 completely
                slab1Qty = slab1BonusLimit;
                // Remainder goes to Slab 2
                slab2Qty = bonusTonnage.subtract(slab1BonusLimit);

                BigDecimal bonusFromSlab1 = slab1Qty.multiply(rateS1);
                BigDecimal bonusFromSlab2 = slab2Qty.multiply(rateS2);

                totalBonus = bonusFromSlab1.add(bonusFromSlab2);
            } else {
                // Case B: Only Slab 1 Hit (or only 1 slab exists)
                slab1Qty = bonusTonnage;
                slab2Qty = BigDecimal.ZERO;

                totalBonus = slab1Qty.multiply(rateS1);
            }
        } else {
            // No bonus if bonus tonnage is negative or zero
            bonusTonnage = BigDecimal.ZERO;
        }

        // Prepare Response
        BonusResponseDTO response = new BonusResponseDTO();
        response.setTotalBonus(totalBonus.setScale(2, RoundingMode.HALF_UP)); // Currency precision
        response.setBonusTonnage(bonusTonnage.setScale(3, RoundingMode.HALF_UP)); // Tonnage precision
        response.setSlab1Qty(slab1Qty.setScale(3, RoundingMode.HALF_UP));
        response.setSlab2Qty(slab2Qty.setScale(3, RoundingMode.HALF_UP));

        return response;
    }
}