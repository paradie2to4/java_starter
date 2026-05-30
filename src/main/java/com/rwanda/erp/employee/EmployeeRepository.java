package com.rwanda.erp.employee;

import com.rwanda.erp.common.EmployeeStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByCode(String code);
    Optional<Employee> findByEmail(String email);
    boolean existsByCode(String code);
    boolean existsByEmail(String email);
    List<Employee> findByStatus(EmployeeStatus status);
}
