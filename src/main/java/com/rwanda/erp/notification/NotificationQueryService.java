package com.rwanda.erp.notification;

import com.rwanda.erp.notification.dto.NotificationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationQueryService {

    private final PayrollNotificationRepository payrollNotificationRepository;

    @Transactional(readOnly = true)
    public List<NotificationResponse> findAll() {
        return payrollNotificationRepository.findAll().stream()
                .map(notification -> NotificationResponse.builder()
                        .id(notification.getId())
                        .employeeCode(notification.getEmployee().getCode())
                        .recipientEmail(notification.getRecipientEmail())
                        .message(notification.getMessage())
                        .emailSent(notification.isEmailSent())
                        .createdAt(notification.getCreatedAt())
                        .build())
                .toList();
    }
}
