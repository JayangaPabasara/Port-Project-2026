package com.targetbonus.repository;

import com.targetbonus.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    long countByUserIdStartingWith(String prefix);
    boolean existsByUserId(String userId);
    Optional<User> findByUserId(String userId);
}
