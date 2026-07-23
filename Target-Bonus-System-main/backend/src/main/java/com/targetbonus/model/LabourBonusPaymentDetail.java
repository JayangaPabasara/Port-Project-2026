package com.targetbonus.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "labour_bonus_payment_details")
public class LabourBonusPaymentDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "payment_id", nullable = false)
    private Long paymentId;           // FK to labour_bonus_payments.id

    @Column(name = "manpower_entry_id")
    private Long manpowerEntryId;     // FK to manpower_entries.id (for audit)

    @Column(name = "vessel_key", length = 50)
    private String vesselKey;         // e.g. "25-4499 03 12/07/2026D"

    @Column(name = "date_worked")
    private LocalDate dateWorked;

    @Column(name = "shift", length = 1)
    private String shift;

    @Column(name = "cargo_code")
    private Integer cargoCode;

    @Column(name = "tonnage", precision = 10, scale = 2)
    private BigDecimal tonnage;

    @Column(name = "total_time", precision = 10, scale = 2)
    private BigDecimal totalTime;

    @Column(name = "target_rate", precision = 6, scale = 2)
    private BigDecimal targetRate;

    @Column(name = "actual_rate", precision = 10, scale = 2)
    private BigDecimal actualRate;

    @Column(name = "first_val", precision = 12, scale = 4)
    private BigDecimal firstVal;

    @Column(name = "second_val", precision = 12, scale = 4)
    private BigDecimal secondVal;

    public LabourBonusPaymentDetail() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPaymentId() { return paymentId; }
    public void setPaymentId(Long paymentId) { this.paymentId = paymentId; }

    public Long getManpowerEntryId() { return manpowerEntryId; }
    public void setManpowerEntryId(Long manpowerEntryId) { this.manpowerEntryId = manpowerEntryId; }

    public String getVesselKey() { return vesselKey; }
    public void setVesselKey(String vesselKey) { this.vesselKey = vesselKey; }

    public LocalDate getDateWorked() { return dateWorked; }
    public void setDateWorked(LocalDate dateWorked) { this.dateWorked = dateWorked; }

    public String getShift() { return shift; }
    public void setShift(String shift) { this.shift = shift; }

    public Integer getCargoCode() { return cargoCode; }
    public void setCargoCode(Integer cargoCode) { this.cargoCode = cargoCode; }

    public BigDecimal getTonnage() { return tonnage; }
    public void setTonnage(BigDecimal tonnage) { this.tonnage = tonnage; }

    public BigDecimal getTotalTime() { return totalTime; }
    public void setTotalTime(BigDecimal totalTime) { this.totalTime = totalTime; }

    public BigDecimal getTargetRate() { return targetRate; }
    public void setTargetRate(BigDecimal targetRate) { this.targetRate = targetRate; }

    public BigDecimal getActualRate() { return actualRate; }
    public void setActualRate(BigDecimal actualRate) { this.actualRate = actualRate; }

    public BigDecimal getFirstVal() { return firstVal; }
    public void setFirstVal(BigDecimal firstVal) { this.firstVal = firstVal; }

    public BigDecimal getSecondVal() { return secondVal; }
    public void setSecondVal(BigDecimal secondVal) { this.secondVal = secondVal; }
}
