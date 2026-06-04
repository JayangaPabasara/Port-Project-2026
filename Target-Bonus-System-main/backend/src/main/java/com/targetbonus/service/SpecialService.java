package com.targetbonus.service;

import com.targetbonus.model.Special;
import com.targetbonus.model.Vessel;
import com.targetbonus.repository.SpecialRepository;
import com.targetbonus.repository.VesselRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SpecialService {

    @Autowired
    private SpecialRepository specialRepository;

    @Autowired
    private VesselRepository vesselRepository;

    public List<Special> getAllSpecials() {
        return specialRepository.findAll();
    }

    public Optional<Special> getSpecialById(Long id) {
        return specialRepository.findById(id);
    }

    public Special createSpecial(Special special) {
        if (specialRepository.existsByItemCode(special.getItemCode())) {
            throw new IllegalArgumentException("Special item code already exists");
        }
        return specialRepository.save(special);
    }

    public Special updateSpecial(Long id, Special specialDetails) {
        Optional<Special> optionalSpecial = specialRepository.findById(id);
        if (optionalSpecial.isPresent()) {
            Special special = optionalSpecial.get();

            // Check if item code is being changed and if it already exists
            if (!special.getItemCode().equals(specialDetails.getItemCode()) &&
                specialRepository.existsByItemCode(specialDetails.getItemCode())) {
                throw new IllegalArgumentException("Special item code already exists");
            }

            special.setItemCode(specialDetails.getItemCode());
            special.setDescription(specialDetails.getDescription());
            special.setVessel(specialDetails.getVessel());

            return specialRepository.save(special);
        } else {
            throw new IllegalArgumentException("Special not found with id: " + id);
        }
    }

    public void deleteSpecial(Long id) {
        if (!specialRepository.existsById(id)) {
            throw new IllegalArgumentException("Special not found with id: " + id);
        }
        specialRepository.deleteById(id);
    }

    public Optional<Vessel> getVesselById(Long vesselId) {
        return vesselRepository.findById(vesselId);
    }

    public List<Vessel> getAllVessels() {
        return vesselRepository.findAll();
    }
}
