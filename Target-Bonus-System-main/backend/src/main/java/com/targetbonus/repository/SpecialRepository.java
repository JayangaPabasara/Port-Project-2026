package com.targetbonus.repository;

import com.targetbonus.model.Special;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SpecialRepository extends JpaRepository<Special, Long> {
    Optional<Special> findByItemCode(String itemCode);
    boolean existsByItemCode(String itemCode);
}
