package com.rwanda.erp.employment.dto;

import com.rwanda.erp.common.EmploymentStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
public class EmploymentResponse {
    private Long id;
    private String code;
    private String employeeCode;
    private String employeeName;
    private String department;
    private String position;
    private BigDecimal baseSalary;
    private EmploymentStatus status;
    private LocalDate joiningDate;
}
