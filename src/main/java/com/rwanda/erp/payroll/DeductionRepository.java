package com.rwanda.erp.payroll;

import com.rwanda.erp.common.PayrollStatus;
import com.rwanda.erp.employee.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface DeductionRepository extends JpaRepository<Deduction, Long> {
    Optional<Deduction> findByCode(String code);
    boolean existsByEmployeeAndMonthAndYear(Employee employee, int month, int year);

    @Query("""
            SELECT d FROM Deduction d
            JOIN FETCH d.employee e
            JOIN FETCH d.employment emp
            WHERE d.month = :month AND d.year = :year
            ORDER BY e.code
            """)
    List<Deduction> findByMonthAndYear(int month, int year);

    List<Deduction> findByEmployeeAndMonthAndYear(Employee employee, int month, int year);

    List<Deduction> findByStatus(PayrollStatus status);

    @Query("""
            SELECT d FROM Deduction d
            JOIN FETCH d.employee e
            JOIN FETCH d.employment emp
            WHERE d.employee.code = :employeeCode
            ORDER BY d.year DESC, d.month DESC
            """)
    List<Deduction> findPaySlipsByEmployeeCode(String employeeCode);
}
