package com.targetbonus.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "manpower_payment")
public class ManpowerPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "employee_id", nullable = false)
    private String employeeId;

    @Column(name = "employee_name", nullable = false)
    private String employeeName;

    @Column(name = "vessel_number")
    private String vesselNumber;

    @Column(name = "hatch_number")
    private String hatchNumber;

    @Column(name = "date_worked")
    private LocalDate dateWorked;

    @Column(name = "slab1_bonus", precision = 15, scale = 2, nullable = false)
    private BigDecimal slab1Bonus = BigDecimal.ZERO;

    @Column(name = "slab2_bonus", precision = 15, scale = 2, nullable = false)
    private BigDecimal slab2Bonus = BigDecimal.ZERO;

    @Column(name = "total_bonus", precision = 15, scale = 2, nullable = false)
    private BigDecimal totalBonus = BigDecimal.ZERO;

    @Column(name = "processed", nullable = false)
    private boolean processed = false;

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

    public boolean isProcessed() {
        return processed;
    }

    public void setProcessed(boolean processed) {
        this.processed = processed;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
