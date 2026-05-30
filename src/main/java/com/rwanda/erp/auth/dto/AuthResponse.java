package com.rwanda.erp.auth.dto;

import lombok.Builder;
import lombok.Data;

import java.util.Set;

@Data
@Builder
public class AuthResponse {
    private String token;
    private String email;
    private String employeeCode;
    private Set<String> roles;
}
