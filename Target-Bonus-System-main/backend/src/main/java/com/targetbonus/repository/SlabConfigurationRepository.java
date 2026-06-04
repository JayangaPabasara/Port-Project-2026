package com.targetbonus.repository;

import com.targetbonus.model.SlabConfiguration;
import com.targetbonus.model.CargoType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SlabConfigurationRepository extends JpaRepository<SlabConfiguration, Long> {
    
    List<SlabConfiguration> findByCargoType(CargoType cargoType);
    
    List<SlabConfiguration> findByCargoTypeAndIsActiveTrue(CargoType cargoType);
    
    List<SlabConfiguration> findByCargoTypeAndIsActiveTrueOrderBySlabOrderAsc(CargoType cargoType);
    
    Optional<SlabConfiguration> findByCargoTypeAndSlabOrder(CargoType cargoType, Integer slabOrder);
    
    boolean existsByCargoTypeAndSlabOrder(CargoType cargoType, Integer slabOrder);
}

