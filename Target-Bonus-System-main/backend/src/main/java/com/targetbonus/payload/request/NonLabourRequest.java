package com.targetbonus.payload.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class NonLabourRequest {

    @NotBlank
    private String employeeId;

    @NotBlank
    private String employeeName;

    private String role;

    private String chosenCargo;

    @NotNull
    private Long vesselId;

    @NotNull
    private Double hoursWorked;

    @NotNull
    private Double fullTons;

    @NotNull
    private Double slabRate1;

    @NotNull
    private Double slabRate2;

    @NotNull
    private Double b1;

    @NotNull
    private Double b2;

    private LocalDate date;

    // Constructors
    public NonLabourRequest() {}

    public NonLabourRequest(String employeeId, String employeeName, String role, String chosenCargo, Long vesselId,
                           Double hoursWorked, Double fullTons, Double slabRate1, Double slabRate2, 
                           Double b1, Double b2, LocalDate date) {
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.role = role;
        this.chosenCargo = chosenCargo;
        this.vesselId = vesselId;
        this.hoursWorked = hoursWorked;
        this.fullTons = fullTons;
        this.slabRate1 = slabRate1;
        this.slabRate2 = slabRate2;
        this.b1 = b1;
        this.b2 = b2;
        this.date = date;
    }

    // Getters and Setters
    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }

    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getChosenCargo() { return chosenCargo; }
    public void setChosenCargo(String chosenCargo) { this.chosenCargo = chosenCargo; }

    public Long getVesselId() { return vesselId; }
    public void setVesselId(Long vesselId) { this.vesselId = vesselId; }

    public Double getHoursWorked() { return hoursWorked; }
    public void setHoursWorked(Double hoursWorked) { this.hoursWorked = hoursWorked; }

    public Double getFullTons() { return fullTons; }
    public void setFullTons(Double fullTons) { this.fullTons = fullTons; }

    public Double getSlabRate1() { return slabRate1; }
    public void setSlabRate1(Double slabRate1) { this.slabRate1 = slabRate1; }

    public Double getSlabRate2() { return slabRate2; }
    public void setSlabRate2(Double slabRate2) { this.slabRate2 = slabRate2; }

    public Double getB1() { return b1; }
    public void setB1(Double b1) { this.b1 = b1; }

    public Double getB2() { return b2; }
    public void setB2(Double b2) { this.b2 = b2; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
}
