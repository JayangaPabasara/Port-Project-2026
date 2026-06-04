package com.targetbonus.payload.request;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class BonusRecordRequest {

    @NotBlank(message = "Employee ID is required")
    private String employeeId;

    @NotNull(message = "Work date is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate workDate;

    @NotNull(message = "Target for 8 hours is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Target must be greater than zero")
    private BigDecimal target8Hrs;

    @NotNull(message = "Actual tonnage is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Actual tonnage must be greater than zero")
    private BigDecimal actualTonnage;

    @NotNull(message = "Excess minutes are required")
    @Min(value = 0, message = "Excess minutes must be zero or more")
    private Integer excessMins;

    public BonusRecordRequest() {
    }

    public BonusRecordRequest(String employeeId, LocalDate workDate, BigDecimal target8Hrs, BigDecimal actualTonnage, Integer excessMins) {
        this.employeeId = employeeId;
        this.workDate = workDate;
        this.target8Hrs = target8Hrs;
        this.actualTonnage = actualTonnage;
        this.excessMins = excessMins;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public LocalDate getWorkDate() {
        return workDate;
    }

    public void setWorkDate(LocalDate workDate) {
        this.workDate = workDate;
    }

    public BigDecimal getTarget8Hrs() {
        return target8Hrs;
    }

    public void setTarget8Hrs(BigDecimal target8Hrs) {
        this.target8Hrs = target8Hrs;
    }

    public BigDecimal getActualTonnage() {
        return actualTonnage;
    }

    public void setActualTonnage(BigDecimal actualTonnage) {
        this.actualTonnage = actualTonnage;
    }

    public Integer getExcessMins() {
        return excessMins;
    }

    public void setExcessMins(Integer excessMins) {
        this.excessMins = excessMins;
    }
}
