package com.targetbonus.payload.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Request object for processing labor bonus calculations.
 * Supports optional manual employee identification when employeeId is not present.
 */
@Data
@NoArgsConstructor
public class LaborProcessingRequest {

    // Either employeeId or both manualEmpId/manualEmpName must be provided
    private String employeeId;
    private String manualEmpId;
    private String manualEmpName;

    @NotNull(message = "Target per 8 hours for Slab 1 is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Target per 8 hours S1 must be positive")
    private BigDecimal targetPer8HrsS1;

    @NotNull(message = "Bonus per ton for Slab 1 is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Bonus per ton S1 must be positive")
    private BigDecimal bonusPerTonS1;

    @NotNull(message = "Target per 8 hours for Slab 2 is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Target per 8 hours S2 must be positive")
    private BigDecimal targetPer8HrsS2;

    @NotNull(message = "Bonus per ton for Slab 2 is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Bonus per ton S2 must be positive")
    private BigDecimal bonusPerTonS2;

    @NotNull(message = "Total tonnage is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Total tonnage cannot be negative")
    private BigDecimal totalTonnage;

    @NotNull(message = "Excess worked minutes is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Excess worked minutes cannot be negative")
    private BigDecimal excessWorkedMins;

    private String vesselNumber;
    private String hatchNumber;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateWorked;

        // Explicit getters and setters to avoid issues when Lombok annotation processing is unavailable
        public String getEmployeeId() {
            return employeeId;
        }

        public void setEmployeeId(String employeeId) {
            this.employeeId = employeeId;
        }

        public String getManualEmpId() {
            return manualEmpId;
        }

        public void setManualEmpId(String manualEmpId) {
            this.manualEmpId = manualEmpId;
        }

        public String getManualEmpName() {
            return manualEmpName;
        }

        public void setManualEmpName(String manualEmpName) {
            this.manualEmpName = manualEmpName;
        }

        public BigDecimal getTargetPer8HrsS1() {
            return targetPer8HrsS1;
        }

        public void setTargetPer8HrsS1(BigDecimal targetPer8HrsS1) {
            this.targetPer8HrsS1 = targetPer8HrsS1;
        }

        public BigDecimal getBonusPerTonS1() {
            return bonusPerTonS1;
        }

        public void setBonusPerTonS1(BigDecimal bonusPerTonS1) {
            this.bonusPerTonS1 = bonusPerTonS1;
        }

        public BigDecimal getTargetPer8HrsS2() {
            return targetPer8HrsS2;
        }

        public void setTargetPer8HrsS2(BigDecimal targetPer8HrsS2) {
            this.targetPer8HrsS2 = targetPer8HrsS2;
        }

        public BigDecimal getBonusPerTonS2() {
            return bonusPerTonS2;
        }

        public void setBonusPerTonS2(BigDecimal bonusPerTonS2) {
            this.bonusPerTonS2 = bonusPerTonS2;
        }

        public BigDecimal getTotalTonnage() {
            return totalTonnage;
        }

        public void setTotalTonnage(BigDecimal totalTonnage) {
            this.totalTonnage = totalTonnage;
        }

        public BigDecimal getExcessWorkedMins() {
            return excessWorkedMins;
        }

        public void setExcessWorkedMins(BigDecimal excessWorkedMins) {
            this.excessWorkedMins = excessWorkedMins;
        }

        public String getVesselNumber() {
            return vesselNumber;
        }

        public void setVesselNumber(String vesselNumber) {
            this.vesselNumber = vesselNumber;
        }

        public String getHatchNumber() {
            return hatchNumber;
        }

        public void setHatchNumber(String hatchNumber) {
            this.hatchNumber = hatchNumber;
        }

        public LocalDate getDateWorked() {
            return dateWorked;
        }

        public void setDateWorked(LocalDate dateWorked) {
            this.dateWorked = dateWorked;
        }
}
