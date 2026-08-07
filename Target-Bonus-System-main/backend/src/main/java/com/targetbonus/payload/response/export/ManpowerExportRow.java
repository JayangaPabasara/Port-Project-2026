package com.targetbonus.payload.response.export;

public class ManpowerExportRow {

    private String vesselNo;
    private String gangHatchNo;
    private String dateWorked;
    private String shift;
    private int empNo;
    private String empName;
    private String tokenNo;
    private String status;
    private String enteredDate;

    public ManpowerExportRow(String vesselNo, String gangHatchNo, String dateWorked,
                              String shift, int empNo, String empName, String tokenNo,
                              String status, String enteredDate) {
        this.vesselNo = vesselNo;
        this.gangHatchNo = gangHatchNo;
        this.dateWorked = dateWorked;
        this.shift = shift;
        this.empNo = empNo;
        this.empName = empName;
        this.tokenNo = tokenNo;
        this.status = status;
        this.enteredDate = enteredDate;
    }

    public String getVesselNo() { return vesselNo; }
    public String getGangHatchNo() { return gangHatchNo; }
    public String getDateWorked() { return dateWorked; }
    public String getShift() { return shift; }
    public int getEmpNo() { return empNo; }
    public String getEmpName() { return empName; }
    public String getTokenNo() { return tokenNo; }
    public String getStatus() { return status; }
    public String getEnteredDate() { return enteredDate; }
}
