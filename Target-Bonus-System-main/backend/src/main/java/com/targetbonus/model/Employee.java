package com.targetbonus.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "employees")
public class Employee {

    @Id
    private Integer empNo;

    @Column(length = 20)
    private String name;

    @Column(name = "emp_category")
    private Integer empCategory;

    @Column(name = "service_token", length = 10)
    private String serviceToken;

    @Column(name = "pay_office", length = 5)
    private String payOffice;

    public Employee() {}

    public Employee(Integer empNo, String name, Integer empCategory, String serviceToken, String payOffice) {
        this.empNo = empNo;
        this.name = name;
        this.empCategory = empCategory;
        this.serviceToken = serviceToken;
        this.payOffice = payOffice;
    }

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
