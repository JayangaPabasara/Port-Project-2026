package com.targetbonus.payload.response;

import java.math.BigDecimal;

public class BonusCalculationResponse {
    
    private String cargoCode;
    private BigDecimal tonnage;
    private BigDecimal calculatedBonus;
    private String message;

    public BonusCalculationResponse() {}

    public BonusCalculationResponse(String cargoCode, BigDecimal tonnage, BigDecimal calculatedBonus) {
        this.cargoCode = cargoCode;
        this.tonnage = tonnage;
        this.calculatedBonus = calculatedBonus;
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

    public BigDecimal getCalculatedBonus() {
        return calculatedBonus;
    }

    public void setCalculatedBonus(BigDecimal calculatedBonus) {
        this.calculatedBonus = calculatedBonus;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}

