package com.targetbonus.payload.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PaymentGenerationResponse {

    private String paymentType;
    private Long paymentId;
    private String employeeId;
    private String vesselNumber;
    private String cargoCode;
    private BigDecimal amount;
    private LocalDate paymentDate;

    public PaymentGenerationResponse() {}

    public PaymentGenerationResponse(String paymentType, Long paymentId, String employeeId,
                                     String vesselNumber, String cargoCode,
                                     BigDecimal amount, LocalDate paymentDate) {
        this.paymentType = paymentType;
        this.paymentId = paymentId;
        this.employeeId = employeeId;
        this.vesselNumber = vesselNumber;
        this.cargoCode = cargoCode;
        this.amount = amount;
        this.paymentDate = paymentDate;
    }

    public String getPaymentType() { return paymentType; }
    public void setPaymentType(String paymentType) { this.paymentType = paymentType; }

    public Long getPaymentId() { return paymentId; }
    public void setPaymentId(Long paymentId) { this.paymentId = paymentId; }

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }

    public String getVesselNumber() { return vesselNumber; }
    public void setVesselNumber(String vesselNumber) { this.vesselNumber = vesselNumber; }

    public String getCargoCode() { return cargoCode; }
    public void setCargoCode(String cargoCode) { this.cargoCode = cargoCode; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public LocalDate getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }
}
