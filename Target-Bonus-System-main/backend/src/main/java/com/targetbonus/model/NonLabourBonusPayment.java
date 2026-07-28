package com.targetbonus.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "non_labour_bonus_payments",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"emp_no", "payment_month", "payment_year"}
    ))
public class NonLabourBonusPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "emp_no", nullable = false)
    private Integer empNo;

    @Column(name = "emp_name", length = 100)
    private String empName;

    @Column(name = "pay_office", length = 5)
    private String payOffice;

    @Column(name = "service_token", length = 10)
    private String serviceToken;

    @Column(name = "payment_month", nullable = false)
    private Integer paymentMonth;

    @Column(name = "payment_year", nullable = false)
    private Integer paymentYear;

    @Column(name = "sum_first_slab", precision = 12, scale = 2)
    private BigDecimal sumFirstSlab;

    @Column(name = "sum_second_slab", precision = 12, scale = 2)
    private BigDecimal sumSecondSlab;

    @Column(name = "slab1_bonus", precision = 12, scale = 2)
    private BigDecimal slab1Bonus;

    @Column(name = "slab2_bonus", precision = 12, scale = 2)
    private BigDecimal slab2Bonus;

    @Column(name = "grand_total", precision = 12, scale = 2)
    private BigDecimal grandTotal;

    @Column(name = "entry_count")
    private Integer entryCount;      // how many non-labour entries were included

    @Column(name = "calculated_at")
    private LocalDateTime calculatedAt;

    @Column(name = "calculated_by", length = 100)
    private String calculatedBy;     // username of who clicked Calculate

    @Column(name = "status", length = 20)
    private String status;           // "CALCULATED" | "APPROVED" | "PAID"

    @PrePersist
    protected void onCreate() {
        calculatedAt = LocalDateTime.now();
        if (status == null) status = "CALCULATED";
    }

    public NonLabourBonusPayment() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Integer getEmpNo() { return empNo; }
    public void setEmpNo(Integer empNo) { this.empNo = empNo; }

    public String getEmpName() { return empName; }
    public void setEmpName(String empName) { this.empName = empName; }

    public String getPayOffice() { return payOffice; }
    public void setPayOffice(String payOffice) { this.payOffice = payOffice; }

    public String getServiceToken() { return serviceToken; }
    public void setServiceToken(String serviceToken) { this.serviceToken = serviceToken; }

    public Integer getPaymentMonth() { return paymentMonth; }
    public void setPaymentMonth(Integer paymentMonth) { this.paymentMonth = paymentMonth; }

    public Integer getPaymentYear() { return paymentYear; }
    public void setPaymentYear(Integer paymentYear) { this.paymentYear = paymentYear; }

    public BigDecimal getSumFirstSlab() { return sumFirstSlab; }
    public void setSumFirstSlab(BigDecimal sumFirstSlab) { this.sumFirstSlab = sumFirstSlab; }

    public BigDecimal getSumSecondSlab() { return sumSecondSlab; }
    public void setSumSecondSlab(BigDecimal sumSecondSlab) { this.sumSecondSlab = sumSecondSlab; }

    public BigDecimal getSlab1Bonus() { return slab1Bonus; }
    public void setSlab1Bonus(BigDecimal slab1Bonus) { this.slab1Bonus = slab1Bonus; }

    public BigDecimal getSlab2Bonus() { return slab2Bonus; }
    public void setSlab2Bonus(BigDecimal slab2Bonus) { this.slab2Bonus = slab2Bonus; }

    public BigDecimal getGrandTotal() { return grandTotal; }
    public void setGrandTotal(BigDecimal grandTotal) { this.grandTotal = grandTotal; }

    public Integer getEntryCount() { return entryCount; }
    public void setEntryCount(Integer entryCount) { this.entryCount = entryCount; }

    public LocalDateTime getCalculatedAt() { return calculatedAt; }
    public void setCalculatedAt(LocalDateTime calculatedAt) { this.calculatedAt = calculatedAt; }

    public String getCalculatedBy() { return calculatedBy; }
    public void setCalculatedBy(String calculatedBy) { this.calculatedBy = calculatedBy; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
