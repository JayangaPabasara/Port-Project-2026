package com.targetbonus.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.targetbonus.model.WorkLog;

public interface WorkLogRepository extends JpaRepository<WorkLog, Long> {

    List<WorkLog> findByVessel_VesselNumberAndDateBetween(String vesselNumber, LocalDate start, LocalDate end);

    List<WorkLog> findByLabour_EmployeeIdAndDateBetween(String employeeId, LocalDate start, LocalDate end);

    List<WorkLog> findByVessel_VesselNumber(String vesselNumber);
}
