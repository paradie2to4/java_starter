package com.rwanda.erp.employee.dto;

import com.rwanda.erp.common.EmployeeStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.Set;

@Data
public class EmployeeRequest {
    @NotBlank
    private String code;

    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;

    @Email
    @NotBlank
    private String email;

    @NotBlank
    private String password;

    @NotEmpty
    private Set<String> roles;

    @NotBlank
    private String mobile;

    @NotNull
    private LocalDate dateOfBirth;

    @NotNull
    private EmployeeStatus status;
}
