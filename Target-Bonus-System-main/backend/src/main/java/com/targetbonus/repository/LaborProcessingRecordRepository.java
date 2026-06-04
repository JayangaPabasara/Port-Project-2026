package com.targetbonus.repository;

import com.targetbonus.model.LaborProcessingRecord;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LaborProcessingRecordRepository extends JpaRepository<LaborProcessingRecord, Long> {

    List<LaborProcessingRecord> findByDateWorkedBetween(LocalDate startDate, LocalDate endDate);

    @Modifying(clearAutomatically = true)
    @Query("update LaborProcessingRecord r set r.processed = :processed where r.dateWorked between :start and :end")
    int updateProcessedBetween(@Param("start") LocalDate start,
                               @Param("end") LocalDate end,
                               @Param("processed") boolean processed);
}
