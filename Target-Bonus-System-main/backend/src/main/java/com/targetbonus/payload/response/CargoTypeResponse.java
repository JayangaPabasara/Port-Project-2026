package com.targetbonus.payload.response;

import com.targetbonus.model.CargoType;
import com.targetbonus.model.CargoType.EmployeeGroup;
import java.time.LocalDateTime;

public class CargoTypeResponse {
    
    private Long id;
    private String cargoCode;
    private String description;
    private EmployeeGroup employeeGroup;
    private Boolean isActive;
    private String createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public CargoTypeResponse() {}

    public CargoTypeResponse(CargoType cargoType) {
        this.id = cargoType.getId();
        this.cargoCode = cargoType.getCargoCode();
        this.description = cargoType.getDescription();
        this.employeeGroup = cargoType.getEmployeeGroup();
        this.isActive = cargoType.getIsActive();
        this.createdBy = cargoType.getCreatedBy() != null ? cargoType.getCreatedBy().getUsername() : null;
        this.createdAt = cargoType.getCreatedAt();
        this.updatedAt = cargoType.getUpdatedAt();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCargoCode() {
        return cargoCode;
    }

    public void setCargoCode(String cargoCode) {
        this.cargoCode = cargoCode;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public EmployeeGroup getEmployeeGroup() {
        return employeeGroup;
    }

    public void setEmployeeGroup(EmployeeGroup employeeGroup) {
        this.employeeGroup = employeeGroup;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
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

