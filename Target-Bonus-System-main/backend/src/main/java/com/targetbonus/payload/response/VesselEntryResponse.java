package com.targetbonus.payload.response;

import com.targetbonus.model.VesselEntry;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class VesselEntryResponse {
    private Long id;
    private String vesselNo;
    private String gangHatchNo;
    private LocalDate dateWorked;
    private String shift;
    private String shiftLetter;
    private String vesselName;
    private String workPoint;
    private String actualStartTime;
    private String actualStopTime;
    private Integer detention;
    private Integer cargoCode;
    private String cargoDetails;
    private BigDecimal tonnage;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter KEY_DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public VesselEntryResponse() {}

    public static VesselEntryResponse fromEntity(VesselEntry entry) {
        VesselEntryResponse r = new VesselEntryResponse();
        r.id = entry.getId();
        r.vesselNo = entry.getVesselNo();
        r.gangHatchNo = entry.getGangHatchNo();
        r.dateWorked = entry.getDateWorked();
        r.shift = entry.getShift();
        r.shiftLetter = entry.getShiftLetter() != null ? entry.getShiftLetter() : "A";
        r.vesselName = entry.getVesselName();
        r.workPoint = entry.getWorkPoint();
        r.actualStartTime = entry.getActualStartTime() != null ? entry.getActualStartTime().format(TIME_FMT) : null;
        r.actualStopTime = entry.getActualStopTime() != null ? entry.getActualStopTime().format(TIME_FMT) : null;
        r.detention = entry.getDetention();
        r.cargoCode = entry.getCargoCode();
        r.cargoDetails = entry.getCargoDetails();
        r.tonnage = entry.getTonnage();
        r.createdAt = entry.getCreatedAt();
        r.updatedAt = entry.getUpdatedAt();
        return r;
    }

    public String getVesselKey() {
        if (vesselNo == null || gangHatchNo == null || dateWorked == null || shift == null) {
            return null;
        }
        String letter = shiftLetter != null ? shiftLetter : "A";
        return vesselNo + " " + gangHatchNo + " " +
               dateWorked.format(KEY_DATE_FMT) + letter + shift;
        // Example: "25-4419 04 20/09/2025AD" (A-Day), "25-4419 04 20/09/2025BN" (B-Night)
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

    public String getVesselName() { return vesselName; }
    public void setVesselName(String vesselName) { this.vesselName = vesselName; }

    public String getWorkPoint() { return workPoint; }
    public void setWorkPoint(String workPoint) { this.workPoint = workPoint; }

    public String getActualStartTime() { return actualStartTime; }
    public void setActualStartTime(String actualStartTime) { this.actualStartTime = actualStartTime; }

    public String getActualStopTime() { return actualStopTime; }
    public void setActualStopTime(String actualStopTime) { this.actualStopTime = actualStopTime; }

    public Integer getDetention() { return detention; }
    public void setDetention(Integer detention) { this.detention = detention; }

    public Integer getCargoCode() { return cargoCode; }
    public void setCargoCode(Integer cargoCode) { this.cargoCode = cargoCode; }

    public String getCargoDetails() { return cargoDetails; }
    public void setCargoDetails(String cargoDetails) { this.cargoDetails = cargoDetails; }

    public BigDecimal getTonnage() { return tonnage; }
    public void setTonnage(BigDecimal tonnage) { this.tonnage = tonnage; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
