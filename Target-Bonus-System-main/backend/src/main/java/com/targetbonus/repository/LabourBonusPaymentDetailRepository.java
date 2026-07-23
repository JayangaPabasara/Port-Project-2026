package com.targetbonus.repository;

import com.targetbonus.model.LabourBonusPaymentDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LabourBonusPaymentDetailRepository extends JpaRepository<LabourBonusPaymentDetail, Long> {

    List<LabourBonusPaymentDetail> findByPaymentId(Long paymentId);
}
