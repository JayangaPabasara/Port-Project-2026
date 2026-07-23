package com.targetbonus.payload.request;

public class EmployeeCategoryRequest {
    private Integer empCat;
    private String designation;

    public EmployeeCategoryRequest() {}

    public Integer getEmpCat() { return empCat; }
    public void setEmpCat(Integer empCat) { this.empCat = empCat; }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
}
