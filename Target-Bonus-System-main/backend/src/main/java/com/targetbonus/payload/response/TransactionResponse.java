package com.targetbonus.payload.response;

import com.targetbonus.model.DailyTransaction;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class TransactionResponse {
    
    private Long id;
    private LocalDate transactionDate;
    private Long cargoTypeId;
    private String cargoCode;
    private String employeeGroup;
    private BigDecimal tonnage;
    private BigDecimal calculatedBonus;
    private String enteredBy;
    private Long vesselId;
    private String vesselNo;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public TransactionResponse() {}

    public TransactionResponse(DailyTransaction transaction) {
        this.id = transaction.getId();
        this.transactionDate = transaction.getTransactionDate();
        this.cargoTypeId = transaction.getCargoType().getId();
        this.cargoCode = transaction.getCargoType().getCargoCode();
        this.employeeGroup = transaction.getCargoType().getEmployeeGroup().name();
        this.tonnage = transaction.getTonnage();
        this.calculatedBonus = transaction.getCalculatedBonus();
        this.enteredBy = transaction.getEnteredBy().getUsername();
        this.vesselId = transaction.getVessel() != null ? transaction.getVessel().getId() : null;
        this.vesselNo = transaction.getVessel() != null ? transaction.getVessel().getVesselNo() : null;
        this.notes = transaction.getNotes();
        this.createdAt = transaction.getCreatedAt();
        this.updatedAt = transaction.getUpdatedAt();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDate transactionDate) {
        this.transactionDate = transactionDate;
    }

    public Long getCargoTypeId() {
        return cargoTypeId;
    }

    public void setCargoTypeId(Long cargoTypeId) {
        this.cargoTypeId = cargoTypeId;
    }

    public String getCargoCode() {
        return cargoCode;
    }

    public void setCargoCode(String cargoCode) {
        this.cargoCode = cargoCode;
    }

    public String getEmployeeGroup() {
        return employeeGroup;
    }

    public void setEmployeeGroup(String employeeGroup) {
        this.employeeGroup = employeeGroup;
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

    public String getEnteredBy() {
        return enteredBy;
    }

    public void setEnteredBy(String enteredBy) {
        this.enteredBy = enteredBy;
    }

    public Long getVesselId() {
        return vesselId;
    }

    public void setVesselId(Long vesselId) {
        this.vesselId = vesselId;
    }

    public String getVesselNo() {
        return vesselNo;
    }

    public void setVesselNo(String vesselNo) {
        this.vesselNo = vesselNo;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}

