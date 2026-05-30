package com.rwanda.erp.notification;

import com.rwanda.erp.employee.Employee;
import com.rwanda.erp.payroll.Deduction;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final PayrollNotificationRepository payrollNotificationRepository;
    private final JavaMailSender mailSender;

    @Value("${erp.institution.name}")
    private String institutionName;

    @Transactional
    public void ensureNotificationForPaidPayroll(Deduction deduction) {
        if (payrollNotificationRepository.existsByDeductionId(deduction.getId())) {
            sendPendingEmails();
            return;
        }
        createAndSendNotification(deduction);
    }

    @Transactional
    public void createAndSendNotification(Deduction deduction) {
        Employee employee = deduction.getEmployee();
        String message = buildMessage(employee, deduction);

        PayrollNotification notification = PayrollNotification.builder()
                .employee(employee)
                .deduction(deduction)
                .message(message)
                .recipientEmail(employee.getEmail())
                .emailSent(false)
                .createdAt(LocalDateTime.now())
                .build();

        payrollNotificationRepository.save(notification);
        sendEmail(notification);
    }

    @Transactional
    public void sendPendingEmails() {
        payrollNotificationRepository.findByEmailSentFalse()
                .forEach(this::sendEmail);
    }

    private void sendEmail(PayrollNotification notification) {
        try {
            SimpleMailMessage mailMessage = new SimpleMailMessage();
            mailMessage.setTo(notification.getRecipientEmail());
            mailMessage.setSubject("Salary Payment Notification");
            mailMessage.setText(notification.getMessage());
            mailSender.send(mailMessage);
            notification.setEmailSent(true);
            payrollNotificationRepository.save(notification);
            log.info("Payroll email sent to {}", notification.getRecipientEmail());
        } catch (Exception ex) {
            log.warn("Email dispatch failed for {}: {}. Message stored in database.",
                    notification.getRecipientEmail(), ex.getMessage());
        }
    }

    private String buildMessage(Employee employee, Deduction deduction) {
        return String.format(
                "Dear %s, Your salary of %d/%d from %s amounting to %s has been credited to your %s account successfully.",
                employee.getFirstName(),
                deduction.getMonth(),
                deduction.getYear(),
                institutionName,
                deduction.getNetSalary().toPlainString(),
                employee.getCode()
        );
    }
}
