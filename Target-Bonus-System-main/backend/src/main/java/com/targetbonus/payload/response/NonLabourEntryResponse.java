package com.targetbonus.payload.response;

import com.targetbonus.model.Employee;
import com.targetbonus.model.NonLabourEntry;

import java.math.BigDecimal;
import java.time.LocalDate;

public class NonLabourEntryResponse {

    private Long id;
    private Integer empNo;
    private String empName;
    private String serviceToken;
    private LocalDate workDate;
    private String shift;
    private String vesselNo;
    private BigDecimal firstSlab;
    private BigDecimal secondSlab;
    private BigDecimal bonusAmount;
    private String processedFlag;

    public static NonLabourEntryResponse fromEntry(NonLabourEntry e, Employee emp) {
        NonLabourEntryResponse r = new NonLabourEntryResponse();
        r.setId(e.getId());
        r.setEmpNo(e.getEmpNo());
        r.setEmpName(emp != null ? emp.getName() : "");
        r.setServiceToken(emp != null ? emp.getServiceToken() : "");
        r.setWorkDate(e.getWorkDate());
        r.setShift(e.getShift());
        r.setVesselNo(e.getVesselNo());
        r.setFirstSlab(e.getFirstSlab());
        r.setSecondSlab(e.getSecondSlab());
        r.setBonusAmount(e.getBonusAmount());
        r.setProcessedFlag(e.getProcessedFlag());
        return r;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Integer getEmpNo() { return empNo; }
    public void setEmpNo(Integer empNo) { this.empNo = empNo; }

    public String getEmpName() { return empName; }
    public void setEmpName(String empName) { this.empName = empName; }

    public String getServiceToken() { return serviceToken; }
    public void setServiceToken(String serviceToken) { this.serviceToken = serviceToken; }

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

    public BigDecimal getBonusAmount() { return bonusAmount; }
    public void setBonusAmount(BigDecimal bonusAmount) { this.bonusAmount = bonusAmount; }

    public String getProcessedFlag() { return processedFlag; }
    public void setProcessedFlag(String processedFlag) { this.processedFlag = processedFlag; }
}
