package com.targetbonus.repository;

import com.targetbonus.model.PayOffice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PayOfficeRepository extends JpaRepository<PayOffice, Long> {
    Optional<PayOffice> findByName(String name);
}
