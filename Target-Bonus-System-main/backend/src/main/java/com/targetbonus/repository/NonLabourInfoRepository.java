package com.targetbonus.repository;

import com.targetbonus.model.NonLabourInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NonLabourInfoRepository extends JpaRepository<NonLabourInfo, Long> {
    Optional<NonLabourInfo> findByComputerNo(String computerNo);
    List<NonLabourInfo> findByVesselId(Long vesselId);
    boolean existsByComputerNo(String computerNo);
}
