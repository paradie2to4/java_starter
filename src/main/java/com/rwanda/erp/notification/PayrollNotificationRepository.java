package com.rwanda.erp.notification;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PayrollNotificationRepository extends JpaRepository<PayrollNotification, Long> {
    List<PayrollNotification> findByEmailSentFalse();
    boolean existsByDeductionId(Long deductionId);
}
