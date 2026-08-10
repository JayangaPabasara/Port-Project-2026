package com.targetbonus.repository;

import com.targetbonus.model.VesselEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface VesselEntryRepository extends JpaRepository<VesselEntry, Long> {

    List<VesselEntry> findByDateWorked(LocalDate dateWorked);

    @Query("SELECT DISTINCT v.vesselNo FROM VesselEntry v WHERE v.dateWorked = :date")
    List<String> findDistinctVesselNosByDate(@Param("date") LocalDate date);

    @Query("SELECT DISTINCT v.gangHatchNo FROM VesselEntry v WHERE v.vesselNo = :vesselNo AND v.dateWorked = :date")
    List<String> findHatchesByVesselAndDate(@Param("vesselNo") String vesselNo, @Param("date") LocalDate date);

    @Query("SELECT DISTINCT v.shift FROM VesselEntry v WHERE v.vesselNo = :vesselNo AND v.gangHatchNo = :hatch AND v.dateWorked = :date")
    List<String> findShiftsByVesselHatchDate(@Param("vesselNo") String vesselNo, @Param("hatch") String hatch, @Param("date") LocalDate date);

    boolean existsByVesselNoAndGangHatchNoAndDateWorkedAndShiftAndShiftLetter(
        String vesselNo, String gangHatchNo, LocalDate dateWorked, String shift, String shiftLetter);

    boolean existsByVesselNoAndGangHatchNoAndDateWorkedAndShiftAndShiftLetterAndIdNot(
        String vesselNo, String gangHatchNo, LocalDate dateWorked, String shift, String shiftLetter, Long id);

    @Query("SELECT v FROM VesselEntry v WHERE MONTH(v.dateWorked) = :month AND YEAR(v.dateWorked) = :year ORDER BY v.dateWorked ASC")
    List<VesselEntry> findByMonthAndYear(@Param("month") int month, @Param("year") int year);

    @Query("SELECT v FROM VesselEntry v WHERE MONTH(v.createdAt) = :month AND YEAR(v.createdAt) = :year ORDER BY v.createdAt ASC, v.dateWorked ASC")
    List<VesselEntry> findByCreatedMonthAndYear(@Param("month") int month, @Param("year") int year);

    @Query("SELECT v FROM VesselEntry v WHERE v.createdAt >= :start AND v.createdAt < :end ORDER BY v.createdAt ASC, v.dateWorked ASC")
    List<VesselEntry> findByCreatedAtBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    Optional<VesselEntry> findByVesselNoAndGangHatchNoAndDateWorkedAndShiftAndShiftLetter(
        String vesselNo, String gangHatchNo, LocalDate dateWorked, String shift, String shiftLetter);

    /**
     * Retained for backward compatibility only — DO NOT call this on tables
     * that may contain both an 'A' and 'B' shiftLetter row for the same
     * vessel/hatch/date/shift, since Spring Data will throw
     * IncorrectResultSizeDataAccessException on more than one match.
     * Use findByVesselNoAndGangHatchNoAndDateWorkedAndShiftAndShiftLetter instead.
     */
    Optional<VesselEntry> findByVesselNoAndGangHatchNoAndDateWorkedAndShift(
        String vesselNo, String gangHatchNo, LocalDate dateWorked, String shift);

    List<VesselEntry> findByDateWorkedBetweenOrderByDateWorkedAsc(LocalDate start, LocalDate end);

    List<VesselEntry> findByDateWorkedBetween(LocalDate start, LocalDate end);

    // Find the most recently used vessel name for a given vessel number
    // so the form can auto-fill it when the same vessel is entered again.
    Optional<VesselEntry> findTopByVesselNoAndVesselNameIsNotNullOrderByDateWorkedDesc(
        String vesselNo);

    // ── Export queries ───────────────────────────────────────────────────
    List<VesselEntry> findByCreatedAtBetweenOrderByCreatedAtAsc(
        LocalDateTime from, LocalDateTime to);

    List<VesselEntry> findAllByOrderByCreatedAtAsc();

    @Query("SELECT COUNT(v) FROM VesselEntry v WHERE DATE(v.createdAt) = :date")
    long countByCreatedAtDate(@Param("date") LocalDate date);
}
