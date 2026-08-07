package com.targetbonus.repository;

import com.targetbonus.model.LabourBonusPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface LabourBonusPaymentRepository extends JpaRepository<LabourBonusPayment, Long> {

    List<LabourBonusPayment> findByPaymentMonthAndPaymentYear(int month, int year);

    boolean existsByPaymentMonthAndPaymentYear(int month, int year);

    Optional<LabourBonusPayment> findByEmpNoAndPaymentMonthAndPaymentYear(
        Integer empNo, int month, int year);

    List<LabourBonusPayment> findByEmpNoOrderByPaymentYearDescPaymentMonthDesc(Integer empNo);

    @Query("SELECT SUM(p.grandTotal) FROM LabourBonusPayment p")
    BigDecimal sumGrandTotal();

    @Query("SELECT DISTINCT p.empNo FROM LabourBonusPayment p")
    List<Integer> findDistinctEmpNos();
}
