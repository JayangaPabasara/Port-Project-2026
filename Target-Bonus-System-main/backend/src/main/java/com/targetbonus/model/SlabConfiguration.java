package com.targetbonus.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "slab_configurations", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"cargo_type_id", "slab_order"}))
public class SlabConfiguration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cargo_type_id", nullable = false)
    private CargoType cargoType;

    @NotNull
    @Column(name = "slab_order", nullable = false)
    private Integer slabOrder; // 1, 2, 3, etc.

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    @Column(name = "limit_tons", precision = 15, scale = 3, nullable = false)
    private BigDecimal limitTons; // Upper limit in tons for this slab

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    @Column(name = "rate_per_kg", precision = 10, scale = 4, nullable = false)
    private BigDecimal ratePerKg; // Rate in RS per kilogram

    @Column(name = "is_active")
    private Boolean isActive = true;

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
    public SlabConfiguration() {}

    public SlabConfiguration(CargoType cargoType, Integer slabOrder, BigDecimal limitTons, BigDecimal ratePerKg) {
        this.cargoType = cargoType;
        this.slabOrder = slabOrder;
        this.limitTons = limitTons;
        this.ratePerKg = ratePerKg;
        this.isActive = true;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public CargoType getCargoType() {
        return cargoType;
    }

    public void setCargoType(CargoType cargoType) {
        this.cargoType = cargoType;
    }

    public Integer getSlabOrder() {
        return slabOrder;
    }

    public void setSlabOrder(Integer slabOrder) {
        this.slabOrder = slabOrder;
    }

    public BigDecimal getLimitTons() {
        return limitTons;
    }

    public void setLimitTons(BigDecimal limitTons) {
        this.limitTons = limitTons;
    }

    public BigDecimal getRatePerKg() {
        return ratePerKg;
    }

    public void setRatePerKg(BigDecimal ratePerKg) {
        this.ratePerKg = ratePerKg;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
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

