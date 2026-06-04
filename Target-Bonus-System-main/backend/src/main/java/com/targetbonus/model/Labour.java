package com.targetbonus.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

@Entity
@Table(name = "labour_information")
public class Labour {

    @Id
    @NotBlank
    @Column(name = "employee_id", length = 50)
    private String employeeId;

    @NotBlank
    @Column(name = "employee_name")
    private String employeeName;

    private String role;

    @Column(name = "working_vessel")
    private String workingVessel;

    @Column(name = "vessel_id")
    private Long vesselId;

    @Column(name = "target_month", length = 7)
    private String targetMonth;

    @Column(name = "target_cargo", precision = 15, scale = 3)
    private BigDecimal targetCargo;

    @Column(name = "actual_cargo_handled", precision = 15, scale = 3)
    private BigDecimal actualCargoHandled;

    @Column(name = "base_rate", precision = 15, scale = 4)
    private BigDecimal baseRate;

    @Column(name = "hours_worked", precision = 10, scale = 2)
    private BigDecimal hoursWorked;

    // Constructors
    public Labour() {}

    public Labour(String employeeId, String employeeName, String role, String workingVessel) {
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.role = role;
        this.workingVessel = workingVessel;
    }

    public Labour(String employeeId, String employeeName, String role, String workingVessel, 
                  Long vesselId, String targetMonth, BigDecimal targetCargo, 
                  BigDecimal actualCargoHandled, BigDecimal baseRate, BigDecimal hoursWorked) {
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.role = role;
        this.workingVessel = workingVessel;
        this.vesselId = vesselId;
        this.targetMonth = targetMonth;
        this.targetCargo = targetCargo;
        this.actualCargoHandled = actualCargoHandled;
        this.baseRate = baseRate;
        this.hoursWorked = hoursWorked;
    }

    // Getters and Setters
    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }

    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getWorkingVessel() { return workingVessel; }
    public void setWorkingVessel(String workingVessel) { this.workingVessel = workingVessel; }

    public Long getVesselId() { return vesselId; }
    public void setVesselId(Long vesselId) { this.vesselId = vesselId; }

    public String getTargetMonth() { return targetMonth; }
    public void setTargetMonth(String targetMonth) { this.targetMonth = targetMonth; }

    public BigDecimal getTargetCargo() { return targetCargo; }
    public void setTargetCargo(BigDecimal targetCargo) { this.targetCargo = targetCargo; }

    public BigDecimal getActualCargoHandled() { return actualCargoHandled; }
    public void setActualCargoHandled(BigDecimal actualCargoHandled) { this.actualCargoHandled = actualCargoHandled; }

    public BigDecimal getBaseRate() { return baseRate; }
    public void setBaseRate(BigDecimal baseRate) { this.baseRate = baseRate; }

    public BigDecimal getHoursWorked() { return hoursWorked; }
    public void setHoursWorked(BigDecimal hoursWorked) { this.hoursWorked = hoursWorked; }

    // For backward compatibility
    public String getId() { return employeeId; }
    public void setId(String id) { this.employeeId = id; }
}
