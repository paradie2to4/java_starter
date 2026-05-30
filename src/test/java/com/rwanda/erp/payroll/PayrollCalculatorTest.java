package com.rwanda.erp.payroll;

import com.rwanda.erp.common.DeductionType;
import com.rwanda.erp.common.EmployeeStatus;
import com.rwanda.erp.common.EmploymentStatus;
import com.rwanda.erp.deduction.DeductionConfigService;
import com.rwanda.erp.employee.Employee;
import com.rwanda.erp.employment.Employment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PayrollCalculatorTest {

    @Mock
    private DeductionConfigService deductionConfigService;

    @InjectMocks
    private PayrollCalculator payrollCalculator;

    private Employment employment;

    @BeforeEach
    void setUp() {
        Employee employee = Employee.builder()
                .code("123")
                .firstName("Mugabo")
                .lastName("Jean")
                .email("mugabo@gov.rw")
                .status(EmployeeStatus.active)
                .build();

        employment = Employment.builder()
                .employee(employee)
                .baseSalary(new BigDecimal("70000"))
                .status(EmploymentStatus.active)
                .joiningDate(LocalDate.of(2020, 1, 1))
                .build();

        when(deductionConfigService.getRate(DeductionType.HOUSING)).thenReturn(new BigDecimal("14"));
        when(deductionConfigService.getRate(DeductionType.TRANSPORT)).thenReturn(new BigDecimal("14"));
        when(deductionConfigService.getRate(DeductionType.EMPLOYEE_TAX)).thenReturn(new BigDecimal("30"));
        when(deductionConfigService.getRate(DeductionType.PENSION)).thenReturn(new BigDecimal("6"));
        when(deductionConfigService.getRate(DeductionType.MEDICAL_INSURANCE)).thenReturn(new BigDecimal("5"));
        when(deductionConfigService.getRate(DeductionType.CASH_ADVANCE)).thenReturn(new BigDecimal("5"));
    }

    @Test
    void shouldCalculatePayrollUsingRwandaRatesIncludingSixPercentPension() {
        PayrollCalculator.PayrollComputation result = payrollCalculator.compute(employment);

        assertThat(result.baseSalary()).isEqualByComparingTo("70000.00");
        assertThat(result.housingAmount()).isEqualByComparingTo("9800.00");
        assertThat(result.transportAmount()).isEqualByComparingTo("9800.00");
        assertThat(result.grossSalary()).isEqualByComparingTo("89600.00");
        assertThat(result.employeeTaxedAmount()).isEqualByComparingTo("21000.00");
        assertThat(result.pensionAmount()).isEqualByComparingTo("4200.00");
        assertThat(result.medicalInsuranceAmount()).isEqualByComparingTo("3500.00");
        assertThat(result.otherTaxedAmount()).isEqualByComparingTo("3500.00");
        assertThat(result.netSalary()).isEqualByComparingTo("57400.00");
    }
}
