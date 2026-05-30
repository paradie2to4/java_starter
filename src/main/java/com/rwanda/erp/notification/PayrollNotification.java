package com.rwanda.erp.notification;

import com.rwanda.erp.employee.Employee;
import com.rwanda.erp.payroll.Deduction;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "payroll_notifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayrollNotification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "deduction_id", nullable = false)
    private Deduction deduction;

    @Column(nullable = false, length = 500)
    private String message;

    @Column(nullable = false, length = 150)
    private String recipientEmail;

    @Column(nullable = false)
    private boolean emailSent;

    @Column(nullable = false)
    private LocalDateTime createdAt;
}
