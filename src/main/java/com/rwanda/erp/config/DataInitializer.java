package com.rwanda.erp.config;

import com.rwanda.erp.common.DeductionType;
import com.rwanda.erp.common.EmployeeStatus;
import com.rwanda.erp.common.EmploymentStatus;
import com.rwanda.erp.deduction.DeductionConfig;
import com.rwanda.erp.deduction.DeductionConfigRepository;
import com.rwanda.erp.employee.Employee;
import com.rwanda.erp.employee.EmployeeRepository;
import com.rwanda.erp.employment.Employment;
import com.rwanda.erp.employment.EmploymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final DeductionConfigRepository deductionConfigRepository;
    private final EmployeeRepository employeeRepository;
    private final EmploymentRepository employmentRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner seedData() {
        return args -> {
            seedDeductionConfigs();
            seedSampleEmployees();
        };
    }

    private void seedDeductionConfigs() {
        if (deductionConfigRepository.count() > 0) {
            return;
        }

        saveConfig(DeductionType.EMPLOYEE_TAX, "Employee Tax", "30.0000");
        saveConfig(DeductionType.PENSION, "Pension (RSSB Jan 2025)", "6.0000");
        saveConfig(DeductionType.MEDICAL_INSURANCE, "Medical Insurance", "5.0000");
        saveConfig(DeductionType.CASH_ADVANCE, "Cash Advance", "5.0000");
        saveConfig(DeductionType.SINKING_FUND, "Sinking Fund", "1.0000");
        saveConfig(DeductionType.HOUSING, "Housing Allowance", "14.0000");
        saveConfig(DeductionType.TRANSPORT, "Transport Allowance", "14.0000");
    }

    private void saveConfig(DeductionType type, String name, String percentage) {
        deductionConfigRepository.save(DeductionConfig.builder()
                .deductionType(type)
                .name(name)
                .percentage(new BigDecimal(percentage))
                .active(true)
                .build());
    }

    private void seedSampleEmployees() {
        if (employeeRepository.count() > 0) {
            return;
        }

        Employee manager = createEmployee("MGR-001", "Manager", "User", "manager@gov.rw",
                Set.of("ROLE_MANAGER"), "250700000001");
        Employee admin = createEmployee("ADM-001", "Admin", "User", "admin@gov.rw",
                Set.of("ROLE_ADMIN"), "250700000002");
        Employee mugabo = createEmployee("123", "Mugabo", "Jean", "mugabo@gov.rw",
                Set.of("ROLE_EMPLOYEE"), "250788000123");
        Employee iratire = createEmployee("224", "Iratire", "Marie", "iratire@gov.rw",
                Set.of("ROLE_EMPLOYEE"), "250788000224");

        employeeRepository.saveAll(java.util.List.of(manager, admin, mugabo, iratire));

        employmentRepository.save(Employment.builder()
                .code("EMP-123")
                .employee(mugabo)
                .department("Finance")
                .position("Accountant")
                .baseSalary(new BigDecimal("70000.00"))
                .status(EmploymentStatus.active)
                .joiningDate(LocalDate.of(2020, 1, 15))
                .build());

        employmentRepository.save(Employment.builder()
                .code("EMP-224")
                .employee(iratire)
                .department("Human Resources")
                .position("HR Officer")
                .baseSalary(new BigDecimal("35000.00"))
                .status(EmploymentStatus.active)
                .joiningDate(LocalDate.of(2021, 6, 1))
                .build());
    }

    private Employee createEmployee(String code, String firstName, String lastName, String email,
                                    Set<String> roles, String mobile) {
        return Employee.builder()
                .code(code)
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .password(passwordEncoder.encode("Password@123"))
                .roles(roles)
                .mobile(mobile)
                .dateOfBirth(LocalDate.of(1990, 5, 20))
                .status(EmployeeStatus.active)
                .build();
    }
}
