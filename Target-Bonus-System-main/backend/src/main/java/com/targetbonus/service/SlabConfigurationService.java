package com.targetbonus.service;

import com.targetbonus.model.CargoType;
import com.targetbonus.model.SlabConfiguration;
import com.targetbonus.payload.request.SlabConfigurationRequest;
import com.targetbonus.repository.CargoTypeRepository;
import com.targetbonus.repository.SlabConfigurationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class SlabConfigurationService {

    @Autowired
    private SlabConfigurationRepository slabConfigurationRepository;

    @Autowired
    private CargoTypeRepository cargoTypeRepository;

    public List<SlabConfiguration> getAllSlabs() {
        return slabConfigurationRepository.findAll();
    }

    public List<SlabConfiguration> getSlabsByCargoType(Long cargoTypeId) {
        CargoType cargoType = cargoTypeRepository.findById(cargoTypeId)
                .orElseThrow(() -> new IllegalArgumentException("Cargo type not found with id: " + cargoTypeId));
        return slabConfigurationRepository.findByCargoTypeAndIsActiveTrueOrderBySlabOrderAsc(cargoType);
    }

    public Optional<SlabConfiguration> getSlabById(Long id) {
        return slabConfigurationRepository.findById(id);
    }

    public SlabConfiguration createSlab(SlabConfigurationRequest request) {
        CargoType cargoType = cargoTypeRepository.findById(request.getCargoTypeId())
                .orElseThrow(() -> new IllegalArgumentException("Cargo type not found with id: " + request.getCargoTypeId()));

        // Check if slab order already exists for this cargo type
        if (slabConfigurationRepository.existsByCargoTypeAndSlabOrder(cargoType, request.getSlabOrder())) {
            throw new IllegalArgumentException("Slab order " + request.getSlabOrder() + 
                    " already exists for cargo type: " + cargoType.getCargoCode());
        }

        SlabConfiguration slab = new SlabConfiguration();
        slab.setCargoType(cargoType);
        slab.setSlabOrder(request.getSlabOrder());
        slab.setLimitTons(request.getLimitTons());
        slab.setRatePerKg(request.getRatePerKg());
        slab.setIsActive(request.getIsActive() != null ? request.getIsActive() : true);

        return slabConfigurationRepository.save(slab);
    }

    public SlabConfiguration updateSlab(Long id, SlabConfigurationRequest request) {
        SlabConfiguration slab = slabConfigurationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Slab not found with id: " + id));

        CargoType cargoType = cargoTypeRepository.findById(request.getCargoTypeId())
                .orElseThrow(() -> new IllegalArgumentException("Cargo type not found with id: " + request.getCargoTypeId()));

        // Check if slab order is being changed and if new order already exists
        if (!slab.getSlabOrder().equals(request.getSlabOrder()) &&
            slabConfigurationRepository.existsByCargoTypeAndSlabOrder(cargoType, request.getSlabOrder())) {
            throw new IllegalArgumentException("Slab order " + request.getSlabOrder() + 
                    " already exists for cargo type: " + cargoType.getCargoCode());
        }

        slab.setCargoType(cargoType);
        slab.setSlabOrder(request.getSlabOrder());
        slab.setLimitTons(request.getLimitTons());
        slab.setRatePerKg(request.getRatePerKg());
        if (request.getIsActive() != null) {
            slab.setIsActive(request.getIsActive());
        }

        return slabConfigurationRepository.save(slab);
    }

    public void deleteSlab(Long id) {
        if (!slabConfigurationRepository.existsById(id)) {
            throw new IllegalArgumentException("Slab not found with id: " + id);
        }
        slabConfigurationRepository.deleteById(id);
    }

    public SlabConfiguration toggleActiveStatus(Long id) {
        SlabConfiguration slab = slabConfigurationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Slab not found with id: " + id));
        slab.setIsActive(!slab.getIsActive());
        return slabConfigurationRepository.save(slab);
    }
}

