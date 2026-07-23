package com.targetbonus.repository;

import com.targetbonus.model.RateFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RateFileRepository extends JpaRepository<RateFile, Integer> {
}
