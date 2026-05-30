package com.rwanda.erp.payroll;

import com.rwanda.erp.common.ApiException;
import com.rwanda.erp.common.DeductionType;
import com.rwanda.erp.deduction.DeductionConfigService;
import com.rwanda.erp.employment.Employment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
@RequiredArgsConstructor
public class PayrollCalculator {

    private static final int SCALE = 2;
    private final DeductionConfigService deductionConfigService;

    public PayrollComputation compute(Employment employment) {
        BigDecimal baseSalary = employment.getBaseSalary().setScale(SCALE, RoundingMode.HALF_UP);

        BigDecimal housingRate = deductionConfigService.getRate(DeductionType.HOUSING);
        BigDecimal transportAllowanceRate = deductionConfigService.getRate(DeductionType.TRANSPORT);

        BigDecimal housingAmount = percentageOf(baseSalary, housingRate);
        BigDecimal transportAmount = percentageOf(baseSalary, transportAllowanceRate);

        BigDecimal grossSalary = baseSalary.add(housingAmount).add(transportAmount);

        BigDecimal employeeTax = percentageOf(baseSalary, deductionConfigService.getRate(DeductionType.EMPLOYEE_TAX));
        BigDecimal pension = percentageOf(baseSalary, deductionConfigService.getRate(DeductionType.PENSION));
        BigDecimal medical = percentageOf(baseSalary, deductionConfigService.getRate(DeductionType.MEDICAL_INSURANCE));
        BigDecimal otherTaxedAmount = percentageOf(baseSalary, deductionConfigService.getRate(DeductionType.CASH_ADVANCE));

        BigDecimal totalDeductions = employeeTax.add(pension).add(medical).add(otherTaxedAmount);
        if (totalDeductions.compareTo(grossSalary) > 0) {
            throw new ApiException("Total deductions exceed gross salary for employee: " + employment.getEmployee().getCode());
        }

        BigDecimal netSalary = grossSalary.subtract(totalDeductions);

        return new PayrollComputation(
                baseSalary,
                housingAmount,
                transportAmount,
                employeeTax,
                pension,
                medical,
                otherTaxedAmount,
                totalDeductions,
                grossSalary,
                netSalary
        );
    }

    private BigDecimal percentageOf(BigDecimal base, BigDecimal ratePercent) {
        return base.multiply(ratePercent)
                .divide(BigDecimal.valueOf(100), SCALE, RoundingMode.HALF_UP);
    }

    public record PayrollComputation(
            BigDecimal baseSalary,
            BigDecimal housingAmount,
            BigDecimal transportAmount,
            BigDecimal employeeTaxedAmount,
            BigDecimal pensionAmount,
            BigDecimal medicalInsuranceAmount,
            BigDecimal otherTaxedAmount,
            BigDecimal deductionAmount,
            BigDecimal grossSalary,
            BigDecimal netSalary
    ) {
    }
}
