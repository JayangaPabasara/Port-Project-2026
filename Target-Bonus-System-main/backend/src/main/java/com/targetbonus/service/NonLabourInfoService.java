package com.targetbonus.service;

import com.targetbonus.model.NonLabourInfo;
import com.targetbonus.model.Vessel;
import com.targetbonus.payload.dto.EmployeeLookupDTO;
import com.targetbonus.repository.NonLabourInfoRepository;
import com.targetbonus.repository.VesselRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class NonLabourInfoService {

    @Autowired
    private NonLabourInfoRepository nonLabourInfoRepository;

    @Autowired
    private VesselRepository vesselRepository;

    public List<NonLabourInfo> getAllNonLabourInfo() {
        return nonLabourInfoRepository.findAll();
    }

    public Optional<NonLabourInfo> getNonLabourInfoById(Long id) {
        return nonLabourInfoRepository.findById(id);
    }

    public Optional<NonLabourInfo> getNonLabourInfoByComputerNo(String computerNo) {
        return nonLabourInfoRepository.findByComputerNo(computerNo);
    }

    public List<NonLabourInfo> getNonLabourInfoByVesselId(Long vesselId) {
        return nonLabourInfoRepository.findByVesselId(vesselId);
    }

    public NonLabourInfo createNonLabourInfo(NonLabourInfo nonLabourInfo) {
        // Validate that vessel exists
        Optional<Vessel> vessel = vesselRepository.findById(nonLabourInfo.getVessel().getId());
        if (!vessel.isPresent()) {
            throw new IllegalArgumentException("Vessel not found with ID: " + nonLabourInfo.getVessel().getId());
        }

        // Check if computer number already exists
        if (nonLabourInfoRepository.existsByComputerNo(nonLabourInfo.getComputerNo())) {
            throw new IllegalArgumentException("Computer No already exists: " + nonLabourInfo.getComputerNo());
        }

        nonLabourInfo.setVessel(vessel.get());
        return nonLabourInfoRepository.save(nonLabourInfo);
    }

    public NonLabourInfo updateNonLabourInfo(Long id, NonLabourInfo nonLabourInfoDetails) {
        Optional<NonLabourInfo> optionalNonLabourInfo = nonLabourInfoRepository.findById(id);
        if (!optionalNonLabourInfo.isPresent()) {
            throw new IllegalArgumentException("Non-Labour Info not found with ID: " + id);
        }

        NonLabourInfo nonLabourInfo = optionalNonLabourInfo.get();

        // Check if computer number is being changed and if it already exists
        if (!nonLabourInfo.getComputerNo().equals(nonLabourInfoDetails.getComputerNo()) &&
            nonLabourInfoRepository.existsByComputerNo(nonLabourInfoDetails.getComputerNo())) {
            throw new IllegalArgumentException("Computer No already exists: " + nonLabourInfoDetails.getComputerNo());
        }

        // Validate that vessel exists
        Optional<Vessel> vessel = vesselRepository.findById(nonLabourInfoDetails.getVessel().getId());
        if (!vessel.isPresent()) {
            throw new IllegalArgumentException("Vessel not found with ID: " + nonLabourInfoDetails.getVessel().getId());
        }

        nonLabourInfo.setComputerNo(nonLabourInfoDetails.getComputerNo());
        nonLabourInfo.setName(nonLabourInfoDetails.getName());
        nonLabourInfo.setDesignation(nonLabourInfoDetails.getDesignation());
        nonLabourInfo.setVessel(vessel.get());

        return nonLabourInfoRepository.save(nonLabourInfo);
    }

    public void deleteNonLabourInfo(Long id) {
        if (!nonLabourInfoRepository.existsById(id)) {
            throw new IllegalArgumentException("Non-Labour Info not found with ID: " + id);
        }
        nonLabourInfoRepository.deleteById(id);
    }

    public List<EmployeeLookupDTO> getAllEmployeesForLookup() {
        return nonLabourInfoRepository.findAll().stream()
                .map(employee -> new EmployeeLookupDTO(employee.getId(), employee.getComputerNo(), employee.getName()))
                .collect(Collectors.toList());
    }
}
