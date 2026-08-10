package com.targetbonus.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "non_labour_entries",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_non_labour_entry",
        columnNames = {"emp_no", "work_date", "shift"}
    ))
public class NonLabourEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "emp_no", nullable = false)
    private Integer empNo;

    @Column(name = "work_date", nullable = false)
    private LocalDate workDate;

    // 'D' = Day, 'N' = Night, 'DN' = combined Day & Night — see
    // NonLabourEntryService for the D/N/DN mutual-exclusion rule.
    @Column(name = "shift", length = 2, nullable = false)
    private String shift = "D";

    @Column(name = "vessel_no", length = 20)
    private String vesselNo;

    @Column(name = "first_slab", precision = 10, scale = 2, nullable = false)
    private BigDecimal firstSlab;

    @Column(name = "second_slab", precision = 10, scale = 2, nullable = false)
    private BigDecimal secondSlab;

    @Column(name = "bonus_amount", precision = 10, scale = 2)
    private BigDecimal bonusAmount;

    @Column(name = "processed_flag", length = 1)
    private String processedFlag;

    @Column(name = "processed_month")
    private Integer processedMonth;

    @Column(name = "processed_year")
    private Integer processedYear;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by", length = 100)
    private String createdBy;

    public NonLabourEntry() {}

    // bonusAmount is no longer computed here — an @Entity can't @Autowired the
    // rate-lookup service, and the multipliers are now admin-editable via
    // BonusRateSettingsService. NonLabourEntryService.create() sets
    // bonusAmount using the current rates before saving, so this stays in
    // sync with the editable rates instead of a stale hard-coded value.
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Integer getEmpNo() { return empNo; }
    public void setEmpNo(Integer empNo) { this.empNo = empNo; }

    public LocalDate getWorkDate() { return workDate; }
    public void setWorkDate(LocalDate workDate) { this.workDate = workDate; }

    public String getShift() { return shift; }
    public void setShift(String shift) { this.shift = shift; }

    public String getVesselNo() { return vesselNo; }
    public void setVesselNo(String vesselNo) { this.vesselNo = vesselNo; }

    public BigDecimal getFirstSlab() { return firstSlab; }
    public void setFirstSlab(BigDecimal firstSlab) { this.firstSlab = firstSlab; }

    public BigDecimal getSecondSlab() { return secondSlab; }
    public void setSecondSlab(BigDecimal secondSlab) { this.secondSlab = secondSlab; }

    public BigDecimal getBonusAmount() { return bonusAmount; }
    public void setBonusAmount(BigDecimal bonusAmount) { this.bonusAmount = bonusAmount; }

    public String getProcessedFlag() { return processedFlag; }
    public void setProcessedFlag(String processedFlag) { this.processedFlag = processedFlag; }

    public Integer getProcessedMonth() { return processedMonth; }
    public void setProcessedMonth(Integer processedMonth) { this.processedMonth = processedMonth; }

    public Integer getProcessedYear() { return processedYear; }
    public void setProcessedYear(Integer processedYear) { this.processedYear = processedYear; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
}
