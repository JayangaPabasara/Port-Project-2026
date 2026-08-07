package com.targetbonus.repository;

import com.targetbonus.model.NonLabourBonusPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface NonLabourBonusPaymentRepository extends JpaRepository<NonLabourBonusPayment, Long> {

    List<NonLabourBonusPayment> findByPaymentMonthAndPaymentYear(int month, int year);

    boolean existsByPaymentMonthAndPaymentYear(int month, int year);

    Optional<NonLabourBonusPayment> findByEmpNoAndPaymentMonthAndPaymentYear(
        Integer empNo, int month, int year);

    List<NonLabourBonusPayment> findByEmpNoOrderByPaymentYearDescPaymentMonthDesc(Integer empNo);

    @Query("SELECT SUM(p.grandTotal) FROM NonLabourBonusPayment p")
    BigDecimal sumGrandTotal();

    @Query("SELECT DISTINCT p.empNo FROM NonLabourBonusPayment p")
    List<Integer> findDistinctEmpNos();
}
