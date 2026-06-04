package com.targetbonus.repository;

import com.targetbonus.model.NonLabourPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface NonLabourPaymentRepository extends JpaRepository<NonLabourPayment, Long> {
    List<NonLabourPayment> findByNonLabour_EmployeeId(String employeeId);
    List<NonLabourPayment> findByPaymentDateBetween(LocalDate startDate, LocalDate endDate);
}

