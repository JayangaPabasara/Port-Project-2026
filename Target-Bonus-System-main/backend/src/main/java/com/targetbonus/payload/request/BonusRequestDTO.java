package com.targetbonus.payload.request;

import java.math.BigDecimal;
import java.time.LocalDate;

public class BonusRequestDTO {

    private String employeeId;
    private BigDecimal targetPer8Hrs;
    private BigDecimal actualTonnage;
    private Integer excessMinutes;
    private LocalDate workDate;
    private Long cargoTypeId;
    private Long cargoId;

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }

    public BigDecimal getTargetPer8Hrs() { return targetPer8Hrs; }
    public void setTargetPer8Hrs(BigDecimal targetPer8Hrs) { this.targetPer8Hrs = targetPer8Hrs; }

    public BigDecimal getActualTonnage() { return actualTonnage; }
    public void setActualTonnage(BigDecimal actualTonnage) { this.actualTonnage = actualTonnage; }

    public Integer getExcessMinutes() { return excessMinutes; }
    public void setExcessMinutes(Integer excessMinutes) { this.excessMinutes = excessMinutes; }

    public LocalDate getWorkDate() { return workDate; }
    public void setWorkDate(LocalDate workDate) { this.workDate = workDate; }

    public Long getCargoTypeId() { return cargoTypeId; }
    public void setCargoTypeId(Long cargoTypeId) { this.cargoTypeId = cargoTypeId; }

    public Long getCargoId() { return cargoId; }
    public void setCargoId(Long cargoId) { this.cargoId = cargoId; }
}
