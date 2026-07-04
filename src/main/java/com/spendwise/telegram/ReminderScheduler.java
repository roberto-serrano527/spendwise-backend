package com.spendwise.telegram;

import com.spendwise.repository.CreditCardRepository;
import com.spendwise.repository.ReminderRepository;
import com.spendwise.repository.TelegramUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnBean(SpendWiseTelegramBot.class)
public class ReminderScheduler {

    private final CreditCardRepository creditCardRepo;
    private final ReminderRepository reminderRepo;
    private final TelegramUserRepository telegramUserRepo;
    private final SpendWiseTelegramBot bot;

    /**
     * Runs every day at 9:00 AM server time.
     */
    @Scheduled(cron = "0 0 9 * * *")
    @Transactional
    public void processReminders() {
        LocalDate today = LocalDate.now();
        int todayDay = today.getDayOfMonth();

        log.info("Processing daily reminders for {}", today);

        // 1. Credit card cut-off reminders (2 days before)
        int cutOffTargetDay = wrapDay(todayDay + 2, today);
        creditCardRepo.findByCutOffDay(cutOffTargetDay).forEach(card -> {
            telegramUserRepo.findByUserId(card.getUser().getId()).ifPresent(telegramUser ->
                    bot.sendNotification(telegramUser.getTelegramId(),
                            String.format("⚠️ En 2 días es tu fecha de corte de *%s* (*%s).\nRevisa tus gastos del mes.",
                                    card.getAlias(),
                                    card.getLastFourDigits() != null ? card.getLastFourDigits() : "****"))
            );
        });

        // 2. Credit card payment due reminders (3 days before)
        int paymentTargetDay = wrapDay(todayDay + 3, today);
        creditCardRepo.findByPaymentDueDay(paymentTargetDay).forEach(card -> {
            telegramUserRepo.findByUserId(card.getUser().getId()).ifPresent(telegramUser ->
                    bot.sendNotification(telegramUser.getTelegramId(),
                            String.format("🚨 En 3 días vence tu pago de *%s*. ¡No olvides pagarlo!",
                                    card.getAlias()))
            );
        });

        // 3. Custom reminders
        reminderRepo.findDueReminders(today, todayDay).forEach(reminder -> {
            telegramUserRepo.findByUserId(reminder.getUser().getId()).ifPresent(telegramUser ->
                    bot.sendNotification(telegramUser.getTelegramId(),
                            String.format("📌 *Recordatorio:* %s%s",
                                    reminder.getTitle(),
                                    reminder.getAmount() != null
                                            ? String.format(" ($%,.2f)", reminder.getAmount())
                                            : ""))
            );
            reminder.setLastSentAt(OffsetDateTime.now());
        });

        log.info("Daily reminders processed successfully");
    }

    /**
     * Wraps day to handle month boundaries (e.g., day 33 → day 2 of next month concept).
     */
    private int wrapDay(int day, LocalDate reference) {
        int maxDays = reference.lengthOfMonth();
        return day > maxDays ? day - maxDays : day;
    }
}
