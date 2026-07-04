package com.spendwise.telegram;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses natural-language expense messages from Telegram.
 *
 * Supported formats:
 *   "Gasté 150.50 en almuerzo"      → amount: 150.50, desc: "almuerzo"
 *   "café 45"                        → amount: 45.00,  desc: "café"
 *   "transporte 80 taxi al trabajo"  → amount: 80.00,  desc: "taxi al trabajo"
 *   "150"                            → amount: 150.00, desc: "Sin descripción"
 */
@Component
public class ExpenseMessageParser {

    private static final Pattern EXPENSE_PATTERN = Pattern.compile(
            "^(?:gast[eé]?\\s+)?([\\d]+(?:[.,][\\d]{1,2})?)\\s*(?:en\\s+)?(.+)?$",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );

    private static final Pattern AMOUNT_FIRST_PATTERN = Pattern.compile(
            "^(.+?)\\s+([\\d]+(?:[.,][\\d]{1,2})?)\\s*(.*)$",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );

    public Optional<ParsedExpense> parse(String message) {
        if (message == null || message.isBlank()) {
            return Optional.empty();
        }

        String trimmed = message.trim();

        // Try pattern 1: "Gasté 150 en almuerzo" or "150 almuerzo"
        Matcher matcher = EXPENSE_PATTERN.matcher(trimmed);
        if (matcher.matches()) {
            String rawAmount = matcher.group(1).replace(',', '.');
            String description = matcher.group(2) != null
                    ? matcher.group(2).trim()
                    : "Sin descripción";

            return Optional.of(new ParsedExpense(
                    new BigDecimal(rawAmount),
                    description.isEmpty() ? "Sin descripción" : description
            ));
        }

        // Try pattern 2: "café 45 en oxxo" → desc=café en oxxo, amount=45
        Matcher matcher2 = AMOUNT_FIRST_PATTERN.matcher(trimmed);
        if (matcher2.matches()) {
            String beforeAmount = matcher2.group(1).trim();
            String rawAmount = matcher2.group(2).replace(',', '.');
            String afterAmount = matcher2.group(3).trim();

            String description = afterAmount.isEmpty() ? beforeAmount : beforeAmount + " " + afterAmount;

            return Optional.of(new ParsedExpense(
                    new BigDecimal(rawAmount),
                    description
            ));
        }

        return Optional.empty();
    }
}
