package com.targetbonus.payload.response;

import java.math.BigDecimal;

/**
 * Response object for labor bonus calculation results
 */
public class LaborProcessingResponse {

    private String employeeId;
    private String employeeName;
    private String manualEmpId;
    private String manualEmpName;
    private String vesselNumber;
    private String hatchNumber;
    private String dateWorked;
    private BigDecimal totalTonnage;
    private BigDecimal excessWorkedMins;
    private BigDecimal requiredMinTonS1;
    private BigDecimal requiredMinTonS2;
    private BigDecimal slab1Bonus;
    private BigDecimal slab2Bonus;
    private BigDecimal totalBonus;
    private String bonusTier; // "NONE", "SLAB1_ONLY", "SLAB2"
    private Long recordId;
    private Boolean processed;

    // Constructors
    public LaborProcessingResponse() {}

    public LaborProcessingResponse(String employeeId, String employeeName, BigDecimal totalTonnage,
                                   BigDecimal slab1Bonus, BigDecimal slab2Bonus, BigDecimal totalBonus) {
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.totalTonnage = totalTonnage;
        this.slab1Bonus = slab1Bonus;
        this.slab2Bonus = slab2Bonus;
        this.totalBonus = totalBonus;
    }

    // Getters and Setters
    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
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

    public String getDateWorked() {
        return dateWorked;
    }

    public void setDateWorked(String dateWorked) {
        this.dateWorked = dateWorked;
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

    public BigDecimal getRequiredMinTonS1() {
        return requiredMinTonS1;
    }

    public void setRequiredMinTonS1(BigDecimal requiredMinTonS1) {
        this.requiredMinTonS1 = requiredMinTonS1;
    }

    public BigDecimal getRequiredMinTonS2() {
        return requiredMinTonS2;
    }

    public void setRequiredMinTonS2(BigDecimal requiredMinTonS2) {
        this.requiredMinTonS2 = requiredMinTonS2;
    }

    public BigDecimal getSlab1Bonus() {
        return slab1Bonus;
    }

    public void setSlab1Bonus(BigDecimal slab1Bonus) {
        this.slab1Bonus = slab1Bonus;
    }
    public Long getRecordId() {
        return recordId;
    }

    public void setRecordId(Long recordId) {
        this.recordId = recordId;
    }

    public Boolean getProcessed() {
        return processed;
    }

    public void setProcessed(Boolean processed) {
        this.processed = processed;
    }

    public BigDecimal getSlab2Bonus() {
        return slab2Bonus;
    }

    public void setSlab2Bonus(BigDecimal slab2Bonus) {
        this.slab2Bonus = slab2Bonus;
    }

    public BigDecimal getTotalBonus() {
        return totalBonus;
    }

    public void setTotalBonus(BigDecimal totalBonus) {
        this.totalBonus = totalBonus;
    }

    public String getBonusTier() {
        return bonusTier;
    }

    public void setBonusTier(String bonusTier) {
        this.bonusTier = bonusTier;
    }
}
