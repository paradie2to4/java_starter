package com.rwanda.erp.payroll;

import com.rwanda.erp.payroll.dto.ApprovePayrollRequest;
import com.rwanda.erp.payroll.dto.GeneratePayrollRequest;
import com.rwanda.erp.payroll.dto.PayrollResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import com.rwanda.erp.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payroll")
@RequiredArgsConstructor
@Tag(name = "Payroll", description = "Payroll generation, approval, and pay slips")
@SecurityRequirement(name = "bearerAuth")
public class PayrollController {

    private final PayrollService payrollService;
    private final SecurityUtils securityUtils;

    @PostMapping("/generate")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @Operation(summary = "Generate payroll for active employees in a month/year")
    public List<PayrollResponse> generate(@Valid @RequestBody GeneratePayrollRequest request) {
        return payrollService.generatePayroll(request);
    }

    @PutMapping("/approve")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Approve payroll (Pending to Paid) and notify employees")
    public List<PayrollResponse> approve(@Valid @RequestBody ApprovePayrollRequest request) {
        return payrollService.approvePayroll(request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @Operation(summary = "Get payroll records by month and year")
    public List<PayrollResponse> getByPeriod(@RequestParam int month, @RequestParam int year) {
        return payrollService.getPayrollByPeriod(month, year);
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN','EMPLOYEE')")
    @Operation(summary = "View pending salary payments")
    public List<PayrollResponse> getPending() {
        if (securityUtils.hasAnyRole("ROLE_ADMIN", "ROLE_MANAGER")) {
            return payrollService.getPendingPayroll();
        }
        return payrollService.getPendingPayrollForEmployee(securityUtils.getCurrentEmployee().getCode());
    }

    @GetMapping("/payslip/{code}")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN','EMPLOYEE')")
    @Operation(summary = "Download/view pay slip by payroll code")
    public PayrollResponse getPaySlip(@PathVariable String code) {
        String employeeScope = securityUtils.hasAnyRole("ROLE_ADMIN", "ROLE_MANAGER")
                ? null
                : securityUtils.getCurrentEmployee().getCode();
        return payrollService.getPaySlip(code, employeeScope);
    }

    @GetMapping("/employee/{employeeCode}")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN','EMPLOYEE')")
    @Operation(summary = "List pay slips for an employee")
    public List<PayrollResponse> getEmployeePaySlips(@PathVariable String employeeCode) {
        securityUtils.assertCanAccessEmployee(employeeCode);
        return payrollService.getPaySlipsByEmployee(employeeCode);
    }
}
