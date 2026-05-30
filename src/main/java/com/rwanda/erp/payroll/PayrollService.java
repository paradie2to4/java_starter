package com.rwanda.erp.payroll;

import com.rwanda.erp.common.ApiException;
import com.rwanda.erp.common.PayrollStatus;
import com.rwanda.erp.employment.Employment;
import com.rwanda.erp.employment.EmploymentRepository;
import com.rwanda.erp.notification.NotificationService;
import com.rwanda.erp.payroll.dto.ApprovePayrollRequest;
import com.rwanda.erp.payroll.dto.GeneratePayrollRequest;
import com.rwanda.erp.payroll.dto.PayrollResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PayrollService {

    private final EmploymentRepository employmentRepository;
    private final DeductionRepository deductionRepository;
    private final PayrollCalculator payrollCalculator;
    private final NotificationService notificationService;

    @Transactional
    public List<PayrollResponse> generatePayroll(GeneratePayrollRequest request) {
        List<Employment> employments = employmentRepository.findActiveEmploymentsForPayroll();
        List<PayrollResponse> generated = new ArrayList<>();

        for (Employment employment : employments) {
            if (deductionRepository.existsByEmployeeAndMonthAndYear(
                    employment.getEmployee(), request.getMonth(), request.getYear())) {
                throw new ApiException("Duplicate payroll for employee "
                        + employment.getEmployee().getCode()
                        + " in " + request.getMonth() + "/" + request.getYear());
            }

            PayrollCalculator.PayrollComputation computation = payrollCalculator.compute(employment);
            String code = buildPayrollCode(employment, request.getMonth(), request.getYear());

            Deduction deduction = Deduction.builder()
                    .code(code)
                    .employee(employment.getEmployee())
                    .employment(employment)
                    .baseSalary(computation.baseSalary())
                    .housingAmount(computation.housingAmount())
                    .transportAmount(computation.transportAmount())
                    .employeeTaxedAmount(computation.employeeTaxedAmount())
                    .pensionAmount(computation.pensionAmount())
                    .medicalInsuranceAmount(computation.medicalInsuranceAmount())
                    .otherTaxedAmount(computation.otherTaxedAmount())
                    .deductionAmount(computation.deductionAmount())
                    .grossSalary(computation.grossSalary())
                    .netSalary(computation.netSalary())
                    .month(request.getMonth())
                    .year(request.getYear())
                    .status(PayrollStatus.pending)
                    .build();

            generated.add(toResponse(deductionRepository.save(deduction)));
        }

        return generated;
    }

    @Transactional
    public List<PayrollResponse> approvePayroll(ApprovePayrollRequest request) {
        List<Deduction> payrollRecords = deductionRepository.findByMonthAndYear(request.getMonth(), request.getYear());
        if (payrollRecords.isEmpty()) {
            throw new ApiException("No payroll records found for " + request.getMonth() + "/" + request.getYear());
        }

        List<PayrollResponse> approved = new ArrayList<>();
        for (Deduction deduction : payrollRecords) {
            if (deduction.getStatus() == PayrollStatus.paid) {
                continue;
            }
            deduction.setStatus(PayrollStatus.paid);
            Deduction saved = deductionRepository.save(deduction);
            notificationService.ensureNotificationForPaidPayroll(saved);
            approved.add(toResponse(saved));
        }

        return approved;
    }

    @Transactional(readOnly = true)
    public List<PayrollResponse> getPayrollByPeriod(int month, int year) {
        return deductionRepository.findByMonthAndYear(month, year).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PayrollResponse> getPendingPayroll() {
        return deductionRepository.findByStatus(PayrollStatus.pending).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PayrollResponse> getPendingPayrollForEmployee(String employeeCode) {
        return deductionRepository.findPaySlipsByEmployeeCode(employeeCode).stream()
                .filter(d -> d.getStatus() == PayrollStatus.pending)
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PayrollResponse getPaySlip(String payrollCode, String employeeCodeOrNull) {
        Deduction deduction = deductionRepository.findByCode(payrollCode)
                .orElseThrow(() -> new ApiException("Pay slip not found: " + payrollCode));

        if (employeeCodeOrNull != null && !deduction.getEmployee().getCode().equals(employeeCodeOrNull)) {
            throw new ApiException("You can only access your own pay slip");
        }

        return toResponse(deduction);
    }

    @Transactional(readOnly = true)
    public List<PayrollResponse> getPaySlipsByEmployee(String employeeCode) {
        return deductionRepository.findPaySlipsByEmployeeCode(employeeCode).stream()
                .map(this::toResponse)
                .toList();
    }

    private String buildPayrollCode(Employment employment, int month, int year) {
        return "PAY-" + year + String.format("%02d", month) + "-" + employment.getEmployee().getCode();
    }

    private PayrollResponse toResponse(Deduction deduction) {
        return PayrollResponse.builder()
                .code(deduction.getCode())
                .employeeCode(deduction.getEmployee().getCode())
                .employeeName(deduction.getEmployee().getFirstName() + " " + deduction.getEmployee().getLastName())
                .baseSalary(deduction.getBaseSalary())
                .housingAmount(deduction.getHousingAmount())
                .transportAmount(deduction.getTransportAmount())
                .grossSalary(deduction.getGrossSalary())
                .employeeTaxedAmount(deduction.getEmployeeTaxedAmount())
                .pensionAmount(deduction.getPensionAmount())
                .medicalInsuranceAmount(deduction.getMedicalInsuranceAmount())
                .otherTaxedAmount(deduction.getOtherTaxedAmount())
                .deductionAmount(deduction.getDeductionAmount())
                .netSalary(deduction.getNetSalary())
                .month(deduction.getMonth())
                .year(deduction.getYear())
                .status(deduction.getStatus())
                .build();
    }
}
