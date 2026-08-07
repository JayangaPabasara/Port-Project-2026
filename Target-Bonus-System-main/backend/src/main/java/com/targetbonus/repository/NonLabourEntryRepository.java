package com.targetbonus.repository;

import com.targetbonus.model.NonLabourEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NonLabourEntryRepository extends JpaRepository<NonLabourEntry, Long> {

    List<NonLabourEntry> findByEmpNoOrderByWorkDateDesc(Integer empNo);

    // ── Filter by CREATED_AT (entry date) instead of workDate ──────────────
    @Query("SELECT n FROM NonLabourEntry n WHERE MONTH(n.createdAt) = :month " +
           "AND YEAR(n.createdAt) = :year ORDER BY n.empNo ASC, n.workDate ASC")
    List<NonLabourEntry> findByMonthAndYear(
        @Param("month") int month, @Param("year") int year);

    // ── D/N/DN mutual-exclusion + exact-duplicate checks (see NonLabourEntryService) ──
    List<NonLabourEntry> findByEmpNoAndWorkDate(Integer empNo, LocalDate workDate);

    List<NonLabourEntry> findByEmpNoAndWorkDateAndIdNot(Integer empNo, LocalDate workDate, Long id);

    @Query("SELECT n FROM NonLabourEntry n WHERE MONTH(n.createdAt) = :month " +
           "AND YEAR(n.createdAt) = :year AND n.processedFlag IS NULL " +
           "ORDER BY n.empNo ASC")
    List<NonLabourEntry> findUnprocessedByMonthAndYear(
        @Param("month") int month, @Param("year") int year);

    @Query("SELECT DISTINCT n.empNo FROM NonLabourEntry n " +
           "WHERE MONTH(n.createdAt) = :month AND YEAR(n.createdAt) = :year " +
           "AND n.processedFlag IS NULL")
    List<Integer> findDistinctUnprocessedEmpNos(
        @Param("month") int month, @Param("year") int year);

    // Used to un-mark entries when resetting a month's calculation
    List<NonLabourEntry> findByEmpNoAndProcessedMonthAndProcessedYear(
        Integer empNo, Integer processedMonth, Integer processedYear);

    // ── Export queries ───────────────────────────────────────────────────
    List<NonLabourEntry> findByCreatedAtBetweenOrderByCreatedAtAsc(
        LocalDateTime from, LocalDateTime to);

    List<NonLabourEntry> findAllByOrderByCreatedAtAsc();
}
