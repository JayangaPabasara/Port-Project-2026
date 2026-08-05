package com.targetbonus.payload.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public class LabourShiftRow {
    private Integer empNo;
    private String employeeName;
    private String payOffice;

    private String vesselKey;
    private String vesselNo;
    private String gangHatchNo;
    private LocalDate dateWorked;
    private String shift;
    private String shiftLetter;

    private String startTime;
    private String stopTime;
    private Integer detention;
    private String cargoCode;
    private String cargoDetails;
    private BigDecimal tonnage;

    private BigDecimal totalTime;
    private BigDecimal target;
    private BigDecimal actual;
    private BigDecimal first;
    private BigDecimal second;

    private String processedFlag;    // "P" or null
    private Integer processedMonth;  // month this was processed in (if any)
    private Integer processedYear;   // year this was processed in (if any)

    public LabourShiftRow() {}

    public Integer getEmpNo() { return empNo; }
    public void setEmpNo(Integer empNo) { this.empNo = empNo; }

    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }

    public String getPayOffice() { return payOffice; }
    public void setPayOffice(String payOffice) { this.payOffice = payOffice; }

    public String getVesselKey() { return vesselKey; }
    public void setVesselKey(String vesselKey) { this.vesselKey = vesselKey; }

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

    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }

    public String getStopTime() { return stopTime; }
    public void setStopTime(String stopTime) { this.stopTime = stopTime; }

    public Integer getDetention() { return detention; }
    public void setDetention(Integer detention) { this.detention = detention; }

    public String getCargoCode() { return cargoCode; }
    public void setCargoCode(String cargoCode) { this.cargoCode = cargoCode; }

    public String getCargoDetails() { return cargoDetails; }
    public void setCargoDetails(String cargoDetails) { this.cargoDetails = cargoDetails; }

    public BigDecimal getTonnage() { return tonnage; }
    public void setTonnage(BigDecimal tonnage) { this.tonnage = tonnage; }

    public BigDecimal getTotalTime() { return totalTime; }
    public void setTotalTime(BigDecimal totalTime) { this.totalTime = totalTime; }

    public BigDecimal getTarget() { return target; }
    public void setTarget(BigDecimal target) { this.target = target; }

    public BigDecimal getActual() { return actual; }
    public void setActual(BigDecimal actual) { this.actual = actual; }

    public BigDecimal getFirst() { return first; }
    public void setFirst(BigDecimal first) { this.first = first; }

    public BigDecimal getSecond() { return second; }
    public void setSecond(BigDecimal second) { this.second = second; }

    public String getProcessedFlag() { return processedFlag; }
    public void setProcessedFlag(String processedFlag) { this.processedFlag = processedFlag; }

    public Integer getProcessedMonth() { return processedMonth; }
    public void setProcessedMonth(Integer processedMonth) { this.processedMonth = processedMonth; }

    public Integer getProcessedYear() { return processedYear; }
    public void setProcessedYear(Integer processedYear) { this.processedYear = processedYear; }
}
