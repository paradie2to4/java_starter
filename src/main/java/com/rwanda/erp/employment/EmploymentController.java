package com.rwanda.erp.employment;

import com.rwanda.erp.employment.dto.EmploymentRequest;
import com.rwanda.erp.employment.dto.EmploymentResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employments")
@RequiredArgsConstructor
@Tag(name = "Employments", description = "Employment management APIs")
@SecurityRequirement(name = "bearerAuth")
public class EmploymentController {

    private final EmploymentService employmentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Create employment record")
    public EmploymentResponse create(@Valid @RequestBody EmploymentRequest request) {
        return employmentService.create(request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @Operation(summary = "List employment records")
    public List<EmploymentResponse> findAll() {
        return employmentService.findAll();
    }

    @GetMapping("/{code}")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN','EMPLOYEE')")
    @Operation(summary = "Get employment by code")
    public EmploymentResponse findByCode(@PathVariable String code) {
        return employmentService.findByCode(code);
    }

    @PutMapping("/{code}")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Update employment")
    public EmploymentResponse update(@PathVariable String code, @Valid @RequestBody EmploymentRequest request) {
        return employmentService.update(code, request);
    }

    @DeleteMapping("/{code}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Delete employment")
    public void delete(@PathVariable String code) {
        employmentService.delete(code);
    }
}
