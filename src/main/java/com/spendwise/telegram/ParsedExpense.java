package com.spendwise.telegram;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class ParsedExpense {
    private final BigDecimal amount;
    private final String description;
}
