package com.targetbonus.payload.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public class TransactionRequest {

    @NotNull(message = "Transaction date is required")
    private LocalDate transactionDate;

    @NotBlank(message = "Cargo code is required")
    private String cargoCode;

    @NotNull(message = "Tonnage is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Tonnage must be greater than 0")
    private BigDecimal tonnage;

    @NotNull(message = "Target per 8 hours is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Target must be greater than 0")
    private BigDecimal targetPer8Hrs;

    private Integer excessMinutes = 0;

    private Long vesselId;

    private String notes;

    // Constructors
    public TransactionRequest() {
    }

    public TransactionRequest(LocalDate transactionDate, String cargoCode, BigDecimal tonnage, BigDecimal targetPer8Hrs,
            Integer excessMinutes) {
        this.transactionDate = transactionDate;
        this.cargoCode = cargoCode;
        this.tonnage = tonnage;
        this.targetPer8Hrs = targetPer8Hrs;
        this.excessMinutes = excessMinutes;
    }

    // Getters and Setters
    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDate transactionDate) {
        this.transactionDate = transactionDate;
    }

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

    public Long getVesselId() {
        return vesselId;
    }

    public void setVesselId(Long vesselId) {
        this.vesselId = vesselId;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
