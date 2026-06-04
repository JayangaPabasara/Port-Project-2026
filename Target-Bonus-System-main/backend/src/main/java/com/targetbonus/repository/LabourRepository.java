package com.targetbonus.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.targetbonus.model.Labour;

public interface LabourRepository extends JpaRepository<Labour, String> {

    long countByWorkingVesselAndRoleIn(String workingVessel, List<String> roles);

    long countByWorkingVesselAndRole(String workingVessel, String role);

    List<Labour> findByWorkingVessel(String workingVessel);

    // Mass Bonus Generation queries
    List<Labour> findByVesselIdAndTargetMonth(Long vesselId, String targetMonth);

    @Query("SELECT l FROM Labour l WHERE l.vesselId = :vesselId AND l.targetMonth = :targetMonth " +
           "AND l.actualCargoHandled IS NOT NULL AND l.targetCargo IS NOT NULL " +
           "AND l.baseRate IS NOT NULL AND l.hoursWorked IS NOT NULL")
    List<Labour> findBonusEligibleRecords(@Param("vesselId") Long vesselId, 
                                          @Param("targetMonth") String targetMonth);

    List<Labour> findByVesselId(Long vesselId);
}
