package com.targetbonus.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "manpower_entries",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"vessel_no", "gang_hatch_no", "date_worked", "shift", "shift_letter", "emp_no"}
    ))
public class ManpowerEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "vessel_no", length = 7, nullable = false)
    private String vesselNo;

    @Column(name = "gang_hatch_no", length = 10, nullable = false)
    private String gangHatchNo;

    @Column(name = "date_worked", nullable = false)
    private LocalDate dateWorked;

    @Column(name = "shift", length = 2, nullable = false)
    private String shift;

    @Column(name = "shift_letter", length = 1)
    private String shiftLetter;   // "A" or "B" — must match the vessel entry's shiftLetter

    @Column(name = "emp_no", nullable = false)
    private Integer empNo;

    @Column(name = "computer_no", length = 20)
    private String computerNo;

    @Column(name = "token_no", length = 10)
    private String tokenNo;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "processed_flag", length = 1)
    private String processedFlag;        // null = unprocessed, "P" = processed

    @Column(name = "processed_month")
    private Integer processedMonth;      // which month's payment included this entry

    @Column(name = "processed_year")
    private Integer processedYear;       // which year's payment included this entry

    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    @Column(name = "created_by", length = 100)
    private String createdBy;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public ManpowerEntry() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getVesselNo() { return vesselNo; }
    public void setVesselNo(String vesselNo) { this.vesselNo = vesselNo; }

    public String getGangHatchNo() { return gangHatchNo; }
    public void setGangHatchNo(String gangHatchNo) { this.gangHatchNo = gangHatchNo; }

    public LocalDate getDateWorked() { return dateWorked; }
    public void setDateWorked(LocalDate dateWorked) { this.dateWorked = dateWorked; }

    public String getShift() { return shift; }
    public void setShift(String shift) { this.shift = shift; }

    public String getShiftLetter() { return shiftLetter; }
    public void setShiftLetter(String shiftLetter) { this.shiftLetter = shiftLetter; }

    public Integer getEmpNo() { return empNo; }
    public void setEmpNo(Integer empNo) { this.empNo = empNo; }

    public String getComputerNo() { return computerNo; }
    public void setComputerNo(String computerNo) { this.computerNo = computerNo; }

    public String getTokenNo() { return tokenNo; }
    public void setTokenNo(String tokenNo) { this.tokenNo = tokenNo; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getProcessedFlag() { return processedFlag; }
    public void setProcessedFlag(String processedFlag) { this.processedFlag = processedFlag; }

    public Integer getProcessedMonth() { return processedMonth; }
    public void setProcessedMonth(Integer processedMonth) { this.processedMonth = processedMonth; }

    public Integer getProcessedYear() { return processedYear; }
    public void setProcessedYear(Integer processedYear) { this.processedYear = processedYear; }

    public LocalDateTime getProcessedAt() { return processedAt; }
    public void setProcessedAt(LocalDateTime processedAt) { this.processedAt = processedAt; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
}
