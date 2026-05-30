package com.rwanda.erp.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
@RequiredArgsConstructor
@Slf4j
public class DatabaseTriggerConfig {

    private final JdbcTemplate jdbcTemplate;

    @Value("${erp.institution.name}")
    private String institutionName;

    @EventListener(ApplicationReadyEvent.class)
    public void installPayrollNotificationTrigger() {
        try {
            String dbName = jdbcTemplate.queryForObject("select version()", String.class);
            if (dbName != null && dbName.toLowerCase(Locale.ROOT).contains("postgresql")) {
                installPostgresTrigger();
                return;
            }
            log.info("Non-PostgreSQL database detected. Trigger creation skipped.");
        } catch (Exception ex) {
            log.warn("Database trigger installation skipped: {}", ex.getMessage());
        }
    }

    private void installPostgresTrigger() {
        jdbcTemplate.execute("DROP TRIGGER IF EXISTS trg_payroll_paid_notification ON deductions");
        jdbcTemplate.execute("DROP FUNCTION IF EXISTS fn_insert_payroll_notification()");
        jdbcTemplate.execute("""
                CREATE FUNCTION fn_insert_payroll_notification()
                RETURNS trigger
                LANGUAGE plpgsql
                AS $$
                BEGIN
                    IF OLD.status = 'pending' AND NEW.status = 'paid' THEN
                        INSERT INTO payroll_notifications (
                            employee_id,
                            deduction_id,
                            message,
                            recipient_email,
                            email_sent,
                            created_at
                        )
                        SELECT
                            e.id,
                            NEW.id,
                            'Dear ' || e.first_name ||
                            ', Your salary of ' || NEW.month || '/' || NEW.year ||
                            ' from %s amounting to ' || NEW.net_salary ||
                            ' has been credited to your ' || e.code ||
                            ' account successfully.',
                            e.email,
                            FALSE,
                            CURRENT_TIMESTAMP
                        FROM employees e
                        WHERE e.id = NEW.employee_id
                        AND NOT EXISTS (
                            SELECT 1 FROM payroll_notifications pn WHERE pn.deduction_id = NEW.id
                        );
                    END IF;
                    RETURN NEW;
                END;
                $$;
                """.formatted(institutionName));
        jdbcTemplate.execute("""
                CREATE TRIGGER trg_payroll_paid_notification
                AFTER UPDATE ON deductions
                FOR EACH ROW
                EXECUTE FUNCTION fn_insert_payroll_notification()
                """);
        log.info("Installed PostgreSQL trigger: trg_payroll_paid_notification");
    }
}
