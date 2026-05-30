package com.rwanda.erp.employee;

import com.rwanda.erp.employee.dto.EmployeeRequest;
import com.rwanda.erp.employee.dto.EmployeeResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import com.rwanda.erp.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
@Tag(name = "Employees", description = "Employee management APIs")
@SecurityRequirement(name = "bearerAuth")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final SecurityUtils securityUtils;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a new employee user")
    public EmployeeResponse register(@Valid @RequestBody EmployeeRequest request) {
        return employeeService.create(request);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Add employee (Manager only)")
    public EmployeeResponse create(@Valid @RequestBody EmployeeRequest request) {
        return employeeService.create(request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @Operation(summary = "List all employees")
    public List<EmployeeResponse> findAll() {
        return employeeService.findAll();
    }

    @GetMapping("/{code}")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN','EMPLOYEE')")
    @Operation(summary = "Get employee by code")
    public EmployeeResponse findByCode(@PathVariable String code) {
        securityUtils.assertCanAccessEmployee(code);
        return employeeService.findByCode(code);
    }

    @PutMapping("/{code}")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Update employee")
    public EmployeeResponse update(@PathVariable String code, @Valid @RequestBody EmployeeRequest request) {
        return employeeService.update(code, request);
    }

    @DeleteMapping("/{code}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Delete employee")
    public void delete(@PathVariable String code) {
        employeeService.delete(code);
    }
}
