package com.targetbonus.payload.response;

import java.math.BigDecimal;

public class MonthlyBonusResponse {
    private String employeeId;
    private String employeeName;
    private String role;
    private BigDecimal bonusAmount;

    public MonthlyBonusResponse(String employeeId, String employeeName, String role, BigDecimal bonusAmount) {
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.role = role;
        this.bonusAmount = bonusAmount;
    }

    // Getters and Setters
    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }

    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public BigDecimal getBonusAmount() { return bonusAmount; }
    public void setBonusAmount(BigDecimal bonusAmount) { this.bonusAmount = bonusAmount; }
}
