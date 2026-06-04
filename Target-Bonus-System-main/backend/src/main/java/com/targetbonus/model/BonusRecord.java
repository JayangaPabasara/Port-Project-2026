package com.targetbonus.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "bonus_records")
public class BonusRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "employee_id", nullable = false, length = 50)
    private String employeeId;

    @NotNull
    @Column(name = "work_date", nullable = false)
    private LocalDate workDate;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    @Column(name = "target_8hrs", precision = 15, scale = 3, nullable = false)
    private BigDecimal target8Hrs;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    @Column(name = "actual_tonnage", precision = 15, scale = 3, nullable = false)
    private BigDecimal actualTonnage;

    @NotNull
    @Min(0)
    @Column(name = "excess_mins", nullable = false)
    private Integer excessMins;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = true)
    @Column(name = "calculated_bonus", precision = 18, scale = 2, nullable = false)
    private BigDecimal calculatedBonus;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public BonusRecord() {
    }

    public BonusRecord(String employeeId, LocalDate workDate, BigDecimal target8Hrs, BigDecimal actualTonnage, Integer excessMins, BigDecimal calculatedBonus) {
        this.employeeId = employeeId;
        this.workDate = workDate;
        this.target8Hrs = target8Hrs;
        this.actualTonnage = actualTonnage;
        this.excessMins = excessMins;
        this.calculatedBonus = calculatedBonus;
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
