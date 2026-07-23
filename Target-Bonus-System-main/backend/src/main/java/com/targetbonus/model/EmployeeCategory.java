package com.targetbonus.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "employee_categories")
public class EmployeeCategory {

    @Id
    private Integer empCat;

    @Column(length = 20)
    private String designation;

    public EmployeeCategory() {}

    public EmployeeCategory(Integer empCat, String designation) {
        this.empCat = empCat;
        this.designation = designation;
    }

    public Integer getEmpCat() { return empCat; }
    public void setEmpCat(Integer empCat) { this.empCat = empCat; }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
}
