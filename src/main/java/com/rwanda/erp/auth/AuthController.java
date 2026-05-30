package com.rwanda.erp.auth;

import com.rwanda.erp.auth.dto.AuthResponse;
import com.rwanda.erp.auth.dto.LoginRequest;
import com.rwanda.erp.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "JWT authentication endpoints")
public class AuthController {

    private final AuthService authService;
    private final SecurityUtils securityUtils;

    @PostMapping("/login")
    @Operation(summary = "Authenticate employee and receive JWT token")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Get current authenticated user and roles")
    public AuthResponse me() {
        var employee = securityUtils.getCurrentEmployee();
        return AuthResponse.builder()
                .token(null)
                .email(employee.getEmail())
                .employeeCode(employee.getCode())
                .roles(employee.getRoles())
                .build();
    }
}
