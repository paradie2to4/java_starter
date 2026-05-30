package com.rwanda.erp.deduction;

import com.rwanda.erp.common.DeductionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DeductionConfigRepository extends JpaRepository<DeductionConfig, Long> {
    Optional<DeductionConfig> findByDeductionTypeAndActiveTrue(DeductionType deductionType);
}
