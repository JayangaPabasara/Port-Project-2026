package com.targetbonus.repository;

import com.targetbonus.model.NonLabour;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NonLabourRepository extends JpaRepository<NonLabour, Long> {
    boolean existsByEmployeeId(String employeeId);
    Optional<NonLabour> findByEmployeeId(String employeeId);

    // Find non-labours assigned to a vessel by vessel id
    List<NonLabour> findByVesselId(Long vesselId);

    // Find non-labours assigned to a vessel by vessel number
    List<NonLabour> findByVessel_VesselNumber(String vesselNumber);
}
