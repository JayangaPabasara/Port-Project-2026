package com.targetbonus.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "vessel_entries",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"vessel_no", "gang_hatch_no", "date_worked", "shift", "shift_letter"}
    ))
public class VesselEntry {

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

    @Column(name = "shift_letter", length = 1, nullable = false)
    private String shiftLetter;   // "A" or "B" — identifies the work gang/section

    @Column(name = "vessel_name", length = 20)
    private String vesselName;

    @Column(name = "work_point", length = 6)
    private String workPoint;

    @Column(name = "actual_start_time")
    private LocalTime actualStartTime;

    @Column(name = "actual_stop_time")
    private LocalTime actualStopTime;

    @Column(name = "detention")
    private Integer detention;

    @Column(name = "cargo_code")
    private Integer cargoCode;

    @Column(name = "cargo_details", length = 20)
    private String cargoDetails;

    @Column(name = "tonnage", precision = 8, scale = 2)
    private BigDecimal tonnage;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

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

    public VesselEntry() {}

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

    public String getVesselName() { return vesselName; }
    public void setVesselName(String vesselName) { this.vesselName = vesselName; }

    public String getWorkPoint() { return workPoint; }
    public void setWorkPoint(String workPoint) { this.workPoint = workPoint; }

    public LocalTime getActualStartTime() { return actualStartTime; }
    public void setActualStartTime(LocalTime actualStartTime) { this.actualStartTime = actualStartTime; }

    public LocalTime getActualStopTime() { return actualStopTime; }
    public void setActualStopTime(LocalTime actualStopTime) { this.actualStopTime = actualStopTime; }

    public Integer getDetention() { return detention; }
    public void setDetention(Integer detention) { this.detention = detention; }

    public Integer getCargoCode() { return cargoCode; }
    public void setCargoCode(Integer cargoCode) { this.cargoCode = cargoCode; }

    public String getCargoDetails() { return cargoDetails; }
    public void setCargoDetails(String cargoDetails) { this.cargoDetails = cargoDetails; }

    public BigDecimal getTonnage() { return tonnage; }
    public void setTonnage(BigDecimal tonnage) { this.tonnage = tonnage; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
}
