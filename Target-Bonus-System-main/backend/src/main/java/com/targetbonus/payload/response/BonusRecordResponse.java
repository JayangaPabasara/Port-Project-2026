package com.targetbonus.payload.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class BonusRecordResponse {

    private Long id;
    private String employeeId;
    private LocalDate workDate;
    private BigDecimal target8Hrs;
    private BigDecimal actualTonnage;
    private Integer excessMins;
    private BigDecimal calculatedBonus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public BonusRecordResponse() {
    }

    public BonusRecordResponse(Long id, String employeeId, LocalDate workDate, BigDecimal target8Hrs,
                               BigDecimal actualTonnage, Integer excessMins, BigDecimal calculatedBonus,
                               LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.employeeId = employeeId;
        this.workDate = workDate;
        this.target8Hrs = target8Hrs;
        this.actualTonnage = actualTonnage;
        this.excessMins = excessMins;
        this.calculatedBonus = calculatedBonus;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public LocalDate getWorkDate() {
        return workDate;
    }

    public void setWorkDate(LocalDate workDate) {
        this.workDate = workDate;
    }

    public BigDecimal getTarget8Hrs() {
        return target8Hrs;
    }

    public void setTarget8Hrs(BigDecimal target8Hrs) {
        this.target8Hrs = target8Hrs;
    }

    public BigDecimal getActualTonnage() {
        return actualTonnage;
    }

    public void setActualTonnage(BigDecimal actualTonnage) {
        this.actualTonnage = actualTonnage;
    }

    public Integer getExcessMins() {
        return excessMins;
    }

    public void setExcessMins(Integer excessMins) {
        this.excessMins = excessMins;
    }

    public BigDecimal getCalculatedBonus() {
        return calculatedBonus;
    }

    public void setCalculatedBonus(BigDecimal calculatedBonus) {
        this.calculatedBonus = calculatedBonus;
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
