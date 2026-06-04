package com.targetbonus.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Persistent record for SLPA target bonus calculations.
 * Captures raw inputs, computed slab bonuses, and the processing finality flag.
 */
@Entity
@Table(name = "labor_processing_records")
public class LaborProcessingRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "employee_id")
    private String employeeId;

    @Column(name = "employee_name")
    private String employeeName;

    @Column(name = "manual_emp_id")
    private String manualEmpId;

    @Column(name = "manual_emp_name")
    private String manualEmpName;

    @Column(name = "vessel_number")
    private String vesselNumber;

    @Column(name = "hatch_number")
    private String hatchNumber;

    @Column(name = "date_worked")
    private LocalDate dateWorked;

    @Column(name = "target_per_8hrs_s1", precision = 15, scale = 3)
    private BigDecimal targetPer8HrsS1;

    @Column(name = "bonus_per_ton_s1", precision = 15, scale = 3)
    private BigDecimal bonusPerTonS1;

    @Column(name = "target_per_8hrs_s2", precision = 15, scale = 3)
    private BigDecimal targetPer8HrsS2;

    @Column(name = "bonus_per_ton_s2", precision = 15, scale = 3)
    private BigDecimal bonusPerTonS2;

    @Column(name = "total_tonnage", precision = 15, scale = 3)
    private BigDecimal totalTonnage;

    @Column(name = "excess_worked_mins", precision = 10, scale = 2)
    private BigDecimal excessWorkedMins;

    @Column(name = "required_min_ton_s1", precision = 15, scale = 3)
    private BigDecimal requiredMinTonS1;

    @Column(name = "required_min_ton_s2", precision = 15, scale = 3)
    private BigDecimal requiredMinTonS2;

    @Column(name = "slab1_bonus", precision = 15, scale = 2)
    private BigDecimal slab1Bonus;

    @Column(name = "slab2_bonus", precision = 15, scale = 2)
    private BigDecimal slab2Bonus;

    @Column(name = "total_bonus", precision = 15, scale = 2)
    private BigDecimal totalBonus;

    @Column(name = "bonus_tier", length = 24)
    private String bonusTier;

    @Column(name = "processed")
    private boolean processed;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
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

    public LocalDate getDateWorked() {
        return dateWorked;
    }

    public void setDateWorked(LocalDate dateWorked) {
        this.dateWorked = dateWorked;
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

    public boolean isProcessed() {
        return processed;
    }

    public void setProcessed(boolean processed) {
        this.processed = processed;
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
