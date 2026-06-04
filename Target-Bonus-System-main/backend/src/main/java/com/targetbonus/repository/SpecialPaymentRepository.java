package com.targetbonus.repository;

import com.targetbonus.model.SpecialPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface SpecialPaymentRepository extends JpaRepository<SpecialPayment, Long> {
    List<SpecialPayment> findByRecipientId(String recipientId);
    List<SpecialPayment> findByPaymentDateBetween(LocalDate startDate, LocalDate endDate);
}

