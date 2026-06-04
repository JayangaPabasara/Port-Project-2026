package com.targetbonus.repository;

import com.targetbonus.model.CargoType;
import com.targetbonus.model.CargoType.EmployeeGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CargoTypeRepository extends JpaRepository<CargoType, Long> {
    
    Optional<CargoType> findByCargoCode(String cargoCode);
    
    List<CargoType> findByIsActiveTrue();
    
    List<CargoType> findByEmployeeGroup(EmployeeGroup employeeGroup);
    
    List<CargoType> findByEmployeeGroupAndIsActiveTrue(EmployeeGroup employeeGroup);
    
    boolean existsByCargoCode(String cargoCode);
}

