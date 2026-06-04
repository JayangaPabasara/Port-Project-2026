package com.targetbonus.payload.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class SlabConfigurationRequest {
    
    @NotNull(message = "Cargo type ID is required")
    private Long cargoTypeId;
    
    @NotNull(message = "Slab order is required")
    private Integer slabOrder;
    
    @NotNull(message = "Limit in tons is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Limit must be greater than 0")
    private BigDecimal limitTons;
    
    @NotNull(message = "Rate per kg is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Rate must be greater than 0")
    private BigDecimal ratePerKg;
    
    private Boolean isActive = true;

    // Constructors
    public SlabConfigurationRequest() {}

    public SlabConfigurationRequest(Long cargoTypeId, Integer slabOrder, BigDecimal limitTons, BigDecimal ratePerKg) {
        this.cargoTypeId = cargoTypeId;
        this.slabOrder = slabOrder;
        this.limitTons = limitTons;
        this.ratePerKg = ratePerKg;
    }

    // Getters and Setters
    public Long getCargoTypeId() {
        return cargoTypeId;
    }

    public void setCargoTypeId(Long cargoTypeId) {
        this.cargoTypeId = cargoTypeId;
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
}

