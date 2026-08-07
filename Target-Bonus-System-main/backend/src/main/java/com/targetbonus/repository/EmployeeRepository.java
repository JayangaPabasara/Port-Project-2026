package com.targetbonus.repository;

import com.targetbonus.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Integer> {

    List<Employee> findByEmpCategory(Integer empCategory);

    /**
     * Search employees by employee number (as string) or name.
     *
     * FIX: replaced CAST(e.empNo AS string) LIKE %:q% with a native query
     * using CONCAT for the numeric-to-string conversion.
     * CAST ... AS string is Hibernate HQL but behaves differently across
     * MySQL versions. The native CONCAT(e.emp_no, '') trick is safe on all
     * MySQL 5.7+ / 8.x versions and avoids startup validation warnings.
     */
    @Query(
        value = "SELECT * FROM employees e " +
                "WHERE CONCAT(e.emp_no, '') LIKE CONCAT('%', :q, '%') " +
                "OR LOWER(e.name) LIKE LOWER(CONCAT('%', :q, '%'))",
        nativeQuery = true
    )
    List<Employee> searchByEmpNoOrName(@Param("q") String q);

    List<Employee> findAllByOrderByEmpNoAsc();
}