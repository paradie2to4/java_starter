package com.rwanda.erp.notification.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class NotificationResponse {
    private Long id;
    private String employeeCode;
    private String recipientEmail;
    private String message;
    private boolean emailSent;
    private LocalDateTime createdAt;
}
