package com.targetbonus.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.targetbonus.model.BonusRecord;

public interface BonusRecordRepository extends JpaRepository<BonusRecord, Long> {

    List<BonusRecord> findByEmployeeId(String employeeId);

    List<BonusRecord> findByWorkDateBetween(LocalDate start, LocalDate end);

    List<BonusRecord> findByEmployeeIdAndWorkDateBetween(String employeeId, LocalDate start, LocalDate end);

    @Query("select coalesce(sum(b.calculatedBonus), 0) from BonusRecord b where b.employeeId = :employeeId and b.workDate between :start and :end")
    BigDecimal sumBonusForEmployeeAndDateRange(@Param("employeeId") String employeeId,
                                               @Param("start") LocalDate start,
                                               @Param("end") LocalDate end);
}
