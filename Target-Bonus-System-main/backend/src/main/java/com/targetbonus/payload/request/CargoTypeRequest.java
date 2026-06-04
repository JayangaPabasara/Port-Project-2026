package com.targetbonus.payload.request;

import com.targetbonus.model.CargoType.EmployeeGroup;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CargoTypeRequest {
    
    @NotBlank(message = "Cargo code is required")
    private String cargoCode;
    
    private String description;
    
    @NotNull(message = "Employee group is required")
    private EmployeeGroup employeeGroup;
    
    private Boolean isActive = true;

    // Constructors
    public CargoTypeRequest() {}

    public CargoTypeRequest(String cargoCode, String description, EmployeeGroup employeeGroup) {
        this.cargoCode = cargoCode;
        this.description = description;
        this.employeeGroup = employeeGroup;
    }

    // Getters and Setters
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
}

