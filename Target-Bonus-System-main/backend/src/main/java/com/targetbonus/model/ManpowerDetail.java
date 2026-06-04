package com.targetbonus.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "manpower_details")
public class ManpowerDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "manual_emp_id", nullable = false)
    private String manualEmpId;

    @Column(name = "manual_emp_name", nullable = false)
    private String manualEmpName;

    @Column(name = "slab1_bonus", precision = 15, scale = 2, nullable = false)
    private BigDecimal slab1Bonus;

    @Column(name = "slab2_bonus", precision = 15, scale = 2, nullable = false)
    private BigDecimal slab2Bonus;

    @Column(name = "total_bonus", precision = 15, scale = 2, nullable = false)
    private BigDecimal totalBonus;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public ManpowerDetail() {
    }

    public ManpowerDetail(String manualEmpId, String manualEmpName, BigDecimal slab1Bonus, BigDecimal slab2Bonus, BigDecimal totalBonus) {
        this.manualEmpId = manualEmpId;
        this.manualEmpName = manualEmpName;
        this.slab1Bonus = slab1Bonus;
        this.slab2Bonus = slab2Bonus;
        this.totalBonus = totalBonus;
    }

    public Long getId() {
        return id;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
