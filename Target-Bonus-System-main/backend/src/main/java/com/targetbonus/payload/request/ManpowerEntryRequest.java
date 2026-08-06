package com.targetbonus.payload.request;

import java.time.LocalDate;

public class ManpowerEntryRequest {
    private String vesselNo;
    private String gangHatchNo;
    private LocalDate dateWorked;
    private String shift;
    private String shiftLetter;   // "A" or "B"
    private Integer empNo;
    private String computerNo;
    private String tokenNo;

    public ManpowerEntryRequest() {}

    public String getVesselNo() { return vesselNo; }
    public void setVesselNo(String vesselNo) { this.vesselNo = vesselNo; }

    public String getGangHatchNo() { return gangHatchNo; }
    public void setGangHatchNo(String gangHatchNo) { this.gangHatchNo = gangHatchNo; }

    public LocalDate getDateWorked() { return dateWorked; }
    public void setDateWorked(LocalDate dateWorked) { this.dateWorked = dateWorked; }

    public String getShift() { return shift; }
    public void setShift(String shift) { this.shift = shift; }

    public String getShiftLetter() { return shiftLetter; }
    public void setShiftLetter(String shiftLetter) { this.shiftLetter = shiftLetter; }

    public Integer getEmpNo() { return empNo; }
    public void setEmpNo(Integer empNo) { this.empNo = empNo; }

    public String getComputerNo() { return computerNo; }
    public void setComputerNo(String computerNo) { this.computerNo = computerNo; }

    public String getTokenNo() { return tokenNo; }
    public void setTokenNo(String tokenNo) { this.tokenNo = tokenNo; }
}
