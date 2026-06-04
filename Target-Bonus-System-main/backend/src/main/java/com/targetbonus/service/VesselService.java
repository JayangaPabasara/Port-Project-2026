package com.targetbonus.service;

import com.targetbonus.model.Vessel;
import com.targetbonus.repository.VesselRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class VesselService {

    @Autowired
    private VesselRepository vesselRepository;

    public List<Vessel> getAllVessels() {
        return vesselRepository.findAll();
    }

    public Optional<Vessel> getVesselById(Long id) {
        return vesselRepository.findById(id);
    }

    public Optional<Vessel> getVesselByVesselNumber(String vesselNumber) {
        return vesselRepository.findByVesselNumber(vesselNumber);
    }

    public Vessel createVessel(Vessel vessel) {
        if (vesselRepository.existsByVesselNumber(vessel.getVesselNumber())) {
            throw new IllegalArgumentException("Vessel number already exists: " + vessel.getVesselNumber());
        }
        return vesselRepository.save(vessel);
    }

    public Vessel updateVessel(Long id, Vessel vesselDetails) {
        Optional<Vessel> optionalVessel = vesselRepository.findById(id);
        if (optionalVessel.isPresent()) {
            Vessel vessel = optionalVessel.get();
            
            // Check if vessel number is being changed and if it already exists
            if (!vessel.getVesselNumber().equals(vesselDetails.getVesselNumber()) &&
                vesselRepository.existsByVesselNumber(vesselDetails.getVesselNumber())) {
                throw new IllegalArgumentException("Vessel number already exists: " + vesselDetails.getVesselNumber());
            }
            
            vessel.setVesselNumber(vesselDetails.getVesselNumber());
            vessel.setVesselName(vesselDetails.getVesselName());
            vessel.setArrivalDate(vesselDetails.getArrivalDate());
            vessel.setDepartureDate(vesselDetails.getDepartureDate());
            vessel.setTotalWeight(vesselDetails.getTotalWeight());
            return vesselRepository.save(vessel);
        }
        throw new IllegalArgumentException("Vessel not found with id: " + id);
    }

    public void deleteVessel(Long id) {
        if (!vesselRepository.existsById(id)) {
            throw new IllegalArgumentException("Vessel not found with id: " + id);
        }
        vesselRepository.deleteById(id);
    }
}
