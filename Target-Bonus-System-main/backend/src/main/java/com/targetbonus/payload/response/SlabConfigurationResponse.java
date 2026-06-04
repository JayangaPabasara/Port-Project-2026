package com.targetbonus.payload.response;

import com.targetbonus.model.SlabConfiguration;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class SlabConfigurationResponse {
    
    private Long id;
    private Long cargoTypeId;
    private String cargoCode;
    private Integer slabOrder;
    private BigDecimal limitTons;
    private BigDecimal ratePerKg;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public SlabConfigurationResponse() {}

    public SlabConfigurationResponse(SlabConfiguration slab) {
        this.id = slab.getId();
        this.cargoTypeId = slab.getCargoType().getId();
        this.cargoCode = slab.getCargoType().getCargoCode();
        this.slabOrder = slab.getSlabOrder();
        this.limitTons = slab.getLimitTons();
        this.ratePerKg = slab.getRatePerKg();
        this.isActive = slab.getIsActive();
        this.createdAt = slab.getCreatedAt();
        this.updatedAt = slab.getUpdatedAt();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

