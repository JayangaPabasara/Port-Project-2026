package com.targetbonus.repository;

import com.targetbonus.model.NonLabourEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface NonLabourEntryRepository extends JpaRepository<NonLabourEntry, Long> {

    List<NonLabourEntry> findByEmpNoOrderByWorkDateDesc(Integer empNo);

    @Query("SELECT n FROM NonLabourEntry n WHERE MONTH(n.workDate) = :month " +
           "AND YEAR(n.workDate) = :year ORDER BY n.empNo ASC, n.workDate ASC")
    List<NonLabourEntry> findByMonthAndYear(
        @Param("month") int month, @Param("year") int year);

    boolean existsByEmpNoAndWorkDate(Integer empNo, LocalDate workDate);

    @Query("SELECT n FROM NonLabourEntry n WHERE MONTH(n.workDate) = :month " +
           "AND YEAR(n.workDate) = :year AND n.processedFlag IS NULL " +
           "ORDER BY n.empNo ASC")
    List<NonLabourEntry> findUnprocessedByMonthAndYear(
        @Param("month") int month, @Param("year") int year);
}
