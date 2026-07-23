package com.targetbonus.payload.response;

public class EmployeeSearchResult {
    private Integer empNo;
    private String name;
    private Integer empCategory;
    private String designation;
    private String serviceToken;

    public EmployeeSearchResult() {}

    public EmployeeSearchResult(Integer empNo, String name, Integer empCategory, String designation, String serviceToken) {
        this.empNo = empNo;
        this.name = name;
        this.empCategory = empCategory;
        this.designation = designation;
        this.serviceToken = serviceToken;
    }

    public Integer getEmpNo() { return empNo; }
    public void setEmpNo(Integer empNo) { this.empNo = empNo; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getEmpCategory() { return empCategory; }
    public void setEmpCategory(Integer empCategory) { this.empCategory = empCategory; }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }

    public String getServiceToken() { return serviceToken; }
    public void setServiceToken(String serviceToken) { this.serviceToken = serviceToken; }
}
