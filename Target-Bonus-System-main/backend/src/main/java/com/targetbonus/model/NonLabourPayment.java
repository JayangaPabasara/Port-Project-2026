package com.targetbonus.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "nonlabour_payments")
public class NonLabourPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_id")
    private Long paymentId;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "non_labour_id", nullable = false)
    private NonLabour nonLabour;

    @NotNull
    @Column(name = "hutch_count", nullable = false)
    private Integer hutchCount;

    @NotNull
    @Column(precision = 15, scale = 2, nullable = false)
    private BigDecimal amount;

    @NotNull
    @Column(name = "payment_date", nullable = false)
    private LocalDate paymentDate;

    @Column(name = "payment_month", length = 7)
    private String paymentMonth; // Format: YYYY-MM (e.g., 2026-01)

    @Column(name = "bonus_b1", precision = 10, scale = 2)
    private BigDecimal bonusB1 = BigDecimal.valueOf(0.50); // Quantum of Bonus B1 = Rs. 0.50

    @Column(name = "bonus_b2", precision = 10, scale = 2)
    private BigDecimal bonusB2 = BigDecimal.valueOf(0.75); // Quantum of Bonus B2 = Rs. 0.75

    @Column(name = "grand_total_bonus", precision = 15, scale = 2)
    private BigDecimal grandTotalBonus; // Final Payout - Grand Total Bonus

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Constructors
    public NonLabourPayment() {}

    public NonLabourPayment(NonLabour nonLabour, Integer hutchCount, BigDecimal amount, LocalDate paymentDate) {
        this.nonLabour = nonLabour;
        this.hutchCount = hutchCount;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.bonusB1 = BigDecimal.valueOf(0.50);
        this.bonusB2 = BigDecimal.valueOf(0.75);
    }

    // Getters and Setters
    public Long getPaymentId() { return paymentId; }
    public void setPaymentId(Long paymentId) { this.paymentId = paymentId; }

    public NonLabour getNonLabour() { return nonLabour; }
    public void setNonLabour(NonLabour nonLabour) { this.nonLabour = nonLabour; }

    public Integer getHutchCount() { return hutchCount; }
    public void setHutchCount(Integer hutchCount) { this.hutchCount = hutchCount; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public LocalDate getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }

    public String getPaymentMonth() { return paymentMonth; }
    public void setPaymentMonth(String paymentMonth) { this.paymentMonth = paymentMonth; }

    public BigDecimal getBonusB1() { return bonusB1; }
    public void setBonusB1(BigDecimal bonusB1) { this.bonusB1 = bonusB1; }

    public BigDecimal getBonusB2() { return bonusB2; }
    public void setBonusB2(BigDecimal bonusB2) { this.bonusB2 = bonusB2; }

    public BigDecimal getGrandTotalBonus() { return grandTotalBonus; }
    public void setGrandTotalBonus(BigDecimal grandTotalBonus) { this.grandTotalBonus = grandTotalBonus; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}

