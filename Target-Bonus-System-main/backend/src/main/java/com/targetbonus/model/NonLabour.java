package com.targetbonus.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

@Entity
@Table(name = "nonlabour_information")
public class NonLabour {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "employee_id", unique = true, nullable = false)
    private String employeeId;

    @NotBlank
    @Column(name = "employee_name", nullable = false)
    private String employeeName;

    private String role;

    @Column(name = "chosen_cargo")
    private String chosenCargo;

    @Column(name = "hours_worked")
    private Double hoursWorked;

    @Column(name = "full_tons")
    private Double fullTons;

    @Column(name = "slab_rate_1")
    private Double slabRate1;

    @Column(name = "slab_rate_2")
    private Double slabRate2;

    @Column(name = "slab_1_bonus")
    private Double slab1Bonus;

    @Column(name = "slab_2_bonus")
    private Double slab2Bonus;

    @Column(name = "total_payment")
    private Double totalPayment;

    @Column(name = "entry_date")
    private LocalDate entryDate;

    @ManyToOne
    @JoinColumn(name = "vessel_id")
    private Vessel vessel;

    // Constructors
    public NonLabour() {}

    public NonLabour(String employeeId, String employeeName, String role, Vessel vessel) {
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.role = role;
        this.vessel = vessel;
    }

    public NonLabour(String employeeId, String employeeName, String role, Vessel vessel,
                     Double hoursWorked, Double fullTons, Double slab1Bonus, Double slab2Bonus, Double totalPayment) {
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.role = role;
        this.vessel = vessel;
        this.hoursWorked = hoursWorked;
        this.fullTons = fullTons;
        this.slab1Bonus = slab1Bonus;
        this.slab2Bonus = slab2Bonus;
        this.totalPayment = totalPayment;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }

    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getChosenCargo() { return chosenCargo; }
    public void setChosenCargo(String chosenCargo) { this.chosenCargo = chosenCargo; }

    public Vessel getVessel() { return vessel; }
    public void setVessel(Vessel vessel) { this.vessel = vessel; }

    public Double getHoursWorked() { return hoursWorked; }
    public void setHoursWorked(Double hoursWorked) { this.hoursWorked = hoursWorked; }

    public Double getFullTons() { return fullTons; }
    public void setFullTons(Double fullTons) { this.fullTons = fullTons; }

    public Double getSlabRate1() { return slabRate1; }
    public void setSlabRate1(Double slabRate1) { this.slabRate1 = slabRate1; }

    public Double getSlabRate2() { return slabRate2; }
    public void setSlabRate2(Double slabRate2) { this.slabRate2 = slabRate2; }

    public Double getSlab1Bonus() { return slab1Bonus; }
    public void setSlab1Bonus(Double slab1Bonus) { this.slab1Bonus = slab1Bonus; }

    public Double getSlab2Bonus() { return slab2Bonus; }
    public void setSlab2Bonus(Double slab2Bonus) { this.slab2Bonus = slab2Bonus; }

    public Double getTotalPayment() { return totalPayment; }
    public void setTotalPayment(Double totalPayment) { this.totalPayment = totalPayment; }

    public LocalDate getEntryDate() { return entryDate; }
    public void setEntryDate(LocalDate entryDate) { this.entryDate = entryDate; }
}
