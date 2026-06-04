package com.targetbonus.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "daily_transactions")
public class DailyTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = "transaction_date", nullable = false)
    private LocalDate transactionDate;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cargo_type_id", nullable = false)
    private CargoType cargoType;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    @Column(name = "tonnage", precision = 15, scale = 3, nullable = false)
    private BigDecimal tonnage; // Tonnage entered by clerk

    @NotNull
    @Column(name = "working_hours", precision = 5, scale = 2, nullable = false)
    private BigDecimal workingHours; // Working hours

    @NotNull
    @Column(name = "slab1", precision = 15, scale = 3, nullable = false)
    private BigDecimal slab1; // First slab limit

    @NotNull
    @Column(name = "slab2", precision = 15, scale = 3, nullable = false)
    private BigDecimal slab2; // Second slab limit

    @NotNull
    @Column(name = "rate_per_ton", precision = 10, scale = 4, nullable = false)
    private BigDecimal ratePerTon; // Rate per ton

    @NotNull
    @Column(name = "calculated_bonus", precision = 15, scale = 2, nullable = false)
    private BigDecimal calculatedBonus; // Calculated bonus amount

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entered_by", nullable = false)
    private User enteredBy; // Clerk who entered the data

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vessel_id")
    private Vessel vessel;

    @Column(columnDefinition = "TEXT")
    private String notes;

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

    // Constructors
    public DailyTransaction() {}

    public DailyTransaction(LocalDate transactionDate, CargoType cargoType, BigDecimal tonnage,
                           BigDecimal workingHours, BigDecimal slab1, BigDecimal slab2, BigDecimal ratePerTon,
                           BigDecimal calculatedBonus, User enteredBy) {
        this.transactionDate = transactionDate;
        this.cargoType = cargoType;
        this.tonnage = tonnage;
        this.workingHours = workingHours;
        this.slab1 = slab1;
        this.slab2 = slab2;
        this.ratePerTon = ratePerTon;
        this.calculatedBonus = calculatedBonus;
        this.enteredBy = enteredBy;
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

    public CargoType getCargoType() {
        return cargoType;
    }

    public void setCargoType(CargoType cargoType) {
        this.cargoType = cargoType;
    }

    public BigDecimal getTonnage() {
        return tonnage;
    }

    public void setTonnage(BigDecimal tonnage) {
        this.tonnage = tonnage;
    }

    public BigDecimal getWorkingHours() {
        return workingHours;
    }

    public void setWorkingHours(BigDecimal workingHours) {
        this.workingHours = workingHours;
    }

    public BigDecimal getSlab1() {
        return slab1;
    }

    public void setSlab1(BigDecimal slab1) {
        this.slab1 = slab1;
    }

    public BigDecimal getSlab2() {
        return slab2;
    }

    public void setSlab2(BigDecimal slab2) {
        this.slab2 = slab2;
    }

    public BigDecimal getRatePerTon() {
        return ratePerTon;
    }

    public void setRatePerTon(BigDecimal ratePerTon) {
        this.ratePerTon = ratePerTon;
    }

    public BigDecimal getCalculatedBonus() {
        return calculatedBonus;
    }

    public void setCalculatedBonus(BigDecimal calculatedBonus) {
        this.calculatedBonus = calculatedBonus;
    }

    public User getEnteredBy() {
        return enteredBy;
    }

    public void setEnteredBy(User enteredBy) {
        this.enteredBy = enteredBy;
    }

    public Vessel getVessel() {
        return vessel;
    }

    public void setVessel(Vessel vessel) {
        this.vessel = vessel;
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
