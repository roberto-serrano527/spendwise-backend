package com.spendwise.repository;

import com.spendwise.model.Reminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface ReminderRepository extends JpaRepository<Reminder, UUID> {

    List<Reminder> findByUserIdAndIsActiveTrue(UUID userId);

    /**
     * Find reminders that are due today:
     * - ONCE: remind_date minus days_before = today
     * - MONTHLY: remind_day minus days_before = today's day of month
     * - WEEKLY: always due (days_before check by service)
     */
    @Query("""
        SELECT r FROM Reminder r
        WHERE r.isActive = true
        AND (
            (r.recurrence = 'ONCE' AND r.remindDate = :targetDate)
            OR (r.recurrence = 'MONTHLY' AND r.remindDay = :dayOfMonth)
            OR (r.recurrence = 'WEEKLY')
        )
    """)
    List<Reminder> findDueReminders(LocalDate targetDate, int dayOfMonth);
}
