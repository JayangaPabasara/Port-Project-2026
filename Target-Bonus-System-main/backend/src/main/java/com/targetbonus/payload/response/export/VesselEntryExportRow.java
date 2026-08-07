package com.targetbonus.payload.response.export;

public class VesselEntryExportRow {

    private String vesselNo;
    private String gangHatchNo;
    private String dateWorked;
    private String shift;
    private String vesselName;
    private String workPoint;
    private String startTime;
    private String stopTime;
    private String detention;
    private String cargoCode;
    private String cargoDetails;
    private String tonnage;
    private String enteredDate;

    public VesselEntryExportRow(String vesselNo, String gangHatchNo, String dateWorked,
                                 String shift, String vesselName, String workPoint,
                                 String startTime, String stopTime, String detention,
                                 String cargoCode, String cargoDetails, String tonnage,
                                 String enteredDate) {
        this.vesselNo = vesselNo;
        this.gangHatchNo = gangHatchNo;
        this.dateWorked = dateWorked;
        this.shift = shift;
        this.vesselName = vesselName;
        this.workPoint = workPoint;
        this.startTime = startTime;
        this.stopTime = stopTime;
        this.detention = detention;
        this.cargoCode = cargoCode;
        this.cargoDetails = cargoDetails;
        this.tonnage = tonnage;
        this.enteredDate = enteredDate;
    }

    public String getVesselNo() { return vesselNo; }
    public String getGangHatchNo() { return gangHatchNo; }
    public String getDateWorked() { return dateWorked; }
    public String getShift() { return shift; }
    public String getVesselName() { return vesselName; }
    public String getWorkPoint() { return workPoint; }
    public String getStartTime() { return startTime; }
    public String getStopTime() { return stopTime; }
    public String getDetention() { return detention; }
    public String getCargoCode() { return cargoCode; }
    public String getCargoDetails() { return cargoDetails; }
    public String getTonnage() { return tonnage; }
    public String getEnteredDate() { return enteredDate; }
}
