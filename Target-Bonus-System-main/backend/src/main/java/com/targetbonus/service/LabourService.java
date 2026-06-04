package com.targetbonus.service;

import com.targetbonus.model.Labour;
import com.targetbonus.repository.LabourRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LabourService {

    @Autowired
    private LabourRepository labourRepository;

    public List<Labour> getAllLabours() {
        return labourRepository.findAll();
    }

    public List<Labour> getLaboursByVessel(String vesselNumber) {
        return labourRepository.findByWorkingVessel(vesselNumber);
    }

    public Optional<Labour> getLabourById(String id) {
        return labourRepository.findById(id);
    }

    public Labour createLabour(Labour labour) {
        return labourRepository.save(labour);
    }

    public Labour updateLabour(String id, Labour labourDetails) {
        Optional<Labour> optionalLabour = labourRepository.findById(id);
        if (optionalLabour.isPresent()) {
            Labour labour = optionalLabour.get();
            labour.setEmployeeName(labourDetails.getEmployeeName());
            labour.setRole(labourDetails.getRole());
            labour.setWorkingVessel(labourDetails.getWorkingVessel());
            return labourRepository.save(labour);
        }
        throw new IllegalArgumentException("Labour not found with id: " + id);
    }

    public void deleteLabour(String id) {
        if (!labourRepository.existsById(id)) {
            throw new IllegalArgumentException("Labour not found with id: " + id);
        }
        labourRepository.deleteById(id);
    }
}
