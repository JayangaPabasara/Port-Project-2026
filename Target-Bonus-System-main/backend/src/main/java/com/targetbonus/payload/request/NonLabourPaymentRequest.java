package com.targetbonus.payload.request;

import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

public class NonLabourPaymentRequest {

    private String employeeId;
    private String cargoCode;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate paymentDate;

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }

    public String getCargoCode() { return cargoCode; }
    public void setCargoCode(String cargoCode) { this.cargoCode = cargoCode; }

    public LocalDate getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }
}
