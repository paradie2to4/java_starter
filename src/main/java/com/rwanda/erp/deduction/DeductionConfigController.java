package com.rwanda.erp.deduction;

import com.rwanda.erp.deduction.dto.DeductionConfigRequest;
import com.rwanda.erp.deduction.dto.DeductionConfigResponse;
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
@RequestMapping("/api/deduction-configs")
@RequiredArgsConstructor
@Tag(name = "Deduction Configuration", description = "Tax and deduction rate management")
@SecurityRequirement(name = "bearerAuth")
public class DeductionConfigController {

    private final DeductionConfigService deductionConfigService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Create deduction rate configuration")
    public DeductionConfigResponse create(@Valid @RequestBody DeductionConfigRequest request) {
        return deductionConfigService.create(request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @Operation(summary = "List all deduction configurations")
    public List<DeductionConfigResponse> findAll() {
        return deductionConfigService.findAll();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Update deduction configuration")
    public DeductionConfigResponse update(@PathVariable Long id, @Valid @RequestBody DeductionConfigRequest request) {
        return deductionConfigService.update(id, request);
    }
}
