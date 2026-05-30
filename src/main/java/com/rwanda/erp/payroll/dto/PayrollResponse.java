package com.rwanda.erp.payroll.dto;

import com.rwanda.erp.common.PayrollStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class PayrollResponse {
    private String code;
    private String employeeCode;
    private String employeeName;
    private BigDecimal baseSalary;
    private BigDecimal housingAmount;
    private BigDecimal transportAmount;
    private BigDecimal grossSalary;
    private BigDecimal employeeTaxedAmount;
    private BigDecimal pensionAmount;
    private BigDecimal medicalInsuranceAmount;
    private BigDecimal otherTaxedAmount;
    private BigDecimal deductionAmount;
    private BigDecimal netSalary;
    private int month;
    private int year;
    private PayrollStatus status;
}
