package com.rwanda.erp.employee.dto;

import com.rwanda.erp.common.EmployeeStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.Set;

@Data
@Builder
public class EmployeeResponse {
    private Long id;
    private String code;
    private String firstName;
    private String lastName;
    private String email;
    private Set<String> roles;
    private String mobile;
    private LocalDate dateOfBirth;
    private EmployeeStatus status;
}
