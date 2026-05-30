package com.rwanda.erp.deduction;

import com.rwanda.erp.common.ApiException;
import com.rwanda.erp.common.DeductionType;
import com.rwanda.erp.deduction.dto.DeductionConfigRequest;
import com.rwanda.erp.deduction.dto.DeductionConfigResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DeductionConfigService {

    private final DeductionConfigRepository deductionConfigRepository;

    @Transactional
    public DeductionConfigResponse create(DeductionConfigRequest request) {
        deductionConfigRepository.findByDeductionTypeAndActiveTrue(request.getDeductionType())
                .ifPresent(existing -> {
                    throw new ApiException("Active configuration already exists for: " + request.getDeductionType());
                });

        DeductionConfig config = DeductionConfig.builder()
                .deductionType(request.getDeductionType())
                .name(request.getName())
                .percentage(request.getPercentage())
                .active(request.getActive())
                .build();

        return toResponse(deductionConfigRepository.save(config));
    }

    @Transactional(readOnly = true)
    public List<DeductionConfigResponse> findAll() {
        return deductionConfigRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public DeductionConfigResponse update(Long id, DeductionConfigRequest request) {
        DeductionConfig config = deductionConfigRepository.findById(id)
                .orElseThrow(() -> new ApiException("Deduction configuration not found"));

        config.setDeductionType(request.getDeductionType());
        config.setName(request.getName());
        config.setPercentage(request.getPercentage());
        config.setActive(request.getActive());

        return toResponse(deductionConfigRepository.save(config));
    }

    @Transactional(readOnly = true)
    public BigDecimal getRate(DeductionType type) {
        return deductionConfigRepository.findByDeductionTypeAndActiveTrue(type)
                .map(DeductionConfig::getPercentage)
                .orElseThrow(() -> new ApiException("Missing active deduction rate for: " + type));
    }

    private DeductionConfigResponse toResponse(DeductionConfig config) {
        return DeductionConfigResponse.builder()
                .id(config.getId())
                .deductionType(config.getDeductionType())
                .name(config.getName())
                .percentage(config.getPercentage())
                .active(config.isActive())
                .build();
    }
}
