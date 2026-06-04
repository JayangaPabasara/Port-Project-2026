package com.targetbonus.repository;

import com.targetbonus.model.Vessel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VesselRepository extends JpaRepository<Vessel, Long> {
    Optional<Vessel> findByVesselNumber(String vesselNumber);
    boolean existsByVesselNumber(String vesselNumber);
}
