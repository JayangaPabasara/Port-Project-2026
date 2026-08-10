package com.targetbonus.repository;

import com.targetbonus.model.ManpowerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ManpowerEntryRepository extends JpaRepository<ManpowerEntry, Long> {

    /**
     * Retained for backward compatibility only — once a shift can have both an
     * 'A' and 'B' gang (shiftLetter), this silently returns BOTH gangs' rows
     * mixed together. Use findByVesselNoAndGangHatchNoAndDateWorkedAndShiftAndShiftLetter
     * instead wherever the roster must be scoped to a single gang.
     */
    List<ManpowerEntry> findByVesselNoAndGangHatchNoAndDateWorkedAndShift(
        String vesselNo, String gangHatchNo, LocalDate dateWorked, String shift);

    List<ManpowerEntry> findByVesselNoAndGangHatchNoAndDateWorkedAndShiftAndShiftLetter(
        String vesselNo, String gangHatchNo, LocalDate dateWorked, String shift, String shiftLetter);

    List<ManpowerEntry> findByDateWorked(LocalDate dateWorked);

    // ── Cross-type (labour vs non-labour) same-shift check — see
    // ManpowerEntryService.createEntry / NonLabourEntryService.create ────────
    List<ManpowerEntry> findByEmpNoAndDateWorked(Integer empNo, LocalDate dateWorked);

    boolean existsByVesselNoAndGangHatchNoAndDateWorkedAndShiftAndEmpNo(
        String vesselNo, String gangHatchNo, LocalDate dateWorked, String shift, Integer empNo);

    boolean existsByVesselNoAndGangHatchNoAndDateWorkedAndShiftAndShiftLetterAndEmpNo(
        String vesselNo, String gangHatchNo, LocalDate dateWorked, String shift, String shiftLetter, Integer empNo);

    // ── Filter by CREATED_AT (entry date) instead of dateWorked ────────────
    @Query("SELECT m FROM ManpowerEntry m WHERE MONTH(m.createdAt) = :month " +
           "AND YEAR(m.createdAt) = :year ORDER BY m.createdAt ASC, m.empNo ASC")
    List<ManpowerEntry> findByMonthAndYear(
        @Param("month") int month, @Param("year") int year);

    @Query("SELECT m FROM ManpowerEntry m WHERE m.empNo = :empNo " +
           "AND MONTH(m.createdAt) = :month AND YEAR(m.createdAt) = :year " +
           "ORDER BY m.createdAt ASC")
    List<ManpowerEntry> findByEmpNoAndMonthAndYear(
        @Param("empNo") Integer empNo,
        @Param("month") int month,
        @Param("year") int year);

    @Query("SELECT DISTINCT m.empNo FROM ManpowerEntry m WHERE " +
           "MONTH(m.createdAt) = :month AND YEAR(m.createdAt) = :year")
    List<Integer> findDistinctEmpNosByMonthAndYear(
        @Param("month") int month, @Param("year") int year);

    // Find entries where processed_flag is null (not yet processed)
    @Query("SELECT m FROM ManpowerEntry m WHERE m.empNo = :empNo " +
           "AND MONTH(m.createdAt) = :month AND YEAR(m.createdAt) = :year " +
           "AND m.processedFlag IS NULL ORDER BY m.createdAt ASC")
    List<ManpowerEntry> findByEmpNoAndProcessedFlagIsNullAndMonthAndYear(
        @Param("empNo") Integer empNo,
        @Param("month") int month,
        @Param("year") int year);

    // Find distinct empNos for a month that have at least one UNPROCESSED entry
    @Query("SELECT DISTINCT m.empNo FROM ManpowerEntry m " +
           "WHERE MONTH(m.createdAt) = :month AND YEAR(m.createdAt) = :year " +
           "AND m.processedFlag IS NULL")
    List<Integer> findDistinctUnprocessedEmpNosByMonthAndYear(
        @Param("month") int month, @Param("year") int year);

    // Used to un-mark entries when resetting a month's calculation
    List<ManpowerEntry> findByEmpNoAndProcessedMonthAndProcessedYear(
        Integer empNo, Integer processedMonth, Integer processedYear);

    // ── Export queries ───────────────────────────────────────────────────
    List<ManpowerEntry> findByCreatedAtBetweenOrderByCreatedAtAsc(
        LocalDateTime from, LocalDateTime to);

    List<ManpowerEntry> findAllByOrderByCreatedAtAsc();
}
