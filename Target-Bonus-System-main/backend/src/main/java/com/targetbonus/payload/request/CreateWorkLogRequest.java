package com.targetbonus.payload.request;

import org.springframework.format.annotation.DateTimeFormat;
import java.math.BigDecimal;
import java.time.LocalDate;

public class CreateWorkLogRequest {

    private String employeeId;
    private String vesselNumber;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate date;

    private BigDecimal workingHours;
    private BigDecimal cargoTonnage;

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }

    public String getVesselNumber() { return vesselNumber; }
    public void setVesselNumber(String vesselNumber) { this.vesselNumber = vesselNumber; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public BigDecimal getWorkingHours() { return workingHours; }
    public void setWorkingHours(BigDecimal workingHours) { this.workingHours = workingHours; }

    public BigDecimal getCargoTonnage() { return cargoTonnage; }
    public void setCargoTonnage(BigDecimal cargoTonnage) { this.cargoTonnage = cargoTonnage; }
}
