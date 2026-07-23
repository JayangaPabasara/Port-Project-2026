package com.targetbonus.payload.request;

public class EmployeeRequest {
    private Integer empNo;
    private String name;
    private Integer empCategory;
    private String serviceToken;
    private String payOffice;

    public EmployeeRequest() {}

    public Integer getEmpNo() { return empNo; }
    public void setEmpNo(Integer empNo) { this.empNo = empNo; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getEmpCategory() { return empCategory; }
    public void setEmpCategory(Integer empCategory) { this.empCategory = empCategory; }

    public String getServiceToken() { return serviceToken; }
    public void setServiceToken(String serviceToken) { this.serviceToken = serviceToken; }

    public String getPayOffice() { return payOffice; }
    public void setPayOffice(String payOffice) { this.payOffice = payOffice; }
}
