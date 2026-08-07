package com.targetbonus.payload.request;

import java.math.BigDecimal;
import java.time.LocalDate;

public class NonLabourEntryRequest {

    private Integer empNo;
    private LocalDate workDate;
    private String shift;
    private String vesselNo;
    private BigDecimal firstSlab;
    private BigDecimal secondSlab;

    public Integer getEmpNo() { return empNo; }
    public void setEmpNo(Integer empNo) { this.empNo = empNo; }

    public LocalDate getWorkDate() { return workDate; }
    public void setWorkDate(LocalDate workDate) { this.workDate = workDate; }

    public String getShift() { return shift; }
    public void setShift(String shift) { this.shift = shift; }

    public String getVesselNo() { return vesselNo; }
    public void setVesselNo(String vesselNo) { this.vesselNo = vesselNo; }

    public BigDecimal getFirstSlab() { return firstSlab; }
    public void setFirstSlab(BigDecimal firstSlab) { this.firstSlab = firstSlab; }

    public BigDecimal getSecondSlab() { return secondSlab; }
    public void setSecondSlab(BigDecimal secondSlab) { this.secondSlab = secondSlab; }
}
