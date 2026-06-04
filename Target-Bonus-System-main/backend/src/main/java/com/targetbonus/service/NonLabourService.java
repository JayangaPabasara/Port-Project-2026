package com.targetbonus.service;

import java.util.List;
import java.util.Optional;
import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.targetbonus.model.NonLabour;
import com.targetbonus.model.Vessel;
import com.targetbonus.repository.NonLabourRepository;
import com.targetbonus.repository.VesselRepository;

@Service
public class NonLabourService {

    @Autowired
    private NonLabourRepository nonLabourRepository;

    @Autowired
    private VesselRepository vesselRepository;

    public List<NonLabour> getAllNonLabours() {
        return nonLabourRepository.findAll();
    }

    public Optional<NonLabour> getNonLabourById(Long id) {
        return nonLabourRepository.findById(id);
    }

    public Optional<NonLabour> getByEmployeeId(String employeeId) {
        return nonLabourRepository.findByEmployeeId(employeeId);
    }

    public java.util.List<NonLabour> getNonLaboursByVessel(Long vesselId) {
        if (vesselId == null) return java.util.Collections.emptyList();
        return nonLabourRepository.findByVesselId(vesselId);
    }

    public NonLabour createNonLabour(String employeeId, String employeeName, String role, String chosenCargo,
                                     Long vesselId, Double hoursWorked, Double fullTons, 
                                     Double slabRate1, Double slabRate2, Double b1, Double b2, LocalDate entryDate) {
        if (nonLabourRepository.existsByEmployeeId(employeeId)) {
            throw new IllegalArgumentException("Non-Labour employee ID already exists: " + employeeId);
        }

        Vessel vessel = vesselId != null
                ? vesselRepository.findById(vesselId).orElse(null)
                : null;

        // Calculations
        double r1 = hoursWorked * slabRate1;
        double r2 = hoursWorked * slabRate2;
        double slab1Bonus = r2 - r1;
        double slab2Bonus = fullTons - r2;
        double totalPayment = (slab1Bonus * b1) + (slab2Bonus * b2);

        NonLabour nonLabour = new NonLabour();
        nonLabour.setEmployeeId(employeeId);
        nonLabour.setEmployeeName(employeeName);
        nonLabour.setRole(role);
        nonLabour.setChosenCargo(chosenCargo);
        nonLabour.setVessel(vessel);
        nonLabour.setHoursWorked(hoursWorked);
        nonLabour.setFullTons(fullTons);
        nonLabour.setSlabRate1(slabRate1);
        nonLabour.setSlabRate2(slabRate2);
        nonLabour.setSlab1Bonus(slab1Bonus);
        nonLabour.setSlab2Bonus(slab2Bonus);
        nonLabour.setTotalPayment(totalPayment);
        nonLabour.setEntryDate(entryDate);
        
        return nonLabourRepository.save(nonLabour);
    }

    public NonLabour updateNonLabour(Long id, String employeeId, String employeeName, String role, String chosenCargo,
                                     Long vesselId, Double hoursWorked, Double fullTons,
                                     Double slabRate1, Double slabRate2, Double b1, Double b2, LocalDate entryDate) {
        Optional<NonLabour> optionalNonLabour = nonLabourRepository.findById(id);
        if (optionalNonLabour.isEmpty()) {
            throw new IllegalArgumentException("Non-Labour employee not found with id: " + id);
        }

        NonLabour nonLabour = optionalNonLabour.get();

        if (!nonLabour.getEmployeeId().equals(employeeId) && nonLabourRepository.existsByEmployeeId(employeeId)) {
            throw new IllegalArgumentException("Non-Labour employee ID already exists: " + employeeId);
        }

        Vessel vessel = vesselId != null
                ? vesselRepository.findById(vesselId).orElse(null)
                : null;

        // Calculations
        double r1 = hoursWorked * slabRate1;
        double r2 = hoursWorked * slabRate2;
        double slab1Bonus = r2 - r1;
        double slab2Bonus = fullTons - r2;
        double totalPayment = (slab1Bonus * b1) + (slab2Bonus * b2);

        nonLabour.setEmployeeId(employeeId);
        nonLabour.setEmployeeName(employeeName);
        nonLabour.setRole(role);
        nonLabour.setChosenCargo(chosenCargo);
        nonLabour.setVessel(vessel);
        nonLabour.setHoursWorked(hoursWorked);
        nonLabour.setFullTons(fullTons);
        nonLabour.setSlabRate1(slabRate1);
        nonLabour.setSlabRate2(slabRate2);
        nonLabour.setSlab1Bonus(slab1Bonus);
        nonLabour.setSlab2Bonus(slab2Bonus);
        nonLabour.setTotalPayment(totalPayment);
        nonLabour.setEntryDate(entryDate);
        
        return nonLabourRepository.save(nonLabour);
    }

    public void deleteNonLabour(Long id) {
        if (!nonLabourRepository.existsById(id)) {
            throw new IllegalArgumentException("Non-Labour employee not found with id: " + id);
        }
        nonLabourRepository.deleteById(id);
    }
}
