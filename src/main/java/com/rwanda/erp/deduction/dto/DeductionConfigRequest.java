package com.rwanda.erp.deduction.dto;

import com.rwanda.erp.common.DeductionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class DeductionConfigRequest {
    @NotNull
    private DeductionType deductionType;

    @NotBlank
    private String name;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal percentage;

    @NotNull
    private Boolean active;
}
