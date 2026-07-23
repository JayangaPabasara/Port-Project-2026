package com.targetbonus.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "rate_files")
public class RateFile {

    @Id
    private Integer cargoCode;

    @Column(name = "cargo_details", length = 30)
    private String cargoDetails;

    @Column(precision = 5, scale = 2)
    private BigDecimal target1;

    @Column(precision = 5, scale = 2)
    private BigDecimal target2;

    public RateFile() {}

    public RateFile(Integer cargoCode, String cargoDetails, BigDecimal target1, BigDecimal target2) {
        this.cargoCode = cargoCode;
        this.cargoDetails = cargoDetails;
        this.target1 = target1;
        this.target2 = target2;
    }

    public Integer getCargoCode() { return cargoCode; }
    public void setCargoCode(Integer cargoCode) { this.cargoCode = cargoCode; }

    public String getCargoDetails() { return cargoDetails; }
    public void setCargoDetails(String cargoDetails) { this.cargoDetails = cargoDetails; }

    public BigDecimal getTarget1() { return target1; }
    public void setTarget1(BigDecimal target1) { this.target1 = target1; }

    public BigDecimal getTarget2() { return target2; }
    public void setTarget2(BigDecimal target2) { this.target2 = target2; }
}
