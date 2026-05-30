package com.rwanda.erp.employment.dto;

import com.rwanda.erp.common.EmploymentStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class EmploymentRequest {
    @NotBlank
    private String code;

    @NotBlank
    private String employeeCode;

    @NotBlank
    private String department;

    @NotBlank
    private String position;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal baseSalary;

    @NotNull
    private EmploymentStatus status;

    @NotNull
    private LocalDate joiningDate;
}
