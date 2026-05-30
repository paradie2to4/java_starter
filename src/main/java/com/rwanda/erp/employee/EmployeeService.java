package com.rwanda.erp.employee;

import com.rwanda.erp.common.ApiException;
import com.rwanda.erp.employee.dto.EmployeeRequest;
import com.rwanda.erp.employee.dto.EmployeeResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public EmployeeResponse create(EmployeeRequest request) {
        if (employeeRepository.existsByCode(request.getCode())) {
            throw new ApiException("Employee code already exists: " + request.getCode());
        }
        if (employeeRepository.existsByEmail(request.getEmail())) {
            throw new ApiException("Employee email already exists: " + request.getEmail());
        }

        Employee employee = Employee.builder()
                .code(request.getCode())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .roles(request.getRoles())
                .mobile(request.getMobile())
                .dateOfBirth(request.getDateOfBirth())
                .status(request.getStatus())
                .build();

        return toResponse(employeeRepository.save(employee));
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> findAll() {
        return employeeRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public EmployeeResponse findByCode(String code) {
        return employeeRepository.findByCode(code)
                .map(this::toResponse)
                .orElseThrow(() -> new ApiException("Employee not found: " + code));
    }

    @Transactional
    public EmployeeResponse update(String code, EmployeeRequest request) {
        Employee employee = employeeRepository.findByCode(code)
                .orElseThrow(() -> new ApiException("Employee not found: " + code));

        employee.setFirstName(request.getFirstName());
        employee.setLastName(request.getLastName());
        employee.setMobile(request.getMobile());
        employee.setDateOfBirth(request.getDateOfBirth());
        employee.setStatus(request.getStatus());
        employee.setRoles(request.getRoles());

        if (!employee.getEmail().equals(request.getEmail()) && employeeRepository.existsByEmail(request.getEmail())) {
            throw new ApiException("Employee email already exists: " + request.getEmail());
        }
        employee.setEmail(request.getEmail());

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            employee.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        return toResponse(employeeRepository.save(employee));
    }

    @Transactional
    public void delete(String code) {
        Employee employee = employeeRepository.findByCode(code)
                .orElseThrow(() -> new ApiException("Employee not found: " + code));
        employeeRepository.delete(employee);
    }

    private EmployeeResponse toResponse(Employee employee) {
        return EmployeeResponse.builder()
                .id(employee.getId())
                .code(employee.getCode())
                .firstName(employee.getFirstName())
                .lastName(employee.getLastName())
                .email(employee.getEmail())
                .roles(employee.getRoles())
                .mobile(employee.getMobile())
                .dateOfBirth(employee.getDateOfBirth())
                .status(employee.getStatus())
                .build();
    }
}
