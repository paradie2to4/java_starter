package com.rwanda.erp.payroll;

import com.rwanda.erp.common.PayrollStatus;
import com.rwanda.erp.employee.Employee;
import com.rwanda.erp.employment.Employment;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "deductions", uniqueConstraints = {
        @UniqueConstraint(name = "uk_deduction_employee_period", columnNames = {"employee_id", "month", "year"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Deduction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "employment_id", nullable = false)
    private Employment employment;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal baseSalary;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal housingAmount;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal transportAmount;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal deductionAmount;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal employeeTaxedAmount;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal pensionAmount;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal medicalInsuranceAmount;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal otherTaxedAmount;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal grossSalary;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal netSalary;

    @Column(nullable = false)
    private int month;

    @Column(nullable = false)
    private int year;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PayrollStatus status;
}
