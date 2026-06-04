package com.targetbonus.service;

import com.targetbonus.model.CargoType;
import com.targetbonus.model.User;
import com.targetbonus.payload.request.CargoTypeRequest;
import com.targetbonus.repository.CargoTypeRepository;
import com.targetbonus.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class CargoTypeService {

    @Autowired
    private CargoTypeRepository cargoTypeRepository;

    @Autowired
    private UserRepository userRepository;

    public List<CargoType> getAllCargoTypes() {
        return cargoTypeRepository.findAll();
    }

    public List<CargoType> getActiveCargoTypes() {
        return cargoTypeRepository.findByIsActiveTrue();
    }

    public Optional<CargoType> getCargoTypeById(Long id) {
        return cargoTypeRepository.findById(id);
    }

    public Optional<CargoType> getCargoTypeByCode(String cargoCode) {
        return cargoTypeRepository.findByCargoCode(cargoCode);
    }

    public CargoType createCargoType(CargoTypeRequest request, String username) {
        // Check if cargo code already exists
        if (cargoTypeRepository.existsByCargoCode(request.getCargoCode())) {
            throw new IllegalArgumentException("Cargo code already exists: " + request.getCargoCode());
        }

        User createdBy = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));

        CargoType cargoType = new CargoType();
        cargoType.setCargoCode(request.getCargoCode());
        cargoType.setDescription(request.getDescription());
        cargoType.setEmployeeGroup(request.getEmployeeGroup());
        cargoType.setIsActive(request.getIsActive() != null ? request.getIsActive() : true);
        cargoType.setCreatedBy(createdBy);

        return cargoTypeRepository.save(cargoType);
    }

    public CargoType updateCargoType(Long id, CargoTypeRequest request) {
        CargoType cargoType = cargoTypeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cargo type not found with id: " + id));

        // Check if cargo code is being changed and if new code already exists
        if (!cargoType.getCargoCode().equals(request.getCargoCode()) &&
            cargoTypeRepository.existsByCargoCode(request.getCargoCode())) {
            throw new IllegalArgumentException("Cargo code already exists: " + request.getCargoCode());
        }

        cargoType.setCargoCode(request.getCargoCode());
        cargoType.setDescription(request.getDescription());
        cargoType.setEmployeeGroup(request.getEmployeeGroup());
        if (request.getIsActive() != null) {
            cargoType.setIsActive(request.getIsActive());
        }

        return cargoTypeRepository.save(cargoType);
    }

    public void deleteCargoType(Long id) {
        if (!cargoTypeRepository.existsById(id)) {
            throw new IllegalArgumentException("Cargo type not found with id: " + id);
        }
        cargoTypeRepository.deleteById(id);
    }

    public CargoType toggleActiveStatus(Long id) {
        CargoType cargoType = cargoTypeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cargo type not found with id: " + id));
        cargoType.setIsActive(!cargoType.getIsActive());
        return cargoTypeRepository.save(cargoType);
    }
}

