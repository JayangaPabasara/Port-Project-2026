package com.targetbonus.payload.response;

import java.math.BigDecimal;

public class MonthlyBonusReportResponse {

    private String employeeId;
    private int month;
    private int year;
    private BigDecimal totalBonus;

    public MonthlyBonusReportResponse() {
    }

    public MonthlyBonusReportResponse(String employeeId, int month, int year, BigDecimal totalBonus) {
        this.employeeId = employeeId;
        this.month = month;
        this.year = year;
        this.totalBonus = totalBonus;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public int getMonth() {
        return month;
    }

    public void setMonth(int month) {
        this.month = month;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public BigDecimal getTotalBonus() {
        return totalBonus;
    }

    public void setTotalBonus(BigDecimal totalBonus) {
        this.totalBonus = totalBonus;
    }
}
