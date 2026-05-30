package com.rwanda.erp.auth;

import com.rwanda.erp.auth.dto.AuthResponse;
import com.rwanda.erp.auth.dto.LoginRequest;
import com.rwanda.erp.employee.Employee;
import com.rwanda.erp.employee.EmployeeRepository;
import com.rwanda.erp.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final EmployeeRepository employeeRepository;

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtService.generateToken(userDetails);
        Employee employee = employeeRepository.findByEmail(request.getEmail())
                .orElseThrow();

        return AuthResponse.builder()
                .token(token)
                .email(employee.getEmail())
                .employeeCode(employee.getCode())
                .roles(employee.getRoles())
                .build();
    }
}
