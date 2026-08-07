package com.targetbonus.payload.response.export;

public class EmployeeExportRow {

    private int empNo;
    private String name;
    private int empCategory;
    private String serviceToken;
    private String payOffice;

    public EmployeeExportRow(int empNo, String name, int empCategory,
                              String serviceToken, String payOffice) {
        this.empNo = empNo;
        this.name = name;
        this.empCategory = empCategory;
        this.serviceToken = serviceToken;
        this.payOffice = payOffice;
    }

    public int getEmpNo() { return empNo; }
    public String getName() { return name; }
    public int getEmpCategory() { return empCategory; }
    public String getServiceToken() { return serviceToken; }
    public String getPayOffice() { return payOffice; }
}
