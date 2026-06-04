package com.targetbonus.repository;

import com.targetbonus.model.ManpowerPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ManpowerPaymentRepository extends JpaRepository<ManpowerPayment, Long> {
}
