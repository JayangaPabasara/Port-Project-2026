package com.targetbonus.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.targetbonus.model.CargoType;
import com.targetbonus.model.DailyTransaction;
import com.targetbonus.model.User;
import com.targetbonus.model.Vessel;

@Repository
public interface DailyTransactionRepository extends JpaRepository<DailyTransaction, Long> {
    
    List<DailyTransaction> findByTransactionDate(LocalDate transactionDate);
    
    List<DailyTransaction> findByCargoType(CargoType cargoType);
    
    List<DailyTransaction> findByEnteredBy(User enteredBy);
    
    List<DailyTransaction> findByTransactionDateBetween(LocalDate startDate, LocalDate endDate);
    
    List<DailyTransaction> findByCargoTypeAndTransactionDateBetween(
        CargoType cargoType, LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT dt FROM DailyTransaction dt WHERE dt.transactionDate >= :startDate AND dt.transactionDate <= :endDate ORDER BY dt.transactionDate DESC")
    List<DailyTransaction> findTransactionsInDateRange(@Param("startDate") LocalDate startDate,
                                                       @Param("endDate") LocalDate endDate);

    List<DailyTransaction> findByVesselAndTransactionDateBetween(Vessel vessel, LocalDate startDate, LocalDate endDate);
}

