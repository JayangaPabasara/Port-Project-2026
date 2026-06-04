package com.targetbonus.repository;

import com.targetbonus.model.LabourPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface LabourPaymentRepository extends JpaRepository<LabourPayment, Long> {
    List<LabourPayment> findByLabour_EmployeeId(String employeeId);
    List<LabourPayment> findByPaymentDateBetween(LocalDate startDate, LocalDate endDate);
    List<LabourPayment> findByCargoCode(String cargoCode);
}

