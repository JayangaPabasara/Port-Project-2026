package com.targetbonus.payload.response.export;

public class NonLabourExportRow {

    private int empNo;
    private String empName;
    private String vesselNo;
    private String workDate;
    private String shift;
    private String firstSlab;
    private String secondSlab;
    private String bonusAmount;
    private String status;
    private String enteredDate;

    public NonLabourExportRow(int empNo, String empName, String vesselNo, String workDate,
                               String shift, String firstSlab, String secondSlab,
                               String bonusAmount, String status, String enteredDate) {
        this.empNo = empNo;
        this.empName = empName;
        this.vesselNo = vesselNo;
        this.workDate = workDate;
        this.shift = shift;
        this.firstSlab = firstSlab;
        this.secondSlab = secondSlab;
        this.bonusAmount = bonusAmount;
        this.status = status;
        this.enteredDate = enteredDate;
    }

    public int getEmpNo() { return empNo; }
    public String getEmpName() { return empName; }
    public String getVesselNo() { return vesselNo; }
    public String getWorkDate() { return workDate; }
    public String getShift() { return shift; }
    public String getFirstSlab() { return firstSlab; }
    public String getSecondSlab() { return secondSlab; }
    public String getBonusAmount() { return bonusAmount; }
    public String getStatus() { return status; }
    public String getEnteredDate() { return enteredDate; }
}
