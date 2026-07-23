package com.targetbonus.payload.response;

import java.math.BigDecimal;

public class MonthlyReportRow {
    private Integer empNo;
    private String serviceNo;    // employees.service_token
    private BigDecimal amount;   // grand_total from labour_bonus_payments
    private String name;         // emp_name
    private String payOffice;    // pay_office

    public MonthlyReportRow() {}

    public MonthlyReportRow(Integer empNo, String serviceNo,
                             BigDecimal amount, String name, String payOffice) {
        this.empNo = empNo;
        this.serviceNo = serviceNo;
        this.amount = amount;
        this.name = name;
        this.payOffice = payOffice;
    }

    public Integer getEmpNo() { return empNo; }
    public void setEmpNo(Integer empNo) { this.empNo = empNo; }

    public String getServiceNo() { return serviceNo; }
    public void setServiceNo(String serviceNo) { this.serviceNo = serviceNo; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPayOffice() { return payOffice; }
    public void setPayOffice(String payOffice) { this.payOffice = payOffice; }
}
