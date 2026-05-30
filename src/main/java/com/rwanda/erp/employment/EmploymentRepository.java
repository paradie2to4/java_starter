package com.rwanda.erp.employment;

import com.rwanda.erp.common.EmploymentStatus;
import com.rwanda.erp.employee.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface EmploymentRepository extends JpaRepository<Employment, Long> {
    Optional<Employment> findByCode(String code);
    List<Employment> findByEmployee(Employee employee);
    List<Employment> findByStatus(EmploymentStatus status);

    @Query("""
            SELECT e FROM Employment e
            JOIN FETCH e.employee emp
            WHERE e.status = com.rwanda.erp.common.EmploymentStatus.active
              AND emp.status = com.rwanda.erp.common.EmployeeStatus.active
            """)
    List<Employment> findActiveEmploymentsForPayroll();
}
