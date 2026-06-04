package com.targetbonus.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "work_logs")
public class WorkLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", referencedColumnName = "employee_id", nullable = false)
    private Labour labour;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vessel_id", nullable = false)
    private Vessel vessel;

    @NotNull
    @Column(name = "work_date", nullable = false)
    private LocalDate date;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = true)
    @Column(name = "working_hours", precision = 6, scale = 2, nullable = false)
    private BigDecimal workingHours;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = true)
    @Column(name = "cargo_tonnage", precision = 15, scale = 3, nullable = false)
    private BigDecimal cargoTonnage;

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

    public WorkLog() {}

    public WorkLog(Labour labour, Vessel vessel, LocalDate date, BigDecimal workingHours, BigDecimal cargoTonnage) {
        this.labour = labour;
        this.vessel = vessel;
        this.date = date;
        this.workingHours = workingHours;
        this.cargoTonnage = cargoTonnage;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Labour getLabour() { return labour; }
    public void setLabour(Labour labour) { this.labour = labour; }

    public Vessel getVessel() { return vessel; }
    public void setVessel(Vessel vessel) { this.vessel = vessel; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public java.math.BigDecimal getWorkingHours() { return workingHours; }
    public void setWorkingHours(java.math.BigDecimal workingHours) { this.workingHours = workingHours; }

    public java.math.BigDecimal getCargoTonnage() { return cargoTonnage; }
    public void setCargoTonnage(java.math.BigDecimal cargoTonnage) { this.cargoTonnage = cargoTonnage; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
