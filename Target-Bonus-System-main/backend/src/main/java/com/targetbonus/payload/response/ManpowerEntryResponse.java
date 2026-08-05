package com.targetbonus.payload.response;

import com.targetbonus.model.ManpowerEntry;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ManpowerEntryResponse {
    private Long id;
    private String vesselNo;
    private String gangHatchNo;
    private LocalDate dateWorked;
    private String shift;
    private String shiftLetter;
    private Integer empNo;
    private String computerNo;
    private String tokenNo;
    private String employeeName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ManpowerEntryResponse() {}

    public static ManpowerEntryResponse fromEntity(ManpowerEntry entry, String employeeName) {
        ManpowerEntryResponse r = new ManpowerEntryResponse();
        r.id = entry.getId();
        r.vesselNo = entry.getVesselNo();
        r.gangHatchNo = entry.getGangHatchNo();
        r.dateWorked = entry.getDateWorked();
        r.shift = entry.getShift();
        r.shiftLetter = entry.getShiftLetter() != null ? entry.getShiftLetter() : "A";
        r.empNo = entry.getEmpNo();
        r.computerNo = entry.getComputerNo();
        r.tokenNo = entry.getTokenNo();
        r.employeeName = employeeName;
        r.createdAt = entry.getCreatedAt();
        r.updatedAt = entry.getUpdatedAt();
        return r;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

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

    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
