package com.rwanda.erp.security;

import com.rwanda.erp.common.ApiException;
import com.rwanda.erp.employee.Employee;
import com.rwanda.erp.employee.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SecurityUtils {

    private final EmployeeRepository employeeRepository;

    public void assertCanAccessEmployee(String employeeCode) {
        if (hasAnyRole("ROLE_MANAGER", "ROLE_ADMIN")) {
            return;
        }

        Employee current = getCurrentEmployee();
        if (!current.getCode().equals(employeeCode)) {
            throw new ApiException("You can only access your own employee record");
        }
    }

    public Employee getCurrentEmployee() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            throw new ApiException("Unauthenticated request");
        }

        return employeeRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ApiException("Authenticated employee not found"));
    }

    public boolean hasAnyRole(String... roles) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return false;
        }
        for (String role : roles) {
            for (GrantedAuthority authority : authentication.getAuthorities()) {
                if (authority.getAuthority().equals(role)) {
                    return true;
                }
            }
        }
        return false;
    }
}
