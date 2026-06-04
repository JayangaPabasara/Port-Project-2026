package com.targetbonus.payload.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class BonusCalculationRequest {

    @NotBlank(message = "Cargo code is required")
    private String cargoCode;

    @NotNull(message = "Tonnage is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Tonnage must be greater than 0")
    private BigDecimal tonnage;

    @NotNull(message = "Target per 8 hours is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Target must be greater than 0")
    private BigDecimal targetPer8Hrs;

    private Integer excessMinutes = 0;

    // Constructors
    public BonusCalculationRequest() {
    }

    public BonusCalculationRequest(String cargoCode, BigDecimal tonnage, BigDecimal targetPer8Hrs,
            Integer excessMinutes) {
        this.cargoCode = cargoCode;
        this.tonnage = tonnage;
        this.targetPer8Hrs = targetPer8Hrs;
        this.excessMinutes = excessMinutes;
    }

    // Getters and Setters
    public String getCargoCode() {
        return cargoCode;
    }

    public void setCargoCode(String cargoCode) {
        this.cargoCode = cargoCode;
    }

    public BigDecimal getTonnage() {
        return tonnage;
    }

    public void setTonnage(BigDecimal tonnage) {
        this.tonnage = tonnage;
    }

    public BigDecimal getTargetPer8Hrs() {
        return targetPer8Hrs;
    }

    public void setTargetPer8Hrs(BigDecimal targetPer8Hrs) {
        this.targetPer8Hrs = targetPer8Hrs;
    }

    public Integer getExcessMinutes() {
        return excessMinutes;
    }

    public void setExcessMinutes(Integer excessMinutes) {
        this.excessMinutes = excessMinutes;
    }
}
