package com.targetbonus.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "vessels")
public class Vessel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "vessel_number", unique = true, nullable = false)
    private String vesselNumber;

    @NotBlank
    @Column(name = "vessel_name", nullable = false)
    private String vesselName;

    @NotNull
    @Column(name = "arrival_date", nullable = false)
    private LocalDate arrivalDate;

    @Column(name = "departure_date")
    private LocalDate departureDate;

    @Column(name = "total_weight")
    private Double totalWeight;

    // Constructors
    public Vessel() {}

    public Vessel(String vesselNumber, String vesselName, LocalDate arrivalDate, LocalDate departureDate, Double totalWeight) {
        this.vesselNumber = vesselNumber;
        this.vesselName = vesselName;
        this.arrivalDate = arrivalDate;
        this.departureDate = departureDate;
        this.totalWeight = totalWeight;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getVesselNumber() { return vesselNumber; }
    public void setVesselNumber(String vesselNumber) { this.vesselNumber = vesselNumber; }

    public String getVesselName() { return vesselName; }
    public void setVesselName(String vesselName) { this.vesselName = vesselName; }

    public LocalDate getArrivalDate() { return arrivalDate; }
    public void setArrivalDate(LocalDate arrivalDate) { this.arrivalDate = arrivalDate; }

    public LocalDate getDepartureDate() { return departureDate; }
    public void setDepartureDate(LocalDate departureDate) { this.departureDate = departureDate; }

    public Double getTotalWeight() { return totalWeight; }
    public void setTotalWeight(Double totalWeight) { this.totalWeight = totalWeight; }

    public String getVesselNo() { return vesselNumber; }
}
