package com.targetbonus.payload.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

public class VesselEntryRequest {
    @NotBlank
    private String vesselNo;
    @NotBlank
    private String gangHatchNo;
    @NotNull
    private LocalDate dateWorked;
    @NotBlank
    private String shift;
    @NotBlank
    private String shiftLetter;   // "A" or "B"
    @NotBlank
    private String vesselName;
    @NotBlank
    private String workPoint;
    @NotBlank
    private String actualStartTime;
    @NotBlank
    private String actualStopTime;
    @NotNull
    @PositiveOrZero
    private Integer detention;
    @NotNull
    private Integer cargoCode;
    @NotBlank
    private String cargoDetails;
    @NotNull
    @Positive
    private BigDecimal tonnage;

    public VesselEntryRequest() {}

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
}
