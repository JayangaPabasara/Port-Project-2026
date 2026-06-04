package com.targetbonus.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "non_labour_info")
public class NonLabourInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "computer_no", nullable = false)
    private String computerNo;

    @NotBlank
    @Column(name = "name", nullable = false)
    private String name;

    @NotBlank
    @Column(name = "designation", nullable = false)
    private String designation;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "vessel_id", nullable = false)
    private Vessel vessel;

    // Constructors
    public NonLabourInfo() {}

    public NonLabourInfo(String computerNo, String name, String designation, Vessel vessel) {
        this.computerNo = computerNo;
        this.name = name;
        this.designation = designation;
        this.vessel = vessel;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getComputerNo() {
        return computerNo;
    }

    public void setComputerNo(String computerNo) {
        this.computerNo = computerNo;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public Vessel getVessel() {
        return vessel;
    }

    public void setVessel(Vessel vessel) {
        this.vessel = vessel;
    }
}
