package com.targetbonus.payload.request;

public class MonthlyBonusRequest {
    private String vesselNumber;
    private String yearMonth;

    public MonthlyBonusRequest() {}

    public MonthlyBonusRequest(String vesselNumber, String yearMonth) {
        this.vesselNumber = vesselNumber;
        this.yearMonth = yearMonth;
    }

    // Getters and Setters
    public String getVesselNumber() { return vesselNumber; }
    public void setVesselNumber(String vesselNumber) { this.vesselNumber = vesselNumber; }

    public String getYearMonth() { return yearMonth; }
    public void setYearMonth(String yearMonth) { this.yearMonth = yearMonth; }
}
