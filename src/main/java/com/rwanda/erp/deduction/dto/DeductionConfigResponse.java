package com.rwanda.erp.deduction.dto;

import com.rwanda.erp.common.DeductionType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class DeductionConfigResponse {
    private Long id;
    private DeductionType deductionType;
    private String name;
    private BigDecimal percentage;
    private boolean active;
}
