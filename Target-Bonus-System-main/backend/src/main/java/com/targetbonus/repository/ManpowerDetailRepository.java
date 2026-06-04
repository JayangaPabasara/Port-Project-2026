package com.targetbonus.repository;

import com.targetbonus.model.ManpowerDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ManpowerDetailRepository extends JpaRepository<ManpowerDetail, Long> {
}
