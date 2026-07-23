package com.targetbonus.payload.request;

import java.math.BigDecimal;

public class RateFileRequest {
    private Integer cargoCode;
    private String cargoDetails;
    private BigDecimal target1;
    private BigDecimal target2;

    public RateFileRequest() {}

    public Integer getCargoCode() { return cargoCode; }
    public void setCargoCode(Integer cargoCode) { this.cargoCode = cargoCode; }

    public String getCargoDetails() { return cargoDetails; }
    public void setCargoDetails(String cargoDetails) { this.cargoDetails = cargoDetails; }

    public BigDecimal getTarget1() { return target1; }
    public void setTarget1(BigDecimal target1) { this.target1 = target1; }

    public BigDecimal getTarget2() { return target2; }
    public void setTarget2(BigDecimal target2) { this.target2 = target2; }
}
