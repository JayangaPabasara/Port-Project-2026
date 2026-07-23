package com.targetbonus.payload.response;

import java.math.BigDecimal;
import java.util.List;

public class LabourPaymentResult {
    private Integer empNo;
    private String employeeName;
    private String payOffice;
    private int month;
    private int year;
    private List<LabourShiftRow> shifts;
    private BigDecimal sumFirst;
    private BigDecimal sumSecond;
    private BigDecimal slab1Bonus;
    private BigDecimal slab2Bonus;
    private BigDecimal grandTotal;

    public LabourPaymentResult() {}

    public Integer getEmpNo() { return empNo; }
    public void setEmpNo(Integer empNo) { this.empNo = empNo; }

    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }

    public String getPayOffice() { return payOffice; }
    public void setPayOffice(String payOffice) { this.payOffice = payOffice; }

    public int getMonth() { return month; }
    public void setMonth(int month) { this.month = month; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public List<LabourShiftRow> getShifts() { return shifts; }
    public void setShifts(List<LabourShiftRow> shifts) { this.shifts = shifts; }

    public BigDecimal getSumFirst() { return sumFirst; }
    public void setSumFirst(BigDecimal sumFirst) { this.sumFirst = sumFirst; }

    public BigDecimal getSumSecond() { return sumSecond; }
    public void setSumSecond(BigDecimal sumSecond) { this.sumSecond = sumSecond; }

    public BigDecimal getSlab1Bonus() { return slab1Bonus; }
    public void setSlab1Bonus(BigDecimal slab1Bonus) { this.slab1Bonus = slab1Bonus; }

    public BigDecimal getSlab2Bonus() { return slab2Bonus; }
    public void setSlab2Bonus(BigDecimal slab2Bonus) { this.slab2Bonus = slab2Bonus; }

    public BigDecimal getGrandTotal() { return grandTotal; }
    public void setGrandTotal(BigDecimal grandTotal) { this.grandTotal = grandTotal; }
}
