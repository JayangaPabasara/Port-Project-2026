package com.targetbonus.repository;

import com.targetbonus.model.BonusPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BonusPaymentRepository extends JpaRepository<BonusPayment, Long> {
    boolean existsByVesselIdAndTargetMonth(Long vesselId, String targetMonth);
    List<BonusPayment> findByVesselIdAndTargetMonth(Long vesselId, String targetMonth);
}
